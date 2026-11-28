package database;

import java.sql.SQLException;
import java.sql.Statement;

import exception.PersistenciaException;

/** Cria as tabelas na primeira execução (CREATE TABLE IF NOT EXISTS). */
public final class InicializadorBanco {

    private static final String[] TABELAS = {
        "CREATE TABLE IF NOT EXISTS empresa_contratante ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL, documento TEXT NOT NULL UNIQUE,"
            + "email TEXT, telefone TEXT, razao_social TEXT NOT NULL)",

        "CREATE TABLE IF NOT EXISTS motorista ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL, documento TEXT NOT NULL UNIQUE,"
            + "email TEXT, telefone TEXT, cnh TEXT NOT NULL, categoria_cnh TEXT NOT NULL,"
            + "validade_cnh TEXT NOT NULL, disponivel INTEGER NOT NULL DEFAULT 1)",

        "CREATE TABLE IF NOT EXISTS veiculo ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, tipo TEXT NOT NULL, placa TEXT NOT NULL UNIQUE,"
            + "modelo TEXT NOT NULL, capacidade_kg REAL NOT NULL, capacidade_m3 REAL NOT NULL,"
            + "caracteristica TEXT, status TEXT NOT NULL)",

        "CREATE TABLE IF NOT EXISTS solicitacao_transporte ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + "empresa_id INTEGER NOT NULL REFERENCES empresa_contratante(id),"
            + "origem TEXT NOT NULL, destino TEXT NOT NULL,"
            + "carga_descricao TEXT NOT NULL, carga_tipo TEXT NOT NULL,"
            + "carga_peso_kg REAL NOT NULL, carga_volume_m3 REAL NOT NULL,"
            + "data_solicitacao TEXT NOT NULL, data_coleta_desejada TEXT NOT NULL,"
            + "prazo_entrega TEXT NOT NULL, observacoes TEXT, status TEXT NOT NULL)",

        "CREATE TABLE IF NOT EXISTS cotacao ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + "solicitacao_id INTEGER NOT NULL REFERENCES solicitacao_transporte(id),"
            + "estrategia TEXT NOT NULL, data_cotacao TEXT NOT NULL, validade TEXT NOT NULL,"
            + "distancia_km REAL NOT NULL, prazo_estimado_dias INTEGER NOT NULL,"
            + "valor_frete TEXT NOT NULL, status TEXT NOT NULL)",

        "CREATE TABLE IF NOT EXISTS contrato ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, numero TEXT NOT NULL UNIQUE,"
            + "cotacao_id INTEGER NOT NULL UNIQUE REFERENCES cotacao(id),"
            + "data_contratacao TEXT NOT NULL, valor_acordado TEXT NOT NULL, status TEXT NOT NULL)",

        "CREATE TABLE IF NOT EXISTS ordem_transporte ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, numero TEXT NOT NULL UNIQUE,"
            + "contrato_id INTEGER NOT NULL UNIQUE REFERENCES contrato(id),"
            + "data_planejada TEXT NOT NULL, previsao_chegada TEXT NOT NULL,"
            + "rota_origem TEXT NOT NULL, rota_destino TEXT NOT NULL,"
            + "rota_distancia_km REAL NOT NULL, rota_tempo_horas REAL NOT NULL, status TEXT NOT NULL)",

        "CREATE TABLE IF NOT EXISTS alocacao ("
            + "ordem_id INTEGER PRIMARY KEY REFERENCES ordem_transporte(id),"
            + "veiculo_id INTEGER NOT NULL REFERENCES veiculo(id),"
            + "motorista_id INTEGER NOT NULL REFERENCES motorista(id),"
            + "data_alocacao TEXT NOT NULL, ativa INTEGER NOT NULL)"
    };

    private InicializadorBanco() {
    }

    public static void inicializar() {
        try (Statement st = ConexaoSQLite.getConexao().createStatement()) {
            for (String sql : TABELAS) {
                st.execute(sql);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao criar as tabelas do banco.", e);
        }
    }
}
