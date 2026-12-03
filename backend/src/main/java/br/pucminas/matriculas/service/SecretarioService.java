package br.pucminas.matriculas.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.SecretarioRequest;
import br.pucminas.matriculas.dto.SecretarioResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Secretario;
import br.pucminas.matriculas.repository.SecretarioRepository;

/** Manutenção dos usuários da secretaria (feita pela própria secretaria). */
@Service
public class SecretarioService {

    private final SecretarioRepository secretarioRepository;
    private final UsuarioService usuarioService;

    public SecretarioService(SecretarioRepository secretarioRepository, UsuarioService usuarioService) {
        this.secretarioRepository = secretarioRepository;
        this.usuarioService = usuarioService;
    }

    public List<SecretarioResponse> listar() {
        return secretarioRepository.findAll().stream().map(SecretarioResponse::from).toList();
    }

    public SecretarioResponse criar(SecretarioRequest request) {
        usuarioService.validarLoginDisponivel(request.login(), null);
        Secretario secretario = new Secretario(request.nome(), request.email(), request.login(), null);
        usuarioService.definirSenha(secretario, request.senha());
        return SecretarioResponse.from(secretarioRepository.save(secretario));
    }

    public SecretarioResponse atualizar(String id, SecretarioRequest request) {
        Secretario secretario = buscar(id);
        usuarioService.validarLoginDisponivel(request.login(), id);
        secretario.setNome(request.nome());
        secretario.setEmail(request.email());
        secretario.setLogin(request.login());
        if (request.senha() != null && !request.senha().isBlank()) {
            usuarioService.definirSenha(secretario, request.senha());
        }
        return SecretarioResponse.from(secretarioRepository.save(secretario));
    }

    /** Um usuário não pode excluir a si mesmo, e a secretaria precisa ter ao menos um usuário. */
    public void excluir(String id, String idUsuarioLogado) {
        Secretario secretario = buscar(id);
        if (id.equals(idUsuarioLogado)) {
            throw new RegraNegocioException("Você não pode excluir o seu próprio usuário.");
        }
        if (secretarioRepository.count() <= 1) {
            throw new RegraNegocioException("A secretaria precisa ter pelo menos um usuário.");
        }
        secretarioRepository.delete(secretario);
    }

    private Secretario buscar(String id) {
        return secretarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário da secretaria", id));
    }
}
