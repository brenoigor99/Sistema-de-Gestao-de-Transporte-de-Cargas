package repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import exception.PersistenciaException;
import factory.PrecificacaoFactory;
import model.Cotacao;
import model.StatusCotacao;

public class CotacaoRepository extends BaseRepository {

    private final SolicitacaoRepository solicitacaoRepository;

    public CotacaoRepository(SolicitacaoRepository solicitacaoRepository) {
        this.solicitacaoRepository = solicitacaoRepository;
    }

    public void salvar(Cotacao c) {
        String sql = "INSERT INTO cotacao (solicitacao_id, estrategia, data_cotacao, validade, distancia_km, "
                + "prazo_estimado_dias, valor_frete, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, c.getSolicitacao().getId());
            ps.setString(2, c.getEstrategia().getCodigo());
            ps.setString(3, c.getDataCotacao().toString());
            ps.setString(4, c.getValidade().toString());
            ps.setDouble(5, c.getDistanciaKm());
            ps.setInt(6, c.getPrazoEstimadoDias());
            ps.setString(7, c.getValorFrete().toPlainString());
            ps.setString(8, c.getStatus().name());
            c.setId(inserir(ps));
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar cotação.", e);
        }
    }

    public Cotacao buscarPorId(int id) {
        try (PreparedStatement ps = con().prepareStatement("SELECT * FROM cotacao WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar cotação.", e);
        }
    }

    public List<Cotacao> listarPendentes() {
        List<Cotacao> lista = new ArrayList<>();
        try (PreparedStatement ps = con().prepareStatement(
                "SELECT * FROM cotacao WHERE status = ? ORDER BY id")) {
            ps.setString(1, StatusCotacao.PENDENTE.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar cotações.", e);
        }
    }

    public void atualizarStatus(Cotacao c) {
        try (PreparedStatement ps = con().prepareStatement("UPDATE cotacao SET status = ? WHERE id = ?")) {
            ps.setString(1, c.getStatus().name());
            ps.setInt(2, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar cotação.", e);
        }
    }

    private Cotacao mapear(ResultSet rs) throws SQLException {
        return new Cotacao(rs.getInt("id"),
                solicitacaoRepository.buscarPorId(rs.getInt("solicitacao_id")),
                PrecificacaoFactory.criar(rs.getString("estrategia")),
                LocalDateTime.parse(rs.getString("data_cotacao")),
                LocalDate.parse(rs.getString("validade")),
                rs.getDouble("distancia_km"), rs.getInt("prazo_estimado_dias"),
                new BigDecimal(rs.getString("valor_frete")),
                StatusCotacao.valueOf(rs.getString("status")));
    }
}
