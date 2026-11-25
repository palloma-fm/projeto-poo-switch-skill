package switchskillbackend.service;

import java.util.ArrayList;
import java.util.List;
import switchskillbackend.exception.MensagemInvalidaException;
import switchskillbackend.model.Mensagem;
import switchskillbackend.repository.MensagemRepository;

public class MensagemService {

    private MensagemRepository mensagemRepository;

    public MensagemService(MensagemRepository mensagemRepository) {
        if (mensagemRepository == null) {
            throw new IllegalArgumentException("Repositório inválido!");
        }

        this.mensagemRepository = mensagemRepository;
    }

    public void enviarMensagem (Mensagem mensagem) throws MensagemInvalidaException{
        if (mensagem == null){
            throw new MensagemInvalidaException("Mensagem vazia!");
        }

        if(!mensagemRepository.salvar(mensagem)){
            throw new MensagemInvalidaException("Não foi possível enviar a mensagem!");
        }
    }

    public List<Mensagem> listarConversa(int idUsuario1, int idUsuario2) {
        List<Mensagem> mensagens = new ArrayList<>();
            if(idUsuario1 <= 0 || idUsuario2 <= 0|| idUsuario1 == idUsuario2){
                return mensagens;
            }

            mensagens = mensagemRepository.listarConversa(idUsuario1, idUsuario2);
            return mensagens;
    }

    public List<Mensagem> listarTodas() {
        return mensagemRepository.listarTodas();
    }

    public List<Mensagem> listarNaoLidasPorUsuario(int idUsuario) {
        if (idUsuario <= 0) {
            return new ArrayList<>();
        }

        return mensagemRepository.listarNaoLidasPorUsuario(idUsuario);
    }

    public void marcarComoLida(int idMensagem) throws MensagemInvalidaException {
        if (idMensagem <= 0) {
            throw new MensagemInvalidaException("ID inválido!");
        }

        if (!mensagemRepository.marcarComoLida(idMensagem)) {
            throw new MensagemInvalidaException("Mensagem não encontrada!");
        }
    }
}