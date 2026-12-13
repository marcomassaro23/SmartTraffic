package it.unicam.cs.ids.smarttraffic.infrastructure;

import java.util.ArrayList;
import java.util.List;

import it.unicam.cs.ids.smarttraffic.application.RepositorySegnalazioni;
import it.unicam.cs.ids.smarttraffic.core.Segnalazione;
import it.unicam.cs.ids.smarttraffic.core.StatoSegnalazione;

public class RepositorySegnalazioniInMemoria implements RepositorySegnalazioni {

    private final List<Segnalazione> segnalazioniSalvate = new ArrayList<>();

    @Override
    public void salva(Segnalazione segnalazione) {
        if (!segnalazioniSalvate.contains(segnalazione)) {
            segnalazioniSalvate.add(segnalazione);
        }
    }

    @Override
    public List<Segnalazione> cercaPerStato(StatoSegnalazione stato) {
        return segnalazioniSalvate.stream()
                .filter(segnalazione -> segnalazione.getStato() == stato)
                .toList();
    }
}
