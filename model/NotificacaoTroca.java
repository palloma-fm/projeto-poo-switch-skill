package switchskillbackend.model;

import switchskillbackend.exception.NotificacaoInvalidaException;

public class NotificacaoTroca extends Notificacao{

    public NotificacaoTroca(int id, Usuario destinatario) throws NotificacaoInvalidaException{
        super(id, destinatario);
    }
    
    @Override
    public String gerarMensagem(){
        return "Você recebeu uma nova solicitação de troca!";
    }
}
