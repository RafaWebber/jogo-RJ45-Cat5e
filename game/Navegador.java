package game;

public interface Navegador {
    // ações
    void voltarAoMenu();
    void novoJogo();
    void entrarNoJogo(String nome, boolean adm);
    void abrirRanking();
    void fecharRanking();
    void jogarNovamente();

    // consultas
    boolean admin();
    String jogador();
    String origemRanking();
    float tempo();            // o antigo animMenu
    void trocarJogador();
}
