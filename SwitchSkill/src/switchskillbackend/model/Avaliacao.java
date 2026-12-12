package switchskillbackend.model;

import switchskillbackend.exception.AvaliacaoInvalidaException;

public class Avaliacao {
    private int id;
    private Usuario avaliador;
    private Usuario avaliado;
    private Troca troca;
    private double nota;
    private String comentario;

    public Avaliacao(int id, Usuario avaliador, Usuario avaliado, Troca troca, double nota, String comentario) throws AvaliacaoInvalidaException{
        if(id <= 0){
            throw new AvaliacaoInvalidaException("ID inválido!");
        }
        
        if (troca == null || troca.getStatus() == null || !troca.getStatus().equalsIgnoreCase("CONCLUIDA")){
            throw new AvaliacaoInvalidaException("Troca Inválida ou não concluída!");
        }

        if (Double.isNaN(nota) || nota < 1.0 || nota > 5.0){
            throw new AvaliacaoInvalidaException("Nota inválida!");
        }

        if (avaliador == null || avaliado == null){
            throw new AvaliacaoInvalidaException("Avaliador ou avaliado Inexistente!");
        }

        if (avaliador.getId() == avaliado.getId()){
            throw new AvaliacaoInvalidaException("Usuário não pode avaliar a si mesmo!");
        }

        Usuario solicitante = troca.getSolicitacao().getSolicitante();
        Usuario destinatario = troca.getSolicitacao().getDestinatario();

        boolean avaliadorParticipou = avaliador.getId() == solicitante.getId() || avaliador.getId() == destinatario.getId();

        boolean avaliadoParticipou = avaliado.getId() == solicitante.getId() || avaliado.getId() == destinatario.getId();

        if (!avaliadorParticipou || !avaliadoParticipou) {
            throw new AvaliacaoInvalidaException("Os usuários precisam ter participado da troca!");
        }

        this.id = id;
        this.avaliador = avaliador;
        this.avaliado = avaliado;
        this.troca = troca;
        this.nota = nota;
        this.comentario = comentario;
    }

    public int getId() {
        return id;
    }

    public void definirId(int id) {
        if (id > 0 && this.id <= 0) {
            this.id = id;
        }
    }

    public Usuario getAvaliador() {
        return avaliador;
    }

    public Usuario getAvaliado() {
        return avaliado;
    }

    public Troca getTroca() {
        return troca;
    }

    public double getNota() {
        return nota;
    }

    public String getComentario() {
        return comentario;
    }
}
