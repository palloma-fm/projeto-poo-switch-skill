package switchskillbackend.repository;

import java.util.ArrayList;
import java.util.List;
import switchskillbackend.model.Usuario;
public class UsuarioRepository {

    private List<Usuario> usuarios = new ArrayList<>();

    public boolean salvar(Usuario usuario){
        if (usuario == null || buscarPorId(usuario.getId()) != null){
            return false;
        }

        usuarios.add(usuario);
        return true;
    }

    public Usuario buscarPorId(int id){
        if(id <= 0){
            return null;
        }
        
        for (Usuario usuario: usuarios){
            if (usuario.getId() == id){
                return usuario;
            }
        }
        return null;
    }

    public Usuario buscarPorEmail(String email){
        if (email == null || email.isBlank()){
            return null;
        }
        email = email.trim();

        for(Usuario usuario: usuarios){
            if(usuario.getEmail().equalsIgnoreCase(email)){
                return usuario;
            }
        }

        return null;
    }

    public List<Usuario> listarTodos(){
        List<Usuario> copia = new ArrayList<>(usuarios);
        return copia;
    }

    public boolean removerPorId(int id){
        if (id <= 0){
            return false;
        }

        for(Usuario usuario: usuarios){
            if (usuario.getId() == id){
                usuarios.remove(usuario);
                return true;
            }
        }

        return false;
    }

    public boolean atualizar(Usuario usuario){
        if(usuario == null){
            return false;
        }

        Usuario usuarioExistente = buscarPorEmail(usuario.getEmail());

        if(usuarioExistente != null && usuarioExistente.getId() != usuario.getId()){
            return false;
        }

        for(int i = 0; i < usuarios.size(); i++){
            if(usuarios.get(i).getId() == usuario.getId()){
                usuarios.set(i, usuario);
                return true;
            }
        }

        return false;
    }
}
