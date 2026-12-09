package com.example.oportunidades_service.repository;

import com.example.oportunidades_service.model.Oportunidad;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OportunidadRepository extends JpaRepository<Oportunidad, Long> {
}
