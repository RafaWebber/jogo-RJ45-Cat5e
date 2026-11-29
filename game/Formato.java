package game;

import java.awt.*;

public class Formato {
    /*formatarTempo, estrelas, hex, semHtml, limparNome*/
    static String formatarTempo(int seg) { return String.format("%02d:%02d", seg / 60, seg % 60); } // método que formata segundos como mm:ss (divisão inteira e resto)

    static String estrelas(int n) { return "★".repeat(n) + "☆".repeat(3 - n); } // método que monta o texto com n estrelas cheias e o resto vazias (String.repeat repete o texto)

    static String hex(Color c) { return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue()); } // método que converte uma cor p/ o formato #rrggbb usado no HTML dos rótulos

    static String semHtml(String s) { return s.replace("&", "&amp;").replace("<", "&lt;"); } // método que troca & e < pelos códigos deles, p/ o nome não ser interpretado como HTML

    /** Tira do nome o que nao pode ir para o CSV do ranking. Pode devolver vazio. */
    static String limparNome(String s) { // método que limpa o nome digitado
        s = s.replace(";", "").trim(); // remove ";" (separador do CSV) e os espaços das pontas
        return s.length() > 20 ? s.substring(0, 20) : s; // corta em 20 caracteres, se for maior
    }
}
