package tn.driveeasy.location.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.*;

public class RequestDtos {
    public record CreateRental(@NotNull Long clientId, @NotNull Long vehiculeId,
                               @NotNull LocalDate dateDebut, @NotNull LocalDate dateFinPrevue) {}
    public record StartRental(@NotNull @PositiveOrZero(message="Le kilométrage de départ doit être positif ou nul") Long kmDepart) {}
    public record ReturnRental(@NotNull @Positive Long kmRetour, LocalDate dateRetourEffectif) {}
}
