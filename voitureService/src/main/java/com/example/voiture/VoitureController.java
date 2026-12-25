package com.example.voiture;

import feign.FeignException;
import jakarta.validation.Valid;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/voitures")
public class VoitureController {

    private static final Logger log = LoggerFactory.getLogger(VoitureController.class);

    private final VoitureRepository repository;
    private final ClientApi clientApi;

    public VoitureController(VoitureRepository repository, ClientApi clientApi) {
        this.repository = repository;
        this.clientApi = clientApi;
    }

    @GetMapping
    public List<VoitureDetails> lister() {
        return repository.findAll().stream().map(this::avecClient).toList();
    }

    @GetMapping("/{id}")
    public VoitureDetails trouver(@PathVariable Long id) {
        return repository.findById(id).map(this::avecClient)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Voiture introuvable"));
    }

    @GetMapping("/client/{clientId}")
    public List<Voiture> parClient(@PathVariable Long clientId) {
        return repository.findByClientId(clientId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VoitureDetails creer(@Valid @RequestBody Voiture voiture) {
        if (repository.existsByMatricule(voiture.getMatricule())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Matricule déjà utilisé");
        }
        ClientDto client;
        try {
            client = clientApi.trouver(voiture.getClientId());
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le client indiqué n'existe pas");
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "service-client indisponible");
        }
        return new VoitureDetails(repository.save(voiture), client);
    }

    private VoitureDetails avecClient(Voiture voiture) {
        try {
            return new VoitureDetails(voiture, clientApi.trouver(voiture.getClientId()));
        } catch (FeignException e) {
            log.warn("Client {} non récupéré : {}", voiture.getClientId(), e.getMessage());
            return new VoitureDetails(voiture, null);
        }
    }
}
