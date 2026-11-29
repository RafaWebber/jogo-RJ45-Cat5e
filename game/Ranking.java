package game;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/** Ranking em arquivo CSV na pasta do usuário, uma linha por partida. Sem nada de Swing. */
public class Ranking {
    static final Path ARQ_RANKING = Paths.get(System.getProperty("user.home"), ".rj45game_partidas.csv");

    /** Lê o arquivo do ranking e retorna a lista já ordenada. */
    public static List<Resultado> carregarRanking() {
        List<Resultado> lista = new ArrayList<>();
        try {
            if (Files.exists(ARQ_RANKING))
                for (String l : Files.readAllLines(ARQ_RANKING, StandardCharsets.UTF_8)) {
                    try { lista.add(Resultado.ler(l)); } catch (RuntimeException ignorada) { /* linha corrompida */ }
                }
        } catch (IOException e) {
            System.err.println("Não consegui ler o ranking: " + e.getMessage());
        }
        // mais pontos primeiro; no empate, o menor tempo
        lista.sort(Comparator.comparingInt(Resultado::pontos).reversed().thenComparingInt(Resultado::tempo));
        return lista;
    }

    /** Grava um resultado no fim do arquivo. */
    public static void salvarResultado(Resultado r) {
        try {
            Files.writeString(ARQ_RANKING, r.linha() + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Não consegui salvar o ranking: " + e.getMessage());
        }
    }

    /**
     * Apaga do arquivo as partidas que batem com o filtro (só a primeira, se soUma). Antes de regravar,
     * guarda uma cópia em ".bak". Devolve quantas linhas saíram, ou -1 se não conseguiu gravar.
     */
    public static int removerDoRanking(Predicate<Resultado> alvo, boolean soUma) {
        try {
            if (!Files.exists(ARQ_RANKING)) return 0;
            List<String> ficam = new ArrayList<>();
            int removidas = 0;
            for (String l : Files.readAllLines(ARQ_RANKING, StandardCharsets.UTF_8)) {
                boolean tira = false;
                if (!(soUma && removidas > 0)) {
                    try { tira = alvo.test(Resultado.ler(l)); } catch (RuntimeException ignorada) { /* linha corrompida: fica */ }
                }
                if (tira) removidas++; else ficam.add(l);
            }
            if (removidas > 0) {
                Files.copy(ARQ_RANKING, ARQ_RANKING.resolveSibling(ARQ_RANKING.getFileName() + ".bak"),
                        StandardCopyOption.REPLACE_EXISTING);
                Files.write(ARQ_RANKING, ficam, StandardCharsets.UTF_8);
            }
            return removidas;
        } catch (IOException e) {
            System.err.println("Não consegui regravar o ranking: " + e.getMessage());
            return -1;
        }
    }
}