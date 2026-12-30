package it.unicam.cs.ids.smarttraffic.application;

import it.unicam.cs.ids.smarttraffic.core.Categoria;
import it.unicam.cs.ids.smarttraffic.core.Cittadino;
import it.unicam.cs.ids.smarttraffic.core.Mappa;
import it.unicam.cs.ids.smarttraffic.core.Segnalazione;
import it.unicam.cs.ids.smarttraffic.core.StatoSegnalazione;
import it.unicam.cs.ids.smarttraffic.core.TrattoStradale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class GestoreSegnalazioniTest {

    private Cittadino cittadino;
    private TrattoStradale tratto;
    private List<Segnalazione> segnalazioniSalvate;
    private Optional<String> datiMappa;
    private GestoreSegnalazioni gestore;

    private final RepositorySegnalazioni repositorySegnalazioni = new RepositorySegnalazioni() {
        @Override
        public void salva(Segnalazione segnalazione) {
            segnalazioniSalvate.add(segnalazione);
        }

        @Override
        public List<Segnalazione> cercaPerStato(StatoSegnalazione stato) {
            return List.of();
        }
    };

    private final ServizioCartografico servizioCartografico = new ServizioCartografico() {
        @Override
        public Optional<String> richiediDatiMappa() {
            return datiMappa;
        }

        @Override
        public List<String> cercaLuogo(String nome) {
            return nome.equals("Via Roma") ? List.of(nome) : List.of();
        }
    };

    @BeforeEach
    void preparaDati() {
        cittadino = new Cittadino();
        tratto = new TrattoStradale("Via Roma");
        segnalazioniSalvate = new ArrayList<>();
        datiMappa = Optional.of("mappa");
        gestore = new GestoreSegnalazioni(cittadino, repositorySegnalazioni, () -> List.of(tratto),
                servizioCartografico);
    }

    @Test
    void mostraLaMappaConITrattiRegistrati() {
        Mappa mappa = gestore.avviaInvioSegnalazione().orElseThrow();

        assertEquals("mappa", mappa.dati());
        assertEquals(List.of(tratto), mappa.tratti());
    }

    @Test
    void nessunaMappaSeIlSistemaCartograficoNonLaFornisce() {
        datiMappa = Optional.empty();

        assertTrue(gestore.avviaInvioSegnalazione().isEmpty());
    }

    @Test
    void cercaUnLuogoPerNome() {
        assertEquals(List.of("Via Roma"), gestore.cercaLuogo("Via Roma"));
        assertTrue(gestore.cercaLuogo("Via Inesistente").isEmpty());
    }

    @Test
    void registraLaSegnalazioneInviata() {
        gestore.selezionaTratto(tratto);
        gestore.inviaSegnalazione(Categoria.INCIDENTE, "Tamponamento");

        assertEquals(1, segnalazioniSalvate.size());
        Segnalazione segnalazione = segnalazioniSalvate.getFirst();
        assertEquals(StatoSegnalazione.INVIATA, segnalazione.getStato());
        assertEquals(cittadino, segnalazione.getCittadino());
        assertEquals(tratto, segnalazione.getTratto());
        assertEquals(Categoria.INCIDENTE, segnalazione.getCategoria());
        assertEquals("Tamponamento", segnalazione.getDescrizione());
    }

    @Test
    void dopoUnaDescrizioneVuotaSiPuoRiprovare() {
        gestore.selezionaTratto(tratto);

        assertThrows(IllegalArgumentException.class, () -> gestore.inviaSegnalazione(Categoria.INCIDENTE, " "));
        assertTrue(segnalazioniSalvate.isEmpty());

        gestore.inviaSegnalazione(Categoria.INCIDENTE, "Tamponamento");
        assertEquals(1, segnalazioniSalvate.size());
    }

    @Test
    void annullareLInvioNonRegistraNulla() {
        gestore.selezionaTratto(tratto);
        gestore.annullaInvio();

        assertThrows(IllegalStateException.class,
                () -> gestore.inviaSegnalazione(Categoria.INCIDENTE, "Tamponamento"));
        assertTrue(segnalazioniSalvate.isEmpty());
    }

    @Test
    void ogniInvioRichiedeUnNuovoTratto() {
        gestore.selezionaTratto(tratto);
        gestore.inviaSegnalazione(Categoria.INCIDENTE, "Tamponamento");

        assertThrows(IllegalStateException.class,
                () -> gestore.inviaSegnalazione(Categoria.OSTACOLO, "Albero caduto"));
    }

    @Test
    void rifiutaTrattoNullo() {
        assertThrows(NullPointerException.class, () -> gestore.selezionaTratto(null));
    }
}
