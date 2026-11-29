package game;

import javax.swing.*;
import java.awt.*;

import static game.Desenho.suavizar;
import static game.Temas.BORDA;

public class BotaoCabo extends JButton {// herança + classe aninhada estática = BotaoCabo É um JButton, só que com visual próprio
    final Color cor; // atributo final = cor da borda quando o botão está aceso
    final boolean compacto;   // versao menor, para a barra do topo do jogo
    BotaoCabo(String texto, Color cor) { this(texto, cor, false); } // sobrecarga: construtor de 2 parâmetros: chama o de 3 com this(...), usando compacto = false
    BotaoCabo(String texto, Color cor, boolean compacto) { // construtor completo
        super(texto); // super = chama o construtor de JButton, que guarda o texto
        this.cor = cor; // this = diferencia o atributo "cor" do parâmetro "cor"
        this.compacto = compacto; // guarda o tamanho escolhido
        setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false); setOpaque(false); // desliga o desenho padrão do botão (fundo, borda, foco)
        setRolloverEnabled(true); // permite saber quando o mouse está por cima
        setForeground(Color.WHITE); // texto branco
        setFont(getFont().deriveFont(Font.BOLD, compacto ? 12.5f : 15f)); // o tamanho da fonte depende de "compacto"
        setBorder(compacto ? BorderFactory.createEmptyBorder(6, 28, 6, 14) : BorderFactory.createEmptyBorder(11, 40, 11, 24)); // as margens internas também
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // cursor de mãozinha
    }
    @Override protected void paintComponent(Graphics g0) { // sobrescrita = redefine o método de desenho herdado de JButton
        Graphics2D g = (Graphics2D) g0.create(); // cópia do contexto gráfico
        suavizar(g); // antisserrilhamento
        boolean aceso = isEnabled() && (getModel().isRollover() || getModel().isPressed() || isFocusOwner()); // "aceso": habilitado e com o mouse por cima, pressionado ou com o foco
        int arco = compacto ? 12 : 16, led = compacto ? 8 : 10; // arredondamento dos cantos e tamanho do LED
        int w = getWidth(), h = getHeight(); // largura e altura do botão
        g.setPaint(new GradientPaint(0, 0, new Color(56, 62, 80), 0, h, new Color(40, 45, 58))); // degradê cinza-azulado
        g.fillRoundRect(1, 1, w - 3, h - 3, arco, arco); // fundo arredondado
        g.setStroke(new BasicStroke(aceso ? 2.2f : 1.2f)); // borda mais grossa quando aceso
        g.setColor(aceso ? cor : isEnabled() ? BORDA : new Color(64, 70, 86)); // cor da borda: a do botão, a normal ou a de desabilitado
        g.drawRoundRect(1, 1, w - 3, h - 3, arco, arco); // contorno
        g.setColor(aceso ? new Color(0, 230, 100) : new Color(78, 84, 98)); // LED verde quando aceso, cinza quando apagado
        g.fillOval(compacto ? 12 : 17, h / 2 - led / 2, led, led); // círculo do LED
        g.dispose(); // libera a cópia
        super.paintComponent(g0); // super.método() = chama o desenho original de JButton, que escreve o texto
    }
} // fim da classe BotaoCabo


