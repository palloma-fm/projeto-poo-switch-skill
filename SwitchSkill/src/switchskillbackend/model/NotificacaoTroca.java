package switchskillbackend.model;

import java.time.LocalDateTime;
import switchskillbackend.exception.NotificacaoInvalidaException;

public class NotificacaoTroca extends Notificacao {

    public NotificacaoTroca(int id, Usuario destinatario) throws NotificacaoInvalidaException {
        super(id, destinatario);
    }

    public NotificacaoTroca(int id, Usuario destinatario, LocalDateTime dataEnvio, boolean lida) throws NotificacaoInvalidaException {
        super(id, destinatario, dataEnvio, lida);
    }

    @Override
    public String gerarMensagem() {
        return "Você recebeu uma nova solicitação de troca!";
    }
}