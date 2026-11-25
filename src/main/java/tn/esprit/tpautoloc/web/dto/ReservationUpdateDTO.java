package tn.esprit.tpautoloc.web.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/** Fields are optional so PUT can update only the supplied reservation data. */
@Getter
@Setter
@NoArgsConstructor
public class ReservationUpdateDTO {
    private Long clientId;
    private Long vehiculeId;
    private LocalDate dateDebut;
    private LocalDate dateFin;
}
