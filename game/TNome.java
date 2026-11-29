package game;

import javax.swing.*;
import java.awt.*;

import static game.Admin.NOME_ADMIN;
import static game.Cabeamentos.CORES;
import static game.Desenho.*;
import static game.Formato.limparNome;
import static game.Temas.*;

/** Tela "Novo jogo": pede o nome do jogador (e a senha, se o nome for o login do adm). */
public class TNome extends JPanel {
    static final String PEDE_NOME = "Digite seu nome para entrar no ranking:";

    final Navegador nav;
    final JTextField campo = new JTextField(16);
    final JPasswordField senha = new JPasswordField(16);   // só aparece para o nome protegido; não mostra o que é digitado
    final JLabel sub = new JLabel(PEDE_NOME);
    final JLabel erro = new JLabel(" ");   // um espaço mantém a altura reservada
    boolean pedindoSenha;

    public TNome(Navegador nav) {
        this.nav = nav;
        setLayout(new GridBagLayout());   // sem restrições, deixa o conteúdo no centro

        JPanel caixa = new JPanel() {   // caixa central com fundo arredondado
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                suavizar(g);
                g.setColor(new Color(30, 34, 46, 240));
                g.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 28, 28);
                g.setStroke(new BasicStroke(1.5f));
                g.setColor(new Color(96, 104, 124));
                g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 28, 28);
                g.dispose();
            }
        };
        caixa.setOpaque(false);
        caixa.setLayout(new BoxLayout(caixa, BoxLayout.Y_AXIS));
        caixa.setBorder(BorderFactory.createEmptyBorder(30, 48, 28, 48));

        JLabel titulo = new JLabel("NOVO JOGO");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 30f));
        titulo.setForeground(Color.WHITE);
        sub.setFont(sub.getFont().deriveFont(Font.PLAIN, 14f));
        sub.setForeground(new Color(165, 174, 194));
        erro.setFont(erro.getFont().deriveFont(Font.BOLD, 13f));
        erro.setForeground(new Color(255, 190, 70));

        for (JTextField c : new JTextField[]{campo, senha}) {   // os dois campos SÃO JTextField
            c.setFont(new Font(Font.MONOSPACED, Font.BOLD, 22));
            c.setHorizontalAlignment(JTextField.CENTER);
            c.setBackground(new Color(18, 21, 30));
            c.setForeground(Color.WHITE);
            c.setCaretColor(DESTAQUE);
            c.setSelectionColor(AZUL_CABO);
            c.setSelectedTextColor(Color.WHITE);
            c.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(DESTAQUE, 2, true),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)));
            c.setMaximumSize(campo.getPreferredSize());
            c.addActionListener(e -> confirmar());   // Enter dentro do campo confirma
        }
        senha.setVisible(false);

        BotaoCabo voltar = new BotaoCabo("Voltar", new Color(150, 160, 180));
        BotaoCabo conectar = new BotaoCabo("Conectar e jogar", CORES[1]);
        voltar.setFocusable(false); conectar.setFocusable(false);   // o foco fica sempre no campo
        voltar.addActionListener(e -> nav.voltarAoMenu());
        conectar.addActionListener(e -> confirmar());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        botoes.setOpaque(false);
        botoes.add(voltar); botoes.add(conectar);

        for (JComponent c : new JComponent[]{titulo, sub, campo, senha, erro, botoes}) c.setAlignmentX(CENTER_ALIGNMENT);
        caixa.add(titulo);
        caixa.add(Box.createVerticalStrut(8));
        caixa.add(sub);
        caixa.add(Box.createVerticalStrut(18));
        caixa.add(campo);
        caixa.add(senha);   // no mesmo lugar do campo; só um aparece por vez
        caixa.add(Box.createVerticalStrut(6));
        caixa.add(erro);
        caixa.add(Box.createVerticalStrut(12));
        caixa.add(botoes);
        add(caixa);
    }

    /** Prepara a tela cada vez que ela é aberta. */
    void abrir() {
        pedirSenha(false);   // volta ao modo "pedir nome"
        campo.setText(nav.jogador() == null || nav.admin() ? "" : nav.jogador());   // nome do jogador anterior (menos o adm)
        campo.selectAll();
        erro.setText(" ");
    }

    /** Alterna entre o campo do nome e o campo da senha (que esconde o que é digitado). */
    void pedirSenha(boolean sim) {
        pedindoSenha = sim;
        senha.setText("");
        campo.setVisible(!sim);
        senha.setVisible(sim);
        sub.setText(sim ? "Este nome é protegido. Digite a senha:" : PEDE_NOME);
        revalidate();
        (sim ? senha : campo).requestFocusInWindow();
    }

    void confirmar() {
        if (pedindoSenha) {
            boolean certa = Admin.senhaAdm(senha.getPassword());   // confere e apaga a senha da memória
            senha.setText("");
            if (certa) nav.entrarNoJogo(NOME_ADMIN, true);
            else erro.setText("Senha incorreta.");
            return;
        }
        String s = limparNome(campo.getText());
        if (s.isEmpty()) { erro.setText("O nome não pode ficar vazio."); return; }
        if (s.equalsIgnoreCase(NOME_ADMIN)) { erro.setText("Este nome é reservado. Escolha outro."); return; }
        if (Admin.loginAdm(s)) {   // o nome é o login do adm: some da tela e passa a pedir a senha
            campo.setText("");
            erro.setText(" ");
            pedirSenha(true);
            return;
        }
        nav.entrarNoJogo(s, false);   // jogador comum
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        suavizar(g);
        pintarFundo(g, getWidth(), getHeight(), nav.tempo());   // fundo animado dos menus
        g.dispose();
    }
}