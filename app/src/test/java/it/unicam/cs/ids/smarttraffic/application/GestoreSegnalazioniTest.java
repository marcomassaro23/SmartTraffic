package it.unicam.cs.ids.smarttraffic.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import it.unicam.cs.ids.smarttraffic.core.Categoria;
import it.unicam.cs.ids.smarttraffic.core.Cittadino;
import it.unicam.cs.ids.smarttraffic.core.Segnalazione;
import it.unicam.cs.ids.smarttraffic.core.StatoSegnalazione;
import it.unicam.cs.ids.smarttraffic.core.TrattoStradale;

public class GestoreSegnalazioniTest {

    private List<Segnalazione> segnalazioniSalvate;
    private TrattoStradale tratto;
    private Optional<String> datiMappa;
    private GestoreSegnalazioni gestore;

    private final ServizioCartografico cartografia = new ServizioCartografico() {
        @Override
        public Optional<String> richiediDatiMappa() {
            return datiMappa;
        }

        @Override
        public List<String> cercaLuogo(String nome) {
            return List.of(nome);
        }
    };

    @BeforeEach
    void preparaDati() {
        segnalazioniSalvate = new ArrayList<>();
        tratto = new TrattoStradale("Via Roma");
        datiMappa = Optional.of("mappa");
        gestore = new GestoreSegnalazioni(
                new Cittadino("Marco"),
                new RepositorySegnalazioniDiProva(segnalazioniSalvate),
                () -> List.of(tratto),
                cartografia);
    }

    @Test
    void mostraITrattiSullaMappa() {
        Mappa mappa = gestore.avviaInvioSegnalazione().get();

        assertEquals(List.of(tratto), mappa.tratti());
    }

    @Test
    void nessunaMappaSeIlServizioNonRisponde() {
        datiMappa = Optional.empty();

        assertTrue(gestore.avviaInvioSegnalazione().isEmpty());
    }

    @Test
    void cercaUnLuogoPerNome() {
        assertEquals(List.of("Duomo"), gestore.cercaLuogo("Duomo"));
    }

    @Test
    void salvaLaSegnalazioneComeInviata() {
        gestore.selezionaTratto(tratto);
        gestore.inviaSegnalazione(Categoria.OSTACOLO, "Albero sulla strada");

        assertEquals(1, segnalazioniSalvate.size());
        assertEquals(tratto, segnalazioniSalvate.get(0).getTratto());
        assertEquals(StatoSegnalazione.INVIATA, segnalazioniSalvate.get(0).getStato());
    }

    @Test
    void nonSalvaSeMancaLaDescrizione() {
        gestore.selezionaTratto(tratto);

        assertThrows(IllegalArgumentException.class,
                () -> gestore.inviaSegnalazione(Categoria.OSTACOLO, ""));
        assertTrue(segnalazioniSalvate.isEmpty());
    }

    @Test
    void seAnnulloDevoRiscegliereIlTratto() {
        gestore.selezionaTratto(tratto);
        gestore.annullaInvio();

        assertThrows(NullPointerException.class,
                () -> gestore.inviaSegnalazione(Categoria.OSTACOLO, "Albero sulla strada"));
    }
}
