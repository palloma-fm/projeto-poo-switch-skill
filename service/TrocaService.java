package switchskillbackend.service;

import java.util.ArrayList;
import java.util.List;

import switchskillbackend.model.Troca;
import switchskillbackend.model.SolicitacaoTroca;
import switchskillbackend.repository.TrocaRepository;

import switchskillbackend.exception.SolicitacaoInvalidaException;
import switchskillbackend.exception.TrocaInvalidaException;

public class TrocaService {
    private TrocaRepository trocaRepository;
    
    public TrocaService(TrocaRepository trocaRepository) {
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

    public void responderSolicitacao(int id, String resposta) throws SolicitacaoInvalidaException {
        if (id <= 0 || resposta == null || resposta.isBlank()){
            throw new SolicitacaoInvalidaException("ID inválido ou resposta vazia!");
        }

        SolicitacaoTroca solicitacao = trocaRepository.buscarSolicitacaoPorId(id);

        if (solicitacao == null){
            throw new SolicitacaoInvalidaException("Solicitação inexistente!");
        }

        solicitacao.responderSolicitacao(resposta);
    }

    public Troca criarTroca(int idTroca, int idSolicitacao) throws TrocaInvalidaException{
        if (idTroca <= 0 || idSolicitacao <= 0){
            throw new TrocaInvalidaException("ID(S) inválido(s)!");
        }

        SolicitacaoTroca solicitacao = trocaRepository.buscarSolicitacaoPorId(idSolicitacao);

        if (solicitacao == null){
            throw new TrocaInvalidaException("Solicitação inexistente!");
        }

        Troca troca = new Troca(idTroca, solicitacao, "EM_ANDAMENTO");

        if(!trocaRepository.salvarTroca(troca)){
            throw new TrocaInvalidaException("Não foi possível criar a troca!");
        }

        return troca;
    }

    public void atualizarStatusTroca(int id, String novoStatus) throws TrocaInvalidaException{
        if(id <= 0){
            throw new TrocaInvalidaException("ID inválido!");
        }

        if (novoStatus == null || novoStatus.isBlank()){
            throw new TrocaInvalidaException("Status vazio!");
        }

        Troca troca = trocaRepository.buscarTrocaPorId(id);

        if (troca == null){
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

