package switchskillbackend.repository;

import java.util.ArrayList;
import java.util.List;
import switchskillbackend.model.Habilidade;

public class HabilidadeRepository {
    private List<Habilidade> habilidades = new ArrayList<>();

    public boolean salvar(Habilidade habilidade){
        if (habilidade == null || buscarPorId(habilidade.getId()) != null){
            return false;
        }

        for (Habilidade h : habilidades){
            if (h.getNome().equalsIgnoreCase(habilidade.getNome()) && h.getCategoria().equalsIgnoreCase(habilidade.getCategoria())){
                return false;
            }
        }

        habilidades.add(habilidade);
        return true;
    }

    public Habilidade buscarPorId(int id){
        if(id <= 0){
            return null;
        }

        for (Habilidade habilidade: habilidades){
            if (habilidade.getId() == id){
                return habilidade;
            }
        }

        return null;
    }

    public List<Habilidade> listarTodos(){
        List<Habilidade> copia = new ArrayList<>(habilidades);
        return copia;
    }

    public boolean removerPorId(int id){
        if (id <= 0){
            return false;
        }

        for (Habilidade habilidade: habilidades){
            if (habilidade.getId() == id){
                habilidades.remove(habilidade);
                return true;
            }
        }

        return false;
    }

    public boolean atualizar(Habilidade habilidade){
        if (habilidade == null){
            return false;
        }

        for (Habilidade h : habilidades){
            if (h.getId() != habilidade.getId() && h.getNome().equalsIgnoreCase(habilidade.getNome()) && h.getCategoria().equalsIgnoreCase(habilidade.getCategoria())){
                return false;
            }
        }
        for (int i = 0; i < habilidades.size(); i++){
            if (habilidades.get(i).getId() == habilidade.getId()){
                habilidades.set(i, habilidade);
                return true;
            }
        }

        return false;
    }
}
