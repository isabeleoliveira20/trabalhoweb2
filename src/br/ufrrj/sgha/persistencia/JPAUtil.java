package br.ufrrj.sgha.persistencia;

import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Mantém uma única fábrica de EntityManager para a aplicação.
 * Os dados de conexão podem ser substituídos pelas variáveis SGHA_DB_URL,
 * SGHA_DB_USER e SGHA_DB_PASSWORD no ambiente do Tomcat.
 */
public final class JPAUtil {

    private static final String UNIDADE_PERSISTENCIA = "sghaPU";
    private static EntityManagerFactory fabrica;

    private JPAUtil() {
    }

    public static synchronized EntityManagerFactory obterFabrica() {
        if (fabrica == null || !fabrica.isOpen()) {
            fabrica = Persistence.createEntityManagerFactory(UNIDADE_PERSISTENCIA, propriedadesDeConexao());
        }
        return fabrica;
    }

    public static synchronized void encerrar() {
        if (fabrica != null && fabrica.isOpen()) {
            fabrica.close();
            fabrica = null;
        }
    }

    private static Map<String, Object> propriedadesDeConexao() {
        Map<String, Object> propriedades = new HashMap<>();
        adicionarSeDefinida(propriedades, "jakarta.persistence.jdbc.url", "SGHA_DB_URL");
        adicionarSeDefinida(propriedades, "jakarta.persistence.jdbc.user", "SGHA_DB_USER");
        adicionarSeDefinida(propriedades, "jakarta.persistence.jdbc.password", "SGHA_DB_PASSWORD");
        return propriedades;
    }

    private static void adicionarSeDefinida(Map<String, Object> propriedades, String chave, String variavel) {
        String valor = System.getenv(variavel);
        if (valor != null && !valor.isBlank()) {
            propriedades.put(chave, valor);
        }
    }
}
