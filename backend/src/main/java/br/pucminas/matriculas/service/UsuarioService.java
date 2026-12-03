package br.pucminas.matriculas.service;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;
import br.pucminas.matriculas.repository.SecretarioRepository;

/** Operações comuns a todos os tipos de usuário (alunos, professores e secretaria). */
@Service
public class UsuarioService {

    public static final int TAMANHO_MINIMO_SENHA = 6;

    private final AlunoRepository alunoRepository;
    private final ProfessorRepository professorRepository;
    private final SecretarioRepository secretarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(AlunoRepository alunoRepository, ProfessorRepository professorRepository,
            SecretarioRepository secretarioRepository, PasswordEncoder passwordEncoder) {
        this.alunoRepository = alunoRepository;
        this.professorRepository = professorRepository;
        this.secretarioRepository = secretarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Procura o login entre alunos, professores e secretaria. */
    public Optional<Usuario> buscarPorLogin(String login) {
        return alunoRepository.findByLogin(login).<Usuario>map(u -> u)
                .or(() -> professorRepository.findByLogin(login).map(u -> u))
                .or(() -> secretarioRepository.findByLogin(login).map(u -> u));
    }

    public Usuario buscarPorIdEPerfil(String id, Perfil perfil) {
        Optional<? extends Usuario> usuario = switch (perfil) {
            case ALUNO -> alunoRepository.findById(id);
            case PROFESSOR -> professorRepository.findById(id);
            case SECRETARIA -> secretarioRepository.findById(id);
        };
        return usuario.orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", id));
    }

    /** O login é único em todo o sistema, independentemente do perfil. */
    public void validarLoginDisponivel(String login, String idUsuarioAtual) {
        buscarPorLogin(login)
                .filter(existente -> !existente.getId().equals(idUsuarioAtual))
                .ifPresent(existente -> {
                    throw new RegraNegocioException("O login \"" + login + "\" já está em uso.");
                });
    }

    /** Valida a senha e define o seu hash no usuário. */
    public void definirSenha(Usuario usuario, String senha) {
        if (senha == null || senha.length() < TAMANHO_MINIMO_SENHA) {
            throw new RegraNegocioException("A senha deve ter pelo menos " + TAMANHO_MINIMO_SENHA + " caracteres.");
        }
        usuario.alterarSenha(senha, passwordEncoder);
    }

    public boolean validarSenha(Usuario usuario, String senha) {
        return usuario.validarSenha(senha, passwordEncoder);
    }
}
