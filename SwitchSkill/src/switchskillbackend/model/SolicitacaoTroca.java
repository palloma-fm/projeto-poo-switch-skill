package switchskillbackend.model;

import switchskillbackend.exception.SolicitacaoInvalidaException;

public class SolicitacaoTroca {
    private int id;
    private Usuario solicitante;
    private Usuario destinatario;
    private Habilidade habilidadeOferecida;
    private Habilidade habilidadeDesejada;
    private String status; // situação da solicitação

    public SolicitacaoTroca(int id, Usuario solicitante, Usuario destinatario, Habilidade habilidadeOferecida, Habilidade habilidadeDesejada) throws SolicitacaoInvalidaException{
        if (id <= 0){
            throw new SolicitacaoInvalidaException("ID inválido!");
        }

        if (solicitante == null){
            throw new SolicitacaoInvalidaException("Solicitante Inválido!");
        }

        if (destinatario == null){
            throw new SolicitacaoInvalidaException("Destinatario Inválido!");
        }

        if (solicitante.getId() == destinatario.getId()){
            throw new SolicitacaoInvalidaException("Não é permitida troca de usuário para si mesmo");
        }

        if(habilidadeOferecida == null){
            throw new SolicitacaoInvalidaException("Habilidade Oferecida não pode ser nula!");
        }

        if(habilidadeDesejada == null){
            throw new SolicitacaoInvalidaException("Habilidade Desejada não pode ser nula!");
        }

        if (!solicitante.getHabilidadesOferecidas().contains(habilidadeOferecida)){
            throw new SolicitacaoInvalidaException("Solicitante não oferece essa habilidade!");
        }

        if(!destinatario.getHabilidadesOferecidas().contains(habilidadeDesejada)){
            throw new SolicitacaoInvalidaException("Destinatário não possui habilidade desejada!");
        }

        if (!solicitante.getHabilidadesDesejadas().contains(habilidadeDesejada)) {
            throw new SolicitacaoInvalidaException("Solicitante não deseja essa habilidade!");
        }

        if (!destinatario.getHabilidadesDesejadas().contains(habilidadeOferecida)) {
            throw new SolicitacaoInvalidaException("Destinatário não deseja essa habilidade!");
        }
        
        this.id = id;
        this.solicitante = solicitante;
        this.destinatario = destinatario;
        this.habilidadeOferecida = habilidadeOferecida;
        this.habilidadeDesejada = habilidadeDesejada;
        this.status = "PENDENTE";
    }

    public int getId() {
        return id;
    }

    public Usuario getSolicitante() {
        return solicitante;
    }

    public Usuario getDestinatario() {
        return destinatario;
    }

    public Habilidade getHabilidadeOferecida() {
        return habilidadeOferecida;
    }

    public Habilidade getHabilidadeDesejada() {
        return habilidadeDesejada;
    }

    public String getStatus() {
        return status;
    }

    public void responderSolicitacao(String resposta) throws SolicitacaoInvalidaException {
        if (status.equalsIgnoreCase("PENDENTE")){
            if(resposta == null || resposta.isBlank()){
                throw new SolicitacaoInvalidaException("Resposta vazia!");
            }
            
            resposta = resposta.trim();
            
            if(resposta.equalsIgnoreCase("ACEITA")){
                status = "ACEITA";
            }else if(resposta.equalsIgnoreCase("RECUSADA")){
                status = "RECUSADA";
            }else{
                throw new SolicitacaoInvalidaException("Resposta Inválida");
            }
        }else{
            throw new SolicitacaoInvalidaException("Solicitação já Respondida");
        }
    }
}
