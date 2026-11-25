package switchskillbackend.service;

import java.util.ArrayList;
import java.util.List;
import switchskillbackend.exception.SolicitacaoInvalidaException;
import switchskillbackend.exception.TrocaInvalidaException;
import switchskillbackend.model.SolicitacaoTroca;
import switchskillbackend.model.Troca;
import switchskillbackend.repository.TrocaRepository;

public class TrocaService {
    private TrocaRepository trocaRepository;
    
    public TrocaService(TrocaRepository trocaRepository) {
        if (trocaRepository == null) {
            throw new IllegalArgumentException("Repositório inválido!");
        }

        this.trocaRepository = trocaRepository;
    }

    public void enviarSolicitacao(SolicitacaoTroca solicitacao) throws SolicitacaoInvalidaException{
        if(solicitacao == null){
            throw new SolicitacaoInvalidaException("Solicitação vazia!");
        }

        if(!trocaRepository.salvarSolicitacao(solicitacao)){
            throw new SolicitacaoInvalidaException("Não foi possível enviar solicitação!");
        }
    }

    public void responderSolicitacao(int id, int idUsuario, String resposta) throws SolicitacaoInvalidaException {
        if (id <= 0 || idUsuario <= 0 || resposta == null || resposta.isBlank()){
            throw new SolicitacaoInvalidaException("ID inválido ou resposta vazia!");
        }

        SolicitacaoTroca solicitacao = trocaRepository.buscarSolicitacaoPorId(id);

        if (solicitacao == null){
            throw new SolicitacaoInvalidaException("Solicitação inexistente!");
        }

        if (solicitacao.getDestinatario().getId() != idUsuario) {
            throw new SolicitacaoInvalidaException("Você não pode responder a essa solicitação!");
        }

        solicitacao.responderSolicitacao(resposta);

        if (!trocaRepository.atualizarSolicitacao(solicitacao)) {
            throw new SolicitacaoInvalidaException("Não foi possível atualizar a solicitação!");
        }
    }

    public Troca criarTroca(int idTroca, int idSolicitacao) throws TrocaInvalidaException{
        if (idTroca <= 0 || idSolicitacao <= 0){
            throw new TrocaInvalidaException("ID(S) inválido(s)!");
        }

        for (Troca t : trocaRepository.listarTrocas()) {
            if (t.getSolicitacao().getId() == idSolicitacao) {
                throw new TrocaInvalidaException("Essa solicitação já possui uma troca!");
            }
        }

        SolicitacaoTroca solicitacao = trocaRepository.buscarSolicitacaoPorId(idSolicitacao);

        if (solicitacao == null){
            throw new TrocaInvalidaException("Solicitação inexistente!");
        }

        Troca troca = new Troca(idTroca, solicitacao);

        if(!trocaRepository.salvarTroca(troca)){
            throw new TrocaInvalidaException("Não foi possível criar a troca!");
        }

        return troca;
    }

    public void atualizarStatusTroca(int id, String novoStatus) throws TrocaInvalidaException {

        if (id <= 0) {
            throw new TrocaInvalidaException("ID inválido!");
        }

        Troca troca = trocaRepository.buscarTrocaPorId(id);

        if (troca == null) {
            throw new TrocaInvalidaException("Troca inexistente!");
        }

        troca.setStatus(novoStatus);

        if (!trocaRepository.atualizarTroca(troca)) {
            throw new TrocaInvalidaException("Não foi possível atualizar a troca!");
        }
    }

    public List<Troca> listarTrocas(){
        return trocaRepository.listarTrocas();
    }

    public List<Troca> listarHistoricoPorUsuario(int idUsuario){
        List<Troca> historico = new ArrayList<>();
        if (idUsuario <= 0){
            return historico;
        }

        historico = trocaRepository.listarTrocasPorUsuario(idUsuario);

        return historico;
    }
}