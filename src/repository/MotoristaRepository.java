package repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import exception.PersistenciaException;
import model.CategoriaCnh;
import model.Motorista;

public class MotoristaRepository extends BaseRepository {

    public void salvar(Motorista m) {
        String sql = "INSERT INTO motorista (nome, documento, email, telefone, cnh, categoria_cnh, "
                + "validade_cnh, disponivel) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getNome());
            ps.setString(2, m.getDocumento());
            ps.setString(3, m.getEmail());
            ps.setString(4, m.getTelefone());
            ps.setString(5, m.getCnh());
            ps.setString(6, m.getCategoriaCnh().name());
            ps.setString(7, m.getValidadeCnh().toString());
            ps.setInt(8, m.estaDisponivel() ? 1 : 0);
            m.setId(inserir(ps));
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar motorista.", e);
        }
    }

    public List<Motorista> listarTodos() {
        List<Motorista> lista = new ArrayList<>();
        try (PreparedStatement ps = con().prepareStatement("SELECT * FROM motorista ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Motorista(rs.getInt("id"), rs.getString("nome"), rs.getString("documento"),
                        rs.getString("email"), rs.getString("telefone"), rs.getString("cnh"),
                        CategoriaCnh.valueOf(rs.getString("categoria_cnh")),
                        LocalDate.parse(rs.getString("validade_cnh")), rs.getInt("disponivel") == 1));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar motoristas.", e);
        }
    }

    public void atualizarDisponibilidade(Motorista m) {
        try (PreparedStatement ps = con().prepareStatement("UPDATE motorista SET disponivel = ? WHERE id = ?")) {
            ps.setInt(1, m.estaDisponivel() ? 1 : 0);
            ps.setInt(2, m.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar motorista.", e);
        }
    }
}
