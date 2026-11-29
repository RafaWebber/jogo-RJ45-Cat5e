package game;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;

import static game.Desenho.pintarCabo;
import static game.Desenho.suavizar;
import static game.Temas.BORDA;
import static game.Temas.CINZA;
import static java.awt.Component.LEFT_ALIGNMENT;

public class Dialogo {
    public static int perguntar(Component pai, String titulo, Color corTitulo, JComponent corpo, String[] opcoes, String[] descr, Color[] cores) { // método responsável pelo diálogo bonitinho de perguntas, recebe vetores paralelos: opções, descrições e cores
        Window janela =  SwingUtilities.getWindowAncestor(pai);
        JDialog d = new JDialog(janela, titulo, Dialog.ModalityType.APPLICATION_MODAL); // JDialog modal (o "true"): bloqueia a janela principal até ser fechado
        d.setUndecorated(true); // sem a barra de título do sistema
        int[] escolha = {-1}; // vetor de 1 posição: variável local usada em lambda não pode ser reatribuída, mas o conteúdo do vetor pode
        JPanel p = new JPanel() { // classe anônima = painel do diálogo, com desenho próprio
            @Override protected void paintComponent(Graphics g0) { // sobrescrita = desenho do fundo do diálogo
                Graphics2D g = (Graphics2D) g0.create(); // cria uma cópia do contexto gráfico, para não alterar o original
                suavizar(g); // liga o antisserrilhamento
                int w = getWidth(), h = getHeight(); // largura e altura do painel
                g.setPaint(new GradientPaint(0, 0, new Color(16, 20, 30), 0, h, new Color(34, 39, 52))); // degradê escuro, de cima para baixo
                g.fillRect(0, 0, w, h); // pinta o fundo
                g.setColor(new Color(255, 255, 255, 12)); // branco quase transparente
                for (int y = 14; y < h; y += 28) // laços aninhados = percorre as linhas...
                    for (int x = 14; x < w; x += 28) g.fillRect(x, y, 2, 2); // ...e as colunas, desenhando um pontilhado a cada 28 pixels
                // um par trançado no topo, como nas telas de menu
                for (int lado = 0; lado < 2; lado++) { // dois fios, um de cada lado do par trançado
                    Path2D par = new Path2D.Double(); // caminho do fio
                    for (int x = -10; x <= w + 10; x += 6) { // percorre a largura de 6 em 6 pixels
                        double y = 20 + (lado == 0 ? 7 : -7) * Math.sin(x / 30.0); // altura em forma de onda (seno); os dois fios ficam em oposição
                        if (x == -10) par.moveTo(x, y); else par.lineTo(x, y); // o primeiro ponto move a caneta, os demais traçam linhas
                    }
                    pintarCabo(g, par, corTitulo, 5, lado == 1); // pinta o fio (o segundo é o listrado)
                }
                g.setStroke(new BasicStroke(2)); // espessura do traço 2
                g.setColor(BORDA); // cor da borda
                g.drawRect(1, 1, w - 2, h - 2); // contorno do diálogo
                g.dispose(); // libera a cópia do contexto gráfico
            }
        }; // fim da classe anônima
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); // BoxLayout no eixo Y: componentes empilhados na vertical
        p.setBorder(BorderFactory.createEmptyBorder(52, 34, 26, 34)); // margens internas (em cima, esquerda, embaixo, direita)
        JLabel t = new JLabel(titulo); // rótulo do título
        t.setFont(t.getFont().deriveFont(Font.BOLD, 26f)); // fonte grande em negrito
        t.setForeground(corTitulo); // na cor recebida por parâmetro
        t.setAlignmentX(LEFT_ALIGNMENT); // alinhado à esquerda
        corpo.setAlignmentX(LEFT_ALIGNMENT); // o corpo também fica alinhado à esquerda
        p.add(t); // adiciona o título
        p.add(Box.createVerticalStrut(14)); // espaço vertical de 14 pixels
        p.add(corpo); // adiciona o corpo
        p.add(Box.createVerticalStrut(20)); // espaço vertical de 20 pixels
        for (int i = 0; i < opcoes.length; i++) { // cria um botão para cada opção
            int indice = i; // cópia do índice: a lambda só pode usar variável local que não muda
            OpcaoPorta b = new OpcaoPorta(opcoes[i], descr[i], cores[i]); // instanciação = cria o botão em forma de porta de rede
            b.setAlignmentX(LEFT_ALIGNMENT); // alinhado à esquerda
            b.addActionListener(e -> { escolha[0] = indice; d.dispose(); }); // lambda = ao clicar: guarda a opção escolhida e fecha o diálogo
            if (i > 0) p.add(Box.createVerticalStrut(10)); // espaço entre uma opção e outra (menos antes da primeira)
            p.add(b); // adiciona o botão
        }
        JLabel rodape = new JLabel("↑ ↓ para escolher   ·   Enter para confirmar"); // rodapé com as instruções de teclado
        rodape.setFont(rodape.getFont().deriveFont(Font.PLAIN, 12f)); // fonte normal, tamanho 12
        rodape.setForeground(CINZA); // cinza
        rodape.setAlignmentX(LEFT_ALIGNMENT); // alinhado à esquerda
        p.add(Box.createVerticalStrut(14)); // espaço vertical
        p.add(rodape); // adiciona o rodapé

        JRootPane r = d.getRootPane(); // painel raiz do diálogo
        KeyboardFocusManager kfm = KeyboardFocusManager.getCurrentKeyboardFocusManager(); // gerenciador do foco do teclado
        r.registerKeyboardAction(e -> d.dispose(), KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW); // Esc fecha o diálogo sem escolher nada
        r.registerKeyboardAction(e -> kfm.focusNextComponent(), KeyStroke.getKeyStroke("DOWN"), JComponent.WHEN_IN_FOCUSED_WINDOW); // seta para baixo: foco no próximo botão
        r.registerKeyboardAction(e -> kfm.focusPreviousComponent(), KeyStroke.getKeyStroke("UP"), JComponent.WHEN_IN_FOCUSED_WINDOW); // seta para cima: foco no botão anterior
        d.setContentPane(p); // define o painel como o conteúdo do diálogo
        d.pack(); // ajusta o tamanho ao conteúdo
        d.setLocationRelativeTo(pai); // centraliza sobre a janela do jogo
        d.setVisible(true);   // modal: so volta quando escolher
        return escolha[0]; // retorna a opção escolhida (ou -1)
    }
}
