package switchskillbackend.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import switchskillbackend.Conexao;
import switchskillbackend.exception.HabilidadeInvalidaException;
import switchskillbackend.model.Habilidade;

public class HabilidadeRepository {

    public boolean salvar(Habilidade habilidade) {
        if (habilidade == null) {
            return false;
        }

        String sql = "INSERT INTO habilidade (nome, categoria, nivel) VALUES (?, ?, ?)";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, habilidade.getNome());
                stmt.setString(2, habilidade.getCategoria());
                stmt.setString(3, habilidade.getNivel());

                int linhas = stmt.executeUpdate();
                if (linhas > 0) {
                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            habilidade.definirId(rs.getInt(1));
                        }
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao salvar habilidade: " + e.getMessage());
        }
        return false;
    }

    public Habilidade buscarPorId(int id) {
        if (id <= 0) {
            return null;
        }

        String sql = "SELECT id, nome, categoria, nivel FROM habilidade WHERE id = ?";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return null;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return mapearHabilidade(rs);
                    }
                }
            }
        } catch (SQLException | HabilidadeInvalidaException e) {
            System.out.println("Erro ao buscar habilidade por ID: " + e.getMessage());
        }
        return null;
    }

    public List<Habilidade> listarTodos() {
        List<Habilidade> habilidades = new ArrayList<>();
        String sql = "SELECT id, nome, categoria, nivel FROM habilidade ORDER BY id ASC";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return habilidades;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    habilidades.add(mapearHabilidade(rs));
                }
            }
        } catch (SQLException | HabilidadeInvalidaException e) {
            System.out.println("Erro ao listar habilidades: " + e.getMessage());
        }
        return habilidades;
    }

    public boolean removerPorId(int id) {
        if (id <= 0) {
            return false;
        }

        String sql = "DELETE FROM habilidade WHERE id = ?";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao remover habilidade: " + e.getMessage());
        }
        return false;
    }

    public boolean atualizar(Habilidade habilidade) {
        if (habilidade == null || habilidade.getId() <= 0) {
            return false;
        }

        String sql = "UPDATE habilidade SET nome = ?, categoria = ?, nivel = ? WHERE id = ?";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, habilidade.getNome());
                stmt.setString(2, habilidade.getCategoria());
                stmt.setString(3, habilidade.getNivel());
                stmt.setInt(4, habilidade.getId());

                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar habilidade: " + e.getMessage());
        }
        return false;
    }

    private Habilidade mapearHabilidade(ResultSet rs) throws SQLException, HabilidadeInvalidaException {
        return new Habilidade(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("categoria"),
                rs.getString("nivel")
        );
    }
}