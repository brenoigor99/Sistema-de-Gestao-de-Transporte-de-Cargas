package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.function.Supplier;

import exception.PersistenciaException;

/** Mantém a conexão única com o arquivo SQLite e oferece controle simples de transação. */
public final class ConexaoSQLite {

    private static final String URL = "jdbc:sqlite:transporte.db";
    private static Connection conexao;

    private ConexaoSQLite() {
    }

    public static synchronized Connection getConexao() {
        try {
            if (conexao == null || conexao.isClosed()) {
                Class.forName("org.sqlite.JDBC");
                conexao = DriverManager.getConnection(URL);
                try (Statement st = conexao.createStatement()) {
                    st.execute("PRAGMA foreign_keys = ON");
                }
            }
            return conexao;
        } catch (ClassNotFoundException e) {
            throw new PersistenciaException(
                    "Driver JDBC do SQLite não encontrado. Coloque o .jar da pasta lib/ no classpath.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível conectar ao banco SQLite.", e);
        }
    }

    /** Executa a ação em uma transação: commit se concluir, rollback se lançar exceção. */
    public static <T> T emTransacao(Supplier<T> acao) {
        Connection con = getConexao();
        try {
            con.setAutoCommit(false);
            T resultado = acao.get();
            con.commit();
            return resultado;
        } catch (RuntimeException e) {
            desfazer(con);
            throw e;
        } catch (SQLException e) {
            desfazer(con);
            throw new PersistenciaException("Falha ao controlar a transação.", e);
        } finally {
            try {
                con.setAutoCommit(true);
            } catch (SQLException ignorada) {
                // sem ação: a conexão será recriada se estiver inválida
            }
        }
    }

    private static void desfazer(Connection con) {
        try {
            con.rollback();
        } catch (SQLException ignorada) {
            // sem ação: o erro original é o que importa para o usuário
        }
    }

    public static synchronized void fechar() {
        try {
            if (conexao != null && !conexao.isClosed()) {
                conexao.close();
            }
        } catch (SQLException ignorada) {
            // encerramento do programa
        }
    }
}
