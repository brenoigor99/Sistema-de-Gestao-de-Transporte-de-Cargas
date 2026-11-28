package repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import exception.PersistenciaException;
import model.Alocacao;
import model.OrdemTransporte;
import model.Rota;
import model.StatusOrdemTransporte;

public class OrdemTransporteRepository extends BaseRepository {

    private final ContratoRepository contratoRepository;

    public OrdemTransporteRepository(ContratoRepository contratoRepository) {
        this.contratoRepository = contratoRepository;
    }

    public void salvar(OrdemTransporte o) {
        String sql = "INSERT INTO ordem_transporte (numero, contrato_id, data_planejada, previsao_chegada, "
                + "rota_origem, rota_destino, rota_distancia_km, rota_tempo_horas, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, o.getNumero());
            ps.setInt(2, o.getContrato().getId());
            ps.setString(3, o.getDataPlanejada().toString());
            ps.setString(4, o.getPrevisaoChegada().toString());
            ps.setString(5, o.getRota().getOrigem());
            ps.setString(6, o.getRota().getDestino());
            ps.setDouble(7, o.getRota().getDistanciaKm());
            ps.setDouble(8, o.getRota().getTempoEstimadoHoras());
            ps.setString(9, o.getStatus().name());
            o.setId(inserir(ps));
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar ordem de transporte.", e);
        }
    }

    /** Ordens planejadas, aguardando alocação de recursos (não possuem alocação gravada). */
    public List<OrdemTransporte> listarPlanejadas() {
        List<OrdemTransporte> lista = new ArrayList<>();
        try (PreparedStatement ps = con().prepareStatement(
                "SELECT * FROM ordem_transporte WHERE status = ? ORDER BY id")) {
            ps.setString(1, StatusOrdemTransporte.PLANEJADA.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Rota rota = new Rota(rs.getString("rota_origem"), rs.getString("rota_destino"),
                            rs.getDouble("rota_distancia_km"), rs.getDouble("rota_tempo_horas"));
                    lista.add(new OrdemTransporte(rs.getInt("id"), rs.getString("numero"),
                            contratoRepository.buscarPorId(rs.getInt("contrato_id")),
                            LocalDate.parse(rs.getString("data_planejada")),
                            LocalDateTime.parse(rs.getString("previsao_chegada")), rota,
                            StatusOrdemTransporte.valueOf(rs.getString("status"))));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar ordens de transporte.", e);
        }
    }

    /** Atualiza o status da ordem e grava a alocação (se houver). */
    public void atualizar(OrdemTransporte o) {
        try (PreparedStatement ps = con().prepareStatement(
                "UPDATE ordem_transporte SET status = ? WHERE id = ?")) {
            ps.setString(1, o.getStatus().name());
            ps.setInt(2, o.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar ordem de transporte.", e);
        }
        Alocacao a = o.getAlocacao();
        if (a != null) {
            salvarAlocacao(o.getId(), a);
        }
    }

    private void salvarAlocacao(int ordemId, Alocacao a) {
        String sql = "INSERT OR REPLACE INTO alocacao (ordem_id, veiculo_id, motorista_id, data_alocacao, ativa) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setInt(1, ordemId);
            ps.setInt(2, a.getVeiculo().getId());
            ps.setInt(3, a.getMotorista().getId());
            ps.setString(4, a.getDataAlocacao().toString());
            ps.setInt(5, a.isAtiva() ? 1 : 0);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar alocação.", e);
        }
    }
}
