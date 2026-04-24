package com.finanzas.finanzas.controller;

import com.finanzas.finanzas.model.Reporte;
import com.finanzas.finanzas.service.ReporteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reportes")
@CrossOrigin(origins = "*")
public class ReporteController {

    @Autowired
    private ReporteService reporteService;

    // POST /api/reportes/{usuarioId}
    @PostMapping("/{usuarioId}")
    public ResponseEntity<?> guardarReporte(
            @PathVariable Long usuarioId,
            @RequestBody Reporte reporte) {
        try {
            Reporte nuevo = reporteService.guardarReporte(usuarioId, reporte);
            return ResponseEntity.ok(nuevo);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // GET /api/reportes/{usuarioId}
    @GetMapping("/{usuarioId}")
    public ResponseEntity<List<Reporte>> listarReportes(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(reporteService.obtenerReportesPorUsuario(usuarioId));
    }

    // DELETE /api/reportes/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarReporte(@PathVariable Long id) {
        try {
            reporteService.eliminarReporte(id);
            return ResponseEntity.ok(Map.of("mensaje", "Reporte eliminado correctamente."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
