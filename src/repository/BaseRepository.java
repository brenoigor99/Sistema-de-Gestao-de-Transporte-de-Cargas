package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import database.ConexaoSQLite;

/** Utilitários comuns aos repositórios. */
abstract class BaseRepository {

    protected Connection con() {
        return ConexaoSQLite.getConexao();
    }

    /** Executa um INSERT e devolve o id gerado. */
    protected int inserir(PreparedStatement ps) throws SQLException {
        ps.executeUpdate();
        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        throw new SQLException("O banco não retornou o id gerado.");
    }
}
