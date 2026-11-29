package game;


import static game.Admin.NOME_ADMIN;

/** fases: um caractere por fase, '1' = acertou, '0' = pulou. */
public record Resultado(String nome, int pontos, int tempo, int testes, String fases, boolean dicas, String padrao, String data) {
    // record = classe de dados imutável: o Java gera sozinho o construtor, os métodos de acesso, equals, hashCode e toString



    /** Transforma o resultado em uma linha de texto do CSV. */
    public String linha() {
        return String.join(";", nome, "" + pontos, "" + tempo, "" + testes, fases, dicas ? "1" : "0", padrao, data);
    }

    /** Método estático de fábrica: cria um Resultado a partir de uma linha do arquivo. */
    public static Resultado ler(String l) {
        String[] p = l.split(";");
        String fases = p[4];
        if (fases.length() == 1) fases = fases + "1";   // linha da versão de 2 fases (RJ45 + keystone)
        // partidas antigas do adm foram gravadas com o login: mostra sempre o nome público
        String nome = Admin.loginAdm(p[0]) ? NOME_ADMIN : p[0];
        return new Resultado(nome, Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]),
                fases, p[5].equals("1"), p[6], p[7]);
    }

    /** Texto das fases para a tabela: um certinho ou xizinho por fase. */
    public String fasesTexto() {
        StringBuilder sb = new StringBuilder();
        for (char c : fases.toCharArray()) sb.append(c == '1' ? "✔ " : "✗ ");
        return sb.toString().trim();
    }
}
