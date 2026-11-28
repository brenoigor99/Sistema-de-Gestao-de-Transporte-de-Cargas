package repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;

import exception.PersistenciaException;
import model.Carga;
import model.SolicitacaoTransporte;
import model.StatusSolicitacao;
import model.TipoCarga;

public class SolicitacaoRepository extends BaseRepository {

    private final EmpresaRepository empresaRepository;

    public SolicitacaoRepository(EmpresaRepository empresaRepository) {
        this.empresaRepository = empresaRepository;
    }

    public void salvar(SolicitacaoTransporte s) {
        String sql = "INSERT INTO solicitacao_transporte (empresa_id, origem, destino, carga_descricao, "
                + "carga_tipo, carga_peso_kg, carga_volume_m3, data_solicitacao, data_coleta_desejada, "
                + "prazo_entrega, observacoes, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, s.getSolicitante().getId());
            ps.setString(2, s.getOrigem());
            ps.setString(3, s.getDestino());
            ps.setString(4, s.getCarga().getDescricao());
            ps.setString(5, s.getCarga().getTipo().name());
            ps.setDouble(6, s.getCarga().getPesoKg());
            ps.setDouble(7, s.getCarga().getVolumeM3());
            ps.setString(8, s.getDataSolicitacao().toString());
            ps.setString(9, s.getDataColetaDesejada().toString());
            ps.setString(10, s.getPrazoEntrega().toString());
            ps.setString(11, s.getObservacoes());
            ps.setString(12, s.getStatus().name());
            s.setId(inserir(ps));
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar solicitação.", e);
        }
    }

    public SolicitacaoTransporte buscarPorId(int id) {
        try (PreparedStatement ps = con().prepareStatement("SELECT * FROM solicitacao_transporte WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Carga carga = new Carga(rs.getString("carga_descricao"),
                        TipoCarga.valueOf(rs.getString("carga_tipo")),
                        rs.getDouble("carga_peso_kg"), rs.getDouble("carga_volume_m3"));
                return new SolicitacaoTransporte(rs.getInt("id"),
                        empresaRepository.buscarPorId(rs.getInt("empresa_id")),
                        rs.getString("origem"), rs.getString("destino"), carga,
                        LocalDateTime.parse(rs.getString("data_solicitacao")),
                        LocalDate.parse(rs.getString("data_coleta_desejada")),
                        LocalDate.parse(rs.getString("prazo_entrega")),
                        rs.getString("observacoes"), StatusSolicitacao.valueOf(rs.getString("status")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar solicitação.", e);
        }
    }

    public void atualizarStatus(SolicitacaoTransporte s) {
        try (PreparedStatement ps = con().prepareStatement(
                "UPDATE solicitacao_transporte SET status = ? WHERE id = ?")) {
            ps.setString(1, s.getStatus().name());
            ps.setInt(2, s.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar solicitação.", e);
        }
    }
}
