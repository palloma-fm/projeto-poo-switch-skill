package switchskillbackend.model;

import switchskillbackend.exception.NotificacaoInvalidaException;

public class NotificacaoMensagem extends Notificacao{

    public NotificacaoMensagem(int id, Usuario destinatario) throws NotificacaoInvalidaException{
        super(id, destinatario);
    }
    @Override
    public String gerarMensagem(){
        return "Você recebeu uma Mensagem!";
    }

}
