package game;

public interface OuvinteJogo {
    void status(String mensagem);   // texto do rodapé
    void cabecalhoMudou();          // fase, dicas ou estrelas mudaram
    void tique();                   // a cada 30 ms, para atualizar o cronômetro
    void partidaTerminou(Fase[] fases, boolean desistiu, int seg, int testes, int dicasUsadas,
                         boolean modoAdm, boolean usouDicas, int pontos, int recordeAnterior);

}
