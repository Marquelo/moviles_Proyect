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

    // Deben llamarse igual que en OportunidadEntity de la app
    private String fechaEvento = "";
    private String comuna = "";
    private String organizacion = "";
    private String contactoNombre = "";
    private String contactoMedio = "";
    private String publicoEsperado = "";
    private String responsable = "";
    @Column(length = 1000) private String proximaAccion = "";
    @Column(length = 1000) private String condicionesActivacion = "";
    @Column(length = 1000) private String resultadoActivacion = "";
    @Column(length = 2000) private String historialCambios = "";

    private Double latitud;
    private Double longitud;
    private String fotoPath;
}