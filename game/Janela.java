package game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.HashMap;
import java.util.Map;

/** A janela do jogo: troca as telas, guarda os atalhos e liga o Board às telas. */
public class Janela extends JFrame implements Navegador, OuvinteJogo {
    static final String MENU = "menu", NOME = "nome", RANKING = "ranking", JOGO = "jogo", RESULTADO = "resultado";

    final CardLayout cartas = new CardLayout();
    final JPanel raiz = new JPanel(cartas);
    final Map<String, Runnable> atalhos = new HashMap<>();   // "tela:tecla" -> ação
    final JLabel status = new JLabel(" ");

    // ordem importa: o Board vem antes da barra, e as telas por último
    final Board board = new Board(this, this);
    final BarraTopo barra = new BarraTopo(board, this);
    final TMenu telaMenu = new TMenu(this);
    final TNome telaNome = new TNome(this);
    final TRanking telaRanking = new TRanking(this);
    final TResultado telaResultado = new TResultado(this);

    String tela = MENU;
    String origem = MENU;   // para onde o "voltar" do ranking leva
    String jogador;         // null até alguém escolher "Novo jogo"
    boolean ehAdmin;
    float animMenu = 0;

    public Janela() {
        super("Monte o cabo de rede - RJ45 / Cat5e");
        board.dicasAdm = barra::dicasLigadas;   // o Board consulta a caixa "Mostrar dicas" por aqui

        // rodapé de mensagens
        status.setOpaque(true);
        status.setBackground(new Color(16, 20, 30));
        status.setForeground(Color.WHITE);
        status.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(58, 64, 82)),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        status.setFont(status.getFont().deriveFont(Font.BOLD, 14f));

        // atalhos de teclado (cada tecla vale só na tela indicada)
        atalho(JOGO, "T", board::iniciarTeste);
        atalho(JOGO, "ENTER", board::iniciarTeste);
        atalho(JOGO, "R", board::embaralharFios);
        atalho(JOGO, "D", board::usarDica);
        atalho(JOGO, "N", board::novaPartida);
        atalho(JOGO, "K", this::abrirRanking);
        atalho(JOGO, "M", this::voltarAoMenu);
        atalho(MENU, "UP", () -> telaMenu.mover(-1));
        atalho(MENU, "DOWN", () -> telaMenu.mover(1));
        atalho(MENU, "ENTER", () -> telaMenu.escolher(telaMenu.sel));
        atalho(NOME, "ESCAPE", () -> mostrar(MENU));
        atalho(RANKING, "ESCAPE", this::fecharRanking);
        atalho(RANKING, "ENTER", this::fecharRanking);
        atalho(RESULTADO, "ENTER", () -> telaResultado.principal.run());
        atalho(RESULTADO, "K", this::abrirRanking);
        atalho(RESULTADO, "M", this::voltarAoMenu);

        // tela do jogo: barra em cima, tabuleiro no centro, mensagens embaixo
        JPanel jogo = new JPanel(new BorderLayout());
        jogo.add(barra, BorderLayout.NORTH);
        jogo.add(board, BorderLayout.CENTER);
        jogo.add(status, BorderLayout.SOUTH);

        raiz.add(telaMenu, MENU);
        raiz.add(telaNome, NOME);
        raiz.add(telaRanking, RANKING);
        raiz.add(jogo, JOGO);
        raiz.add(telaResultado, RESULTADO);
        add(raiz);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setMinimumSize(new Dimension(700, 520));
        setLocationRelativeTo(null);

        barra.aplicarPerfil();
        board.novaPartida();   // deixa a primeira partida preparada

        // animação dos cabos nas telas de menu
        new Timer(30, e -> {
            if (tela.equals(JOGO)) return;
            animMenu += 0.02f;
            telaMenu.animar();
            raiz.repaint();
        }).start();
    }

    // ---------- Navegador (o que as telas pedem à janela) ----------
    @Override public boolean admin()        { return ehAdmin; }
    @Override public String jogador()       { return jogador; }
    @Override public String origemRanking() { return origem; }
    @Override public float tempo()          { return animMenu; }

    @Override public void novoJogo() {
        telaNome.abrir();
        mostrar(NOME);
    }

    @Override public void entrarNoJogo(String nome, boolean adm) {
        jogador = nome;
        ehAdmin = adm;
        barra.aplicarPerfil();
        board.novaPartida();
        mostrar(JOGO);
    }

    @Override public void abrirRanking() {
        if (!tela.equals(RANKING)) origem = tela;
        telaRanking.atualizar();
        mostrar(RANKING);
    }

    @Override public void fecharRanking()  { mostrar(origem); }

    @Override public void jogarNovamente() {
        board.novaPartida();
        mostrar(JOGO);
    }

    @Override public void voltarAoMenu() {
        if (board.emAndamento() && JOptionPane.showConfirmDialog(this,
                "Voltar ao menu inicial? A partida atual será perdida.", "Menu inicial",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        board.novaPartida();
        mostrar(MENU);
    }

    @Override public void trocarJogador() {
        if (board.emAndamento() && JOptionPane.showConfirmDialog(this,
                "Trocar de jogador? A partida atual será perdida.", "Trocar jogador",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        board.novaPartida();
        novoJogo();
    }

    // ---------- OuvinteJogo (o que o Board avisa) ----------
    @Override public void status(String mensagem) { status.setText(mensagem); }
    @Override public void cabecalhoMudou()        { barra.atualizar(); }
    @Override public void tique()                 { barra.atualizarTempo(); }

    @Override public void partidaTerminou(Fase[] fases, boolean desistiu, int seg, int testes, int dicasUsadas,
                                          boolean modoAdm, boolean usouDicas, int pontos, int recordeAnterior) {
        barra.atualizar();
        telaResultado.abrir(fases, desistiu, seg, testes, dicasUsadas, modoAdm, usouDicas, pontos, recordeAnterior);
        mostrar(RESULTADO);
    }

    // ---------- internos ----------
    void mostrar(String t) {
        tela = t;
        cartas.show(raiz, t);
        if (t.equals(NOME)) telaNome.campo.requestFocusInWindow();
        else raiz.requestFocusInWindow();
    }

    /** Atalho de teclado que só vale na tela indicada. */
    void atalho(String naTela, String tecla, Runnable acao) {
        atalhos.put(naTela + ":" + tecla, acao);
        JRootPane r = getRootPane();
        r.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tecla), tecla);
        r.getActionMap().put(tecla, new AbstractAction() {
            public boolean isEnabled() { return atalhos.containsKey(tela + ":" + tecla); }
            public void actionPerformed(ActionEvent e) {
                Runnable a = atalhos.get(tela + ":" + tecla);
                if (a != null) a.run();
            }
        });
    }
}