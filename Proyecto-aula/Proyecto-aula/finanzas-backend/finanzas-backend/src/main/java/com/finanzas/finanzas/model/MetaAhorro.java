package com.finanzas.finanzas.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "metas_ahorro")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MetaAhorro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relación con el usuario
    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private String nombre; // ej: "Laptop", "Viaje", "Emergencias"

    @Column(name = "monto_objetivo", nullable = false)
    private Double montoObjetivo; // Cuánto quiere ahorrar

    @Column(name = "monto_actual")
    private Double montoActual = 0.0; // Cuánto lleva ahorrado

    @Column(name = "fecha_limite")
    private LocalDate fechaLimite; // Fecha meta para lograrlo

    @Column
    private String estado; // "EN_PROGRESO", "COMPLETADA", "CANCELADA"

    // ── Semestre ────────────────────────────────────────────────
    @Column
    private Integer semestre; // ej: 1, 2, 3, etc.
}
