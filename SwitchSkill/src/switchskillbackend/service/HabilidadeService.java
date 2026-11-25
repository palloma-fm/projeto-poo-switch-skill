package switchskillbackend.service;

import java.util.List;
import switchskillbackend.exception.HabilidadeInvalidaException;
import switchskillbackend.model.Habilidade;
import switchskillbackend.repository.HabilidadeRepository;

public class HabilidadeService {

    private HabilidadeRepository habilidadeRepository;

    public HabilidadeService(HabilidadeRepository habilidadeRepository) {
        if (habilidadeRepository == null) {
            throw new IllegalArgumentException("Repositório inválido!");
        }

        this.habilidadeRepository = habilidadeRepository;
    }
    
    public void cadastrarHabilidade(Habilidade habilidade) throws HabilidadeInvalidaException{
        if (habilidade == null){
            throw new HabilidadeInvalidaException("Habilidade inválida!");
        }

        if(!habilidadeRepository.salvar(habilidade)){
            throw new HabilidadeInvalidaException("Não foi possível cadastrar habilidade!");
        }
    }

    public Habilidade buscarHabilidadePorId(int id) throws HabilidadeInvalidaException{
        if (id <= 0){
            throw new HabilidadeInvalidaException("ID inválido!");
        }

        Habilidade habilidade = habilidadeRepository.buscarPorId(id);
        if(habilidade == null){
            throw new HabilidadeInvalidaException("Não foi possível encontrar a habilidade!");
        }

        return habilidade;
    }

    public void removerHabilidade(int id) throws HabilidadeInvalidaException {
        if (id <= 0){
            throw new HabilidadeInvalidaException("ID inválido!");
        }

        if(!habilidadeRepository.removerPorId(id)){
            throw new HabilidadeInvalidaException("Não foi possível remover a habilidade!");
        }
    }

    public List<Habilidade> listarHabilidades(){
        return habilidadeRepository.listarTodos();
    }
}
