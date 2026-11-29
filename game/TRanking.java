package game;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static game.Cabeamentos.CORES;
import static game.Desenho.*;
import static game.Formato.formatarTempo;
import static game.Ranking.carregarRanking;
import static game.Temas.*;

/** Tela do ranking (top 10 partidas; o adm vê todas e pode excluir), com botão para voltar. */
public class TRanking extends JPanel {
    static final String SUB_TOP10 = "Top 10 partidas  ·  mais pontos primeiro, desempate pelo menor tempo";
    static final String SUB_ADM = "Modo adm  ·  todas as partidas  ·  clique em uma linha para poder excluir";

    final Navegador nav;
    final JPanel centro = new JPanel(new BorderLayout());   // área central, onde entra a tabela
    final BotaoCabo voltar = new BotaoCabo("", CORES[3]);   // o texto é definido em atualizar()
    final BotaoCabo excluir = new BotaoCabo("Excluir do ranking (adm)", VERMELHO);
    final JLabel sub = new JLabel(SUB_TOP10, SwingConstants.CENTER);
    final JLabel aviso = new JLabel(" ", SwingConstants.CENTER);
    JTable tabelaAtual;   // tabela que está na tela (null se não houver)
    List<Resultado> listados = new ArrayList<>();   // na mesma ordem das linhas da tabela

    public TRanking(Navegador nav) {
        this.nav = nav;   // sem esta linha o nav ficava null
        setLayout(new BorderLayout(0, 18));
        setBorder(BorderFactory.createEmptyBorder(130, 90, 110, 90));

        JLabel titulo = new JLabel("RANKING", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 38f));
        titulo.setForeground(Color.WHITE);
        sub.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        sub.setForeground(DESTAQUE);
        JPanel norte = new JPanel(new GridLayout(2, 1, 0, 4));
        norte.setOpaque(false);
        norte.add(titulo); norte.add(sub);

        centro.setOpaque(false);
        voltar.setFocusable(false);
        voltar.addActionListener(e -> nav.fecharRanking());
        excluir.setFocusable(false);
        excluir.addActionListener(e -> excluirSelecionado());
        aviso.setFont(aviso.getFont().deriveFont(Font.BOLD, 13f));
        aviso.setForeground(AMARELO);

        JPanel linha = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        linha.setOpaque(false);
        linha.add(voltar); linha.add(excluir);
        JPanel sul = new JPanel(new BorderLayout(0, 4));
        sul.setOpaque(false);
        sul.add(linha, BorderLayout.CENTER);
        sul.add(aviso, BorderLayout.SOUTH);

        add(norte, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(sul, BorderLayout.SOUTH);
    }

    boolean admin() { return nav.admin(); }

    /** Recarrega o arquivo do ranking e remonta a tabela (chamado cada vez que a tela é aberta). */
    void atualizar() {
        String origem = nav.origemRanking();
        voltar.setText(origem.equals(Janela.JOGO) ? "Voltar ao jogo (Esc)"
                : origem.equals(Janela.RESULTADO) ? "Voltar ao resultado (Esc)" : "Voltar ao menu inicial (Esc)");
        centro.removeAll();
        tabelaAtual = null;
        List<Resultado> todos = carregarRanking();
        // o adm vê todas as partidas (para poder excluir qualquer uma); os outros, o top 10
        listados = admin() ? todos : todos.subList(0, Math.min(10, todos.size()));
        sub.setText(admin() ? SUB_ADM : SUB_TOP10);
        excluir.setVisible(admin() && !todos.isEmpty());
        aviso.setText(" ");
        if (todos.isEmpty()) {
            JLabel vazio = new JLabel("Ninguém terminou uma partida ainda. Seja o primeiro!", SwingConstants.CENTER);
            vazio.setFont(vazio.getFont().deriveFont(Font.PLAIN, 17f));
            vazio.setForeground(new Color(200, 206, 220));
            centro.add(vazio);
        } else {
            centro.add(tabela(listados));
        }
        centro.revalidate();
        centro.repaint();
    }

    /** Só o adm chega aqui: exclui a partida da linha selecionada, ou todas as partidas daquele jogador. */
    void excluirSelecionado() {
        if (!admin()) return;   // segurança: confere de novo, mesmo com o botão escondido para os outros
        int i = tabelaAtual == null ? -1 : tabelaAtual.getSelectedRow();
        if (i < 0) { aviso.setText("Clique em uma linha da tabela para escolher quem excluir."); return; }
        Resultado r = listados.get(i);
        long total = carregarRanking().stream().filter(x -> x.nome().equalsIgnoreCase(r.nome())).count();
        String nome = Formato.semHtml(r.nome());
        JLabel texto = new JLabel("<html><div style='width:350px'>Jogador <b>" + nome + "</b>: partida de <b>" + r.pontos()
                + " pontos</b> em " + r.data() + " (" + (i + 1) + "º lugar).<br>"
                + "<font color='" + Formato.hex(new Color(165, 174, 194)) + "'>Esse jogador tem " + total
                + (total == 1 ? " partida" : " partidas") + " no ranking. Uma cópia do arquivo fica em "
                + Ranking.ARQ_RANKING.getFileName() + ".bak antes de apagar.</font></div></html>");
        texto.setFont(texto.getFont().deriveFont(Font.PLAIN, 14f));
        int op = Dialogo.perguntar(this, "EXCLUIR DO RANKING", VERMELHO, texto,
                new String[]{"Cancelar", "Excluir só esta partida", "Excluir tudo de " + r.nome()},
                new String[]{"não apaga nada", "tira do ranking apenas a linha selecionada",
                        "tira do ranking " + (total == 1 ? "a única partida" : "as " + total + " partidas") + " desse jogador"},
                new Color[]{CORES[5], CORES[1], VERMELHO});
        if (op < 1) return;   // Esc (-1) ou "Cancelar" (0): não faz nada
        int n = op == 1 ? Ranking.removerDoRanking(r::equals, true)   // equals do record compara todos os campos
                : Ranking.removerDoRanking(x -> x.nome().equalsIgnoreCase(r.nome()), false);
        atualizar();
        aviso.setText(n < 0 ? "Não consegui regravar o arquivo do ranking."
                : n + (n == 1 ? " partida excluída." : " partidas excluídas."));
    }

    JScrollPane tabela(List<Resultado> todos) {
        String[] colunas = {"#", "Jogador", "Pontos", "Tempo", "Testes", "Fases", "Dicas", "Padrão", "Data"};
        DefaultTableModel m = new DefaultTableModel(colunas, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (int i = 0; i < todos.size(); i++) {
            Resultado r = todos.get(i);
            m.addRow(new Object[]{i + 1, r.nome(), r.pontos(), formatarTempo(r.tempo()), r.testes(),
                    r.fasesTexto(), r.dicas() ? "sim" : "não", r.padrao(), r.data()});
        }
        Color fundo = new Color(36, 41, 54), claro = new Color(222, 228, 240);
        Color[] podio = {new Color(255, 210, 60), new Color(200, 208, 222), new Color(222, 150, 90)};
        JTable t = new JTable(m);
        t.setFont(t.getFont().deriveFont(14f));
        t.setRowHeight(32);
        t.setBackground(fundo);
        t.setGridColor(new Color(58, 64, 82));
        t.setShowVerticalLines(false);
        t.setRowSelectionAllowed(admin());   // só o adm seleciona linhas (para excluir)
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaAtual = t;
        t.setFocusable(false);
        t.setFillsViewportHeight(true);
        t.getColumnModel().getColumn(0).setMaxWidth(44);
        t.getColumnModel().getColumn(1).setPreferredWidth(190);
        t.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer cab = new DefaultTableCellRenderer();
        cab.setHorizontalAlignment(SwingConstants.CENTER);
        cab.setBackground(new Color(20, 24, 34));
        cab.setForeground(DESTAQUE);
        cab.setFont(t.getFont().deriveFont(Font.BOLD));
        cab.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));
        t.getTableHeader().setDefaultRenderer((tb, v, s, f, r, c) -> { cab.setText(String.valueOf(v)); return cab; });
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tb, v, false, false, r, c);
                setHorizontalAlignment(c == 1 ? LEFT : CENTER);
                setBackground(tb.isRowSelected(r) ? new Color(24, 74, 150) : r % 2 == 0 ? fundo : new Color(42, 48, 63));
                setForeground(r < 3 && c <= 2 ? podio[r] : claro);   // ouro, prata e bronze
                setFont(tb.getFont().deriveFont(r < 3 && c <= 2 ? Font.BOLD : Font.PLAIN));
                return this;
            }
        });
        JScrollPane sp = new JScrollPane(t);
        sp.getViewport().setBackground(fundo);
        sp.setBackground(new Color(20, 24, 34));
        sp.setBorder(BorderFactory.createLineBorder(new Color(96, 104, 124)));
        return sp;
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        suavizar(g);
        pintarFundo(g, getWidth(), getHeight(), nav.tempo());   // fundo animado dos menus
        g.dispose();
    }
}