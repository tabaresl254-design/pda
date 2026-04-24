package com.finanzas.finanzas.service;

import com.finanzas.finanzas.model.Usuario;
import com.finanzas.finanzas.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    // ── Registro ──────────────────────────────────────────────
    public Usuario registrar(Usuario usuario) {
        if (usuarioRepository.existsByNombre(usuario.getNombre())) {
            throw new RuntimeException("El nombre de usuario ya existe.");
        }
        if (usuarioRepository.existsBynDoc(usuario.getNDoc())) {
            throw new RuntimeException("El número de documento ya está registrado.");
        }
        // Valores por defecto para semestre y ahorro
        if (usuario.getSemestreActual() == null) {
            usuario.setSemestreActual(1);
        }
        if (usuario.getPorcentajeAhorro() == null) {
            usuario.setPorcentajeAhorro(10.0);
        }
        if (usuario.getMontoAhorrado() == null) {
            usuario.setMontoAhorrado(0.0);
        }
        return usuarioRepository.save(usuario);
    }

    // ── Login ─────────────────────────────────────────────────
    public Optional<Usuario> login(String nombre, String contrasena) {
        return usuarioRepository.findByNombre(nombre)
                .filter(u -> u.getContrasena().equals(contrasena));
    }

    // ── Buscar por ID ─────────────────────────────────────────
    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    // ── Listar todos ──────────────────────────────────────────
    public java.util.List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    // ── Actualizar perfil ─────────────────────────────────────
    public Usuario actualizar(Long id, Usuario datosNuevos) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        usuario.setApellido(datosNuevos.getApellido());
        usuario.setUniversidad(datosNuevos.getUniversidad());
        // Solo actualizar contraseña si se envía una nueva
        if (datosNuevos.getContrasena() != null && !datosNuevos.getContrasena().isBlank()) {
            usuario.setContrasena(datosNuevos.getContrasena());
        }
        return usuarioRepository.save(usuario);
    }

    // ── Configurar semestre ──────────────────────────────────
    public Usuario configurarSemestre(Long id, Integer semestre, String fechaInicioStr,
                                       String fechaFinStr, Double porcentajeAhorro) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        if (semestre != null) {
            usuario.setSemestreActual(semestre);
        }
        if (fechaInicioStr != null && !fechaInicioStr.isBlank()) {
            try {
                usuario.setFechaInicioSemestre(LocalDate.parse(fechaInicioStr));
            } catch (DateTimeParseException e) {
                throw new RuntimeException("Formato de fecha inicio inválido. Use YYYY-MM-DD.");
            }
        }
        if (fechaFinStr != null && !fechaFinStr.isBlank()) {
            try {
                usuario.setFechaFinSemestre(LocalDate.parse(fechaFinStr));
            } catch (DateTimeParseException e) {
                throw new RuntimeException("Formato de fecha fin inválido. Use YYYY-MM-DD.");
            }
        }
        if (porcentajeAhorro != null && porcentajeAhorro >= 0 && porcentajeAhorro <= 100) {
            usuario.setPorcentajeAhorro(porcentajeAhorro);
        }

        return usuarioRepository.save(usuario);
    }

    // ── Agregar ahorro ────────────────────────────────────────
    public Usuario agregarAhorro(Long id, Double monto) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));
        double nuevo = usuario.getMontoAhorrado() + monto;
        usuario.setMontoAhorrado(nuevo);
        return usuarioRepository.save(usuario);
    }

    // ── Retirar ahorro ────────────────────────────────────────
    public Usuario retirarAhorro(Long id, Double monto) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));
        if (monto > usuario.getMontoAhorrado()) {
            throw new RuntimeException("No tienes suficiente ahorro para retirar esa cantidad.");
        }
        double nuevo = usuario.getMontoAhorrado() - monto;
        usuario.setMontoAhorrado(nuevo);
        return usuarioRepository.save(usuario);
    }
}