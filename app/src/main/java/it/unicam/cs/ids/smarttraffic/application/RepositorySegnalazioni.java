package it.unicam.cs.ids.smarttraffic.application;

import it.unicam.cs.ids.smarttraffic.core.Segnalazione;
import it.unicam.cs.ids.smarttraffic.core.StatoSegnalazione;

import java.util.List;

public interface RepositorySegnalazioni {
    void salva(Segnalazione segnalazione);
    List<Segnalazione> cercaPerStato(StatoSegnalazione stato);
}
