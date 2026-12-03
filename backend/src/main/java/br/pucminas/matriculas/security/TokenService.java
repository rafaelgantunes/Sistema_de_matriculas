package br.pucminas.matriculas.security;

import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.model.Usuario;

/**
 * Emite tokens JWT (HS256) após o login. O token carrega o id do usuário ("sub")
 * e o seu perfil ("perfil"), usado para autorização nas rotas da API.
 */
@Service
public class TokenService {

    public static final String CLAIM_PERFIL = "perfil";
    public static final String CLAIM_NOME = "nome";

    private final JwtEncoder encoder;
    private final Duration validade;

    public TokenService(JwtEncoder encoder, @Value("${app.jwt.validade-horas:8}") long validadeHoras) {
        this.encoder = encoder;
        this.validade = Duration.ofHours(validadeHoras);
    }

    public String gerarToken(Usuario usuario) {
        Instant agora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("sistema-matriculas")
                .issuedAt(agora)
                .expiresAt(agora.plus(validade))
                .subject(usuario.getId())
                .claim(CLAIM_PERFIL, usuario.getPerfil().name())
                .claim(CLAIM_NOME, usuario.getNome())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long getValidadeEmSegundos() {
        return validade.toSeconds();
    }
}
