package com.example.voiture;

/** Partie du client utile au service voiture. */
public record ClientDto(Long id, String nom, String prenom, String email, String ville, String categorie) {
}
