package tn.esprit.autoloc.repository;

public record AgenceVehiculeCountDTO(
        Long idAgence,
        String nom,
        Long nombreVehicules
) {}
