package switchskillbackend.model;
import java.time.LocalDateTime;
import switchskillbackend.exception.MensagemInvalidaException;

public class Mensagem {
    private int id;
    private Usuario remetente;
    private Usuario destinatario;
    private String conteudo;
    private LocalDateTime dataEnvio;
    private boolean lida;

    public Mensagem(int id, Usuario remetente, Usuario destinatario, String conteudo) throws MensagemInvalidaException {
        if (id <= 0){
            throw new MensagemInvalidaException("ID inválido!");
        }
        
        if (remetente == null || destinatario == null){
            throw new MensagemInvalidaException("Remetente ou Destinatário nulos!");
        }else if(remetente.getId() == destinatario.getId()){
            throw new MensagemInvalidaException("Usuário não pode enviar mensagem para si mesmo!");
        }

        if (conteudo == null || conteudo.isBlank()){
            throw new MensagemInvalidaException("Conteúdo da mensagem não pode ser vazio!");
        }

        this.id = id;
        this.remetente = remetente;
        this.destinatario = destinatario;
        this.conteudo = conteudo;
        this.dataEnvio = LocalDateTime.now();
        this.lida = false;
    }

    // Construtor usado pelo repositório ao carregar registros do banco de dados
    public Mensagem(int id, Usuario remetente, Usuario destinatario, String conteudo,
                    LocalDateTime dataEnvio, boolean lida) throws MensagemInvalidaException {
        this(id, remetente, destinatario, conteudo);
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

    public Usuario getRemetente() {
        return remetente;
    }

    public Usuario getDestinatario() {
        return destinatario;
    }

    public String getConteudo() {
        return conteudo;
    }

    public LocalDateTime getDataEnvio() {
        return dataEnvio;
    }

    public void marcarComoLida(){
        lida = true;
    }

    public boolean isLida(){
        return lida;
    }
}