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
import switchskillbackend.exception.UsuarioInvalidoException;
import switchskillbackend.model.Habilidade;
import switchskillbackend.model.Usuario;

public class UsuarioRepository {

    public boolean salvar(Usuario usuario) {
        if (usuario == null) {
            return false;
        }

        String sql = "INSERT INTO usuario (nome, email, senha, descricao) VALUES (?, ?, ?, ?)";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, usuario.getNome());
                stmt.setString(2, usuario.getEmail());
                stmt.setString(3, usuario.getSenha());
                stmt.setString(4, usuario.getDescricao());

                int linhas = stmt.executeUpdate();
                if (linhas > 0) {
                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            usuario.definirId(rs.getInt(1));
                        }
                    }
                    sincronizarHabilidades(conn, usuario);
                    return true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao salvar usuário: " + e.getMessage());
        }
        return false;
    }

    public boolean vincularHabilidade(int idUsuario, int idHabilidade, String tipo) {
        if (idUsuario <= 0 || idHabilidade <= 0 || tipo == null) {
            return false;
        }

        String sql = "INSERT IGNORE INTO usuario_habilidade (usuario_id, habilidade_id, tipo) VALUES (?, ?, ?)";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, idUsuario);
                stmt.setInt(2, idHabilidade);
                stmt.setString(3, tipo.trim().toUpperCase());
                stmt.executeUpdate();
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao vincular habilidade ao usuário: " + e.getMessage());
        }
        return false;
    }

    public Usuario buscarPorId(int id) {
        if (id <= 0) {
            return null;
        }

        String sql = "SELECT id, nome, email, senha, descricao FROM usuario WHERE id = ?";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return null;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        Usuario usuario = mapearUsuario(rs);
                        carregarHabilidadesUsuario(conn, usuario);
                        return usuario;
                    }
                }
            }
        } catch (SQLException | UsuarioInvalidoException e) {
            System.out.println("Erro ao buscar usuário por ID: " + e.getMessage());
        }
        return null;
    }

    public Usuario buscarPorEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }

        String sql = "SELECT id, nome, email, senha, descricao FROM usuario WHERE LOWER(email) = LOWER(?)";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return null;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, email.trim());
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        Usuario usuario = mapearUsuario(rs);
                        carregarHabilidadesUsuario(conn, usuario);
                        return usuario;
                    }
                }
            }
        } catch (SQLException | UsuarioInvalidoException e) {
            System.out.println("Erro ao buscar usuário por e-mail: " + e.getMessage());
        }
        return null;
    }

    public List<Usuario> listarTodos() {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT id, nome, email, senha, descricao FROM usuario ORDER BY id ASC";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return usuarios;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Usuario usuario = mapearUsuario(rs);
                    carregarHabilidadesUsuario(conn, usuario);
                    usuarios.add(usuario);
                }
            }
        } catch (SQLException | UsuarioInvalidoException e) {
            System.out.println("Erro ao listar usuários: " + e.getMessage());
        }
        return usuarios;
    }

    public boolean removerPorId(int id) {
        if (id <= 0) {
            return false;
        }

        String sql = "DELETE FROM usuario WHERE id = ?";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao remover usuário: " + e.getMessage());
        }
        return false;
    }

    public boolean atualizar(Usuario usuario) {
        if (usuario == null || usuario.getId() <= 0) {
            return false;
        }

        String sql = "UPDATE usuario SET nome = ?, email = ?, senha = ?, descricao = ? WHERE id = ?";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, usuario.getNome());
                stmt.setString(2, usuario.getEmail());
                stmt.setString(3, usuario.getSenha());
                stmt.setString(4, usuario.getDescricao());
                stmt.setInt(5, usuario.getId());

                int linhas = stmt.executeUpdate();
                if (linhas > 0) {
                    sincronizarHabilidades(conn, usuario);
                    return true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar usuário: " + e.getMessage());
        }
        return false;
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException, UsuarioInvalidoException {
        return new Usuario(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("email"),
                rs.getString("senha"),
                rs.getString("descricao")
        );
    }

    private void carregarHabilidadesUsuario(Connection conn, Usuario usuario) {
        String sql = "SELECT h.id, h.nome, h.categoria, h.nivel, uh.tipo "
                   + "FROM usuario_habilidade uh "
                   + "INNER JOIN habilidade h ON uh.habilidade_id = h.id "
                   + "WHERE uh.usuario_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, usuario.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Habilidade h = new Habilidade(
                            rs.getInt("id"),
                            rs.getString("nome"),
                            rs.getString("categoria"),
                            rs.getString("nivel")
                    );
                    String tipo = rs.getString("tipo");
                    if ("OFERECE".equalsIgnoreCase(tipo)) {
                        usuario.adicionarHabilidadeOferecida(h);
                    } else if ("DESEJA_APRENDER".equalsIgnoreCase(tipo)) {
                        usuario.adicionarHabilidadeDesejada(h);
                    }
                }
            }
        } catch (SQLException | HabilidadeInvalidaException e) {
            System.out.println("Erro ao carregar habilidades do usuário: " + e.getMessage());
        }
    }

    private void sincronizarHabilidades(Connection conn, Usuario usuario) throws SQLException {
        String deleteSql = "DELETE FROM usuario_habilidade WHERE usuario_id = ?";
        try (PreparedStatement delStmt = conn.prepareStatement(deleteSql)) {
            delStmt.setInt(1, usuario.getId());
            delStmt.executeUpdate();
        }

        String insertSql = "INSERT INTO usuario_habilidade (usuario_id, habilidade_id, tipo) VALUES (?, ?, ?)";
        try (PreparedStatement insStmt = conn.prepareStatement(insertSql)) {
            for (Habilidade h : usuario.getHabilidadesOferecidas()) {
                if (h.getId() > 0) {
                    insStmt.setInt(1, usuario.getId());
                    insStmt.setInt(2, h.getId());
                    insStmt.setString(3, "OFERECE");
                    insStmt.addBatch();
                }
            }
            for (Habilidade h : usuario.getHabilidadesDesejadas()) {
                if (h.getId() > 0) {
                    insStmt.setInt(1, usuario.getId());
                    insStmt.setInt(2, h.getId());
                    insStmt.setString(3, "DESEJA_APRENDER");
                    insStmt.addBatch();
                }
            }
            insStmt.executeBatch();
        }
    }
}