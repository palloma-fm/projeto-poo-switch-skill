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
import switchskillbackend.exception.NotificacaoInvalidaException;
import switchskillbackend.model.Notificacao;
import switchskillbackend.model.NotificacaoAvaliacao;
import switchskillbackend.model.NotificacaoMensagem;
import switchskillbackend.model.NotificacaoTroca;
import switchskillbackend.model.Usuario;

public class NotificacaoRepository {

    private final UsuarioRepository usuarioRepository = new UsuarioRepository();

    public boolean salvar(Notificacao notificacao) {
        if (notificacao == null) {
            return false;
        }

        String sql = "INSERT INTO notificacao (destinatario_id, tipo, mensagem, data_envio, lida) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, notificacao.getDestinatario().getId());
                stmt.setString(2, identificarTipo(notificacao));
                stmt.setString(3, notificacao.gerarMensagem());
                stmt.setTimestamp(4, Timestamp.valueOf(notificacao.getDataEnvio()));
                stmt.setBoolean(5, notificacao.isLida());

                int linhas = stmt.executeUpdate();
                if (linhas > 0) {
                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            notificacao.definirId(rs.getInt(1));
                        }
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao salvar notificação: " + e.getMessage());
        }
        return false;
    }

    public Notificacao buscarPorId(int id) {
        if (id <= 0) {
            return null;
        }

        String sql = "SELECT id, destinatario_id, tipo, data_envio, lida FROM notificacao WHERE id = ?";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return null;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return mapearNotificacao(rs);
                    }
                }
            }
        } catch (SQLException | NotificacaoInvalidaException e) {
            System.out.println("Erro ao buscar notificação por ID: " + e.getMessage());
        }
        return null;
    }

    public List<Notificacao> listarTodas() {
        List<Notificacao> notificacoes = new ArrayList<>();
        String sql = "SELECT id, destinatario_id, tipo, data_envio, lida FROM notificacao ORDER BY id ASC";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return notificacoes;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Notificacao n = mapearNotificacao(rs);
                    if (n != null) {
                        notificacoes.add(n);
                    }
                }
            }
        } catch (SQLException | NotificacaoInvalidaException e) {
            System.out.println("Erro ao listar notificações: " + e.getMessage());
        }
        return notificacoes;
    }

    public List<Notificacao> listarPorUsuario(int usuarioId) {
        List<Notificacao> notificacoes = new ArrayList<>();
        if (usuarioId <= 0) {
            return notificacoes;
        }

        String sql = "SELECT id, destinatario_id, tipo, data_envio, lida "
                   + "FROM notificacao "
                   + "WHERE destinatario_id = ? "
                   + "ORDER BY data_envio DESC, id DESC";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return notificacoes;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, usuarioId);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Notificacao n = mapearNotificacao(rs);
                        if (n != null) {
                            notificacoes.add(n);
                        }
                    }
                }
            }
        } catch (SQLException | NotificacaoInvalidaException e) {
            System.out.println("Erro ao listar notificações por usuário: " + e.getMessage());
        }
        return notificacoes;
    }

    public List<Notificacao> listarNaoLidasPorUsuario(int usuarioId) {
        List<Notificacao> notificacoes = new ArrayList<>();
        if (usuarioId <= 0) {
            return notificacoes;
        }

        String sql = "SELECT id, destinatario_id, tipo, data_envio, lida "
                   + "FROM notificacao "
                   + "WHERE destinatario_id = ? AND lida = FALSE "
                   + "ORDER BY data_envio DESC, id DESC";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return notificacoes;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, usuarioId);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Notificacao n = mapearNotificacao(rs);
                        if (n != null) {
                            notificacoes.add(n);
                        }
                    }
                }
            }
        } catch (SQLException | NotificacaoInvalidaException e) {
            System.out.println("Erro ao listar notificações não lidas: " + e.getMessage());
        }
        return notificacoes;
    }

    public boolean marcarComoLida(int id) {
        return atualizarStatusLida(id, true);
    }

    public boolean atualizarStatusLida(int id, boolean lida) {
        if (id <= 0) {
            return false;
        }

        String sql = "UPDATE notificacao SET lida = ? WHERE id = ?";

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
            System.out.println("Erro ao atualizar leitura da notificação: " + e.getMessage());
        }
        return false;
    }

    public boolean removerPorId(int id) {
        if (id <= 0) {
            return false;
        }

        String sql = "DELETE FROM notificacao WHERE id = ?";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao remover notificação: " + e.getMessage());
        }
        return false;
    }

    private String identificarTipo(Notificacao notificacao) {
        if (notificacao instanceof NotificacaoMensagem) {
            return "MENSAGEM";
        } else if (notificacao instanceof NotificacaoTroca) {
            return "TROCA";
        } else if (notificacao instanceof NotificacaoAvaliacao) {
            return "AVALIACAO";
        }
        return "TROCA";
    }

    private Notificacao mapearNotificacao(ResultSet rs) throws SQLException, NotificacaoInvalidaException {
        Usuario destinatario = usuarioRepository.buscarPorId(rs.getInt("destinatario_id"));
        if (destinatario == null) {
            return null;
        }

        int id = rs.getInt("id");
        String tipo = rs.getString("tipo");
        Timestamp ts = rs.getTimestamp("data_envio");
        LocalDateTime dataEnvio = (ts != null) ? ts.toLocalDateTime() : LocalDateTime.now();
        boolean lida = rs.getBoolean("lida");

        if ("MENSAGEM".equalsIgnoreCase(tipo)) {
            return new NotificacaoMensagem(id, destinatario, dataEnvio, lida);
        } else if ("AVALIACAO".equalsIgnoreCase(tipo)) {
            return new NotificacaoAvaliacao(id, destinatario, dataEnvio, lida);
        } else {
            return new NotificacaoTroca(id, destinatario, dataEnvio, lida);
        }
    }
}