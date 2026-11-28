package repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import exception.PersistenciaException;
import model.EmpresaContratante;

public class EmpresaRepository extends BaseRepository {

    public void salvar(EmpresaContratante empresa) {
        String sql = "INSERT INTO empresa_contratante (nome, documento, email, telefone, razao_social) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, empresa.getNome());
            ps.setString(2, empresa.getDocumento());
            ps.setString(3, empresa.getEmail());
            ps.setString(4, empresa.getTelefone());
            ps.setString(5, empresa.getRazaoSocial());
            empresa.setId(inserir(ps));
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar empresa.", e);
        }
    }

    public EmpresaContratante buscarPorId(int id) {
        try (PreparedStatement ps = con().prepareStatement("SELECT * FROM empresa_contratante WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar empresa.", e);
        }
    }

    public List<EmpresaContratante> listarTodas() {
        List<EmpresaContratante> lista = new ArrayList<>();
        try (PreparedStatement ps = con().prepareStatement("SELECT * FROM empresa_contratante ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar empresas.", e);
        }
    }

    private EmpresaContratante mapear(ResultSet rs) throws SQLException {
        return new EmpresaContratante(rs.getInt("id"), rs.getString("nome"), rs.getString("documento"),
                rs.getString("email"), rs.getString("telefone"), rs.getString("razao_social"));
    }
}
