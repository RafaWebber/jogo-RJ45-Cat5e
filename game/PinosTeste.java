package game;

import javax.swing.*;
import java.awt.*;

import static game.Desenho.escrever;
import static game.Desenho.suavizar;
import static game.Temas.*;

/* Fileira com os 8 pinos do ultimo teste: verde = certo, vermelho = errado. */
public class PinosTeste extends JComponent { // herança = componente próprio, herdando direto de JComponent
    final boolean[] ok; // resultado de cada um dos 8 pinos
    PinosTeste(boolean[] ok) { // construtor
        this.ok = ok; // guarda o vetor recebido
        Dimension t = new Dimension(480, 78); // tamanho fixo
        setPreferredSize(t); setMinimumSize(t); setMaximumSize(t); // preferido, mínimo e máximo iguais
    }
    @Override protected void paintComponent(Graphics g0) { // sobrescrita = desenho do componente
        Graphics2D g = (Graphics2D) g0.create(); // cópia do contexto gráfico
        suavizar(g); // antisserrilhamento
        int w = getWidth(), h = getHeight(); // largura e altura
        g.setPaint(new GradientPaint(0, 0, new Color(52, 58, 75), 0, h, new Color(38, 43, 56))); // degradê do fundo
        g.fillRoundRect(0, 0, w - 1, h - 1, 16, 16); // fundo arredondado
        g.setColor(BORDA); // cor da borda
        g.drawRoundRect(0, 0, w - 1, h - 1, 16, 16); // contorno
        Font f = new Font(Font.DIALOG, Font.BOLD, 13); // fonte base
        for (int i = 0; i < 8; i++) { // percorre cada um dos 8 pinos
            int cx = 37 + i * 58; // posição horizontal do pino i
            Color c = ok[i] ? VERDE : VERMELHO; // verde se certo, vermelho se errado
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 50)); // a mesma cor, translúcida
            g.fillOval(cx - 14, 10, 28, 28); // halo em volta do LED
            g.setColor(c); // cor cheia
            g.fillOval(cx - 9, 15, 18, 18); // LED
            escrever(g, "pino " + (i + 1), cx, 56, CLARO, f.deriveFont(Font.PLAIN, 11.5f), true); // rótulo "pino N" (i + 1, porque o vetor começa em 0)
            escrever(g, ok[i] ? "certo" : "errado", cx, 70, c, f.deriveFont(11f), true); // "certo" ou "errado"
        }
        g.dispose(); // libera a cópia
    }
} // fim da classe PinosTeste
