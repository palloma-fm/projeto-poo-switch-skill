package switchskillbackend.service;

import java.util.List;
import switchskillbackend.exception.UsuarioInvalidoException;
import switchskillbackend.model.Usuario;
import switchskillbackend.repository.UsuarioRepository;

public class UsuarioService {

    private UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        if (usuarioRepository == null) {
            throw new IllegalArgumentException("Repositório inválido!");
        }

        this.usuarioRepository = usuarioRepository;
    }

    public void cadastrarUsuario(Usuario usuario) throws UsuarioInvalidoException{
        if (usuario == null){
            throw new UsuarioInvalidoException("Usuário inválido!");
        }

        if (usuario.getEmail() == null || usuario.getEmail().isBlank()) {
            throw new UsuarioInvalidoException("E-mail inválido!");
        }


        if (usuarioRepository.buscarPorEmail(usuario.getEmail()) != null){
            throw new UsuarioInvalidoException("E-mail já cadastrado!");
        }

        if(!usuarioRepository.salvar(usuario)){
            throw new UsuarioInvalidoException("Não foi possível cadastrar o usuário!");
        }
    }

    public Usuario login(String email, String senha) throws UsuarioInvalidoException{
        if (email == null || email.isBlank()){
            throw new UsuarioInvalidoException("E-mail vazio!");
        }
        if (senha == null || senha.isBlank()){
            throw new UsuarioInvalidoException("Senha vazia!");
        }

        Usuario usuario = usuarioRepository.buscarPorEmail(email);
        if (usuario == null){
            throw new UsuarioInvalidoException("E-mail não cadastrado!");
        }

        if(!usuario.verificarSenha(senha)){
            throw new UsuarioInvalidoException("Senha incorreta!");
        }

        return usuario;
    }

    public void atualizarPerfil(Usuario usuario) throws UsuarioInvalidoException {
        if(usuario == null){
            throw new UsuarioInvalidoException("Usuário inválido!");
        }

        if (usuario.getEmail() == null || usuario.getEmail().isBlank()) {
            throw new UsuarioInvalidoException("E-mail inválido!");
        }

        Usuario usuarioExistente = usuarioRepository.buscarPorEmail(usuario.getEmail());

        if (usuarioExistente != null && usuarioExistente.getId() != usuario.getId()) {
            throw new UsuarioInvalidoException("E-mail já cadastrado!");
        }

        if(!usuarioRepository.atualizar(usuario)){
            throw new UsuarioInvalidoException("Usuário não cadastrado!");
        }
    }

    public Usuario buscarUsuarioPorId(int id) throws UsuarioInvalidoException {
        if (id <= 0){
           throw new UsuarioInvalidoException("ID inválido!"); 
        }

        Usuario usuario = usuarioRepository.buscarPorId(id);
        if(usuario == null){
            throw new UsuarioInvalidoException("Usuário inexistente");
        }

        return usuario;
    }

    public void removerUsuario(int id) throws UsuarioInvalidoException {
        if (id <= 0){
           throw new UsuarioInvalidoException("ID inválido!"); 
        }

        if(!usuarioRepository.removerPorId(id)){
            throw new UsuarioInvalidoException("Usuário inexistente!");
        }
    }

    public List<Usuario> listarUsuarios() {
        return usuarioRepository.listarTodos();
    }
}
