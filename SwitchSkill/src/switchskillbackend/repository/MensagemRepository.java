package switchskillbackend.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import switchskillbackend.Conexao;
import switchskillbackend.exception.MensagemInvalidaException;
import switchskillbackend.model.Mensagem;
import switchskillbackend.model.Usuario;

public class MensagemRepository {

    private final UsuarioRepository usuarioRepository = new UsuarioRepository();

    public boolean salvar(Mensagem mensagem) {
        if (mensagem == null) {
            return false;
        }

        String sql = "INSERT INTO mensagem (remetente_id, destinatario_id, conteudo, data_envio, lida) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, mensagem.getRemetente().getId());
                stmt.setInt(2, mensagem.getDestinatario().getId());
                stmt.setString(3, mensagem.getConteudo());
                stmt.setTimestamp(4, Timestamp.valueOf(mensagem.getDataEnvio()));
                stmt.setBoolean(5, mensagem.isLida());

                int linhas = stmt.executeUpdate();
                if (linhas > 0) {
                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            mensagem.definirId(rs.getInt(1));
                        }
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao salvar mensagem: " + e.getMessage());
        }
        return false;
    }

    public Mensagem buscarPorId(int id) {
        if (id <= 0) {
            return null;
        }

        String sql = "SELECT id, remetente_id, destinatario_id, conteudo, data_envio, lida FROM mensagem WHERE id = ?";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return null;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return mapearMensagem(rs);
                    }
                }
            }
        } catch (SQLException | MensagemInvalidaException e) {
            System.out.println("Erro ao buscar mensagem por ID: " + e.getMessage());
        }
        return null;
    }

    public List<Mensagem> listarTodas() {
        List<Mensagem> mensagens = new ArrayList<>();
        String sql = "SELECT id, remetente_id, destinatario_id, conteudo, data_envio, lida FROM mensagem ORDER BY id ASC";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return mensagens;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Mensagem m = mapearMensagem(rs);
                    if (m != null) {
                        mensagens.add(m);
                    }
                }
            }
        } catch (SQLException | MensagemInvalidaException e) {
            System.out.println("Erro ao listar mensagens: " + e.getMessage());
        }
        return mensagens;
    }

    public List<Mensagem> listarConversa(int usuario1Id, int usuario2Id) {
        List<Mensagem> mensagens = new ArrayList<>();
        if (usuario1Id <= 0 || usuario2Id <= 0) {
            return mensagens;
        }

        String sql = "SELECT id, remetente_id, destinatario_id, conteudo, data_envio, lida "
                   + "FROM mensagem "
                   + "WHERE (remetente_id = ? AND destinatario_id = ?) "
                   + "   OR (remetente_id = ? AND destinatario_id = ?) "
                   + "ORDER BY data_envio ASC, id ASC";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return mensagens;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, usuario1Id);
                stmt.setInt(2, usuario2Id);
                stmt.setInt(3, usuario2Id);
                stmt.setInt(4, usuario1Id);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Mensagem m = mapearMensagem(rs);
                        if (m != null) {
                            mensagens.add(m);
                        }
                    }
                }
            }
        } catch (SQLException | MensagemInvalidaException e) {
            System.out.println("Erro ao listar conversa: " + e.getMessage());
        }
        return mensagens;
    }

    public List<Mensagem> listarNaoLidasPorUsuario(int usuarioId) {
        List<Mensagem> mensagens = new ArrayList<>();
        if (usuarioId <= 0) {
            return mensagens;
        }

        String sql = "SELECT id, remetente_id, destinatario_id, conteudo, data_envio, lida "
                   + "FROM mensagem "
                   + "WHERE destinatario_id = ? AND lida = FALSE "
                   + "ORDER BY data_envio ASC, id ASC";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return mensagens;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, usuarioId);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Mensagem m = mapearMensagem(rs);
                        if (m != null) {
                            mensagens.add(m);
                        }
                    }
                }
            }
        } catch (SQLException | MensagemInvalidaException e) {
            System.out.println("Erro ao listar mensagens não lidas: " + e.getMessage());
        }
        return mensagens;
    }

    public boolean marcarComoLida(int id) {
        return atualizarStatusLida(id, true);
    }

    public boolean atualizarStatusLida(int id, boolean lida) {
        if (id <= 0) {
            return false;
        }

        String sql = "UPDATE mensagem SET lida = ? WHERE id = ?";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setBoolean(1, lida);
                stmt.setInt(2, id);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar leitura da mensagem: " + e.getMessage());
        }
        return false;
    }

    public boolean removerPorId(int id) {
        if (id <= 0) {
            return false;
        }

        String sql = "DELETE FROM mensagem WHERE id = ?";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao remover mensagem: " + e.getMessage());
        }
        return false;
    }

    private Mensagem mapearMensagem(ResultSet rs) throws SQLException, MensagemInvalidaException {
        Usuario remetente = usuarioRepository.buscarPorId(rs.getInt("remetente_id"));
        Usuario destinatario = usuarioRepository.buscarPorId(rs.getInt("destinatario_id"));

        if (remetente == null || destinatario == null) {
            return null;
        }

        Timestamp ts = rs.getTimestamp("data_envio");
        LocalDateTime dataEnvio = (ts != null) ? ts.toLocalDateTime() : LocalDateTime.now();

        return new Mensagem(
                rs.getInt("id"),
                remetente,
                destinatario,
                rs.getString("conteudo"),
                dataEnvio,
                rs.getBoolean("lida")
        );
    }
}