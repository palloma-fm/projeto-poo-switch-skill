package switchskillbackend.repository;

import java.util.ArrayList;
import java.util.List;

import switchskillbackend.model.Troca;
import switchskillbackend.model.SolicitacaoTroca;

public class TrocaRepository {
    private List<Troca> trocas = new ArrayList<>();
    private List<SolicitacaoTroca> solicitacoes = new ArrayList<>();

    public SolicitacaoTroca buscarSolicitacaoPorId(int id){
        if (id <= 0){
            return null;
        }

        for (SolicitacaoTroca solicitacao: solicitacoes){
            if(solicitacao.getId() == id){
                return solicitacao;
            }
        }

        return null;
    }

    public Troca buscarTrocaPorId(int id){
        if (id <= 0){
            return null;
        }

        for (Troca troca: trocas){
            if(troca.getId() == id){
                return troca;
            }
        }

        return null;
    }

    public boolean salvarSolicitacao(SolicitacaoTroca solicitacao){
        if (solicitacao == null || buscarSolicitacaoPorId(solicitacao.getId()) != null){
            return false;
        }

        solicitacoes.add(solicitacao);
        return true;
    }

    public boolean salvarTroca(Troca troca){
        if (troca == null || buscarTrocaPorId(troca.getId()) != null){
            return false;
        }

        trocas.add(troca);
        return true;
    }

    public List<SolicitacaoTroca> listarSolicitacoes() {
        List<SolicitacaoTroca> copia = new ArrayList<>(solicitacoes);
        return copia;
    }

    public List<Troca> listarTrocas() {
        List<Troca> copia = new ArrayList<>(trocas);
        return copia;
    }

    public boolean removerSolicitacaoPorId(int id){
        if (id <= 0){
            return false;
        }

        for(SolicitacaoTroca solicitacao: solicitacoes){
            if(solicitacao.getId() == id){
                solicitacoes.remove(solicitacao);
                return true;
            }
        }

        return false;
    }

    public boolean removerTrocaPorId(int id){
        if (id <= 0){
            return false;
        }

        for(Troca troca: trocas){
            if(troca.getId() == id){
                trocas.remove(troca);
                return true;
            }
        }

        return false;
    }

    public boolean atualizarSolicitacao(SolicitacaoTroca solicitacao) {
        if (solicitacao == null){
            return false;
        }

        for (int i = 0; i < solicitacoes.size(); i++){
            if (solicitacoes.get(i).getId() == solicitacao.getId()){
                solicitacoes.set(i, solicitacao);
                return true;
            }
        }
        return false;
    }

    public boolean atualizarTroca(Troca troca) {
        if (troca == null){
            return false;
        }

        for (int i = 0; i < trocas.size(); i++){
            if (trocas.get(i).getId() == troca.getId()){
                trocas.set(i, troca);
                return true;
            }
        }
        return false;
    }

    public List<Troca> listarTrocasPorUsuario(int idUsuario){
        List<Troca> resultado = new ArrayList<>();
        if(idUsuario <= 0){
            return resultado;
        }
        for (Troca troca: trocas){
            if (troca.getSolicitacao().getSolicitante().getId() == idUsuario || troca.getSolicitacao().getDestinatario().getId() == idUsuario){
                resultado.add(troca);
            }
        }
        return resultado;
    }
}
