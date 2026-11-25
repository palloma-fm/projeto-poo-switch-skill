package switchskillbackend.service;

import java.util.ArrayList;
import java.util.List;

import switchskillbackend.model.Avaliacao;
import switchskillbackend.repository.AvaliacaoRepository;
import switchskillbackend.exception.AvaliacaoInvalidaException;

public class AvaliacaoService {

    private AvaliacaoRepository avaliacaoRepository;

    public AvaliacaoService(AvaliacaoRepository avaliacaoRepository) {
        this.avaliacaoRepository = avaliacaoRepository;
    }

    public void cadastrarAvaliacao(Avaliacao avaliacao) throws AvaliacaoInvalidaException {
        if (avaliacao == null){
            throw new AvaliacaoInvalidaException("Avaliação vazia!");
        }

        if(!avaliacaoRepository.salvar(avaliacao)){
            throw new AvaliacaoInvalidaException("Não foi possível salvar avaliação!");
        }
    }

    public List<Avaliacao> listarAvaliacoesPorUsuario(int idUsuario) {
        List<Avaliacao> avaliacoes = new ArrayList<>();
        if (idUsuario <= 0){
            return avaliacoes;
        }

        List<Avaliacao> todas = avaliacaoRepository.listarTodas();
        for (Avaliacao toda: todas){
            if (toda.getAvaliado().getId() == idUsuario){
                avaliacoes.add(toda);
            }
        }
        return avaliacoes;
    }

    public double calcularReputacao(int idUsuario) {
        List<Avaliacao> avaliacoes = listarAvaliacoesPorUsuario(idUsuario);

        if(avaliacoes.isEmpty()){
            return 0.0;
        }

        double soma = 0;

        for(Avaliacao avaliacao: avaliacoes){
            soma += avaliacao.getNota();
        }

        return  soma / avaliacoes.size();
    }

}