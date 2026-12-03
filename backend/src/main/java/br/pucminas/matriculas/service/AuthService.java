package br.pucminas.matriculas.service;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.LoginRequest;
import br.pucminas.matriculas.dto.LoginResponse;
import br.pucminas.matriculas.dto.UsuarioResponse;
import br.pucminas.matriculas.exception.CredenciaisInvalidasException;
import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.security.TokenService;

/** Autenticação de alunos, professores e secretaria por usuário e senha. */
@Service
public class AuthService {

    private final UsuarioService usuarioService;
    private final TokenService tokenService;

    public AuthService(UsuarioService usuarioService, TokenService tokenService) {
        this.usuarioService = usuarioService;
        this.tokenService = tokenService;
    }

    public LoginResponse autenticar(LoginRequest request) {
        Usuario usuario = usuarioService.buscarPorLogin(request.login().trim())
                .filter(u -> usuarioService.validarSenha(u, request.senha()))
                .orElseThrow(CredenciaisInvalidasException::new);
        String token = tokenService.gerarToken(usuario);
        return new LoginResponse(token, tokenService.getValidadeEmSegundos(), UsuarioResponse.from(usuario));
    }

    public UsuarioResponse usuarioAtual(String id, Perfil perfil) {
        return UsuarioResponse.from(usuarioService.buscarPorIdEPerfil(id, perfil));
    }
}
