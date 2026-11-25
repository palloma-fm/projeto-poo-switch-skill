package switchskillbackend.service;

import java.util.ArrayList;
import java.util.List;

import switchskillbackend.model.Notificacao;
import switchskillbackend.repository.NotificacaoRepository;
import switchskillbackend.exception.NotificacaoInvalidaException;

public class NotificacaoService {

    private NotificacaoRepository notificacaoRepository;

    public NotificacaoService(NotificacaoRepository notificacaoRepository) {
        this.notificacaoRepository = notificacaoRepository;
    }

    public void cadastrarNotificacao(Notificacao notificacao) throws NotificacaoInvalidaException {
        if (notificacao == null){
            throw new NotificacaoInvalidaException("Notificação inválida!");
        }

        if(!notificacaoRepository.salvar(notificacao)){
            throw new NotificacaoInvalidaException("Não foi possível cadastrar a notificação!");
        }
    }

    public List<Notificacao> listarPorUsuario(int idUsuario) {
        List<Notificacao> notificacoes = new ArrayList<>();
        if (idUsuario <= 0){
            return notificacoes;
        }

        notificacoes = notificacaoRepository.listarPorUsuario(idUsuario);
        return notificacoes;
    }

    public List<Notificacao> listarTodas() {
        return notificacaoRepository.listarTodas();
    }

    public void marcarComoLida(int idNotificacao) throws NotificacaoInvalidaException {
        if(idNotificacao  <= 0){
            throw new NotificacaoInvalidaException("ID inválido!");
        }

        if(!notificacaoRepository.marcarComoLida(idNotificacao)){
            throw new NotificacaoInvalidaException("Notificação não foi encontrada!");
        }
    }

    public List<Notificacao> listarNaoLidasPorUsuario(int idUsuario) {
        List<Notificacao> resultado = new ArrayList<>();

        if (idUsuario <= 0) {
            return resultado;
        }

        return notificacaoRepository.listarNaoLidasPorUsuario(idUsuario);
    }
}