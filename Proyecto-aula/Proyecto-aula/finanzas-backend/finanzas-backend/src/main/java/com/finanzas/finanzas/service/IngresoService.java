package com.finanzas.finanzas.service;

import com.finanzas.finanzas.model.Ingreso;
import com.finanzas.finanzas.model.Usuario;
import com.finanzas.finanzas.repository.IngresoRepository;
import com.finanzas.finanzas.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class IngresoService {

    @Autowired
    private IngresoRepository ingresoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // ── Agregar ingreso (asigna semestre automático) ───────────
    @Transactional
    public Ingreso agregar(Long usuarioId, Ingreso ingreso) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        // Asigna semestre del usuario si no se envió
        if (ingreso.getSemestre() == null) {
            ingreso.setSemestre(usuario.getSemestreActual());
        }

        // Guardar ingreso
        ingreso.setUsuario(usuario);

        // Si tiene porcentaje de ahorro configured, separar ahorro
        if (usuario.getPorcentajeAhorro() != null && usuario.getPorcentajeAhorro() > 0) {
            double montoAhorro = ingreso.getMonto() * (usuario.getPorcentajeAhorro() / 100.0);
            double montoDisponible = ingreso.getMonto() - montoAhorro;

            // Guardar el monto disponible (sin ahorro)
            ingreso.setMonto(montoDisponible);

            // Acumular ahorro
            double nuevoAhorro = usuario.getMontoAhorrado() + montoAhorro;
            usuario.setMontoAhorrado(nuevoAhorro);
            usuarioRepository.save(usuario);
        }

        return ingresoRepository.save(ingreso);
    }

    // ── Listar ingresos de un usuario ─────────────────────────
    public List<Ingreso> listar(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));
        return ingresoRepository.findByUsuarioOrderByFechaDesc(usuario);
    }

    // ── Listar por semestre ─────────────────────────────────────
    public List<Ingreso> listarPorSemestre(Long usuarioId, Integer semestre) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));
        return ingresoRepository.findByUsuarioAndSemestreOrderByFechaDesc(usuario, semestre);
    }

    // ── Ingresos del mes actual ────────────────────────────────
    public List<Ingreso> listarMesActual(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));
        return ingresoRepository.findIngresosMesActual(usuario);
    }

    // ── Ingresos semanales ─────────────────────────────────────
    public List<Ingreso> listarSemanales(Long usuarioId, LocalDate fechaInicio, LocalDate fechaFin) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));
        return ingresoRepository.findIngresosSemanales(usuario, fechaInicio, fechaFin);
    }

    // ── Total de ingresos ──────────────────────────────────────
    public Double totalIngresos(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));
        return ingresoRepository.sumMontoByUsuario(usuario);
    }

    // ── Total por semestre ─────────────────────────────────────
    public Double totalPorSemestre(Long usuarioId, Integer semestre) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));
        return ingresoRepository.sumMontoByUsuarioAndSemestre(usuario, semestre);
    }

    // ── Editar ingreso ─────────────────────────────────────────
    public Ingreso editar(Long id, Ingreso datosNuevos) {
        Ingreso ingreso = ingresoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ingreso no encontrado."));
        ingreso.setMonto(datosNuevos.getMonto());
        ingreso.setDescripcion(datosNuevos.getDescripcion());
        ingreso.setFecha(datosNuevos.getFecha());
        ingreso.setCategoria(datosNuevos.getCategoria());
        ingreso.setSemestre(datosNuevos.getSemestre());
        return ingresoRepository.save(ingreso);
    }

    // ── Eliminar ingreso ───────────────────────────────────────
    public void eliminar(Long id) {
        if (!ingresoRepository.existsById(id)) {
            throw new RuntimeException("Ingreso no encontrado.");
        }
        ingresoRepository.deleteById(id);
    }
}