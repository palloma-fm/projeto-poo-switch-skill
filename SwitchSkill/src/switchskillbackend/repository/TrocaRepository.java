package switchskillbackend.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import switchskillbackend.Conexao;
import switchskillbackend.exception.SolicitacaoInvalidaException;
import switchskillbackend.exception.TrocaInvalidaException;
import switchskillbackend.model.Habilidade;
import switchskillbackend.model.SolicitacaoTroca;
import switchskillbackend.model.Troca;
import switchskillbackend.model.Usuario;

public class TrocaRepository {

    private final UsuarioRepository usuarioRepository = new UsuarioRepository();
    private final HabilidadeRepository habilidadeRepository = new HabilidadeRepository();

    public boolean salvarSolicitacao(SolicitacaoTroca solicitacao) {
        if (solicitacao == null) {
            return false;
        }

        String sql = "INSERT INTO solicitacao_troca "
                   + "(solicitante_id, destinatario_id, habilidade_oferecida_id, habilidade_desejada_id, status) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, solicitacao.getSolicitante().getId());
                stmt.setInt(2, solicitacao.getDestinatario().getId());
                stmt.setInt(3, solicitacao.getHabilidadeOferecida().getId());
                stmt.setInt(4, solicitacao.getHabilidadeDesejada().getId());
                stmt.setString(5, solicitacao.getStatus());

                int linhas = stmt.executeUpdate();
                if (linhas > 0) {
                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            solicitacao.definirId(rs.getInt(1));
                        }
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao salvar solicitação de troca: " + e.getMessage());
        }
        return false;
    }

    public SolicitacaoTroca buscarSolicitacaoPorId(int id) {
        if (id <= 0) {
            return null;
        }

        String sql = "SELECT id, solicitante_id, destinatario_id, habilidade_oferecida_id, habilidade_desejada_id, status "
                   + "FROM solicitacao_troca WHERE id = ?";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return null;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return mapearSolicitacao(rs);
                    }
                }
            }
        } catch (SQLException | SolicitacaoInvalidaException e) {
            System.out.println("Erro ao buscar solicitação por ID: " + e.getMessage());
        }
        return null;
    }

    public List<SolicitacaoTroca> listarSolicitacoes() {
        List<SolicitacaoTroca> lista = new ArrayList<>();
        String sql = "SELECT id, solicitante_id, destinatario_id, habilidade_oferecida_id, habilidade_desejada_id, status "
                   + "FROM solicitacao_troca ORDER BY id ASC";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return lista;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    SolicitacaoTroca s = mapearSolicitacao(rs);
                    if (s != null) {
                        lista.add(s);
                    }
                }
            }
        } catch (SQLException | SolicitacaoInvalidaException e) {
            System.out.println("Erro ao listar solicitações: " + e.getMessage());
        }
        return lista;
    }

    public boolean atualizarSolicitacao(SolicitacaoTroca solicitacao) {
        if (solicitacao == null || solicitacao.getId() <= 0) {
            return false;
        }

        String sql = "UPDATE solicitacao_troca SET status = ? WHERE id = ?";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, solicitacao.getStatus());
                stmt.setInt(2, solicitacao.getId());
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar solicitação: " + e.getMessage());
        }
        return false;
    }

    public boolean salvarTroca(Troca troca) {
        if (troca == null) {
            return false;
        }

        String sql = "INSERT INTO troca (solicitacao_id, status) VALUES (?, ?)";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, troca.getSolicitacao().getId());
                stmt.setString(2, troca.getStatus());

                int linhas = stmt.executeUpdate();
                if (linhas > 0) {
                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            troca.definirId(rs.getInt(1));
                        }
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao salvar troca: " + e.getMessage());
        }
        return false;
    }

    public Troca buscarTrocaPorId(int id) {
        if (id <= 0) {
            return null;
        }

        String sql = "SELECT id, solicitacao_id, status FROM troca WHERE id = ?";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return null;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return mapearTroca(rs);
                    }
                }
            }
        } catch (SQLException | TrocaInvalidaException e) {
            System.out.println("Erro ao buscar troca por ID: " + e.getMessage());
        }
        return null;
    }

    public List<Troca> listarTrocas() {
        List<Troca> lista = new ArrayList<>();
        String sql = "SELECT id, solicitacao_id, status FROM troca ORDER BY id ASC";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return lista;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Troca t = mapearTroca(rs);
                    if (t != null) {
                        lista.add(t);
                    }
                }
            }
        } catch (SQLException | TrocaInvalidaException e) {
            System.out.println("Erro ao listar trocas: " + e.getMessage());
        }
        return lista;
    }

    public List<Troca> listarTrocasPorUsuario(int usuarioId) {
        List<Troca> lista = new ArrayList<>();
        if (usuarioId <= 0) {
            return lista;
        }

        String sql = "SELECT t.id, t.solicitacao_id, t.status "
                   + "FROM troca t "
                   + "INNER JOIN solicitacao_troca s ON t.solicitacao_id = s.id "
                   + "WHERE s.solicitante_id = ? OR s.destinatario_id = ? "
                   + "ORDER BY t.id ASC";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return lista;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, usuarioId);
                stmt.setInt(2, usuarioId);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Troca t = mapearTroca(rs);
                        if (t != null) {
                            lista.add(t);
                        }
                    }
                }
            }
        } catch (SQLException | TrocaInvalidaException e) {
            System.out.println("Erro ao listar trocas por usuário: " + e.getMessage());
        }
        return lista;
    } 

    public boolean atualizarTroca(Troca troca) {
        if (troca == null || troca.getId() <= 0) {
            return false;
        }

        String sql = "UPDATE troca SET status = ? WHERE id = ?";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, troca.getStatus());
                stmt.setInt(2, troca.getId());
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao atualizar troca: " + e.getMessage());
        }
        return false;
    }

    private SolicitacaoTroca mapearSolicitacao(ResultSet rs) throws SQLException, SolicitacaoInvalidaException {
        Usuario solicitante = usuarioRepository.buscarPorId(rs.getInt("solicitante_id"));
        Usuario destinatario = usuarioRepository.buscarPorId(rs.getInt("destinatario_id"));
        Habilidade habOferecida = habilidadeRepository.buscarPorId(rs.getInt("habilidade_oferecida_id"));
        Habilidade habDesejada = habilidadeRepository.buscarPorId(rs.getInt("habilidade_desejada_id"));

        if (solicitante == null || destinatario == null || habOferecida == null || habDesejada == null) {
            return null;
        }

        return new SolicitacaoTroca(
                rs.getInt("id"),
                solicitante,
                destinatario,
                habOferecida,
                habDesejada,
                rs.getString("status")
        );
    }

    private Troca mapearTroca(ResultSet rs) throws SQLException, TrocaInvalidaException {
        SolicitacaoTroca solicitacao = buscarSolicitacaoPorId(rs.getInt("solicitacao_id"));
        if (solicitacao == null) {
            return null;
        }
        return new Troca(rs.getInt("id"), solicitacao, rs.getString("status"));
    }
}