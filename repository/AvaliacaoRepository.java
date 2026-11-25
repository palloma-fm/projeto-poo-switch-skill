package switchskillbackend.repository;

import java.util.ArrayList;
import java.util.List;

import switchskillbackend.model.Avaliacao;

public class AvaliacaoRepository {

    private List<Avaliacao> avaliacoes = new ArrayList<>();

    public boolean salvar(Avaliacao avaliacao) {
        if (avaliacao == null) {
            return false;
        }

        avaliacoes.add(avaliacao);
        return true;
    }

    public List<Avaliacao> listarPorUsuario(int idUsuario) {
        List<Avaliacao> resultado = new ArrayList<>();
        if (idUsuario <= 0) {
            return resultado;
        }

        for (Avaliacao avaliacao: avaliacoes){
            if(avaliacao.getAvaliado().getId() == idUsuario){
                resultado.add(avaliacao);
            }
        }
        return resultado;
    }

    public List<Avaliacao> listarTodas() {
        return new ArrayList<>(avaliacoes);
    }
}