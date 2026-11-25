package switchskillbackend.model;
import java.util.ArrayList;
import java.util.List;
import switchskillbackend.exception.UsuarioInvalidoException;

public class Usuario {

    private int id;
    private String nome;
    private String email;
    private String senha;
    private String descricao;
    private List<Habilidade> habilidadesOferecidas = new ArrayList<>();
    private List<Habilidade> habilidadesDesejadas = new ArrayList<>();

    public int getId() {
        return id;
    }

    public void definirId(int id) {
        if (id > 0 && this.id <= 0) {
            this.id = id;
        }
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) throws UsuarioInvalidoException{
        if (nome == null || nome.isBlank()){
            throw new UsuarioInvalidoException("Nome Inválido!");
        }
        this.nome = nome.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) throws UsuarioInvalidoException {
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new UsuarioInvalidoException("Email inválido!");
        }

        this.email = email.trim();
    }

    public String getSenha(){
        return senha;
    }

    public boolean verificarSenha(String senha) {
        return this.senha.equals(senha);
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public List<Habilidade> getHabilidadesOferecidas() {
        return new ArrayList<>(habilidadesOferecidas);
    }

    public List<Habilidade> getHabilidadesDesejadas() {
        return new ArrayList<>(habilidadesDesejadas);
    }

    public Usuario(String nome, String email, String senha, String descricao) throws UsuarioInvalidoException {

        validarDados(nome, email, senha);
      
        this.nome = nome.trim();
        this.email = email.trim();
        this.senha = senha;
        this.descricao = descricao;
    }

    public Usuario(int id, String nome, String email, String senha, String descricao) throws UsuarioInvalidoException {

        validarDados(nome, email, senha);

        if (id <= 0) {
            throw new UsuarioInvalidoException("ID inválido!");
        }

        this.id = id;
        this.nome = nome.trim();
        this.email = email.trim();
        this.senha = senha;
        this.descricao = descricao;
    }

    private void validarDados(String nome, String email, String senha) throws UsuarioInvalidoException {

        if (nome == null || nome.isBlank()) {
            throw new UsuarioInvalidoException("Nome inválido!");
        }

        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new UsuarioInvalidoException("Email inválido!");
        }

        if (senha == null || senha.isBlank()) {
            throw new UsuarioInvalidoException("Senha inválida!");
        }
    }

    public void adicionarHabilidadeOferecida(Habilidade habilidade) {
        if (habilidade != null && !habilidadesOferecidas.contains(habilidade)) {
            habilidadesOferecidas.add(habilidade);
        }
    }

    public void adicionarHabilidadeDesejada(Habilidade habilidade) {
        if (habilidade != null && !habilidadesDesejadas.contains(habilidade)) {
            habilidadesDesejadas.add(habilidade);
        }
    }

    public void removerHabilidadeOferecida(Habilidade habilidade) {
        habilidadesOferecidas.remove(habilidade);
        
    }

    public void removerHabilidadeDesejada(Habilidade habilidade) {
        habilidadesDesejadas.remove(habilidade);
    }

    public void exibirInfo(){
        System.out.println("ID: " + id);
        System.out.println("Nome: " + nome);
        System.out.println("Email: " + email);
        System.out.println("Descrição: " + descricao);
        System.out.println("Habilidades Oferecidas: " + habilidadesOferecidas);
        System.out.println("Habilidades Desejadas: " + habilidadesDesejadas);
    }
}
