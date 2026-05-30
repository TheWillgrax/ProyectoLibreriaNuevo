package com.tulibreria.libreria.repository;

import com.tulibreria.libreria.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}