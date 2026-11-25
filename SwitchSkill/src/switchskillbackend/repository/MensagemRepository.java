package switchskillbackend.repository;

import java.util.ArrayList;
import java.util.List;
import switchskillbackend.model.Mensagem;

public class MensagemRepository {

    private List<Mensagem> mensagens = new ArrayList<>();

    public boolean salvar(Mensagem mensagem) {
        if (mensagem == null) {
            return false;
        }

        if (mensagem.getRemetente() == null || mensagem.getDestinatario() == null
                || mensagem.getConteudo() == null || mensagem.getConteudo().isBlank()) {
            return false;
        }

        if (mensagem.getRemetente().getId() == mensagem.getDestinatario().getId()) {
            return false;
        }

        for (Mensagem m : mensagens) {
            if (m.getId() == mensagem.getId()) {
                return false;
            }
        }

        mensagens.add(mensagem);
        return true;
    }

    public List<Mensagem> listarConversa(int idUsuario1, int idUsuario2) {
        List<Mensagem> resultado = new ArrayList<>();

        if (idUsuario1 <= 0 || idUsuario2 <= 0) {
            return resultado;
        }

        for (Mensagem mensagem : mensagens) {
            int remetente = mensagem.getRemetente().getId();
            int destinatario = mensagem.getDestinatario().getId();

            if ((remetente == idUsuario1 && destinatario == idUsuario2) || (remetente == idUsuario2 && destinatario == idUsuario1)) {
                resultado.add(mensagem);
            }
        }
        return resultado;
    }

    public List<Mensagem> listarTodas(){
        return new ArrayList<>(mensagens);
    }

    public List<Mensagem> listarNaoLidasPorUsuario(int idUsuario) {
        List<Mensagem> resultado = new ArrayList<>();

        if (idUsuario <= 0) {
            return resultado;
        }

        for (Mensagem mensagem : mensagens) {
            if (mensagem.getDestinatario().getId() == idUsuario && !mensagem.isLida()) {
                resultado.add(mensagem);
            }
        }

        return resultado;
    }

    public boolean marcarComoLida(int idMensagem) {
        if (idMensagem <= 0) {
            return false;
        }

        for (Mensagem mensagem : mensagens) {
            if (mensagem.getId() == idMensagem) {
                mensagem.marcarComoLida();
                return true;
            }
        }

        return false;
    }
}