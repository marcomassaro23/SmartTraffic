package it.unicam.cs.ids.smarttraffic.application;

import java.util.List;

import it.unicam.cs.ids.smarttraffic.core.Segnalazione;
import it.unicam.cs.ids.smarttraffic.core.StatoSegnalazione;

public interface RepositorySegnalazioni {
    void salva(Segnalazione segnalazione);
    List<Segnalazione> cercaPerStato(StatoSegnalazione stato);
}
