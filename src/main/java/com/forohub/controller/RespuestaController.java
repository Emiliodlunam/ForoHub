package com.forohub.controller;

import com.forohub.dto.respuesta.CrearRespuestaRequest;
import com.forohub.dto.respuesta.RespuestaResponse;
import com.forohub.model.Usuario;
import com.forohub.service.RespuestaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/topicos/{topicoId}/respuestas")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearer-jwt")
@Tag(name = "Respuestas", description = "Respuestas a tópicos")
public class RespuestaController {

    private final RespuestaService respuestaService;

    @GetMapping
    @Operation(summary = "Listar respuestas de un tópico")
    public ResponseEntity<Page<RespuestaResponse>> listar(
            @PathVariable Long topicoId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(respuestaService.listarPorTopico(topicoId, pageable));
    }

    @PostMapping
    @Operation(summary = "Responder a un tópico")
    public ResponseEntity<RespuestaResponse> crear(
            @PathVariable Long topicoId,
            @RequestBody @Valid CrearRespuestaRequest request,
            @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(respuestaService.crear(topicoId, request, usuario));
    }

    @PatchMapping("/{respuestaId}/solucion")
    @Operation(summary = "Marcar respuesta como solución",
               description = "Solo el autor del tópico o un admin puede hacerlo")
    public ResponseEntity<RespuestaResponse> marcarSolucion(
            @PathVariable Long topicoId,
            @PathVariable Long respuestaId,
            @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(respuestaService.marcarSolucion(topicoId, respuestaId, usuario));
    }

    @DeleteMapping("/{respuestaId}")
    @Operation(summary = "Eliminar respuesta")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long topicoId,
            @PathVariable Long respuestaId,
            @AuthenticationPrincipal Usuario usuario) {
        respuestaService.eliminar(respuestaId, usuario);
        return ResponseEntity.noContent().build();
    }
}
