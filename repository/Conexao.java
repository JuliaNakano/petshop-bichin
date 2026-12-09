package repository;

import exception.PersistenciaException;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Responsável por abrir conexões com o banco MySQL.
 *
 * Os dados de acesso (url, usuário e senha) ficam no arquivo db.properties,
 * na raiz do projeto. Esse arquivo NÃO vai para o git (cada pessoa do grupo
 * tem o seu, com a própria senha). Use o db.properties.exemplo como modelo.
 */
public class Conexao {

    private static final String ARQUIVO_CONFIG = "db.properties";

    private static String url;
    private static String usuario;
    private static String senha;

    // lê o db.properties uma única vez, quando a classe é usada pela primeira vez
    static {
        Properties config = new Properties();
        try (FileInputStream entrada = new FileInputStream(ARQUIVO_CONFIG)) {
            config.load(entrada);
        } catch (IOException e) {
            System.err.println("Arquivo " + ARQUIVO_CONFIG + " não encontrado. "
                    + "Copie o db.properties.exemplo e preencha sua senha.");
        }
        url = config.getProperty("db.url", "jdbc:mysql://localhost:3306/petshop_bichin");
        usuario = config.getProperty("db.usuario", "root");
        senha = config.getProperty("db.senha", "root");
    }

    // impede instanciar a classe: use Conexao.conectar()
    private Conexao() {
    }

    /**
     * Abre uma nova conexão. Quem chama deve fechá-la, de preferência com
     * try-with-resources:
     *
     *   try (Connection conn = Conexao.conectar()) { ... }
     *
     * A conexão não é guardada em atributo estático de propósito: cada operação
     * abre e fecha a sua, evitando conexões presas ou fechadas por engano.
     */
    public static Connection conectar() {
        try {
            return DriverManager.getConnection(url, usuario, senha);
        } catch (SQLException e) {
            throw new PersistenciaException("Falha na conexão com o banco de dados: " + e.getMessage(), e);
        }
    }

    // testa a conexão e mostra o resultado no console
    public static boolean testarConexao() {
        try (Connection conn = conectar()) {
            if (conn.isValid(2)) {
                System.out.println("Conexão com o MySQL bem-sucedida! (" + url + ")");
                return true;
            }
        } catch (SQLException | RuntimeException e) {
            System.err.println("Falha na conexão: " + e.getMessage());
        }
        return false;
    }

    // permite rodar só esta classe para testar a conexão
    public static void main(String[] args) {
        testarConexao();
    }
}
