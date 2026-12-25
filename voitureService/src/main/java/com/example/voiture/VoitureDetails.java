package com.example.voiture;

/** Voiture accompagnée de son client ; client est null si service-client ne répond pas. */
public record VoitureDetails(Voiture voiture, ClientDto client) {
}
