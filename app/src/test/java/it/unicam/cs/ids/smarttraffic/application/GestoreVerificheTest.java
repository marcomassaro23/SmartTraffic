package it.unicam.cs.ids.smarttraffic.application;

import it.unicam.cs.ids.smarttraffic.core.Categoria;
import it.unicam.cs.ids.smarttraffic.core.Cittadino;
import it.unicam.cs.ids.smarttraffic.core.Notifica;
import it.unicam.cs.ids.smarttraffic.core.OperatoreDellaViabilita;
import it.unicam.cs.ids.smarttraffic.core.Segnalazione;
import it.unicam.cs.ids.smarttraffic.core.StatoSegnalazione;
import it.unicam.cs.ids.smarttraffic.core.TrattoStradale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GestoreVerificheTest {

    private Cittadino cittadino;
    private OperatoreDellaViabilita operatore;
    private Segnalazione segnalazione;
    private List<Segnalazione> segnalazioni;
    private List<Segnalazione> segnalazioniSalvate;
    private List<Notifica> notificheInviate;
    private boolean servizioRaggiungibile;
    private GestoreVerifiche gestore;

    private final RepositorySegnalazioni repositorySegnalazioni = new RepositorySegnalazioni() {
        @Override
        public void salva(Segnalazione segnalazione) {
            segnalazioniSalvate.add(segnalazione);
        }

        @Override
        public List<Segnalazione> cercaPerStato(StatoSegnalazione stato) {
            return segnalazioni.stream().filter(presente -> presente.getStato() == stato).toList();
        }
    };

    private final ServizioNotifiche servizioNotifiche = notifica -> {
        if (servizioRaggiungibile) {
            notificheInviate.add(notifica);
        }
        return servizioRaggiungibile;
    };

    @BeforeEach
    void preparaDati() {
        cittadino = new Cittadino();
        operatore = new OperatoreDellaViabilita();
        segnalazione = new Segnalazione(cittadino, new TrattoStradale("Via Roma"), Categoria.OSTACOLO,
                "Albero caduto");
        segnalazioni = new ArrayList<>(List.of(segnalazione));
        segnalazioniSalvate = new ArrayList<>();
        notificheInviate = new ArrayList<>();
        servizioRaggiungibile = true;
        gestore = new GestoreVerifiche(operatore, repositorySegnalazioni, servizioNotifiche);
    }

    @Test
    void elencaSoloLeSegnalazioniInviate() {
        Segnalazione giaPresa = new Segnalazione(cittadino, new TrattoStradale("Via Verdi"), Categoria.ALTRO,
                "Semaforo spento");
        giaPresa.prendiInCarico(new OperatoreDellaViabilita());
        segnalazioni.add(giaPresa);

        assertEquals(List.of(segnalazione), gestore.elencaSegnalazioniInviate());
    }

    @Test
    void nessunaSegnalazioneDaPrendereInCarico() {
        segnalazioni.clear();

        assertTrue(gestore.elencaSegnalazioniInviate().isEmpty());
    }

    @Test
    void prendeInCaricoLaSegnalazioneSelezionata() {
        gestore.selezionaSegnalazione(segnalazione);

        assertTrue(gestore.prendiInCarico());

        assertEquals(StatoSegnalazione.IN_VERIFICA, segnalazione.getStato());
        assertEquals(operatore, segnalazione.getOperatore());
        assertEquals(List.of(segnalazione), segnalazioniSalvate);
    }

    @Test
    void avvisaIlCittadinoDellaPresaInCarico() {
        gestore.selezionaSegnalazione(segnalazione);
        gestore.prendiInCarico();

        assertEquals(1, notificheInviate.size());
        assertEquals(cittadino, notificheInviate.getFirst().destinatario());
        assertTrue(gestore.getNotificheDaInviare().isEmpty());
    }

    @Test
    void segnalaSeUnAltroOperatoreLHaGiaPresaInCarico() {
        OperatoreDellaViabilita altroOperatore = new OperatoreDellaViabilita();
        gestore.selezionaSegnalazione(segnalazione);
        segnalazione.prendiInCarico(altroOperatore);

        assertFalse(gestore.prendiInCarico());

        assertEquals(altroOperatore, segnalazione.getOperatore());
        assertTrue(segnalazioniSalvate.isEmpty());
        assertTrue(notificheInviate.isEmpty());
    }

    @Test
    void conservaLaNotificaSeIlServizioNonERaggiungibile() {
        servizioRaggiungibile = false;
        gestore.selezionaSegnalazione(segnalazione);

        assertTrue(gestore.prendiInCarico());

        assertEquals(StatoSegnalazione.IN_VERIFICA, segnalazione.getStato());
        assertEquals(1, gestore.getNotificheDaInviare().size());
        assertEquals(cittadino, gestore.getNotificheDaInviare().getFirst().destinatario());
    }

    @Test
    void annullareNonModificaLaSegnalazione() {
        gestore.selezionaSegnalazione(segnalazione);
        gestore.annullaOperazione();

        assertThrows(IllegalStateException.class, () -> gestore.prendiInCarico());
        assertEquals(StatoSegnalazione.INVIATA, segnalazione.getStato());
    }

    @Test
    void rifiutaSegnalazioneNulla() {
        assertThrows(NullPointerException.class, () -> gestore.selezionaSegnalazione(null));
    }
}
