package com.example.client;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {

    List<Client> findByVilleIgnoreCase(String ville);

    boolean existsByEmail(String email);
}
