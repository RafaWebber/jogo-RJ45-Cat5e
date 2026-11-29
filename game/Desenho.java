package game;

import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

import static game.Cabeamentos.CORES;

public class Desenho {
    /*suavizar, pintarCabo, pintarPlugue, pintarFundo, estrela, escrever*/
    static void suavizar(Graphics2D g) { // método que liga as opções de qualidade do desenho
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // suaviza as bordas das formas (antisserrilhamento)
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON); // suaviza as letras
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE); // traços posicionados com mais precisão
    }

    /** Um cabo/fio ao longo do caminho: contorno escuro, cor e (se listrado) branco com tracos da cor. */
    static void pintarCabo(Graphics2D g, Shape caminho, Color cor, float esp, boolean listrado) { // método que desenha um cabo ou fio ao longo de qualquer forma (Shape)
        Stroke old = g.getStroke(); // guarda o traço atual, para restaurar no final
        g.setStroke(new BasicStroke(esp + 3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); // traço 3 pixels mais grosso, com pontas e junções arredondadas
        g.setColor(new Color(0, 0, 0, 110)); // preto translúcido
        g.draw(caminho); // desenha o contorno escuro
        g.setStroke(new BasicStroke(esp, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); // traço na espessura do fio
        g.setColor(listrado ? Color.WHITE : cor); // branco se for listrado; senão, a cor do fio
        g.draw(caminho); // desenha o fio
        if (listrado) { // fio listrado:
            g.setStroke(new BasicStroke(esp, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1, new float[]{9, 13}, 0)); // traço tracejado (9 pixels desenhados, 13 pulados)
            g.setColor(cor); // na cor do fio
        } else { // fio de cor inteira:
            g.setStroke(new BasicStroke(esp * 0.22f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); // traço fino
            g.setColor(new Color(255, 255, 255, 70)); // branco translúcido, para dar brilho
        }
        g.draw(caminho); // desenha as listras ou o brilho
        g.setStroke(old); // restaura o traço original
    }

    /** Plugue RJ45 visto de lado, apontando para a direita. (fx, cy) = ponta da frente; s = escala. Ocupa 60*s para tras. */
    static void pintarPlugue(Graphics2D g0, double fx, double cy, double s, Color cabo) { // método que desenha um plugue RJ45
        Graphics2D g = (Graphics2D) g0.create(); // cópia do contexto gráfico (as transformações abaixo não "vazam")
        g.translate(fx, cy); // move a origem do desenho para a ponta do plugue
        g.scale(s, s); // aplica a escala
        // capa de borracha na saida do cabo
        g.setColor(cabo.darker()); // cor do cabo, mais escura
        g.fill(new RoundRectangle2D.Double(-60, -9, 28, 18, 8, 8)); // retângulo arredondado da capa
        // trava
        g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); // traço de 3 pixels com pontas arredondadas
        g.setColor(new Color(170, 190, 210)); // cinza azulado
        g.draw(new Line2D.Double(-34, -15, -10, -13)); // linha da trava
        // corpo transparente com os fios aparecendo
        Shape corpo = new RoundRectangle2D.Double(-36, -12, 36, 24, 5, 5); // polimorfismo = o RoundRectangle2D é guardado como Shape
        g.setColor(new Color(214, 230, 244)); // cor do plástico
        g.fill(corpo); // preenche o corpo
        int[] par = {1, 5, 3, 7};   // laranja, verde, azul, marrom
        for (int k = 0; k < 4; k++) { // percorre cada um dos 4 pares
            g.setColor(CORES[par[k]]); // cor do par
            g.fill(new Rectangle2D.Double(-34, -9 + k * 5, 20, 3)); // pequeno retângulo representando o fio
        }
        // contatos dourados
        g.setColor(new Color(235, 190, 40)); // dourado
        for (int k = 0; k < 4; k++) g.fill(new Rectangle2D.Double(-13, -9 + k * 5, 11, 3)); // 4 contatos metálicos
        g.setStroke(new BasicStroke(1)); // traço fino
        g.setColor(new Color(110, 122, 140)); // cinza
        g.draw(corpo); // contorno do corpo
        g.dispose(); // libera a cópia do contexto gráfico
    }

    /** Fundo das telas de menu: gradiente escuro, pontilhado e 4 pares trancados passando em cima e embaixo. */
    static void pintarFundo(Graphics2D g, int w, int h, float t) { // método que pinta o fundo animado das telas de menu; t = tempo da animação
        g.setPaint(new GradientPaint(0, 0, new Color(16, 20, 30), 0, h, new Color(34, 39, 52))); // degradê escuro, de cima para baixo
        g.fillRect(0, 0, w, h); // pinta a tela inteira
        g.setColor(new Color(255, 255, 255, 12)); // branco quase transparente
        for (int y = 14; y < h; y += 28) // percorre as linhas...
            for (int x = 14; x < w; x += 28) g.fillRect(x, y, 2, 2); // ...e as colunas do pontilhado

        double[] ys = {0.05, 0.13, 0.89, 0.96}; // altura relativa (0 a 1) de cada um dos 4 pares
        int[] par = {1, 5, 3, 7};   // laranja, verde, azul, marrom
        Composite old = g.getComposite(); // guarda o modo de composição atual
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f)); // passa a desenhar com 55% de opacidade
        for (int k = 0; k < 4; k++) { // percorre cada par
            double y0 = h * ys[k], fase = t * (k % 2 == 0 ? 0.8 : -0.8) + k * 1.7; // altura base e deslocamento da onda (pares alternados andam em sentidos opostos)
            for (int lado = 0; lado < 2; lado++) { // os dois fios do par
                Path2D p = new Path2D.Double(); // caminho do fio
                for (int x = -10; x <= w + 10; x += 6) { // percorre a largura da tela
                    double y = y0 + (lado == 0 ? 13 : -13) * Math.sin(x / 46.0 + fase); // onda senoidal; os dois fios ficam em oposição, formando a trança
                    if (x == -10) p.moveTo(x, y); else p.lineTo(x, y); // o primeiro ponto move a caneta, os demais traçam linhas
                }
                pintarCabo(g, p, CORES[par[k]], 7, lado == 1); // pinta o fio (o segundo do par é o listrado)
            }
        }
        g.setComposite(old); // restaura opacidade normal
    }

    static Shape estrela(double cx, double cy, double r) { // metodo que constrói a forma de uma estrelinha
        Path2D p = new Path2D.Double(); // caminho geométrico vazio
        for (int k = 0; k < 10; k++) { // 10 vértices: 5 pontas e 5 reentrâncias
            double a = -Math.PI / 2 + k * Math.PI / 5, raio = k % 2 == 0 ? r : r * 0.42; // ângulo do vértice e raio (cheio nas pontas, 42% nas reentrâncias)
            if (k == 0) p.moveTo(cx + raio * Math.cos(a), cy + raio * Math.sin(a)); // primeiro vértice: apenas posiciona a "caneta"
            else p.lineTo(cx + raio * Math.cos(a), cy + raio * Math.sin(a)); // demais vértices: traça uma linha até eles
        }
        p.closePath(); // fecha o contorno, ligando o último ponto ao primeiro
        return p; // polimorfismo = retorna o Path2D como Shape (interface que ele implementa)
    }

    static void escrever(Graphics2D g, String s, double x, double y, Color c, Font f, boolean centro) { // método que escreve um texto na posição (x, y), com cor e fonte; centro = centralizar em x
        g.setFont(f); // define a fonte
        g.setColor(c); // define a cor
        if (centro) x -= g.getFontMetrics().stringWidth(s) / 2.0; // para centralizar, recua metade da largura do texto
        g.drawString(s, (float) x, (float) y); // desenha o texto
    }

}
