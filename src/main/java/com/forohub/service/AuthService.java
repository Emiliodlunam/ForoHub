package com.forohub.service;

import com.forohub.dto.auth.LoginRequest;
import com.forohub.dto.auth.RegisterRequest;
import com.forohub.dto.auth.TokenResponse;
import com.forohub.exception.EmailYaRegistradoException;
import com.forohub.model.Perfil;
import com.forohub.model.Usuario;
import com.forohub.repository.UsuarioRepository;
import com.forohub.security.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final AuthenticationManager authenticationManager;

    public TokenResponse login(LoginRequest request) {
        var authToken = new UsernamePasswordAuthenticationToken(
                request.email(), request.contrasena());
        var authentication = authenticationManager.authenticate(authToken);
        var usuario = (Usuario) authentication.getPrincipal();
        var jwt = tokenService.generarToken(usuario);
        return TokenResponse.of(jwt, usuario.getEmail(), usuario.getPerfil().name());
    }

    public TokenResponse registrar(RegisterRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new EmailYaRegistradoException(request.email());
        }

        var usuario = Usuario.builder()
                .nombre(request.nombre())
                .email(request.email())
                .contrasena(passwordEncoder.encode(request.contrasena()))
                .perfil(Perfil.USUARIO)
                .build();

        usuarioRepository.save(usuario);
        var jwt = tokenService.generarToken(usuario);
        return TokenResponse.of(jwt, usuario.getEmail(), usuario.getPerfil().name());
    }
}
