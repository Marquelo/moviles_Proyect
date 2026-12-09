package com.example.oportunidades_service.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "oportunidades")
@Getter @Setter @NoArgsConstructor
public class Oportunidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank private String nombre;
    @NotBlank private String tipo;
    @Column(length = 1000) private String descripcion;
    private String fuente;
    @NotBlank private String prioridad;
    private String potencial;
    @NotBlank private String estado;
    @Column(length = 1000) private String observaciones;
    private Double latitud;
    private Double longitud;
    private String fotoPath;
}