package com.forohub.service;

import com.forohub.dto.topico.ActualizarTopicoRequest;
import com.forohub.dto.topico.CrearTopicoRequest;
import com.forohub.dto.topico.TopicoResponse;
import com.forohub.exception.AccesoDenegadoException;
import com.forohub.exception.TopicoNoEncontradoException;
import com.forohub.exception.TopicoYaExisteException;
import com.forohub.model.EstadoTopico;
import com.forohub.model.Perfil;
import com.forohub.model.Topico;
import com.forohub.model.Usuario;
import com.forohub.repository.TopicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TopicoService {

    private final TopicoRepository topicoRepository;

    @Transactional
    public TopicoResponse crear(CrearTopicoRequest request, Usuario autor) {
        if (topicoRepository.existsByTituloAndMensaje(request.titulo(), request.mensaje())) {
            throw new TopicoYaExisteException();
        }

        var topico = Topico.builder()
                .titulo(request.titulo())
                .mensaje(request.mensaje())
                .curso(request.curso())
                .autor(autor)
                .build();

        return TopicoResponse.from(topicoRepository.save(topico));
    }

    @Transactional(readOnly = true)
    public Page<TopicoResponse> listar(String curso, String estado, Pageable pageable) {
        EstadoTopico estadoEnum = null;
        if (estado != null) {
            try {
                estadoEnum = EstadoTopico.valueOf(estado.toUpperCase());
            } catch (IllegalArgumentException ignored) {}
        }
        return topicoRepository
                .buscarConFiltros(curso, estadoEnum, pageable)
                .map(TopicoResponse::from);
    }

    @Transactional(readOnly = true)
    public TopicoResponse buscarPorId(Long id) {
        return TopicoResponse.from(obtenerTopico(id));
    }

    @Transactional
    public TopicoResponse actualizar(Long id, ActualizarTopicoRequest request, Usuario usuario) {
        var topico = obtenerTopico(id);
        validarPropietario(topico, usuario);

        if (request.titulo() != null)  topico.setTitulo(request.titulo());
        if (request.mensaje() != null) topico.setMensaje(request.mensaje());
        if (request.curso() != null)   topico.setCurso(request.curso());

        return TopicoResponse.from(topico);
    }

    @Transactional
    public void eliminar(Long id, Usuario usuario) {
        var topico = obtenerTopico(id);
        // Admin puede eliminar cualquiera; el autor solo el suyo
        if (usuario.getPerfil() != Perfil.ADMIN) {
            validarPropietario(topico, usuario);
        }
        topico.desactivar();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Topico obtenerTopico(Long id) {
        return topicoRepository.findById(id)
                .filter(t -> t.getActivo())
                .orElseThrow(() -> new TopicoNoEncontradoException(id));
    }

    private void validarPropietario(Topico topico, Usuario usuario) {
        if (!topico.getAutor().getId().equals(usuario.getId())) {
            throw new AccesoDenegadoException();
        }
    }
}
