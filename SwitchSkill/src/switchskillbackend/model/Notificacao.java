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

    // Construtor usado pelo repositório ao carregar registros do banco de dados
    public Notificacao(int id, Usuario destinatario, LocalDateTime dataEnvio, boolean lida) throws NotificacaoInvalidaException {
        this(id, destinatario);
        this.dataEnvio = (dataEnvio != null) ? dataEnvio : LocalDateTime.now();
        this.lida = lida;
    }

    public int getId() {
        return id;
    }

    public void definirId(int id) {
        if (id > 0 && this.id <= 0) {
            this.id = id;
        }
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