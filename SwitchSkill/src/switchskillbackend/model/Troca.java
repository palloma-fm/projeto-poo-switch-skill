package switchskillbackend.model;

import switchskillbackend.exception.TrocaInvalidaException;

public class Troca {
    private int id;
    private SolicitacaoTroca solicitacao;
    private String status;

    public Troca(int id, SolicitacaoTroca solicitacao) throws TrocaInvalidaException {
        if (solicitacao == null) {
            throw new TrocaInvalidaException("Solicitação Inexistente!");
        } else if (!solicitacao.getStatus().equalsIgnoreCase("ACEITA")) {
            throw new TrocaInvalidaException("Solicitação ainda não foi aceita");
        }

        if (id <= 0) {
            throw new TrocaInvalidaException("ID inválido!");
        }

        this.id = id;
        this.solicitacao = solicitacao;
        this.status = "EM_ANDAMENTO";
    }

    // Construtor usado pelo repositório ao carregar registros do banco de dados
    public Troca(int id, SolicitacaoTroca solicitacao, String status) throws TrocaInvalidaException {
        if (id <= 0 || solicitacao == null || status == null || status.isBlank()) {
            throw new TrocaInvalidaException("Dados inválidos ao carregar troca!");
        }
        this.id = id;
        this.solicitacao = solicitacao;
        this.status = status.trim().toUpperCase();
    }

    public int getId() {
        return id;
    }

    public void definirId(int id) {
        if (id > 0 && this.id <= 0) {
            this.id = id;
        }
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

        status = status.trim().toUpperCase();

        if (!(status.equals("EM_ANDAMENTO") || status.equals("CONCLUIDA") || status.equals("CANCELADA"))) {
            throw new TrocaInvalidaException("Status inválido!");
        }

        if (!this.status.equalsIgnoreCase("EM_ANDAMENTO")) {
            throw new TrocaInvalidaException("Alteração proibida!");
        }

        if (status.equals("EM_ANDAMENTO")) {
            throw new TrocaInvalidaException("A troca já está em andamento!");
        }

        this.status = status;
    }
} 