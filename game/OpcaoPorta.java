package game;

import javax.swing.*;
import java.awt.*;

import static game.Desenho.escrever;
import static game.Desenho.suavizar;
import static game.Temas.BORDA;
import static game.Temas.VERDE;

public class OpcaoPorta extends JButton { // herança = outra subclasse de JButton: a opção em forma de porta de rede

    final String descr; // linha de explicação abaixo do título
    final Color cor; // cor de destaque da opção
    OpcaoPorta(String titulo, String descr, Color cor) { // construtor
        super(titulo); // super = o título vai para o JButton
        this.descr = descr; // guarda a descrição
        this.cor = cor; // guarda a cor
        setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false); setOpaque(false); // desliga o desenho padrão do botão
        setRolloverEnabled(true); // permite saber quando o mouse está por cima
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // cursor de mãozinha
        Dimension t = new Dimension(480, 62); // tamanho fixo de 480 x 62
        setPreferredSize(t); setMinimumSize(t); setMaximumSize(t); // usa o mesmo tamanho como preferido, mínimo e máximo
        // Enter aciona a opcao com foco (no Swing padrao so a barra de espaco faz isso)
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke("ENTER"), "pressed"); // Enter pressionado = botão pressionado
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke("released ENTER"), "released"); // Enter solto = botão solto (dispara o clique)
    }
    @Override protected void paintComponent(Graphics g0) { // sobrescrita = desenho da opção
        Graphics2D g = (Graphics2D) g0.create(); // cópia do contexto gráfico
        suavizar(g); // antisserrilhamento
        boolean aceso = getModel().isRollover() || isFocusOwner(); // aceso com o mouse por cima ou com o foco do teclado
        int w = getWidth(), h = getHeight(); // largura e altura
        if (aceso) { // se estiver aceso
            g.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 45)); // usa a cor da opção, translúcida
            g.fillRoundRect(0, 0, w, h, 22, 22); // e desenha um halo em volta
        }
        g.setPaint(new GradientPaint(0, 0, new Color(56, 62, 80), 0, h, new Color(38, 43, 56))); // degradê do corpo
        g.fillRoundRect(4, 4, w - 8, h - 8, 16, 16); // corpo arredondado
        g.setColor(new Color(16, 18, 24)); // quase preto
        g.fillRoundRect(9, h / 2 - 15, 8, 30, 4, 4);   // entrada do plugue
        g.setStroke(new BasicStroke(aceso ? 2.4f : 1.2f)); // borda mais grossa quando aceso
        g.setColor(aceso ? cor : BORDA); // cor da borda
        g.drawRoundRect(4, 4, w - 8, h - 8, 16, 16); // contorno
        g.setColor(aceso ? VERDE : new Color(78, 84, 98)); // LED verde ou apagado
        g.fillOval(30, h / 2 - 6, 12, 12); // círculo do LED
        Font base = new Font(Font.DIALOG, Font.BOLD, 17); // fonte base
        escrever(g, getText(), 56, h / 2 - 1, Color.WHITE, base, false); // título da opção (getText() é herdado de JButton)
        escrever(g, descr, 56, h / 2 + 17, new Color(165, 174, 194), base.deriveFont(Font.PLAIN, 12.5f), false); // descrição, em fonte menor
        escrever(g, "›", w - 32, h / 2 + 10, aceso ? cor : BORDA, base.deriveFont(30f), false); // seta à direita
        g.dispose(); // libera a cópia
    }
} // fim da classe OpcaoPorta