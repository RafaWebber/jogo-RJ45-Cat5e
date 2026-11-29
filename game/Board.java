package game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

import static game.Cabeamentos.*;
import static game.Temas.*;

/**
 * O tabuleiro: guarda o estado da partida, trata o mouse, aplica as regras (teste, dicas, pontos)
 * e desenha. Não mexe em nenhum componente da janela: ele AVISA por meio do OuvinteJogo
 * e pede navegação ao Navegador.
 */
public class Board extends JPanel {
    static final int LARGURA = 1000, ALTURA = 650;   // tamanho lógico da área de jogo

    final Navegador nav;
    final OuvinteJogo ouvinte;
    java.util.function.BooleanSupplier dicasAdm = () -> false;   // a Janela troca por barra::dicasLigadas

    // ---------- estado ----------
    int fase = 0;
    int[] padrao = PADRAO_FASE[0];
    Fio[] fios = new Fio[8];
    Fio[] slot = new Fio[8];          // slot[p] = fio que está no pino p (null = vazio)
    Fio arrastando;
    int origem = -1;                  // pino de onde o fio arrastado saiu (-1 = bandeja)
    int offX, offY;
    int alvo = -1;
    Point mouse = new Point();
    int ledPasso = -1;                // -1 = sem teste; 0..8 = quantos LEDs já acenderam
    boolean[] ok = new boolean[8];
    int velocidade = 0;               // 0 = sem link, 100 ou 1000 Mbps
    float anim = 0;
    boolean conectando;
    float plugado = 0;
    Point ponteiro = new Point(-1, -1);

    final javax.swing.Timer teste = new javax.swing.Timer(300, e -> passoTeste());
    final javax.swing.Timer proximaFase = new javax.swing.Timer(1800, e -> iniciarFase(fase + 1));

    Fase[] fases = novasFases();
    int testesTotal;
    int testesFase;
    long faseInicio;                  // 0 = cronômetro da fase ainda não começou
    int segAnteriores;
    boolean usouDicas, faseEncerrada, partidaEncerrada;

    int dicasDisp;
    int dicasUsadas;
    boolean modoAdm;
    boolean[] revelado = new boolean[8];

    double escala = 1, dx = 0, dy = 0;

    final Rectangle BOTAO_TESTAR = new Rectangle(150, 472, 570, 148);

    public Board(Navegador nav, OuvinteJogo ouvinte) {
        this.nav = nav;
        this.ouvinte = ouvinte;
        setPreferredSize(new Dimension(LARGURA, ALTURA));
        setBackground(new Color(30, 34, 44));
        proximaFase.setRepeats(false);

        new javax.swing.Timer(30, e -> {
            anim += 0.02f;
            ouvinte.tique();   // a janela atualiza o cronômetro
            if (conectando) {
                plugado = Math.min(1, plugado + 0.09f);
                if (plugado >= 1) { conectando = false; comecarTeste(); }
            }
            if (velocidade > 0 || arrastando != null || todosEncaixados()) repaint();
        }).start();

        MouseAdapter m = new MouseAdapter() {
            public void mousePressed(MouseEvent e) { pegar(logico(e.getPoint())); }
            public void mouseDragged(MouseEvent e) { arrastar(logico(e.getPoint())); }
            public void mouseReleased(MouseEvent e) { soltar(logico(e.getPoint())); }
            public void mouseMoved(MouseEvent e) {
                Point p = ponteiro = logico(e.getPoint());
                boolean clicavel = fioEm(p) != null || (mostrarBotaoTestar() && BOTAO_TESTAR.contains(p));
                setCursor(Cursor.getPredefinedCursor(clicavel ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        };
        addMouseListener(m);
        addMouseMotionListener(m);
    }

    Fase[] novasFases() {
        Fase[] f = new Fase[N_FASES];
        for (int i = 0; i < N_FASES; i++) f[i] = new Fase();
        return f;
    }

    boolean keystone() { return fase == FASE_KEYSTONE; }

    void calcularEscala() {
        escala = Math.min(getWidth() / (double) LARGURA, getHeight() / (double) ALTURA);
        if (escala <= 0) escala = 1;
        dx = (getWidth() - LARGURA * escala) / 2;
        dy = (getHeight() - ALTURA * escala) / 2;
    }

    Point logico(Point p) {
        calcularEscala();
        return new Point((int) ((p.x - dx) / escala), (int) ((p.y - dy) / escala));
    }

    // ---------- fluxo da partida ----------
    void novaPartida() {
        proximaFase.stop();
        fases = novasFases();
        testesTotal = 0; segAnteriores = 0; dicasDisp = 0; dicasUsadas = 0;
        partidaEncerrada = false;
        usouDicas = modoAdm = dicasAdm.getAsBoolean();
        iniciarFase(0);
    }

    void iniciarFase(int f) {
        fase = f;
        padrao = PADRAO_FASE[f];
        testesFase = 0; faseInicio = 0; faseEncerrada = false;
        Arrays.fill(revelado, false);
        embaralharFios();
        ouvinte.status("Fase " + (fase + 1) + ": monte o " + FASES[fase] + " no padrão " + nomePadrao()
                + ". Errou um teste? Ganha 1 dica (tecla D).");
    }

    /** Devolve os fios para a bandeja em ordem aleatória (não zera testes, tempo nem dicas). */
    void embaralharFios() {
        if (partidaEncerrada) { ouvinte.status("Partida terminada. Aperte N para jogar de novo."); return; }
        if (faseEncerrada) return;
        resetTeste();
        arrastando = null; alvo = -1;
        List<Integer> ordem = new ArrayList<>();
        for (int i = 0; i < 8; i++) ordem.add(i);
        Collections.shuffle(ordem);
        for (int k = 0; k < 8; k++) {
            Fio fio = new Fio();
            fio.id = ordem.get(k);
            fio.casa = new Rectangle(70 + k * 95, 470, 30, 110);
            fios[fio.id] = fio;
        }
        Arrays.fill(slot, null);
        ouvinte.cabecalhoMudou();
        repaint();
    }

    String nomePadrao() { return padrao == T568B ? "T568B" : "T568A"; }

    void dicasAlteradas() {
        if (dicasAdm.getAsBoolean() && !partidaEncerrada) usouDicas = modoAdm = true;
        repaint();
    }

    /** Gasta 1 dica para revelar o fio certo de um pino (de preferência vazio ou errado). */
    void usarDica() {
        if (partidaEncerrada || faseEncerrada || teste.isRunning() || conectando || arrastando != null) return;
        if (dicasDisp == 0) {
            ouvinte.status("💡 Você não tem dicas. Ganha 1 a cada teste errado.");
            return;
        }
        int p = -1;
        for (int i = 0; i < 8 && p < 0; i++)
            if (!revelado[i] && (slot[i] == null || slot[i].id != padrao[i])) p = i;
        for (int i = 0; i < 8 && p < 0; i++)
            if (!revelado[i]) p = i;
        if (p < 0) { ouvinte.status("Todos os pinos desta fase já foram revelados."); return; }
        revelado[p] = true;
        dicasDisp--;
        dicasUsadas++;
        usouDicas = true;
        ouvinte.status("💡 Dica: o pino " + (p + 1) + " leva o fio " + NOMES[padrao[p]]
                + ".  (dicas restantes: " + dicasDisp + ")");
        ouvinte.cabecalhoMudou();
        repaint();
    }

    void resetTeste() {
        teste.stop(); ledPasso = -1; velocidade = 0; Arrays.fill(ok, false);
        conectando = false; plugado = 0;
    }

    // ---------- cronômetro ----------
    int segFase() {
        if (faseInicio == 0) return 0;
        return (int) ((System.currentTimeMillis() - faseInicio) / 1000);
    }

    int segTotal() { return segAnteriores + (faseEncerrada ? 0 : segFase()); }

    int encerrarFase() {
        int s = segFase();
        segAnteriores += s;
        faseEncerrada = true;
        return s;
    }

    boolean todosEncaixados() {
        for (Fio s : slot) if (s == null) return false;
        return true;
    }

    boolean mostrarBotaoTestar() {
        return todosEncaixados() && arrastando == null && !teste.isRunning() && !faseEncerrada && !partidaEncerrada
                && !conectando && plugado == 0;
    }

    /** Já mexeu em algum fio ou passou de fase nesta partida? */
    boolean emAndamento() { return !partidaEncerrada && (faseInicio != 0 || testesTotal > 0 || fase > 0); }

    /** Refazer: os fios no pino certo ficam, os errados voltam para a bandeja. */
    int devolverErrados() {
        resetTeste();
        int certos = 0;
        for (int p = 0; p < 8; p++) {
            Fio f = slot[p];
            if (f == null) continue;
            if (f.id == padrao[p]) certos++;
            else { slot[p] = null; f.pino = -1; }
        }
        repaint();
        return certos;
    }

    // ---------- geometria ----------
    Rectangle slotRect(int pino) {
        if (!keystone()) return new Rectangle(250 + pino * 60, 110, 40, 250);
        for (int r = 0; r < 4; r++) {
            if (KS_ESQ[r] == pino) return new Rectangle(250, 105 + r * 66, 190, 46);
            if (KS_DIR[r] == pino) return new Rectangle(520, 105 + r * 66, 190, 46);
        }
        return new Rectangle();
    }

    Rectangle encaixado(int pino) {
        Rectangle s = slotRect(pino);
        return keystone() ? new Rectangle(s.x + 8, s.y + 8, s.width - 16, s.height - 16)
                : new Rectangle(s.x + 5, s.y + 25, s.width - 10, s.height - 25);
    }

    Rectangle limites(Fio f) {
        if (f == arrastando) return new Rectangle(mouse.x - offX, mouse.y - offY, 30, 110);
        return f.pino >= 0 ? encaixado(f.pino) : f.casa;
    }

    Fio fioEm(Point p) {
        for (int i = 7; i >= 0; i--) if (fios[i] != null && limites(fios[i]).contains(p)) return fios[i];
        return null;
    }

    int slotMaisProximo(Point p) {
        int melhor = -1; double menor = 70;
        for (int i = 0; i < 8; i++) {
            Rectangle s = slotRect(i);
            double d = s.contains(p) ? 0 : Point.distance(p.x, p.y, s.getCenterX(), s.getCenterY());
            if (d < menor) { menor = d; melhor = i; }
        }
        return melhor;
    }

    // ---------- mouse ----------
    void pegar(Point p) {
        if (mostrarBotaoTestar() && BOTAO_TESTAR.contains(p)) { iniciarTeste(); return; }
        if (teste.isRunning() || conectando || faseEncerrada) return;
        Fio f = fioEm(p);
        if (f == null) return;
        if (faseInicio == 0) faseInicio = System.currentTimeMillis();
        resetTeste();
        if (f.pino >= 0) {
            offX = 15; offY = 55;
            origem = f.pino; slot[f.pino] = null; f.pino = -1;
        } else {
            offX = p.x - f.casa.x; offY = p.y - f.casa.y;
            origem = -1;
        }
        arrastando = f; mouse = p; alvo = slotMaisProximo(p);
        setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
        repaint();
    }

    void arrastar(Point p) {
        if (arrastando == null) return;
        mouse = p; alvo = slotMaisProximo(p);
        repaint();
    }

    void soltar(Point p) {
        if (arrastando == null) return;
        Fio f = arrastando; arrastando = null; alvo = -1;
        int melhor = slotMaisProximo(p);
        if (melhor >= 0) {
            Fio antigo = slot[melhor];
            if (antigo != null) {
                antigo.pino = origem;
                if (origem >= 0) slot[origem] = antigo;
            }
            slot[melhor] = f; f.pino = melhor;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        int n = 0; for (Fio s : slot) if (s != null) n++;
        ouvinte.status(n == 8 ? "Tudo encaixado! Clique em CONECTAR E TESTAR O CABO (ou aperte T)."
                : "Fios encaixados: " + n + "/8");
        repaint();
    }

    // ---------- teste ----------
    void iniciarTeste() {
        if (partidaEncerrada) { ouvinte.status("Partida terminada. Aperte N para jogar de novo."); return; }
        if (arrastando != null || teste.isRunning() || conectando || faseEncerrada) return;
        for (Fio s : slot) if (s == null) { ouvinte.status("Encaixe os 8 fios antes de testar."); return; }
        resetTeste();
        conectando = true;   // o plugue desliza até o testador; ao encaixar chama comecarTeste()
        ouvinte.status("Conectando o cabo ao testador...");
    }

    void comecarTeste() {
        for (int i = 0; i < 8; i++) ok[i] = slot[i].id == padrao[i];
        testesTotal++; testesFase++;
        velocidade = 0; ledPasso = 0; teste.restart();
        ouvinte.status("Testando pino a pino...");
        ouvinte.cabecalhoMudou();
    }

    void passoTeste() {
        ledPasso++;
        if (ledPasso >= 8) { teste.stop(); finalizar(); }
        repaint();
    }

    void finalizar() {
        StringBuilder erros = new StringBuilder();
        for (int i = 0; i < 8; i++) if (!ok[i]) erros.append(i + 1).append(' ');
        String msg, titulo, explicacao;
        if (erros.length() == 0) {
            velocidade = 1000;
            ouvinte.status("✔ Link Gigabit (1000 Mbps)! Os 4 pares estão corretos. A internet passou!");
            faseConcluida();
            return;
        } else if (ok[0] && ok[1] && ok[2] && ok[5]) {
            velocidade = 100;
            titulo = "LINK SÓ A 100 MBPS";
            explicacao = "Os pinos 1, 2, 3 e 6 estão certos, mas o Gigabit usa os 8 fios.";
            msg = "⚠ Link só a 100 Mbps: pinos 1,2,3,6 OK, mas erros nos pinos: " + erros + "(Gigabit usa os 8 fios).";
        } else {
            titulo = "SEM LINK";
            explicacao = "Lembre: 1-2 e 3-6 são os pares de dados do Fast Ethernet.";
            msg = "✘ Sem link. Pinos errados: " + erros + "→ Lembre: 1-2 e 3-6 são os pares de dados do Fast Ethernet.";
        }
        dicasDisp++;   // cada teste errado dá direito a 1 dica
        ouvinte.cabecalhoMudou();
        ouvinte.status(msg + "  💡 +1 dica (" + dicasDisp + ")");
        repaint();
        perguntarAposErro(titulo, explicacao, erros.toString().trim());
    }

    /** Errou: mostra os pinos e deixa escolher refazer ou seguir (RJ45: próxima fase; keystone: desistir). */
    void perguntarAposErro(String titulo, String explicacao, String erros) {
        boolean ks = keystone();
        String cinza = Formato.hex(new Color(165, 174, 194));
        JLabel texto = new JLabel("<html><div style='width:350px'>"
                + "O cabo <b>" + FASES[fase] + "</b> não passou. Pinos errados: <b><font color='" + Formato.hex(VERMELHO) + "'>" + erros + "</font></b><br>"
                + "<font color='" + cinza + "'>" + explicacao + "</font><br><br>"
                + "<b><font color='" + Formato.hex(AMARELO) + "'>+1 dica!</font></b> Você tem <b>" + dicasDisp + "</b> "
                + (dicasDisp == 1 ? "dica" : "dicas") + " para usar (tecla D ou o botão).<br>"
                + "Testes até agora: <b>" + testesTotal + "</b>"
                + (ks ? "" : " <font color='" + cinza + "'>(continua contando na próxima fase)</font>") + "</div></html>");
        texto.setFont(texto.getFont().deriveFont(Font.PLAIN, 14f));
        texto.setAlignmentX(LEFT_ALIGNMENT);
        JComponent pinos = new PinosTeste(ok.clone());
        pinos.setAlignmentX(LEFT_ALIGNMENT);
        JPanel corpo = new JPanel();
        corpo.setOpaque(false);
        corpo.setLayout(new BoxLayout(corpo, BoxLayout.Y_AXIS));
        corpo.add(pinos);
        corpo.add(Box.createVerticalStrut(14));
        corpo.add(texto);

        String[] opcoes = {(ks ? "Refazer a " : "Refazer o ") + FASES[fase],
                ks ? "Desistir" : "Ir para a próxima fase: " + FASES[fase + 1]};
        String[] descr = {"os fios certos ficam no lugar, os errados voltam para a bandeja",
                ks ? "salva no ranking o que você fez até aqui (" + pontosPartida() + " pontos)"
                        : "pula o " + FASES[fase] + " com 0 pontos nele"};
        int r = Dialogo.perguntar(this, titulo, velocidade == 100 ? AMARELO : VERMELHO, corpo, opcoes, descr,
                new Color[]{CORES[5], ks ? VERMELHO : CORES[1]});
        if (r != 1) { refazer(); return; }   // Esc também conta como refazer

        Fase f = fases[fase];
        f.ok = false; f.desistiu = ks; f.falhas = testesFase; f.seg = encerrarFase(); f.pontos = 0; f.estrelas = 0;
        if (ks) { terminarPartida(true); return; }
        String pulada = FASES[fase];
        iniciarFase(fase + 1);
        ouvinte.status("Você pulou o " + pulada + " (0 pontos nele). Fase " + (fase + 1) + ": monte o "
                + FASES[fase] + " no padrão " + nomePadrao() + ".");
    }

    void refazer() {
        int certos = devolverErrados();
        ouvinte.status("Refazendo a fase " + (fase + 1) + " (" + FASES[fase] + "): " + certos
                + " fio(s) certo(s) ficaram no lugar, os errados voltaram para a bandeja. (próximo teste: nº "
                + (testesTotal + 1) + ")");
    }

    // ---------- pontuação ----------
    /** Soma dos pontos das fases concluídas (x2 se não usou dicas). */
    int pontosPartida() {
        int pontos = 0;
        for (Fase f : fases) pontos += f.pontos;
        return usouDicas ? pontos : pontos * 2;
    }

    void faseConcluida() {
        Fase f = fases[fase];
        f.ok = true;
        f.seg = encerrarFase();
        f.falhas = testesFase - 1;
        f.pontos = Math.max(100, 1000 - 5 * f.seg - 150 * f.falhas);
        f.estrelas = (f.falhas == 0 && f.seg <= 60) ? 3 : (f.falhas <= 1 && f.seg <= 120) ? 2 : 1;
        ouvinte.cabecalhoMudou();
        repaint();

        if (fase < N_FASES - 1) {
            ouvinte.status("✔ " + FASES[fase] + " perfeito! " + Formato.estrelas(f.estrelas) + " " + f.pontos
                    + " pontos. Indo para a fase " + (fase + 2) + ": " + FASES[fase + 1] + "...");
            proximaFase.restart();
        } else {
            terminarPartida(false);
        }
    }

    void terminarPartida(boolean desistiu) {
        partidaEncerrada = true;
        int pontos = pontosPartida();
        StringBuilder codigo = new StringBuilder();
        for (Fase f : fases) codigo.append(f.ok ? '1' : '0');
        int seg = segAnteriores;

        int recordeAnterior = 0;   // a lista vem ordenada: a primeira partida do jogador é a melhor
        for (Resultado r : Ranking.carregarRanking())
            if (r.nome().equalsIgnoreCase(nav.jogador())) { recordeAnterior = r.pontos(); break; }
        Ranking.salvarResultado(new Resultado(nav.jogador(), pontos, seg, testesTotal, codigo.toString(), usouDicas,
                "A/B/KS-B", LocalDate.now().toString()));

        ouvinte.partidaTerminou(fases, desistiu, seg, testesTotal, dicasUsadas, modoAdm, usouDicas, pontos, recordeAnterior);
    }

    // ---------- desenho ----------
    void desenharFio(Graphics2D g, int id, Rectangle r, float alpha) {
        Composite oldC = g.getComposite();
        Shape oldClip = g.getClip();
        Stroke oldS = g.getStroke();
        if (alpha < 1f) g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        Shape forma = new RoundRectangle2D.Float(r.x, r.y, r.width, r.height, 10, 10);
        g.setColor(LISTRADO[id] ? Color.WHITE : CORES[id]);
        g.fill(forma);
        if (LISTRADO[id]) {
            g.clip(forma);
            g.setColor(CORES[id]);
            g.setStroke(new BasicStroke(8));
            for (int d = -r.height; d < r.width; d += 22)
                g.drawLine(r.x + d, r.y + r.height, r.x + d + r.height, r.y);
            g.setClip(oldClip);
        }
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(new Color(0, 0, 0, 150));
        g.draw(forma);
        g.setStroke(oldS);
        g.setComposite(oldC);
    }

    void painel(Graphics2D g, int x, int y, int w, int h) {
        g.setPaint(new GradientPaint(0, y, new Color(52, 58, 75), 0, y + h, new Color(38, 43, 56)));
        g.fillRoundRect(x, y, w, h, 20, 20);
        g.setColor(BORDA);
        g.drawRoundRect(x, y, w, h, 20, 20);
    }

    void texto(Graphics2D g, String s, int x, int y, Color c, float tam, boolean centro) {
        g.setFont(getFont().deriveFont(tam));
        g.setColor(c);
        if (centro) x -= g.getFontMetrics().stringWidth(s) / 2;
        g.drawString(s, x, y);
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, new Color(22, 26, 37), 0, getHeight(), new Color(34, 39, 52)));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(new Color(255, 255, 255, 12));
        for (int y = 14; y < getHeight(); y += 28)
            for (int x = 14; x < getWidth(); x += 28) g.fillRect(x, y, 2, 2);
        calcularEscala();
        g.translate(dx, dy);
        g.scale(escala, escala);
        boolean dicasLigadas = dicasAdm.getAsBoolean();
        boolean keystone = keystone();
        Color amarelo = new Color(255, 210, 60);

        // corpo do conector
        if (keystone) {
            g.setColor(new Color(240, 240, 245));
            g.fillRoundRect(220, 70, 520, 310, 24, 24);
            g.setColor(new Color(150, 150, 160)); g.drawRoundRect(220, 70, 520, 310, 24, 24);
            texto(g, "KEYSTONE CAT.5e  (punch-down)", 480, 92, new Color(90, 90, 100), 13f, true);
            texto(g, "Padrão " + nomePadrao() + " (etiqueta da tomada)", 480, 372, new Color(90, 90, 100), 12f, true);
        } else {
            g.setColor(new Color(190, 220, 240, 110));
            g.fillRoundRect(220, 70, 520, 310, 24, 24);
            g.setColor(new Color(170, 175, 185)); g.setStroke(new BasicStroke(3));
            g.drawRoundRect(220, 70, 520, 310, 24, 24); g.setStroke(new BasicStroke(1));
            texto(g, "PLUGUE RJ45 " + nomePadrao() + " (vista de baixo, pino 1 à esquerda)", 480, 395, new Color(190, 195, 205), 12f, true);
        }

        // pinos
        for (int p = 0; p < 8; p++) {
            Rectangle s = slotRect(p);
            if (!keystone) {
                g.setColor(new Color(235, 190, 40));
                g.fillRoundRect(s.x + 14, 76, 12, 28, 4, 4);
                texto(g, String.valueOf(p + 1), s.x + 20, 64, revelado[p] ? amarelo : Color.WHITE, 15f, true);
            }
            g.setColor(keystone ? new Color(0, 0, 0, 25) : new Color(255, 255, 255, 40));
            g.fillRoundRect(s.x, s.y, s.width, s.height, 10, 10);
            g.setColor(new Color(120, 125, 135));
            g.drawRoundRect(s.x, s.y, s.width, s.height, 10, 10);
            if (keystone) texto(g, "Pino " + (p + 1), s.x + 8, s.y + 18, new Color(70, 70, 80), 13f, false);

            // fio "fantasma": dica revelada ou "Mostrar dicas" (só adm)
            if (slot[p] == null && (dicasLigadas || revelado[p])) {
                int esperado = padrao[p];
                desenharFio(g, esperado, encaixado(p), 0.28f);
                if (keystone) {
                    texto(g, NOMES[esperado], s.x + s.width - 8 - g.getFontMetrics().stringWidth(NOMES[esperado]), s.y + 18, new Color(60, 60, 70), 12f, false);
                } else {
                    textoVertical(g, s, NOMES[esperado]);
                }
            }
            if (revelado[p]) {
                g.setColor(amarelo);
                g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1, new float[]{5, 4}, 0));
                g.drawRoundRect(s.x - 5, s.y - 5, s.width + 10, s.height + 10, 14, 14);
                g.setStroke(new BasicStroke(1));
            }
        }

        // destaque do pino onde o fio vai cair
        if (arrastando != null && alvo >= 0) {
            Rectangle s = slotRect(alvo);
            g.setColor(new Color(80, 200, 255, 60));
            g.fillRoundRect(s.x, s.y, s.width, s.height, 10, 10);
            g.setColor(new Color(80, 200, 255));
            g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1, new float[]{8, 6}, anim * 40));
            g.drawRoundRect(s.x - 3, s.y - 3, s.width + 6, s.height + 6, 12, 12);
            g.setStroke(new BasicStroke(1));
        }

        // fios encaixados
        for (Fio f : fios) if (f.pino >= 0 && f != arrastando) {
            desenharFio(g, f.id, encaixado(f.pino), 1f);
            if (ledPasso >= 0 && f.pino < ledPasso) {
                Rectangle s = slotRect(f.pino);
                g.setColor(ok[f.pino] ? new Color(0, 220, 90) : new Color(240, 50, 50));
                g.setStroke(new BasicStroke(3));
                g.drawRoundRect(s.x - 2, s.y - 2, s.width + 4, s.height + 4, 12, 12);
                g.setStroke(new BasicStroke(1));
            }
        }

        // bandeja
        painel(g, 20, 440, 830, 190);
        texto(g, todosEncaixados() ? "Todos os fios encaixados! Agora conecte o cabo no testador:"
                : "Fios soltos: arraste para o conector (soltar em cima de outro fio troca os dois)", 36, 460, new Color(170, 180, 200), 13f, false);
        for (Fio f : fios) if (f.pino < 0 && f != arrastando) {
            desenharFio(g, f.id, f.casa, 1f);
            texto(g, NOMES[f.id], f.casa.x + 15, f.casa.y + f.casa.height + 16, new Color(200, 205, 215), 10.5f, true);
        }
        if (arrastando != null) {
            Rectangle r = limites(arrastando);
            g.setColor(new Color(0, 0, 0, 90));
            g.fillRoundRect(r.x + 6, r.y + 8, r.width, r.height, 10, 10);
            desenharFio(g, arrastando.id, r, 1f);
        }

        if (todosEncaixados() && arrastando == null && !partidaEncerrada) desenharConexao(g);

        painelTestador(g, amarelo);
        painelAtalhos(g);
        g.dispose();
    }

    /** Em vez de um botão: o plugue do cabo pronto para entrar no testador. */
    void desenharConexao(Graphics2D g) {
        Rectangle b = BOTAO_TESTAR;
        boolean clicavel = mostrarBotaoTestar();
        boolean hover = clicavel && b.contains(ponteiro);
        Shape oldClip = g.getClip();

        g.setColor(new Color(30, 34, 44));
        g.fillRoundRect(b.x, b.y, b.width, b.height, 22, 22);
        g.setStroke(new BasicStroke(hover ? 2.5f : 1.3f));
        g.setColor(hover ? DESTAQUE : new Color(84, 92, 112));
        g.drawRoundRect(b.x, b.y, b.width, b.height, 22, 22);
        g.setStroke(new BasicStroke(1));
        g.clip(new RoundRectangle2D.Float(b.x + 2, b.y + 2, b.width - 4, b.height - 4, 20, 20));

        int tx = b.x + b.width - 200, ty = b.y + 12, tw = 184, th = 88;   // testador
        double cy = ty + th / 2.0;
        float e = plugado * plugado * (3 - 2 * plugado);
        double solto = tx - 62 + (hover ? 14 : 7) * Math.sin(anim * 5);
        double frente = solto + (tx + 34 - solto) * e;
        double fim = frente - 116;
        Desenho.pintarCabo(g, new CubicCurve2D.Double(b.x - 20, cy + 26, b.x + 70, cy + 26, fim - 70, cy, fim, cy), AZUL_CABO, 15, false);
        Desenho.pintarPlugue(g, frente, cy, 2, AZUL_CABO);

        if (clicavel) {
            g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int k = 0; k < 3; k++) {
                double a = 0.5 + 0.5 * Math.sin(anim * 7 - k * 1.1);
                g.setColor(new Color(80, 200, 255, (int) (40 + 190 * a)));
                int sx = (int) frente + 12 + k * 13;
                g.drawPolyline(new int[]{sx, sx + 7, sx}, new int[]{(int) cy - 9, (int) cy, (int) cy + 9}, 3);
            }
            g.setStroke(new BasicStroke(1));
        }

        // testador (por cima: a ponta do plugue some dentro da porta)
        g.setPaint(new GradientPaint(0, ty, new Color(84, 91, 110), 0, ty + th, new Color(54, 60, 75)));
        g.fillRoundRect(tx, ty, tw, th, 14, 14);
        g.setColor(new Color(120, 128, 148));
        g.drawRoundRect(tx, ty, tw, th, 14, 14);
        g.setColor(new Color(14, 16, 22));
        g.fillRoundRect(tx + 4, (int) cy - 30, 12, 60, 5, 5);
        texto(g, "TESTADOR", tx + 30, ty + 21, new Color(200, 206, 220), 11f, false);

        boolean testando = conectando || teste.isRunning();
        boolean pronto = !testando && plugado >= 1 && ledPasso >= 8;
        boolean pisca = Math.sin(anim * 14) > 0;
        Color apagado = new Color(40, 44, 54), verde = new Color(0, 230, 100), ambar = new Color(255, 190, 40);
        Color link = apagado, act = apagado;
        String visor = "aguardando cabo";
        if (testando) {
            link = pisca ? ambar : apagado;
            visor = conectando ? "conectando..." : "testando " + Math.min(8, ledPasso + 1) + "/8";
        } else if (pronto) {
            link = velocidade == 1000 ? verde : velocidade == 100 ? ambar : new Color(240, 50, 50);
            act = velocidade > 0 && pisca ? verde : apagado;
            visor = velocidade > 0 ? "link " + velocidade + " Mbps" : "sem link";
        }
        g.setColor(link); g.fillOval(tx + tw - 44, ty + 11, 11, 11);
        g.setColor(act);  g.fillOval(tx + tw - 26, ty + 11, 11, 11);
        g.setColor(new Color(16, 26, 22));
        g.fillRoundRect(tx + 28, ty + 34, tw - 42, 36, 8, 8);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        g.setColor(new Color(120, 255, 170));
        g.drawString(visor, tx + 28 + (tw - 42 - g.getFontMetrics().stringWidth(visor)) / 2, ty + 57);
        g.setClip(oldClip);

        int cx = b.x + b.width / 2;
        String titulo = clicavel ? "CONECTAR E TESTAR O CABO" : testando ? "Testando o cabo..." : "Cabo conectado ao testador";
        g.setFont(getFont().deriveFont(Font.BOLD, 19f));
        g.setColor(hover ? DESTAQUE : Color.WHITE);
        g.drawString(titulo, cx - g.getFontMetrics().stringWidth(titulo) / 2, b.y + 122);
        if (clicavel) texto(g, "clique aqui ou aperte T / Enter", cx, b.y + 140, new Color(170, 180, 200), 12f, true);
    }

    void textoVertical(Graphics2D g, Rectangle s, String nome) {
        AffineTransform old = g.getTransform();
        g.rotate(-Math.PI / 2, s.x + 25, s.y + s.height - 8);
        texto(g, nome, s.x + 25, s.y + s.height - 8, new Color(30, 30, 30, 200), 11f, false);
        g.setTransform(old);
    }

    void painelAtalhos(Graphics2D g) {
        int x = 865, y = 440;
        painel(g, x, y, 115, 190);
        texto(g, "ATALHOS", x + 57, y + 22, DESTAQUE, 12f, true);
        String[] linhas = {"T / Enter  testar", "D  usar dica", "R  embaralhar", "N  nova partida", "K  ranking", "M  menu inicial"};
        for (int i = 0; i < linhas.length; i++)
            texto(g, linhas[i], x + 12, y + 48 + i * 24, new Color(190, 195, 210), 11.5f, false);
    }

    void painelTestador(Graphics2D g, Color amarelo) {
        int x = 770, y = 70;
        painel(g, x, y, 210, 310);
        texto(g, "TESTADOR DE CABO", x + 105, y + 24, DESTAQUE, 13f, true);
        for (int i = 0; i < 8; i++) {
            int ly = y + 50 + i * 24;
            Color c = new Color(80, 85, 95);
            if (ledPasso >= 0 && i < ledPasso) c = ok[i] ? new Color(0, 230, 100) : new Color(240, 50, 50);
            g.setColor(c); g.fillOval(x + 14, ly - 11, 14, 14);
            String n = slot[i] != null ? NOMES[slot[i].id] : "—";
            texto(g, (i + 1) + "  " + n, x + 38, ly, revelado[i] ? amarelo : new Color(210, 215, 225), 12f, false);
            if (revelado[i]) desenharFio(g, padrao[i], new Rectangle(x + 186, ly - 15, 12, 19), 1f);
        }
        int ny = y + 270;
        g.setColor(new Color(70, 75, 90)); g.fillRoundRect(x + 12, ny - 16, 44, 28, 8, 8);
        g.fillRoundRect(x + 154, ny - 16, 44, 28, 8, 8);
        texto(g, "PC", x + 34, ny + 3, Color.WHITE, 12f, true);
        texto(g, "Web", x + 176, ny + 3, Color.WHITE, 12f, true);
        g.setColor(velocidade == 1000 ? new Color(0, 230, 100) : velocidade == 100 ? new Color(240, 190, 40) : new Color(110, 110, 120));
        g.setStroke(new BasicStroke(3)); g.drawLine(x + 56, ny - 2, x + 154, ny - 2); g.setStroke(new BasicStroke(1));
        if (velocidade > 0) {
            int pacotes = velocidade == 1000 ? 5 : 2;
            for (int k = 0; k < pacotes; k++) {
                float t = (anim * (velocidade == 1000 ? 2f : 1f) + k / (float) pacotes) % 1f;
                g.fillOval(x + 56 + (int) (t * 92), ny - 6, 8, 8);
            }
            texto(g, velocidade + " Mbps", x + 105, ny + 24, Color.WHITE, 12f, true);
        } else {
            texto(g, "sem link", x + 105, ny + 24, new Color(170, 170, 180), 12f, true);
        }
    }
}
