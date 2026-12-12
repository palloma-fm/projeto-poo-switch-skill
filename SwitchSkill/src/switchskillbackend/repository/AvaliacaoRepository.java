package switchskillbackend.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import switchskillbackend.Conexao;
import switchskillbackend.exception.AvaliacaoInvalidaException;
import switchskillbackend.model.Avaliacao;
import switchskillbackend.model.Troca;
import switchskillbackend.model.Usuario;

public class AvaliacaoRepository {

    private final TrocaRepository trocaRepository = new TrocaRepository();
    private final UsuarioRepository usuarioRepository = new UsuarioRepository();

    public boolean salvar(Avaliacao avaliacao) {
        if (avaliacao == null) {
            return false;
        }

        String sql = "INSERT INTO avaliacao (troca_id, avaliador_id, avaliado_id, nota, comentario) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, avaliacao.getTroca().getId());
                stmt.setInt(2, avaliacao.getAvaliador().getId());
                stmt.setInt(3, avaliacao.getAvaliado().getId());
                stmt.setDouble(4, avaliacao.getNota());
                stmt.setString(5, avaliacao.getComentario());

                int linhas = stmt.executeUpdate();
                if (linhas > 0) {
                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            avaliacao.definirId(rs.getInt(1));
                        }
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao salvar avaliação: " + e.getMessage());
        }
        return false;
    }

    public Avaliacao buscarPorId(int id) {
        if (id <= 0) {
            return null;
        }

        String sql = "SELECT id, troca_id, avaliador_id, avaliado_id, nota, comentario FROM avaliacao WHERE id = ?";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return null;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return mapearAvaliacao(rs);
                    }
                }
            }
        } catch (SQLException | AvaliacaoInvalidaException e) {
            System.out.println("Erro ao buscar avaliação por ID: " + e.getMessage());
        }
        return null;
    }

    public List<Avaliacao> listarTodas() {
        List<Avaliacao> avaliacoes = new ArrayList<>();
        String sql = "SELECT id, troca_id, avaliador_id, avaliado_id, nota, comentario FROM avaliacao ORDER BY id ASC";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return avaliacoes;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Avaliacao av = mapearAvaliacao(rs);
                    if (av != null) {
                        avaliacoes.add(av);
                    }
                }
            }
        } catch (SQLException | AvaliacaoInvalidaException e) {
            System.out.println("Erro ao listar avaliações: " + e.getMessage());
        }
        return avaliacoes;
    }

    public boolean removerPorId(int id) {
        if (id <= 0) {
            return false;
        }

        String sql = "DELETE FROM avaliacao WHERE id = ?";

        try (Connection conn = Conexao.conectar()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erro ao remover avaliação: " + e.getMessage());
        }
        return false;
    }

    private Avaliacao mapearAvaliacao(ResultSet rs) throws SQLException, AvaliacaoInvalidaException {
        Troca troca = trocaRepository.buscarTrocaPorId(rs.getInt("troca_id"));
        Usuario avaliador = usuarioRepository.buscarPorId(rs.getInt("avaliador_id"));
        Usuario avaliado = usuarioRepository.buscarPorId(rs.getInt("avaliado_id"));

        if (troca == null || avaliador == null || avaliado == null) {
            return null;
        }

        return new Avaliacao(
                rs.getInt("id"),
                avaliador,
                avaliado,
                troca,
                rs.getDouble("nota"),
                rs.getString("comentario")
        );
    }
}