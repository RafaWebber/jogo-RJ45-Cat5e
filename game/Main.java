package game;

import javax.swing.*;

public class Main {
    static void main() {
        Temas.temaEscuro();
        SwingUtilities.invokeLater(() -> new Janela().setVisible(true));
    }
}
