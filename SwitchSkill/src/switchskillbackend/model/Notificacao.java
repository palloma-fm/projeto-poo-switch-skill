package switchskillbackend.model;
import java.time.LocalDateTime;
import switchskillbackend.exception.NotificacaoInvalidaException;

public abstract class Notificacao {
    private int id;
    private Usuario destinatario;
    private LocalDateTime dataEnvio;
    private boolean lida;

    public Notificacao(int id, Usuario destinatario) throws NotificacaoInvalidaException{
        if (id <= 0){
            throw new NotificacaoInvalidaException("ID Inválido!");
        }

        if (destinatario == null){
            throw new NotificacaoInvalidaException("Destinatário Vazio!");
        }

        this.id = id;
        this.destinatario = destinatario;
        this.dataEnvio = LocalDateTime.now();
        this.lida = false;
        
    }

    public int getId() {
        return id;
    }

    public Usuario getDestinatario() {
        return destinatario;
    }

    public LocalDateTime getDataEnvio() {
        return dataEnvio;
    }

    public boolean isLida() {
        return lida;
    }

    public void marcarComoLida(){
        lida = true;
    }

    public abstract String gerarMensagem();
}
