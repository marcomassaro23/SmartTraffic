package it.unicam.cs.ids.smarttraffic.application;

import java.util.List;
import java.util.Optional;

import it.unicam.cs.ids.smarttraffic.core.Categoria;
import it.unicam.cs.ids.smarttraffic.core.Cittadino;
import it.unicam.cs.ids.smarttraffic.core.Segnalazione;
import it.unicam.cs.ids.smarttraffic.core.TrattoStradale;

public class GestoreSegnalazioni {

    private final Cittadino cittadino;
    private final RepositorySegnalazioni repositorySegnalazioni;
    private final RepositoryTratti repositoryTratti;
    private final ServizioCartografico cartografia;
    private TrattoStradale tratto;

    public GestoreSegnalazioni(Cittadino cittadino, RepositorySegnalazioni repositorySegnalazioni,
            RepositoryTratti repositoryTratti, ServizioCartografico cartografia) {
        this.cittadino = cittadino;
        this.repositorySegnalazioni = repositorySegnalazioni;
        this.repositoryTratti = repositoryTratti;
        this.cartografia = cartografia;
    }

    public Optional<Mappa> avviaInvioSegnalazione() {
        annullaInvio();
        return cartografia.richiediDatiMappa().map(this::aggiungiTrattiAllaMappa);
    }

    public List<String> cercaLuogo(String nome) { return cartografia.cercaLuogo(nome); }

    public void selezionaTratto(TrattoStradale tratto) { this.tratto = tratto; }

    public void annullaInvio() { tratto = null; }

    public void inviaSegnalazione(Categoria categoria, String descrizione) {
        repositorySegnalazioni.salva(new Segnalazione(cittadino, tratto, categoria, descrizione));
    }

    private Mappa aggiungiTrattiAllaMappa(String dati) {
        return new Mappa(dati, repositoryTratti.elencaTratti());
    }
}
