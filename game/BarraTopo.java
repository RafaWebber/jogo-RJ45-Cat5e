package game;

import javax.swing.*;
import java.awt.*;

import static game.Cabeamentos.*;
import static game.Temas.*;

/** Barra do topo da tela de jogo: fase, botões, jogador, tempo e estrelas de cada fase. */
public class BarraTopo extends JPanel {
    final Board board;
    final Navegador nav;
    final JCheckBox dicasBox = new JCheckBox("Mostrar dicas (adm)", true);
    final JButton dicaBtn = new BotaoCabo("", new Color(255, 210, 60), true);
    final JLabel faseLbl = new JLabel(), jogadorLbl = new JLabel(),
            tempoLbl = new JLabel(), progresso = new JLabel();

    public BarraTopo(Board board, Navegador nav) {
        super(new GridLayout(3, 1));   // a própria barra é o painel de 3 linhas
        this.board = board;
        this.nav = nav;

        JButton nova = new BotaoCabo("Nova partida (N)", CORES[1], true);
        JButton embaralhar = new BotaoCabo("Embaralhar fios (R)", CORES[5], true);
        JButton ranking = new BotaoCabo("Ranking (K)", CORES[3], true);
        JButton trocar = new BotaoCabo("Trocar jogador", CORES[1], true);
        JButton menu = new BotaoCabo("Menu inicial (M)", CORES[5], true);
        for (JComponent c : new JComponent[]{dicasBox, dicaBtn, nova, embaralhar, ranking, trocar, menu})
            c.setFocusable(false);   // assim os atalhos de teclado sempre funcionam

        JPanel linha1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        faseLbl.setFont(faseLbl.getFont().deriveFont(Font.BOLD, 17f));
        faseLbl.setForeground(Color.WHITE);
        linha1.add(faseLbl); linha1.add(dicaBtn); linha1.add(embaralhar); linha1.add(nova);

        JPanel linha2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 2));
        jogadorLbl.setFont(jogadorLbl.getFont().deriveFont(Font.BOLD));
        jogadorLbl.setForeground(DESTAQUE);
        tempoLbl.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        tempoLbl.setForeground(new Color(120, 255, 170));
        dicasBox.setOpaque(false);
        linha2.add(jogadorLbl); linha2.add(trocar); linha2.add(ranking); linha2.add(menu);
        linha2.add(dicasBox); linha2.add(tempoLbl);

        JPanel linha3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 2));
        linha3.add(progresso);

        setBorder(BorderFactory.createEmptyBorder(6, 8, 8, 8));
        for (JPanel l : new JPanel[]{linha1, linha2, linha3}) l.setOpaque(false);   // deixa aparecer o degradê
        add(linha1); add(linha2); add(linha3);

        dicasBox.addActionListener(e -> board.dicasAlteradas());
        dicaBtn.addActionListener(e -> board.usarDica());
        nova.addActionListener(e -> board.novaPartida());
        embaralhar.addActionListener(e -> board.embaralharFios());
        ranking.addActionListener(e -> nav.abrirRanking());
        trocar.addActionListener(e -> nav.trocarJogador());
        menu.addActionListener(e -> nav.voltarAoMenu());
    }

    /** Fundo escuro em degradê com uma linha azul na base. */
    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setPaint(new GradientPaint(0, 0, new Color(16, 20, 30), 0, getHeight(), new Color(26, 30, 42)));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(new Color(80, 200, 255, 90));
        g.fillRect(0, getHeight() - 2, getWidth(), 2);
        g.dispose();
    }

    /** O adm está com "Mostrar dicas" ligado? (o Board consulta isto) */
    public boolean dicasLigadas() { return nav.admin() && dicasBox.isSelected(); }

    /** Mostra a caixa "Mostrar dicas" só para o adm. */
    public void aplicarPerfil() {
        dicasBox.setVisible(nav.admin());
        dicasBox.setSelected(nav.admin());
    }

    /** Antigo Board.atualizarCabecalho(). */
    public void atualizar() {
        faseLbl.setText("Fase " + (board.fase + 1) + "/" + N_FASES + ": " + FASES[board.fase]);
        jogadorLbl.setText("👤 " + nav.jogador() + (nav.admin() ? " (adm)" : ""));
        dicaBtn.setText("💡 Usar dica (D): " + board.dicasDisp);
        dicaBtn.setEnabled(board.dicasDisp > 0);
        StringBuilder sb = new StringBuilder("<html>");
        for (int i = 0; i < N_FASES; i++) {
            if (i > 0) sb.append("&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;");
            sb.append(FASES[i]).append(' ').append(resumo(board.fases[i], board.fase > i || board.partidaEncerrada));
        }
        progresso.setText(sb.toString());
        atualizarTempo();
    }

    /** Antigo Board.resumo(): texto colorido com a situação de uma fase. */
    String resumo(Fase f, boolean passou) {
        if (f.ok)
            return "<font color='" + Formato.hex(corEstrelas(f.estrelas)) + "'>" + Formato.estrelas(f.estrelas) + "</font>";
        return "<font color='" + Formato.hex(CINZA) + "'>"
                + (passou ? (f.desistiu ? "(desistiu)" : "(pulou)") : Formato.estrelas(0)) + "</font>";
    }

    /** Antigo Board.atualizarTempo(). */
    public void atualizarTempo() {
        String t = "⏱ " + Formato.formatarTempo(board.segTotal()) + "   Testes: " + board.testesTotal
                + (board.usouDicas ? "   Dicas usadas: " + board.dicasUsadas + (board.modoAdm ? " + adm" : "")
                : "   (sem dicas = pontos x2)");
        if (!t.equals(tempoLbl.getText())) tempoLbl.setText(t);   // só mexe no rótulo se o texto mudou
    }
}
