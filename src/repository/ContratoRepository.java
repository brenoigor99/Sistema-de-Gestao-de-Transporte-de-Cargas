package repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import exception.PersistenciaException;
import model.Contrato;
import model.StatusContrato;

public class ContratoRepository extends BaseRepository {

    private final CotacaoRepository cotacaoRepository;

    public ContratoRepository(CotacaoRepository cotacaoRepository) {
        this.cotacaoRepository = cotacaoRepository;
    }

    public void salvar(Contrato c) {
        String sql = "INSERT INTO contrato (numero, cotacao_id, data_contratacao, valor_acordado, status) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNumero());
            ps.setInt(2, c.getCotacao().getId());
            ps.setString(3, c.getDataContratacao().toString());
            ps.setString(4, c.getValorAcordado().toPlainString());
            ps.setString(5, c.getStatus().name());
            c.setId(inserir(ps));
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar contrato.", e);
        }
    }

    /** Contratos ativos ainda sem ordem de transporte (após a ordem o status vira EM_EXECUCAO). */
    public List<Contrato> listarAtivos() {
        List<Contrato> lista = new ArrayList<>();
        try (PreparedStatement ps = con().prepareStatement(
                "SELECT * FROM contrato WHERE status = ? ORDER BY id")) {
            ps.setString(1, StatusContrato.ATIVO.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar contratos.", e);
        }
    }

    public Contrato buscarPorId(int id) {
        try (PreparedStatement ps = con().prepareStatement("SELECT * FROM contrato WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar contrato.", e);
        }
    }

    public void atualizarStatus(Contrato c) {
        try (PreparedStatement ps = con().prepareStatement("UPDATE contrato SET status = ? WHERE id = ?")) {
            ps.setString(1, c.getStatus().name());
            ps.setInt(2, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar contrato.", e);
        }
    }

    private Contrato mapear(ResultSet rs) throws SQLException {
        return new Contrato(rs.getInt("id"), rs.getString("numero"),
                cotacaoRepository.buscarPorId(rs.getInt("cotacao_id")),
                LocalDateTime.parse(rs.getString("data_contratacao")),
                new BigDecimal(rs.getString("valor_acordado")),
                StatusContrato.valueOf(rs.getString("status")));
    }
}
