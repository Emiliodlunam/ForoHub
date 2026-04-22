package com.forohub.service;

import com.forohub.dto.respuesta.CrearRespuestaRequest;
import com.forohub.dto.respuesta.RespuestaResponse;
import com.forohub.exception.AccesoDenegadoException;
import com.forohub.exception.RespuestaNoEncontradaException;
import com.forohub.exception.TopicoNoEncontradoException;
import com.forohub.model.EstadoTopico;
import com.forohub.model.Perfil;
import com.forohub.model.Respuesta;
import com.forohub.model.Usuario;
import com.forohub.repository.RespuestaRepository;
import com.forohub.repository.TopicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RespuestaService {

    private final RespuestaRepository respuestaRepository;
    private final TopicoRepository topicoRepository;

    @Transactional
    public RespuestaResponse crear(Long topicoId, CrearRespuestaRequest request, Usuario autor) {
        var topico = topicoRepository.findById(topicoId)
                .filter(t -> t.getActivo() && t.getEstado() == EstadoTopico.ABIERTO)
                .orElseThrow(() -> new TopicoNoEncontradoException(topicoId));

        var respuesta = Respuesta.builder()
                .mensaje(request.mensaje())
                .topico(topico)
                .autor(autor)
                .build();

        return RespuestaResponse.from(respuestaRepository.save(respuesta));
    }

    @Transactional(readOnly = true)
    public Page<RespuestaResponse> listarPorTopico(Long topicoId, Pageable pageable) {
        return respuestaRepository
                .findByTopicoIdOrderByFechaAsc(topicoId, pageable)
                .map(RespuestaResponse::from);
    }

    @Transactional
    public RespuestaResponse marcarSolucion(Long topicoId, Long respuestaId, Usuario usuario) {
        var respuesta = respuestaRepository.findById(respuestaId)
                .filter(r -> r.getTopico().getId().equals(topicoId))
                .orElseThrow(() -> new RespuestaNoEncontradaException(respuestaId));

        // Solo el autor del tópico o un admin puede marcar la solución
        var autorTopico = respuesta.getTopico().getAutor();
        if (!autorTopico.getId().equals(usuario.getId())
                && usuario.getPerfil() != Perfil.ADMIN) {
            throw new AccesoDenegadoException();
        }

        respuesta.marcarComoSolucion();
        return RespuestaResponse.from(respuesta);
    }

    @Transactional
    public void eliminar(Long respuestaId, Usuario usuario) {
        var respuesta = respuestaRepository.findById(respuestaId)
                .orElseThrow(() -> new RespuestaNoEncontradaException(respuestaId));

        if (!respuesta.getAutor().getId().equals(usuario.getId())
                && usuario.getPerfil() != Perfil.ADMIN) {
            throw new AccesoDenegadoException();
        }

        respuestaRepository.delete(respuesta);
    }
}
