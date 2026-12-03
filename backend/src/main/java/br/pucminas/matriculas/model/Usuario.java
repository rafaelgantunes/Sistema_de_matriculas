package br.pucminas.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Superclasse abstrata de todos os usuários do sistema (alunos, professores e secretaria).
 * Todo usuário possui login e senha, utilizados para autenticação.
 * A senha é armazenada somente como hash BCrypt.
 */
public abstract class Usuario {

    @Id
    protected String id;
    protected String nome;
    protected String email;

    @Indexed(unique = true)
    protected String login;

    /** Hash BCrypt da senha (nunca a senha em texto puro). */
    protected String senha;

    protected Usuario() {
    }

    protected Usuario(String nome, String email, String login, String senhaHash) {
        this.nome = nome;
        this.email = email;
        this.login = login;
        this.senha = senhaHash;
    }

    /** Perfil de acesso do usuário, definido por cada subclasse. */
    public abstract Perfil getPerfil();

    /** Valida a senha informada no login comparando-a com o hash armazenado. */
    public boolean validarSenha(String senhaInformada, PasswordEncoder encoder) {
        return senhaInformada != null && senha != null && encoder.matches(senhaInformada, senha);
    }

    /** Define uma nova senha, armazenando apenas o seu hash. */
    public void alterarSenha(String novaSenha, PasswordEncoder encoder) {
        this.senha = encoder.encode(novaSenha);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
}
