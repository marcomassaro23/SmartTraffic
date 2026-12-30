package it.unicam.cs.ids.smarttraffic.application;

import it.unicam.cs.ids.smarttraffic.core.Avviso;
import it.unicam.cs.ids.smarttraffic.core.Chiusura;
import it.unicam.cs.ids.smarttraffic.core.DettagliTratto;
import it.unicam.cs.ids.smarttraffic.core.Mappa;
import it.unicam.cs.ids.smarttraffic.core.TrattoStradale;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class GestoreConsultazione {

    private final RepositoryTratti repositoryTratti;
    private final RepositoryChiusure repositoryChiusure;
    private final RepositoryAvvisi repositoryAvvisi;
    private final ServizioCartografico cartografia;

    public GestoreConsultazione(RepositoryTratti repositoryTratti, RepositoryChiusure repositoryChiusure,
                                RepositoryAvvisi repositoryAvvisi, ServizioCartografico cartografia) {
        this.repositoryTratti = repositoryTratti;
        this.repositoryChiusure = repositoryChiusure;
        this.repositoryAvvisi = repositoryAvvisi;
        this.cartografia = cartografia;
    }

    // ---------- UC01: Consultare la viabilità ----------

    public Optional<Mappa> consultaViabilita() {
        return cartografia.richiediDatiMappa().map(this::aggiungiDatiAllaMappa);
    }

    public List<String> cercaTratto(String nome) { return cartografia.cercaLuogo(nome); }

    public DettagliTratto selezionaTratto(TrattoStradale tratto) {
        Objects.requireNonNull(tratto, "Il tratto stradale è obbligatorio");
        List<Chiusura> chiusure = chiusureAttive().stream()
                .filter(chiusura -> chiusura.getTratto().equals(tratto))
                .toList();
        List<Avviso> avvisi = repositoryAvvisi.elencaAvvisi().stream()
                .filter(avviso -> avviso.getTratto().equals(tratto))
                .toList();
        return new DettagliTratto(tratto.getStato(), chiusure, avvisi);
    }

    private Mappa aggiungiDatiAllaMappa(String dati) {
        return new Mappa(dati, repositoryTratti.elencaTratti(), chiusureAttive(),
                repositoryAvvisi.elencaAvvisi());
    }

    private List<Chiusura> chiusureAttive() {
        return repositoryChiusure.elencaChiusure().stream()
                .filter(Chiusura::isAttiva)
                .toList();
    }
}
