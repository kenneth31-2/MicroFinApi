package com.example.microFin.repositories;

import com.example.microFin.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long>, JpaSpecificationExecutor<Client> {
    Optional<Client> findByClientCode(String clientCode);
    Optional<Client> findByNationalId(String nationalId);
    boolean existsByNationalId(String nationalId);
    boolean existsByPhone(String phone);
}
