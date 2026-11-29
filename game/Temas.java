package game;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.util.Arrays;

public class Temas {
    /*FUNDO, CLARO, BORDA, AZUL_CABO, DESTAQUE, VERDE, AMARELO, VERMELHO, CINZA, o método temaEscuro() e corEstrelas()*/
    static final Color FUNDO = new Color(30, 34, 46);
    static final Color CLARO = new Color(222, 228, 240);
    static final Color BORDA = new Color(96, 104, 124); // cores do tema: fundo, texto claro e borda
    static final Color AZUL_CABO = new Color(30, 110, 220);
    static final Color DESTAQUE = new Color(80, 200, 255); // azul do cabo e azul de destaque
    static final Color VERDE = new Color(0, 230, 100);
    static final Color AMARELO = new Color(255, 210, 60);
    static final Color VERMELHO = new Color(240, 70, 70); // cores de estado: verde (certo), amarelo (atenção) e vermelho (erro)
    static final Color CINZA = new Color(150, 160, 182); // cinza para textos apagados

    static { temaEscuro(); }   // antes de criar qualquer componente; bloco estático = roda uma única vez, quando a classe é carregada pela JVM

    /** Deixa os componentes padrao do Swing (dialogos, botoes, campos) com as cores do menu inicial. */
    static void temaEscuro() { // metodo que aplica o tema escuro aos componentes padrão do Swing
        Color botao = new Color(56, 62, 80); // cor de fundo dos botões
        Object[] tema = { // vetor de Object = pares "chave do Swing, valor". Object é a superclasse de tudo, então aceita String, Color, Font...
                "Panel.background", FUNDO, "OptionPane.background", FUNDO, "OptionPane.messageForeground", CLARO, // fundo dos painéis e dos diálogos, cor do texto das mensagens
                "Label.foreground", CLARO, "CheckBox.background", FUNDO, "CheckBox.foreground", CLARO, // cor do texto dos rótulos e cores das caixas de seleção
                "Button.background", botao, "Button.foreground", Color.WHITE, "Button.select", new Color(38, 43, 56), // cores dos botões: fundo, texto e fundo quando pressionado
                "Button.focus", DESTAQUE, "Button.disabledText", new Color(120, 128, 146), // cor do foco e do texto de botão desabilitado
                "Button.gradient", Arrays.asList(0.3f, 0f, botao, botao, botao), // gradiente do botão (todas as cores iguais = cor lisa)
                "Button.font", new Font(Font.DIALOG, Font.BOLD, 13), // fonte dos botões
                "Button.border", new javax.swing.plaf.BorderUIResource(BorderFactory.createCompoundBorder( // borda dos botões: uma linha arredondada...
                BorderFactory.createLineBorder(BORDA, 1, true), BorderFactory.createEmptyBorder(7, 16, 7, 16))), // ...combinada com uma margem interna
                "TextField.background", new Color(18, 21, 30), "TextField.foreground", Color.WHITE, // cores do campo de texto: fundo e letra
                "TextField.caretForeground", DESTAQUE, "TextField.selectionBackground", AZUL_CABO, // cor do cursor e do fundo da seleção
                "TextField.selectionForeground", Color.WHITE, // cor do texto selecionado
                "ScrollBar.background", new Color(24, 28, 38), "ScrollBar.track", new Color(24, 28, 38), // barra de rolagem: fundo e trilho
                "ScrollBar.thumb", botao, "ScrollBar.thumbShadow", BORDA, "ScrollBar.thumbHighlight", BORDA, // barra de rolagem: a parte que se arrasta e seus contornos
                "ScrollBar.shadow", new Color(24, 28, 38), "ScrollBar.highlight", new Color(24, 28, 38), // barra de rolagem: sombras
                "ScrollBar.darkShadow", BORDA, "ScrollBar.gradient", Arrays.asList(0.3f, 0f, botao, botao, botao), // barra de rolagem: contorno escuro e gradiente
                "ScrollPane.background", FUNDO, // fundo da área com rolagem
                "TextField.border", new javax.swing.plaf.BorderUIResource(BorderFactory.createCompoundBorder( // borda do campo de texto: linha azul arredondada...
                BorderFactory.createLineBorder(DESTAQUE, 1, true), BorderFactory.createEmptyBorder(5, 8, 5, 8))), // ...combinada com uma margem interna
        }; // fim do vetor
        for (int i = 0; i < tema.length; i += 2) UIManager.put(tema[i], tema[i + 1]); // percorre o vetor de 2 em 2, registrando cada chave com seu valor no UIManager (configuração global do Swing)
    }

    /** Cor das estrelas de uma fase: 1 = vermelha, 2 = amarela, 3 = verde. */
    static Color corEstrelas(int n) { return n >= 3 ? VERDE : n == 2 ? AMARELO : n == 1 ? VERMELHO : CINZA; } // metodo que escolhe a cor das estrelas com operador ternário encadeado (condição ? se_sim : se_não)

    static String hex(Color c) { return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue()); } // metodo que converte uma cor p/ o formato #rrggbb usado no HTML dos rótulos

    /** Estrela de 5 pontas com centro em (cx, cy) e raio r. */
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

}
