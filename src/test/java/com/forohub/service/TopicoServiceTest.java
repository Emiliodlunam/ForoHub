package com.forohub.service;

import com.forohub.dto.topico.ActualizarTopicoRequest;
import com.forohub.dto.topico.CrearTopicoRequest;
import com.forohub.exception.AccesoDenegadoException;
import com.forohub.exception.TopicoNoEncontradoException;
import com.forohub.exception.TopicoYaExisteException;
import com.forohub.model.*;
import com.forohub.repository.TopicoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TopicoService - Pruebas unitarias")
class TopicoServiceTest {

    @Mock  private TopicoRepository topicoRepository;
    @InjectMocks private TopicoService topicoService;

    private Usuario autor;
    private Usuario otroUsuario;
    private Topico topico;

    @BeforeEach
    void setUp() {
        autor = Usuario.builder()
                .id(1L).nombre("Emilio").email("emilio@test.com")
                .perfil(Perfil.USUARIO).activo(true).build();

        otroUsuario = Usuario.builder()
                .id(2L).nombre("Otro").email("otro@test.com")
                .perfil(Perfil.USUARIO).activo(true).build();

        topico = Topico.builder()
                .id(1L).titulo("Duda con Spring Boot")
                .mensaje("No entiendo la inyección de dependencias")
                .curso("Java con Spring").autor(autor).build();
    }

    // ── crear ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Debe crear tópico cuando datos son válidos")
    void debeCrearTopicoCuandoDatosSonValidos() {
        var request = new CrearTopicoRequest(
                "Duda con Spring Boot",
                "No entiendo la inyección de dependencias",
                "Java con Spring");

        when(topicoRepository.existsByTituloAndMensaje(any(), any())).thenReturn(false);
        when(topicoRepository.save(any())).thenReturn(topico);

        var response = topicoService.crear(request, autor);

        assertThat(response).isNotNull();
        assertThat(response.titulo()).isEqualTo("Duda con Spring Boot");
        assertThat(response.autorEmail()).isEqualTo("emilio@test.com");
        verify(topicoRepository).save(any(Topico.class));
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando tópico ya existe (mismo título y mensaje)")
    void debeLanzarExcepcionCuandoTopicoYaExiste() {
        var request = new CrearTopicoRequest(
                "Duda con Spring Boot",
                "No entiendo la inyección de dependencias",
                "Java con Spring");

        when(topicoRepository.existsByTituloAndMensaje(any(), any())).thenReturn(true);

        assertThatThrownBy(() -> topicoService.crear(request, autor))
                .isInstanceOf(TopicoYaExisteException.class);

        verify(topicoRepository, never()).save(any());
    }

    // ── buscarPorId ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("Debe retornar tópico cuando existe y está activo")
    void debeRetornarTopicoCuandoExiste() {
        when(topicoRepository.findById(1L)).thenReturn(Optional.of(topico));

        var response = topicoService.buscarPorId(1L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.estado()).isEqualTo(EstadoTopico.ABIERTO);
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando tópico no existe")
    void debeLanzarExcepcionCuandoTopicoNoExiste() {
        when(topicoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> topicoService.buscarPorId(99L))
                .isInstanceOf(TopicoNoEncontradoException.class)
                .hasMessageContaining("99");
    }

    // ── actualizar ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Debe actualizar tópico cuando el usuario es el autor")
    void debeActualizarTopicoCuandoEsElAutor() {
        var request = new ActualizarTopicoRequest("Nuevo título", null, null);
        when(topicoRepository.findById(1L)).thenReturn(Optional.of(topico));

        var response = topicoService.actualizar(1L, request, autor);

        assertThat(response.titulo()).isEqualTo("Nuevo título");
    }

    @Test
    @DisplayName("Debe lanzar AccesoDenegado cuando otro usuario intenta actualizar")
    void debeLanzarExcepcionCuandoOtroUsuarioActualiza() {
        var request = new ActualizarTopicoRequest("Hack", null, null);
        when(topicoRepository.findById(1L)).thenReturn(Optional.of(topico));

        assertThatThrownBy(() -> topicoService.actualizar(1L, request, otroUsuario))
                .isInstanceOf(AccesoDenegadoException.class);
    }

    // ── eliminar ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Debe hacer soft delete cuando el autor elimina su tópico")
    void debeDesactivarTopicoCuandoAutorElimina() {
        when(topicoRepository.findById(1L)).thenReturn(Optional.of(topico));

        topicoService.eliminar(1L, autor);

        assertThat(topico.getActivo()).isFalse();
        verify(topicoRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Admin puede eliminar cualquier tópico")
    void adminPuedeEliminarCualquierTopico() {
        var admin = Usuario.builder()
                .id(99L).nombre("Admin").email("admin@test.com")
                .perfil(Perfil.ADMIN).activo(true).build();

        when(topicoRepository.findById(1L)).thenReturn(Optional.of(topico));

        assertThatCode(() -> topicoService.eliminar(1L, admin))
                .doesNotThrowAnyException();
    }

    // ── listar ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Debe retornar página de tópicos")
    void debeRetornarPaginaDeTopicos() {
        var pageable = PageRequest.of(0, 10);
        when(topicoRepository.buscarConFiltros(null, null, pageable))
                .thenReturn(new PageImpl<>(List.of(topico)));

        var resultado = topicoService.listar(null, null, pageable);

        assertThat(resultado.getContent()).hasSize(1);
        assertThat(resultado.getContent().get(0).titulo()).isEqualTo("Duda con Spring Boot");
    }
}
