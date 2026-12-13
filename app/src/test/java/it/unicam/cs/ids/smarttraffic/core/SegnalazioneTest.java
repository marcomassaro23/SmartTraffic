package it.unicam.cs.ids.smarttraffic.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SegnalazioneTest {

    private Cittadino cittadino;
    private TrattoStradale tratto;

    @BeforeEach
    void preparaDati() {
        cittadino = new Cittadino("Marco");
        tratto = new TrattoStradale("Via Roma");
    }

    private Segnalazione creaSegnalazione(String descrizione) {
        return new Segnalazione(cittadino, tratto, Categoria.INCIDENTE, descrizione);
    }

    @Test
    void nuovaSegnalazioneRisultaInviata() {
        Segnalazione segnalazione = creaSegnalazione("Tamponamento");

        assertEquals(StatoSegnalazione.INVIATA, segnalazione.getStato());
    }

    @Test
    void conservaIDatiInseriti() {
        Segnalazione segnalazione = creaSegnalazione("Tamponamento");

        assertEquals(cittadino, segnalazione.getCittadino());
        assertEquals(tratto, segnalazione.getTratto());
        assertEquals(Categoria.INCIDENTE, segnalazione.getCategoria());
        assertEquals("Tamponamento", segnalazione.getDescrizione());
    }

    @Test
    void rifiutaDescrizioneVuota() {
        assertThrows(IllegalArgumentException.class, () -> creaSegnalazione(""));
    }

    @Test
    void rifiutaDescrizioneAssente() {
        assertThrows(IllegalArgumentException.class, () -> creaSegnalazione(null));
    }

    @Test
    void rifiutaTrattoAssente() {
        assertThrows(NullPointerException.class,
                () -> new Segnalazione(cittadino, null, Categoria.INCIDENTE, "Tamponamento"));
    }

    @Test
    void presaInCarico() {
        Segnalazione segnalazione = creaSegnalazione("Tamponamento");
        OperatoreDellaViabilita operatore = new OperatoreDellaViabilita("Andrea");

        assertTrue(segnalazione.prendiInCarico(operatore));
        assertEquals(StatoSegnalazione.IN_VERIFICA, segnalazione.getStato());
        assertEquals(operatore, segnalazione.getOperatore());
    }

    @Test
    void giaPresaInCarico() {
        Segnalazione segnalazione = creaSegnalazione("Tamponamento");
        OperatoreDellaViabilita primo = new OperatoreDellaViabilita("Andrea");
        segnalazione.prendiInCarico(primo);

        assertFalse(segnalazione.prendiInCarico(new OperatoreDellaViabilita("Sara")));
        assertEquals(primo, segnalazione.getOperatore());
    }

    private Segnalazione creaSegnalazioneInVerifica() {
        Segnalazione segnalazione = creaSegnalazione("Tamponamento");
        segnalazione.prendiInCarico(new OperatoreDellaViabilita("Andrea"));
        return segnalazione;
    }

    @Test
    void risoluzione() {
        Segnalazione segnalazione = creaSegnalazioneInVerifica();

        segnalazione.risolvi();

        assertEquals(StatoSegnalazione.RISOLTA, segnalazione.getStato());
    }

    @Test
    void rifiuto() {
        Segnalazione segnalazione = creaSegnalazioneInVerifica();

        segnalazione.respingi();

        assertEquals(StatoSegnalazione.RESPINTA, segnalazione.getStato());
    }

    @Test
    void nonSiRisolveSeNonInVerifica() {
        Segnalazione segnalazione = creaSegnalazione("Tamponamento");

        assertThrows(IllegalStateException.class, segnalazione::risolvi);
        assertEquals(StatoSegnalazione.INVIATA, segnalazione.getStato());
    }

    @Test
    void nonSiRespingeSeNonInVerifica() {
        Segnalazione segnalazione = creaSegnalazione("Tamponamento");

        assertThrows(IllegalStateException.class, segnalazione::respingi);
        assertEquals(StatoSegnalazione.INVIATA, segnalazione.getStato());
    }
}
