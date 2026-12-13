package it.unicam.cs.ids.smarttraffic.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.ArrayList;

import it.unicam.cs.ids.smarttraffic.core.Categoria;
import it.unicam.cs.ids.smarttraffic.core.Cittadino;
import it.unicam.cs.ids.smarttraffic.core.Notifica;
import it.unicam.cs.ids.smarttraffic.core.OperatoreDellaViabilita;
import it.unicam.cs.ids.smarttraffic.core.Segnalazione;
import it.unicam.cs.ids.smarttraffic.core.StatoSegnalazione;
import it.unicam.cs.ids.smarttraffic.core.TrattoStradale;

public class GestoreVerificheTest {

    private Cittadino cittadino;
    private OperatoreDellaViabilita operatore;
    private Segnalazione segnalazione;
    private List<Notifica> notificheInviate;
    private boolean notificheRaggiungibili;
    private GestoreVerifiche gestore;

    @BeforeEach
    void preparaDati() {
        cittadino = new Cittadino("Marco");
        operatore = new OperatoreDellaViabilita("Luca");
        segnalazione = new Segnalazione(
                cittadino, new TrattoStradale("Via Roma"), Categoria.OSTACOLO, "Albero sulla strada");
        notificheInviate = new ArrayList<>();
        notificheRaggiungibili = true;
        gestore = new GestoreVerifiche(
                operatore,
                new RepositorySegnalazioniDiProva(new ArrayList<>(List.of(segnalazione))),
                notifica -> {
                    if (notificheRaggiungibili) {
                        notificheInviate.add(notifica);
                    }
                    return notificheRaggiungibili;
                });
        gestore.selezionaSegnalazione(segnalazione);
    }

    @Test
    void elencaLeSegnalazioniInviate() {
        assertEquals(List.of(segnalazione), gestore.elencaSegnalazioniInviate());
    }

    @Test
    void presaInCarico() {
        assertTrue(gestore.prendiInCarico());
        assertEquals(StatoSegnalazione.IN_VERIFICA, segnalazione.getStato());
        assertTrue(gestore.elencaSegnalazioniInviate().isEmpty());
    }

    @Test
    void avvisaIlCittadino() {
        gestore.prendiInCarico();

        assertEquals(1, notificheInviate.size());
        assertEquals(cittadino, notificheInviate.get(0).destinatario());
    }

    @Test
    void giaPresaInCarico() {
        gestore.prendiInCarico();

        assertFalse(gestore.prendiInCarico());
        assertEquals(1, notificheInviate.size());
    }

    @Test
    void notificheNonRaggiungibili() {
        notificheRaggiungibili = false;

        assertTrue(gestore.prendiInCarico());
        assertEquals(1, gestore.getNotificheDaInviare().size());
    }

    @Test
    void seAnnulloDevoRiselezionare() {
        gestore.annullaOperazione();

        assertThrows(NullPointerException.class, () -> gestore.prendiInCarico());
        assertEquals(StatoSegnalazione.INVIATA, segnalazione.getStato());
    }

    @Test
    void elencaLeSegnalazioniInVerifica() {
        segnalazione.prendiInCarico(operatore);

        assertEquals(List.of(segnalazione), gestore.elencaSegnalazioniInVerifica());
    }

    @Test
    void nonElencaQuelleDiAltriOperatori() {
        segnalazione.prendiInCarico(new OperatoreDellaViabilita("Sara"));

        assertTrue(gestore.elencaSegnalazioniInVerifica().isEmpty());
    }

    @Test
    void concludeComeRisolta() {
        segnalazione.prendiInCarico(operatore);

        gestore.concludiVerifica(StatoSegnalazione.RISOLTA);

        assertEquals(StatoSegnalazione.RISOLTA, segnalazione.getStato());
    }

    @Test
    void concludeComeRespinta() {
        segnalazione.prendiInCarico(operatore);

        gestore.concludiVerifica(StatoSegnalazione.RESPINTA);

        assertEquals(StatoSegnalazione.RESPINTA, segnalazione.getStato());
    }

    @Test
    void avvisaIlCittadinoDellEsito() {
        segnalazione.prendiInCarico(operatore);

        gestore.concludiVerifica(StatoSegnalazione.RISOLTA);

        assertEquals(1, notificheInviate.size());
        assertEquals(cittadino, notificheInviate.get(0).destinatario());
    }

    @Test
    void rifiutaUnEsitoNonValido() {
        segnalazione.prendiInCarico(operatore);

        assertThrows(IllegalArgumentException.class,
                () -> gestore.concludiVerifica(StatoSegnalazione.INVIATA));
        assertEquals(StatoSegnalazione.IN_VERIFICA, segnalazione.getStato());
    }

    @Test
    void esitoMantenutoSeLeNotificheNonSonoRaggiungibili() {
        segnalazione.prendiInCarico(operatore);
        notificheRaggiungibili = false;

        gestore.concludiVerifica(StatoSegnalazione.RISOLTA);

        assertEquals(StatoSegnalazione.RISOLTA, segnalazione.getStato());
        assertEquals(1, gestore.getNotificheDaInviare().size());
    }

    @Test
    void seAnnulloDevoRiselezionarePrimaDiConcludere() {
        segnalazione.prendiInCarico(operatore);
        gestore.annullaOperazione();

        assertThrows(NullPointerException.class,
                () -> gestore.concludiVerifica(StatoSegnalazione.RISOLTA));
        assertEquals(StatoSegnalazione.IN_VERIFICA, segnalazione.getStato());
    }
}
