package switchskillbackend.repository;

import java.util.ArrayList;
import java.util.List;
import switchskillbackend.model.Notificacao;

public class NotificacaoRepository {

    private List<Notificacao> notificacoes = new ArrayList<>();

    public boolean salvar(Notificacao notificacao) {
        if (notificacao == null || notificacao.getDestinatario() == null) {
            return false;
        }

        if (notificacao.getDestinatario().getId() <= 0) {
            return false;
        }

        for (Notificacao n : notificacoes) {
            if (n.getId() == notificacao.getId()) {
                return false;
            }
        }

        notificacoes.add(notificacao);
        return true;
    }

    public List<Notificacao> listarPorUsuario(int idUsuario) {
        List<Notificacao> resultado = new ArrayList<>();

        if (idUsuario <= 0) {
            return resultado;
        }

        for (Notificacao notificacao : notificacoes) {
            if (notificacao.getDestinatario().getId() == idUsuario) {
                resultado.add(notificacao);
            }
        }
        return resultado;
    }

    public List<Notificacao> listarTodas(){
        return new ArrayList<>(notificacoes);
    }

    public boolean marcarComoLida(int idNotificacao) {
        if (idNotificacao <= 0) {
            return false;
        }

        for (Notificacao notificacao : notificacoes) {
            if (notificacao.getId() == idNotificacao) {
                notificacao.marcarComoLida();
                return true;
            }
        }
        return false;
    }

    public List<Notificacao> listarNaoLidasPorUsuario(int idUsuario) {
        List<Notificacao> resultado = new ArrayList<>();

        if (idUsuario <= 0) {
            return resultado;
        }

        for (Notificacao notificacao : notificacoes) {
            if (notificacao.getDestinatario().getId() == idUsuario && !notificacao.isLida()) {
                resultado.add(notificacao);
            }
        }

        return resultado;
    }
}