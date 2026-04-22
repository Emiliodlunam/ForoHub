package com.forohub.service;

import com.forohub.dto.auth.LoginRequest;
import com.forohub.dto.auth.RegisterRequest;
import com.forohub.exception.EmailYaRegistradoException;
import com.forohub.model.Perfil;
import com.forohub.model.Usuario;
import com.forohub.repository.UsuarioRepository;
import com.forohub.security.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService - Pruebas unitarias")
class AuthServiceTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private TokenService tokenService;
    @Mock private AuthenticationManager authenticationManager;
    @InjectMocks private AuthService authService;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = Usuario.builder()
                .id(1L).nombre("Emilio").email("emilio@test.com")
                .contrasena("hashed_pass").perfil(Perfil.USUARIO).activo(true).build();
    }

    @Test
    @DisplayName("Login exitoso retorna token")
    void loginExitosoRetornaToken() {
        var auth = new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());
        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(tokenService.generarToken(usuario)).thenReturn("jwt-token-123");

        var response = authService.login(new LoginRequest("emilio@test.com", "password"));

        assertThat(response.token()).isEqualTo("jwt-token-123");
        assertThat(response.tipo()).isEqualTo("Bearer");
        assertThat(response.email()).isEqualTo("emilio@test.com");
    }

    @Test
    @DisplayName("Registro exitoso crea usuario y retorna token")
    void registroExitosoRetornaToken() {
        when(usuarioRepository.existsByEmail(any())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("hashed_pass");
        when(usuarioRepository.save(any())).thenReturn(usuario);
        when(tokenService.generarToken(any())).thenReturn("jwt-nuevo");

        var response = authService.registrar(
                new RegisterRequest("Emilio", "emilio@test.com", "Password1!"));

        assertThat(response.token()).isEqualTo("jwt-nuevo");
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Registro falla si email ya está registrado")
    void registroFallaCuandoEmailYaExiste() {
        when(usuarioRepository.existsByEmail("emilio@test.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.registrar(
                new RegisterRequest("Emilio", "emilio@test.com", "Password1!")))
                .isInstanceOf(EmailYaRegistradoException.class)
                .hasMessageContaining("emilio@test.com");

        verify(usuarioRepository, never()).save(any());
    }
}
