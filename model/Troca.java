package switchskillbackend.model;

import switchskillbackend.exception.TrocaInvalidaException;

public class Troca {
    private int id;
    private SolicitacaoTroca solicitacao;
    private String status;

    public Troca(int id, SolicitacaoTroca solicitacao, String status) throws TrocaInvalidaException{
        if (solicitacao == null){
            throw new TrocaInvalidaException("Solicitação Inexistente!");
        }else if (!solicitacao.getStatus().equalsIgnoreCase("ACEITA")){
            throw new TrocaInvalidaException("Solicitação ainda não foi aceita");
        }

        if (id <= 0){
            throw new TrocaInvalidaException("ID inválido!");
        }

        if (status == null || status.isBlank()){
            throw new TrocaInvalidaException("Status inválido!");
        }else if (!(status.equalsIgnoreCase("EM_ANDAMENTO")|| status.equalsIgnoreCase("CONCLUIDA") || status.equalsIgnoreCase("CANCELADA"))){
            throw new TrocaInvalidaException("Status inválido!");
        }


        this.id = id;
        this.solicitacao = solicitacao;
        this.status = status.toUpperCase().trim();
    }

    public int getId() {
        return id;
    }

    public SolicitacaoTroca getSolicitacao() {
        return solicitacao;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) throws TrocaInvalidaException {
        if (status == null || status.isBlank()) {
            throw new TrocaInvalidaException("Status inválido!");
        }

        if (!(status.equalsIgnoreCase("EM_ANDAMENTO") || status.equalsIgnoreCase("CONCLUIDA") || status.equalsIgnoreCase("CANCELADA"))) {
            throw new TrocaInvalidaException("Status inválido!");
        }

        if (this.status.equalsIgnoreCase("CONCLUIDA")
                || this.status.equalsIgnoreCase("CANCELADA")) {
            throw new TrocaInvalidaException("Alteração proibida!");
        }

        this.status = status.toUpperCase().trim();
    }
}
