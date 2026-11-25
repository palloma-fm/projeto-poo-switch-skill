package switchskillbackend.model;

import switchskillbackend.exception.NotificacaoInvalidaException;

public class NotificacaoAvaliacao extends Notificacao{

    public NotificacaoAvaliacao(int id, Usuario destinatario) throws NotificacaoInvalidaException{
        super(id, destinatario);
    }

    @Override
    public String gerarMensagem(){
        return "Você recebeu uma nova avaliação!";
    }
}
