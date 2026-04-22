package com.forohub.controller;

import com.forohub.dto.topico.ActualizarTopicoRequest;
import com.forohub.dto.topico.CrearTopicoRequest;
import com.forohub.dto.topico.TopicoResponse;
import com.forohub.model.Usuario;
import com.forohub.service.TopicoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/topicos")
@RequiredArgsConstructor
@Tag(name = "Tópicos", description = "CRUD de tópicos del foro")
public class TopicoController {

    private final TopicoService topicoService;

    @GetMapping
    @Operation(summary = "Listar tópicos", description = "Soporta filtros por curso y estado, y paginación")
    public ResponseEntity<Page<TopicoResponse>> listar(
            @RequestParam(required = false) String curso,
            @RequestParam(required = false) String estado,
            @PageableDefault(size = 10, sort = "fecha", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(topicoService.listar(curso, estado, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener tópico por ID")
    public ResponseEntity<TopicoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(topicoService.buscarPorId(id));
    }

    @PostMapping
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Crear tópico", description = "Requiere autenticación")
    public ResponseEntity<TopicoResponse> crear(
            @RequestBody @Valid CrearTopicoRequest request,
            @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(topicoService.crear(request, usuario));
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Actualizar tópico", description = "Solo el autor puede editar")
    public ResponseEntity<TopicoResponse> actualizar(
            @PathVariable Long id,
            @RequestBody @Valid ActualizarTopicoRequest request,
            @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(topicoService.actualizar(id, request, usuario));
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearer-jwt")
    @Operation(summary = "Eliminar tópico", description = "Soft delete. Solo autor o admin")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id,
            @AuthenticationPrincipal Usuario usuario) {
        topicoService.eliminar(id, usuario);
        return ResponseEntity.noContent().build();
    }
}
