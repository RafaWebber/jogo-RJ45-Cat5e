package game;

import java.awt.*;

public class Cabeamentos {
    /*NOMES, CORES, LISTRADO, T568A, T568B, KS_ESQ, KS_DIR, FASES, PADRAO_FASE, FASE_KEYSTONE, N_FASES*/
    static final String[] NOMES = {"branco-laranja", "laranja", "branco-verde", "azul", // constante da classe: static = pertence à classe, final = não muda. Vetor com os nomes dos 8 fios
            "branco-azul", "verde", "branco-marrom", "marrom"
    }; // (continuação do vetor) os quatro últimos nomes

    static final Color[] CORES = { // vetor com a cor de cada fio, na mesma ordem de NOMES
            new Color(255, 140, 0), new Color(255, 140, 0), // fios 0 e 1: laranja (new Color(vermelho, verde, azul))
            new Color(0, 190, 0),   new Color(0, 90, 230), // fios 2 e 3: verde e azul
            new Color(0, 90, 230),  new Color(0, 190, 0), // fios 4 e 5: azul e verde
            new Color(120, 70, 20), new Color(120, 70, 20)// fios 6 e 7: marrom; "};" fecha o vetor
    };

    static final boolean[] LISTRADO = {true, false, true, false, true, false, true, false}; // vetor de boolean: true = fio listrado (branco com a cor), false = fio de cor inteira

    // padrao[pino] = id do fio que deve estar naquele pino
    static final int[] T568B = {0, 1, 2, 3, 4, 5, 6, 7}; // T568B: o pino i recebe o fio i, porque a ordem de NOMES já é a do T568B
    static final int[] T568A = {2, 5, 0, 3, 4, 1, 6, 7}; // T568A: em relação ao T568B, troca de lugar os pares laranja e verde

    // Posicao dos pinos no keystone (linhas de cima para baixo), conforme a etiqueta 4-5-2-1 / 6-3-8-7
    static final int[] KS_ESQ = {3, 4, 1, 0};   // pinos 4,5,2,1; coluna esquerda da keystone: qual pino (índice 0..7) fica em cada linha
    static final int[] KS_DIR = {5, 2, 7, 6};   // pinos 6,3,8,7; coluna direita da keystone

    // As 3 fases da partida, em ordem
    static final String[] FASES = {"RJ45 T568A", "RJ45 T568B", "Keystone Cat5e"}; // nomes das fases, mostrados na tela
    static final int[][] PADRAO_FASE = {T568A, T568B, T568B}; // matriz = vetor de vetores: o padrão de cores exigido em cada fase
    static final int FASE_KEYSTONE = 2; // índice da fase da keystone (a terceira; a contagem começa em 0)
    static final int N_FASES = FASES.length;

}
