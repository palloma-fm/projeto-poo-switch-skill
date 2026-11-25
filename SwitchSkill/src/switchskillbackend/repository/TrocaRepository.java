package switchskillbackend.repository;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import switchskillbackend.model.SolicitacaoTroca;
import switchskillbackend.model.Troca;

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

        for (SolicitacaoTroca s : solicitacoes){
            if (s.getSolicitante().getId() == solicitacao.getSolicitante().getId() && s.getDestinatario().getId() == solicitacao.getDestinatario().getId() && s.getHabilidadeOferecida().equals(solicitacao.getHabilidadeOferecida()) && s.getHabilidadeDesejada().equals(solicitacao.getHabilidadeDesejada()) && !s.getStatus().equalsIgnoreCase("RECUSADA")){
                return false;
            }
        }

        solicitacoes.add(solicitacao);
        return true;
    }

    public boolean salvarTroca(Troca troca){
        if (troca == null || buscarTrocaPorId(troca.getId()) != null){
            return false;
        }

        for (Troca t : trocas){
            if (t.getSolicitacao().getId() == troca.getSolicitacao().getId()){
                return false;
            }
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

        Iterator<SolicitacaoTroca> iterator = solicitacoes.iterator();

        while(iterator.hasNext()){
            SolicitacaoTroca solicitacao = iterator.next();

            if(solicitacao.getId() == id){
                iterator.remove();
                return true;
            }
        }

        return false;
    }

    public boolean removerTrocaPorId(int id){
        if (id <= 0){
            return false;
        }

        Iterator<Troca> iterator = trocas.iterator();

        while(iterator.hasNext()){
            Troca troca = iterator.next();

            if(troca.getId() == id){
                iterator.remove();
                return true;
            }
        }

        return false;
    }

    public boolean atualizarSolicitacao(SolicitacaoTroca solicitacao){
        if (solicitacao == null){
            return false;
        }

        for (int i = 0; i < solicitacoes.size(); i++){
            SolicitacaoTroca solicitacaoExistente = solicitacoes.get(i);

            if (solicitacaoExistente.getId() == solicitacao.getId()){

                if (solicitacaoExistente.getSolicitante().getId() != solicitacao.getSolicitante().getId() || solicitacaoExistente.getDestinatario().getId() != solicitacao.getDestinatario().getId()){
                    return false;
                }

                solicitacoes.set(i, solicitacao);
                return true;
            }
        }

        return false;
    }

    public boolean atualizarTroca(Troca troca){
        if (troca == null){
            return false;
        }

        for (int i = 0; i < trocas.size(); i++){
            Troca trocaExistente = trocas.get(i);

            if (trocaExistente.getId() == troca.getId()){

                if (trocaExistente.getSolicitacao().getId() != troca.getSolicitacao().getId()){
                    return false;
                }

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
