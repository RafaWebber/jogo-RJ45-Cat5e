package game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;

import static game.Cabeamentos.CORES;
import static game.Desenho.*;
import static game.Temas.BORDA;
import static game.Temas.DESTAQUE;

public class TMenu extends JPanel {
    final Navegador nav;
    final String[] itens = {"NOVO JOGO", "RANKING", "SAIR"}; // textos das opções
    final float[] plug = new float[3];   // 0 = cabo solto, 1 = conectado na porta
    Point mouse = new Point(); // posição atual do mouse durante o arraste
    int sel = 0; // opção selecionada
    float animMenu = 0; // contador de tempo da animação dos menus


    static final int W = 1000, H = 780;   // tamanho logico da tela
    final String[] descr = {"digite seu nome e comece a montar os cabos", "veja as melhores partidas", "fecha o jogo"}; // descrição de cada opção
    final Color[] cor = {CORES[1], CORES[3], CORES[5]};   // laranja, azul, verde
    double escala = 1, dx = 0, dy = 0; // escala e deslocamento para ajustar o desenho ao tamanho da janela

    public TMenu(Navegador nav){// construtor
        this.nav = nav;
            setPreferredSize(new Dimension(W, H)); // tamanho preferido da tela
            MouseAdapter m = new MouseAdapter() { // classe anônima = MouseAdapter já implementa todos os eventos de mouse vazios; sobrescreve-se só o que interessa
                public void mouseMoved(MouseEvent e) { // o mouse se moveu
                    int i = itemEm(e.getPoint()); // descobre sobre qual opção ele está
                    if (i >= 0) sel = i; // se está sobre alguma, ela passa a ser a selecionada
                    setCursor(Cursor.getPredefinedCursor(i >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR)); // mão sobre uma opção, seta normal fora
                }
                public void mousePressed(MouseEvent e) { // o botão do mouse foi pressionado
                    int i = itemEm(e.getPoint()); // descobre a opção
                    if (i >= 0) escolher(i); // e a executa
                }
            }; // fim da classe anônima
            addMouseListener(m); addMouseMotionListener(m); // registra o mesmo objeto para cliques e para movimentos
        }

        Rectangle botao(int i) { return new Rectangle(310, 330 + i * 92, 380, 68); } // método que retorna o retângulo (em coordenadas lógicas) da opção i

        void calcularEscala() { // método que calcula a escala e o deslocamento do desenho
            escala = Math.min(getWidth() / (double) W, getHeight() / (double) H); // menor proporção entre largura e altura, para caber sem distorcer
            if (escala <= 0) escala = 1; // proteção: janela ainda sem tamanho
            dx = (getWidth() - W * escala) / 2; // sobra horizontal dividida por 2
            dy = (getHeight() - H * escala) / 2; // sobra vertical dividida por 2
        }

        int itemEm(Point p) { // método que descobre qual opção está no ponto p (ou -1)
            calcularEscala(); // atualiza a escala
            Point l = new Point((int) ((p.x - dx) / escala), (int) ((p.y - dy) / escala)); // converte o ponto da janela para coordenadas lógicas
            for (int i = 0; i < itens.length; i++) if (botao(i).contains(l)) return i; // procura a opção cujo retângulo contém o ponto
            return -1; // nenhuma
        }

        void mover(int d) { sel = (sel + d + itens.length) % itens.length; } // método que move a seleção de forma circular (o resto da divisão faz "dar a volta")

        void escolher(int i) { // método que executa a opção i
            sel = i; // marca como selecionada
            if (i == 0) nav.novoJogo(); // opção 0: novo jogo
            else if (i == 1) nav.abrirRanking(); // opção 1: ranking
            else System.exit(0); // opção 2: encerra o programa
        }

        /** O cabo da opcao escolhida desliza para dentro da porta; os outros se soltam. */
        void animar() { // método que avança a animação dos cabos
            for (int i = 0; i < plug.length; i++) // percorre cada opção
                plug[i] = Math.max(0, Math.min(1, plug[i] + (i == sel ? 0.12f : -0.12f))); // o cabo da selecionada avança, os outros recuam; Math.max/min mantêm o valor entre 0 e 1
        }

        void texto(Graphics2D g, String s, int x, int y, Color c, Font f, boolean centro) { // método que escreve um texto (versão com coordenadas inteiras)
            g.setFont(f); // define a fonte
            g.setColor(c); // define a cor
            if (centro) x -= g.getFontMetrics().stringWidth(s) / 2; // recua metade da largura para centralizar
            g.drawString(s, x, y); // desenha
        }

        @Override protected void paintComponent(Graphics g0) { // sobrescrita = desenho completo do menu
            Graphics2D g = (Graphics2D) g0.create(); // cópia do contexto gráfico
            final float animMenu = nav.tempo();
            suavizar(g); // antisserrilhamento
            pintarFundo(g, getWidth(), getHeight(), animMenu); // fundo animado
            calcularEscala(); // calcula a escala
            g.translate(dx, dy); // desloca para centralizar
            g.scale(escala, escala); // aplica a escala
            double esquerda = -dx / escala - 30;   // borda esquerda da janela, em coordenadas logicas

            // logo: a internet (globo) ligada por cabos a 4 computadores, com pacotes indo e voltando
            int gx = 500, gy = 122, gr = 54; // centro (gx, gy) e raio do globo
            int[][] pc = {{318, 78}, {318, 168}, {682, 78}, {682, 168}}; // matriz = posição (x, y) de cada um dos 4 computadores
            int[] par = {1, 5, 3, 7};   // laranja, verde, azul, marrom
            for (int k = 0; k < pc.length; k++) { // percorre cada computador
                double x1 = pc[k][0], y1 = pc[k][1]; // posição dele
                pintarCabo(g, new Line2D.Double(x1, y1, gx, gy), CORES[par[k]], 5, false); // cabo do computador até o globo
                g.setColor(Color.WHITE); // branco
                for (int n = 0; n < 2; n++) { // 2 pacotes de dados por cabo
                    double t = (animMenu * 0.7 + n * 0.5 + k * 0.23) % 1.0; // posição do pacote ao longo do cabo (0 a 1); o resto da divisão por 1 faz voltar ao início
                    if (k % 2 == 1) t = 1 - t;   // metade envia, metade recebe
                    g.fill(new Ellipse2D.Double(x1 + (gx - x1) * t - 3, y1 + (gy - y1) * t - 3, 6, 6)); // bolinha do pacote: interpolação entre as duas pontas do cabo
                }
            }
            for (int k = 0; k < pc.length; k++) { // desenha os 4 computadores
                int x = pc[k][0] - 27, y = pc[k][1] - 20; // canto superior esquerdo do monitor
                g.setColor(BORDA); // cor da base
                g.fillRect(x + 23, y + 36, 8, 7); // haste
                g.fillRoundRect(x + 12, y + 42, 30, 5, 4, 4); // pé
                g.setPaint(new GradientPaint(0, y, new Color(56, 62, 80), 0, y + 36, new Color(38, 43, 56))); // degradê do monitor
                g.fillRoundRect(x, y, 54, 36, 8, 8); // moldura
                g.setColor(new Color(16, 26, 22)); // verde bem escuro
                g.fillRoundRect(x + 5, y + 5, 44, 26, 4, 4); // tela
                g.setColor(Math.sin(animMenu * 8 + k * 2) > -0.3 ? new Color(0, 230, 100) : new Color(40, 70, 55)); // LED que pisca conforme o seno do tempo
                g.fillOval(x + 9, y + 9, 7, 7); // círculo do LED
                g.setColor(new Color(120, 255, 170, 150)); // verde claro translúcido
                g.fillRect(x + 20, y + 11, 24, 2); g.fillRect(x + 9, y + 20, 30, 2); g.fillRect(x + 9, y + 25, 20, 2); // três linhas imitando texto na tela
                g.setColor(BORDA); // cor do contorno
                g.drawRoundRect(x, y, 54, 36, 8, 8); // contorno do monitor
            }
            g.setColor(new Color(80, 200, 255, 40)); // azul translúcido
            g.fillOval(gx - gr - 8, gy - gr - 8, 2 * gr + 16, 2 * gr + 16); // halo em volta do globo
            g.setPaint(new GradientPaint(0, gy - gr, new Color(26, 78, 150), 0, gy + gr, new Color(14, 30, 62))); // degradê azul
            g.fillOval(gx - gr, gy - gr, 2 * gr, 2 * gr); // disco do globo
            g.setStroke(new BasicStroke(1.6f)); // espessura do traço
            g.setColor(new Color(80, 200, 255, 170)); // azul claro
            g.drawLine(gx - gr, gy, gx + gr, gy); // linha do equador
            g.drawLine(gx, gy - gr, gx, gy + gr); // meridiano central
            g.drawOval(gx - 26, gy - gr, 52, 2 * gr); // meridianos laterais (uma elipse)
            g.drawLine(gx - 47, gy - 27, gx + 47, gy - 27); // paralelo de cima
            g.drawLine(gx - 47, gy + 27, gx + 47, gy + 27); // paralelo de baixo
            g.setStroke(new BasicStroke(3)); // traço grosso
            g.setColor(DESTAQUE); // cor de destaque
            g.drawOval(gx - gr, gy - gr, 2 * gr, 2 * gr); // contorno do globo
            g.setStroke(new BasicStroke(1)); // volta ao traço fino

            Font base = getFont(); // fonte padrão do painel
            texto(g, "MONTE O CABO DE REDE", 500, 262, Color.WHITE, base.deriveFont(Font.BOLD, 46f), true); // título do jogo
            texto(g, "RJ45 T568A  ·  RJ45 T568B  ·  Keystone Cat5e", 500, 292, DESTAQUE, // subtítulo com as três fases...
                    new Font(Font.MONOSPACED, Font.BOLD, 15), true); // ...em fonte monoespaçada

            for (int i = 0; i < itens.length; i++) { // percorre cada opção do menu
                Rectangle b = botao(i); // retângulo da opção
                double cy = b.getCenterY(); // centro vertical
                float h = plug[i] * plug[i] * (3 - 2 * plug[i]);   // suaviza o movimento
                // cabo vindo da borda esquerda ate o plugue
                double frente = b.x - 34 + 44 * h, fim = frente - 58; // posição da frente do plugue (entra na porta conforme h cresce) e do fim dele
                double sy = cy + (i - 1) * 120; // altura em que o cabo sai da borda esquerda
                double[] bz = {esquerda, sy, esquerda + (fim - esquerda) * 0.55, sy, fim - (fim - esquerda) * 0.45, cy, fim, cy}; // 8 números = os 4 pontos de controle de uma curva de Bézier cúbica
                pintarCabo(g, new CubicCurve2D.Double(bz[0], bz[1], bz[2], bz[3], bz[4], bz[5], bz[6], bz[7]), cor[i], 10, false); // desenha o cabo curvo
                if (h > 0.05f) { // se o cabo está (quase) conectado
                    // pacotes de dados correndo pelo cabo conectado
                    g.setColor(new Color(255, 255, 255, (int) (220 * h))); // branco com opacidade proporcional a h
                    for (int k = 0; k < 4; k++) { // 4 pacotes
                        double t = (animMenu * 0.9 + k / 4.0) % 1.0, u = 1 - t; // parâmetro t da curva (0 a 1) e seu complemento u
                        double x = u * u * u * bz[0] + 3 * u * u * t * bz[2] + 3 * u * t * t * bz[4] + t * t * t * bz[6]; // fórmula da Bézier cúbica para a coordenada x
                        double y = u * u * u * bz[1] + 3 * u * u * t * bz[3] + 3 * u * t * t * bz[5] + t * t * t * bz[7]; // a mesma fórmula para y
                        g.fill(new Ellipse2D.Double(x - 3, y - 3, 6, 6)); // bolinha do pacote
                    }
                }
                pintarPlugue(g, frente, cy, 1, cor[i]); // plugue na ponta do cabo

                // a porta (botao)
                if (h > 0) { // se o cabo começou a entrar
                    g.setColor(new Color(cor[i].getRed(), cor[i].getGreen(), cor[i].getBlue(), (int) (45 * h))); // cor da opção, translúcida
                    g.fillRoundRect(b.x - 6, b.y - 6, b.width + 12, b.height + 12, 26, 26); // halo em volta da porta
                }
                g.setPaint(new GradientPaint(0, b.y, new Color(56, 62, 80), 0, b.y + b.height, new Color(38, 43, 56))); // degradê do corpo
                g.fillRoundRect(b.x, b.y, b.width, b.height, 18, 18); // corpo da porta
                g.setColor(new Color(16, 18, 24)); // quase preto
                g.fillRoundRect(b.x + 5, (int) cy - 17, 9, 34, 4, 4);   // entrada do plugue
                g.setStroke(new BasicStroke(1.2f + 1.3f * h)); // a borda engrossa com a conexão
                g.setColor(h > 0.5f ? cor[i] : new Color(96, 104, 124)); // e ganha a cor da opção depois da metade
                g.drawRoundRect(b.x, b.y, b.width, b.height, 18, 18); // contorno
                g.setStroke(new BasicStroke(1)); // volta ao traço fino
                // LED de link
                boolean pisca = h >= 1 && Math.sin(animMenu * 9) > -0.6; // o LED pisca só com o cabo totalmente conectado
                if (pisca) { // quando aceso
                    g.setColor(new Color(0, 230, 100, 60)); // verde translúcido
                    g.fillOval(b.x + 26, (int) cy - 10, 20, 20); // halo do LED
                }
                g.setColor(pisca ? new Color(0, 230, 100) : new Color(78, 84, 98)); // verde ou apagado
                g.fillOval(b.x + 30, (int) cy - 6, 12, 12); // LED
                texto(g, itens[i], b.x + 60, (int) cy + 2, Color.WHITE, base.deriveFont(Font.BOLD, 23f), false); // nome da opção
                texto(g, descr[i], b.x + 60, (int) cy + 21, new Color(165, 174, 194), base.deriveFont(12.5f), false); // descrição
                texto(g, "›", b.x + b.width - 30, (int) cy + 10, h > 0.5f ? cor[i] : new Color(96, 104, 124), // seta à direita...
                        base.deriveFont(Font.BOLD, 30f), false); // ...em fonte grande
            }

            texto(g, "↑ ↓ para escolher   ·   Enter para conectar", 500, 640, new Color(140, 150, 172), base.deriveFont(13f), true); // instruções no rodapé
            g.dispose(); // libera a cópia do contexto gráfico
        }
} // fim da classe TelaMenu


