package game;

import javax.swing.*;
import java.awt.*;

import static game.Cabeamentos.*;
import static game.Desenho.*;
import static game.Temas.*;

/** Tela de fim de partida (concluiu ou desistiu): estrelas e pontos por fase, resumo e total. */
public class TResultado extends JPanel {
    static final int W = 1000, H = 490;   // tamanho lógico do placar

    Temas temas;
    final Navegador nav;
    Fase[] fases = new Fase[0];
    boolean desistiu, modoAdm, usouDicas;
    int seg, testes, dicas, pontos, recorde;
    Runnable principal = () -> { };   // ação do Enter (primeiro botão)
    final JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));

    public TResultado(Navegador nav) {
        this.nav = nav;
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(118, 20, 112, 20));
        JComponent placar = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                pintarPlacar((Graphics2D) g.create(), getWidth(), getHeight());
            }
        };
        botoes.setOpaque(false);
        add(placar, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);
    }

    /** Guarda os números da partida que acabou e monta os botões (quem desistiu vê "Outro jogador" primeiro). */
    void abrir(Fase[] fases, boolean desistiu, int seg, int testes, int dicas, boolean modoAdm, boolean usouDicas,
               int pontos, int recorde) {
        this.fases = fases; this.desistiu = desistiu; this.seg = seg; this.testes = testes; this.dicas = dicas;
        this.modoAdm = modoAdm; this.usouDicas = usouDicas; this.pontos = pontos; this.recorde = recorde;
        botoes.removeAll();
        BotaoCabo deNovo = botao("Jogar novamente", CORES[5], nav::jogarNovamente);
        BotaoCabo outro = botao(desistiu ? "Outro jogador" : "Trocar jogador", CORES[1], nav::novoJogo);
        botoes.add(desistiu ? outro : deNovo);
        botoes.add(desistiu ? deNovo : outro);
        botoes.add(botao("Ranking (K)", CORES[3], nav::abrirRanking));
        botoes.add(botao("Menu inicial (M)", CINZA, nav::voltarAoMenu));
        BotaoCabo primeiro = (BotaoCabo) botoes.getComponent(0);
        primeiro.setText(primeiro.getText() + " (Enter)");
        principal = desistiu ? nav::novoJogo : nav::jogarNovamente;   // o Enter acompanha o primeiro botão
        botoes.revalidate();
        repaint();
    }

    BotaoCabo botao(String texto, Color cor, Runnable acao) {
        BotaoCabo b = new BotaoCabo(texto, cor);
        b.setFocusable(false);
        b.addActionListener(e -> acao.run());
        return b;
    }

    void pintarPlacar(Graphics2D g, int w, int h) {
        suavizar(g);
        double escala = Math.min(w / (double) W, h / (double) H);
        g.translate((w - W * escala) / 2, (h - H * escala) / 2);
        g.scale(escala, escala);   // daqui para frente as coordenadas são as lógicas (1000 x 490)
        Font base = new Font(Font.DIALOG, Font.PLAIN, 14), negrito = base.deriveFont(Font.BOLD);
        Font mono = new Font(Font.MONOSPACED, Font.BOLD, 11);
        Color apagado = new Color(140, 150, 172);

        boolean tudoCerto = true;
        for (Fase f : fases) tudoCerto &= f.ok;
        escrever(g, desistiu ? "VOCÊ DESISTIU" : "PARTIDA CONCLUÍDA!", 500, 34,
                desistiu ? AMARELO : VERDE, negrito.deriveFont(32f), true);
        escrever(g, nav.jogador() + "  ·  " + (desistiu ? "sua pontuação ficou com o que você fez até aqui"
                        : tudoCerto ? "rede completa, internet funcionando!" : "você chegou ao fim, mas pulou alguma fase"),
                500, 60, new Color(165, 174, 194), base, true);

        // um cartão por fase: estrelas (vermelha, amarela ou verde), tempo, erros e pontos
        for (int i = 0; i < fases.length; i++) {
            Fase f = fases[i];
            int x = 120 + i * 260, y = 78, cx = x + 120;
            Color c = f.ok ? corEstrelas(f.estrelas) : BORDA;
            g.setPaint(new GradientPaint(0, y, new Color(52, 58, 75), 0, y + 160, new Color(38, 43, 56)));
            g.fillRoundRect(x, y, 240, 160, 20, 20);
            g.setStroke(new BasicStroke(f.ok ? 2.2f : 1.2f));
            g.setColor(c);
            g.drawRoundRect(x, y, 240, 160, 20, 20);
            escrever(g, "FASE " + (i + 1), cx, y + 24, DESTAQUE, mono, true);
            escrever(g, FASES[i], cx, y + 46, Color.WHITE, negrito.deriveFont(16f), true);
            if (f.ok) {
                for (int k = 0; k < 3; k++) {
                    Shape e = temas.estrela(cx - 38 + k * 38, y + 78, 16);
                    g.setStroke(new BasicStroke(1.6f));
                    if (k < f.estrelas) { g.setColor(c); g.fill(e); }
                    else { g.setColor(new Color(96, 104, 124)); g.draw(e); }
                }
                escrever(g, Formato.formatarTempo(f.seg) + "   ·   " + f.falhas + (f.falhas == 1 ? " erro" : " erros"),
                        cx, y + 116, CLARO, base.deriveFont(13f), true);
            } else {
                escrever(g, f.desistiu ? "DESISTIU" : "PULOU", cx, y + 86, apagado, negrito.deriveFont(20f), true);
                escrever(g, f.falhas + (f.falhas == 1 ? " teste com erro" : " testes com erro"),
                        cx, y + 116, apagado, base.deriveFont(13f), true);
            }
            escrever(g, f.pontos + " pts", cx, y + 146, f.ok ? Color.WHITE : apagado, negrito.deriveFont(20f), true);
        }

        // resumo da partida
        g.setPaint(new GradientPaint(0, 256, new Color(52, 58, 75), 0, 340, new Color(38, 43, 56)));
        g.fillRoundRect(120, 256, 760, 84, 20, 20);
        g.setStroke(new BasicStroke(1.2f));
        g.setColor(BORDA);
        g.drawRoundRect(120, 256, 760, 84, 20, 20);
        String[] rotulo = {"TEMPO TOTAL", "TESTES FEITOS", "DICAS USADAS", "BÔNUS SEM DICAS"};
        String[] valor = {Formato.formatarTempo(seg), "" + testes, dicas + (modoAdm ? " + adm" : ""),
                usouDicas ? "não" : "pontos x2"};
        Color[] corValor = {Color.WHITE, Color.WHITE, usouDicas ? AMARELO : VERDE, usouDicas ? apagado : VERDE};
        for (int k = 0; k < 4; k++) {
            int cx = 215 + k * 190;
            if (k > 0) { g.setColor(new Color(96, 104, 124, 140)); g.drawLine(cx - 95, 270, cx - 95, 326); }
            escrever(g, rotulo[k], cx, 282, new Color(165, 174, 194), mono, true);
            escrever(g, valor[k], cx, 318, corValor[k], negrito.deriveFont(24f), true);
        }

        // total: a conta aparece por extenso para dar para entender de onde veio
        StringBuilder conta = new StringBuilder();
        for (int i = 0; i < fases.length; i++) conta.append(i > 0 ? " + " : "").append(fases[i].pontos);
        if (!usouDicas) conta.insert(0, "(").append(")  x 2 sem dicas");
        escrever(g, conta + "  =", 500, 368, new Color(165, 174, 194), mono.deriveFont(13f), true);
        escrever(g, pontos + " PONTOS", 500, 420, Color.WHITE, negrito.deriveFont(46f), true);
        if (pontos > recorde)
            escrever(g, recorde > 0 ? "Novo recorde pessoal!  (antes: " + recorde + ")" : "Primeiro recorde!",
                    500, 448, AMARELO, negrito.deriveFont(15f), true);
        else
            escrever(g, "seu recorde: " + recorde, 500, 448, apagado, base, true);
        escrever(g, "Resultado salvo no ranking." + (modoAdm ? "   (adm = opção \"Mostrar dicas\" ligada)" : ""),
                500, 474, apagado, base.deriveFont(12f), true);
        g.dispose();
    }

    /** Fundo animado, o mesmo dos menus. */
    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        suavizar(g);
        pintarFundo(g, getWidth(), getHeight(), nav.tempo());
        g.dispose();
    }
}