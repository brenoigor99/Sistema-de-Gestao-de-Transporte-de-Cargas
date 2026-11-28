package repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import exception.PersistenciaException;
import factory.VeiculoFactory;
import model.StatusVeiculo;
import model.Veiculo;

public class VeiculoRepository extends BaseRepository {

    public void salvar(Veiculo v) {
        String sql = "INSERT INTO veiculo (tipo, placa, modelo, capacidade_kg, capacidade_m3, "
                + "caracteristica, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, v.getTipo());
            ps.setString(2, v.getPlaca());
            ps.setString(3, v.getModelo());
            ps.setDouble(4, v.getCapacidadeKg());
            ps.setDouble(5, v.getCapacidadeM3());
            ps.setString(6, v.getCaracteristica());
            ps.setString(7, v.getStatus().name());
            v.setId(inserir(ps));
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar veículo.", e);
        }
    }

    /** Reconstrói cada veículo pela VeiculoFactory, de acordo com a coluna "tipo". */
    public List<Veiculo> listarTodos() {
        List<Veiculo> lista = new ArrayList<>();
        try (PreparedStatement ps = con().prepareStatement("SELECT * FROM veiculo ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(VeiculoFactory.criar(rs.getString("tipo"), rs.getInt("id"), rs.getString("placa"),
                        rs.getString("modelo"), rs.getDouble("capacidade_kg"), rs.getDouble("capacidade_m3"),
                        StatusVeiculo.valueOf(rs.getString("status")), rs.getString("caracteristica")));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar veículos.", e);
        }
    }

    public void atualizarStatus(Veiculo v) {
        try (PreparedStatement ps = con().prepareStatement("UPDATE veiculo SET status = ? WHERE id = ?")) {
            ps.setString(1, v.getStatus().name());
            ps.setInt(2, v.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar veículo.", e);
        }
    }
}
