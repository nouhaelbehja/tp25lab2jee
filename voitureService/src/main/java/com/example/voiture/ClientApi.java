package com.example.voiture;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Aucune adresse fixe : "service-client" est résolu par Consul. */
@FeignClient(name = "service-client")
public interface ClientApi {

    @GetMapping("/api/clients/{id}")
    ClientDto trouver(@PathVariable("id") Long id);
}
