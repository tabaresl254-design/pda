package com.finanzas.finanzas.controller;

import com.finanzas.finanzas.model.Usuario;
import com.finanzas.finanzas.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/semestre")
@CrossOrigin(origins = "*")
public class SemestreController {

    @Autowired
    private UsuarioService usuarioService;

    // PUT /api/semestre/{usuarioId}
    // Body: { semestreActual: 2, fechaInicioSemestre: "2026-01-15", fechaFinSemestre: "2026-06-30", porcentajeAhorro: 15 }
    @PutMapping("/{usuarioId}")
    public ResponseEntity<?> configurarSemestre(
            @PathVariable Long usuarioId,
            @RequestBody Map<String, Object> datos) {
        try {
            Integer semestre = (Integer) datos.get("semestreActual");
            String fechaInicioStr = (String) datos.get("fechaInicioSemestre");
            String fechaFinStr = (String) datos.get("fechaFinSemestre");
            Double porcentaje = datos.get("porcentajeAhorro") != null
                    ? ((Number) datos.get("porcentajeAhorro")).doubleValue()
                    : null;

            Usuario usuario = usuarioService.configurarSemestre(
                    usuarioId, semestre, fechaInicioStr, fechaFinStr, porcentaje);

            return ResponseEntity.ok(usuario);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Datos inválidos."));
        }
    }

    // GET /api/semestre/{usuarioId}
    @GetMapping("/{usuarioId}")
    public ResponseEntity<?> obtenerSemestre(@PathVariable Long usuarioId) {
        return usuarioService.buscarPorId(usuarioId)
                .map(u -> ResponseEntity.ok(Map.of(
                        "semestreActual", u.getSemestreActual() != null ? u.getSemestreActual() : 1,
                        "fechaInicioSemestre", u.getFechaInicioSemestre() != null ? u.getFechaInicioSemestre().toString() : "",
                        "fechaFinSemestre", u.getFechaFinSemestre() != null ? u.getFechaFinSemestre().toString() : "",
                        "porcentajeAhorro", u.getPorcentajeAhorro() != null ? u.getPorcentajeAhorro() : 10.0,
                        "montoAhorrado", u.getMontoAhorrado() != null ? u.getMontoAhorrado() : 0.0
                )))
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/semestre/{usuarioId}/ahorrar
    // Body: { monto: 50000 }
    @PostMapping("/{usuarioId}/ahorrar")
    public ResponseEntity<?> ahorrar(
            @PathVariable Long usuarioId,
            @RequestBody Map<String, Double> body) {
        try {
            Double monto = body.get("monto");
            if (monto == null || monto <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "Monto inválido."));
            }
            Usuario usuario = usuarioService.agregarAhorro(usuarioId, monto);
            return ResponseEntity.ok(Map.of(
                    "mensaje", "Ahorro registrado.",
                    "montoAhorrado", usuario.getMontoAhorrado()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // POST /api/semestre/{usuarioId}/retirar-ahorro
    // Body: { monto: 20000 }
    @PostMapping("/{usuarioId}/retirar-ahorro")
    public ResponseEntity<?> retirarAhorro(
            @PathVariable Long usuarioId,
            @RequestBody Map<String, Double> body) {
        try {
            Double monto = body.get("monto");
            if (monto == null || monto <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "Monto inválido."));
            }
            Usuario usuario = usuarioService.retirarAhorro(usuarioId, monto);
            return ResponseEntity.ok(Map.of(
                    "mensaje", "Retiro exitoso.",
                    "montoAhorrado", usuario.getMontoAhorrado()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}