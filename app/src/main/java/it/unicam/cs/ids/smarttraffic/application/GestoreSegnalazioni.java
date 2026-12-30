package it.unicam.cs.ids.smarttraffic.application;

import it.unicam.cs.ids.smarttraffic.core.Categoria;
import it.unicam.cs.ids.smarttraffic.core.Cittadino;
import it.unicam.cs.ids.smarttraffic.core.Mappa;
import it.unicam.cs.ids.smarttraffic.core.Segnalazione;
import it.unicam.cs.ids.smarttraffic.core.TrattoStradale;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class GestoreSegnalazioni {

    private final Cittadino cittadino;
    private final RepositorySegnalazioni repositorySegnalazioni;
    private final RepositoryTratti repositoryTratti;
    private final ServizioCartografico servizioCartografico;
    private TrattoStradale tratto;

    public GestoreSegnalazioni(Cittadino cittadino, RepositorySegnalazioni repositorySegnalazioni,
                               RepositoryTratti repositoryTratti, ServizioCartografico servizioCartografico) {
        this.cittadino = Objects.requireNonNull(cittadino, "Il cittadino è obbligatorio");
        this.repositorySegnalazioni = repositorySegnalazioni;
        this.repositoryTratti = repositoryTratti;
        this.servizioCartografico = servizioCartografico;
    }

    public Optional<Mappa> avviaInvioSegnalazione() {
        return servizioCartografico.richiediDatiMappa().map(this::aggiungiTrattiAllaMappa);
    }

    private Mappa aggiungiTrattiAllaMappa(String dati) {
        return new Mappa(dati, repositoryTratti.elencaTratti());
    }

    public List<String> cercaLuogo(String nome) {
        return servizioCartografico.cercaLuogo(nome);
    }

    public void selezionaTratto(TrattoStradale tratto) {
        this.tratto = Objects.requireNonNull(tratto, "Il tratto stradale è obbligatorio");
    }

    public void inviaSegnalazione(Categoria categoria, String descrizione) {
        if (tratto == null) {
            throw new IllegalStateException("Nessun tratto stradale selezionato");
        }
        repositorySegnalazioni.salva(new Segnalazione(cittadino, tratto, categoria, descrizione));
        tratto = null;
    }

    public void annullaInvio() {
        tratto = null;
    }
}
