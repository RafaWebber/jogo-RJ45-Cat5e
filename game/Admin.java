package game;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;

public class Admin {


    // Administrador: ve a opcao "Mostrar dicas" e pode excluir partidas do ranking.
    // O login e a senha dele nao ficam escritos aqui, so os hashes; na tela ele aparece como NOME_ADMIN.
    static final String NOME_ADMIN = "Juju_Admin"; // nome público do administrador
    private static final String SAL = "rj45game:"; // "sal": texto misturado ao login/senha antes do hash, para dificultar ataques por tabelas prontas
    private static final String HASH_LOGIN_ADM = "9498412e1c684ce702b75c6d8a5f85fd2dc0ecf44e74400dac78c056b8183376";   // SHA-256(SAL + login); hash do login do adm (o login em si não aparece no código)
    private static final String HASH_SENHA_ADM = "0de7ecc0f2ced75aaa667199ebe4f48e0625687df9d5dd24e5d4be1490db3d7c";   // PBKDF2(senha, SAL); hash da senha do adm
    private static final int VOLTAS_SENHA = 120000; // número de repetições do PBKDF2: deixa lenta a tentativa de adivinhar a senha

    static String emHex(byte[] b) { // método estático = converte um vetor de bytes em texto hexadecimal
        StringBuilder sb = new StringBuilder(); // StringBuilder monta um texto aos poucos, sem criar uma String nova a cada passo
        for (byte x : b) sb.append(String.format("%02x", x)); // for-each = para cada byte, acrescenta dois dígitos hexadecimais
        return sb.toString(); // retorna o texto pronto
    }

    static boolean mesmoHash(String a, String b) {   // comparacao em tempo constante; método que compara dois hashes e retorna true se forem iguais
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8)); // MessageDigest.isEqual demora sempre o mesmo tempo, sem revelar em que ponto os textos diferem
    }

    /** O nome digitado e o login do administrador? */
    static boolean loginAdm(String nome) { // método que retorna true se o nome digitado é o login do administrador
        try { // try/catch = o cálculo do hash pode lançar uma exceção
            byte[] h = MessageDigest.getInstance("SHA-256").digest((SAL + nome).getBytes(StandardCharsets.UTF_8)); // calcula o SHA-256 de (sal + nome)
            return mesmoHash(emHex(h), HASH_LOGIN_ADM); // compara com o hash guardado na constante
        } catch (java.security.GeneralSecurityException e) { // exceção = se o algoritmo não existir nesta JVM...
            return false; // ...trata como "não é o adm"
        }
    }

    static boolean senhaAdm(char[] senha) { // método que confere a senha do adm; recebe char[] (e não String) p/ poder apagá-la da memória depois
        try { // bloco protegido contra exceções
            javax.crypto.spec.PBEKeySpec spec = new javax.crypto.spec.PBEKeySpec(senha, // especificação da chave: a senha,
                    SAL.getBytes(StandardCharsets.UTF_8), VOLTAS_SENHA, 256); // o sal em bytes, o número de voltas e o tamanho do resultado (256 bits)
            byte[] h = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); // deriva a chave com PBKDF2-HMAC-SHA256 e pega os bytes do resultado
            spec.clearPassword(); // apaga a cópia da senha guardada na especificação
            return mesmoHash(emHex(h), HASH_SENHA_ADM); // compara o resultado com o hash guardado
        } catch (java.security.GeneralSecurityException e) { // erro de criptografia...
            return false; // ...conta como senha errada
        } finally { // finally = este bloco executa sempre, com erro ou sem
            Arrays.fill(senha, '\0'); // sobrescreve a senha digitada com caracteres nulos
        }
    }



}
