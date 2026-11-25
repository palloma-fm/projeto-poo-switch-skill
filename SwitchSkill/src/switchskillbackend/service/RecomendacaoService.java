package switchskillbackend.service;

import java.util.ArrayList;
import java.util.List;
import switchskillbackend.model.Habilidade;
import switchskillbackend.model.Usuario;
import switchskillbackend.repository.UsuarioRepository;

public class RecomendacaoService {

    private UsuarioRepository usuarioRepository;

    public RecomendacaoService(UsuarioRepository usuarioRepository) {
        if (usuarioRepository == null) {
            throw new IllegalArgumentException("Repositório inválido!");
        }

        this.usuarioRepository = usuarioRepository;
    }

    public List<Usuario> recomendarParceiros(Usuario usuario) {
        
        List<Usuario> recomendacoes = new ArrayList<>();
        if (usuario == null){
            return recomendacoes;
        }

        List<Usuario> usuarios = usuarioRepository.listarTodos();
        for (Usuario parceiro: usuarios){
            if (parceiro.getId() == usuario.getId()){
                continue;
            }

            boolean ofereceOQueUsuarioQuer = false;
            boolean desejaOQueUsuarioOferece = false;

            for (Habilidade desejada: usuario.getHabilidadesDesejadas()){
                for (Habilidade oferecida: parceiro.getHabilidadesOferecidas()){
                    if(desejada.equals(oferecida)){
                        ofereceOQueUsuarioQuer = true;
                    }
                }
            }

            for (Habilidade desejada: parceiro.getHabilidadesDesejadas()){
                for (Habilidade oferecida: usuario.getHabilidadesOferecidas()){
                    if(desejada.equals(oferecida)){
                        desejaOQueUsuarioOferece = true;
                    }
                }
            }

            if (ofereceOQueUsuarioQuer && desejaOQueUsuarioOferece){
                recomendacoes.add(parceiro);
            }
        }
        return recomendacoes;
    }

    public List<Usuario> pesquisarUsuariosPorHabilidade(Habilidade habilidade) {
        List<Usuario> encontrados = new ArrayList<>();

        if (habilidade == null) {
            return encontrados;
        }

        List<Usuario> usuarios = usuarioRepository.listarTodos();

        for (Usuario usuario : usuarios) {
            for (Habilidade oferecida : usuario.getHabilidadesOferecidas()) {
                if (oferecida.equals(habilidade)) {
                    encontrados.add(usuario);
                    break;
                }
            }
        }

        return encontrados;
    }

}
