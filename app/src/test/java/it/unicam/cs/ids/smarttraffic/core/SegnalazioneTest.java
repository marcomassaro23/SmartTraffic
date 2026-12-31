package it.unicam.cs.ids.smarttraffic.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SegnalazioneTest {

    private Cittadino cittadino;
    private TrattoStradale tratto;

    @BeforeEach
    void preparaDati() {
        cittadino = new Cittadino();
        tratto = new TrattoStradale("Via Roma");
    }

    @Test
    void nasceNelloStatoInviataConIDatiInseriti() {
        Segnalazione segnalazione = new Segnalazione(cittadino, tratto, Categoria.OSTACOLO, "Albero caduto");

        assertEquals(StatoSegnalazione.INVIATA, segnalazione.getStato());
        assertEquals(cittadino, segnalazione.getCittadino());
        assertEquals(tratto, segnalazione.getTratto());
        assertEquals(Categoria.OSTACOLO, segnalazione.getCategoria());
        assertEquals("Albero caduto", segnalazione.getDescrizione());
    }

    @Test
    void rifiutaDescrizioneVuota() {
        assertThrows(IllegalArgumentException.class,
                () -> new Segnalazione(cittadino, tratto, Categoria.OSTACOLO, " "));
    }

    @Test
    void rifiutaDescrizioneNulla() {
        assertThrows(IllegalArgumentException.class,
                () -> new Segnalazione(cittadino, tratto, Categoria.OSTACOLO, null));
    }

    @Test
    void rifiutaCittadinoTrattoOCategoriaNulli() {
        assertThrows(NullPointerException.class,
                () -> new Segnalazione(null, tratto, Categoria.OSTACOLO, "Albero caduto"));
        assertThrows(NullPointerException.class,
                () -> new Segnalazione(cittadino, null, Categoria.OSTACOLO, "Albero caduto"));
        assertThrows(NullPointerException.class,
                () -> new Segnalazione(cittadino, tratto, null, "Albero caduto"));
    }

    @Test
    void presaInCaricoPassaInVerificaEAssegnaLOperatore() {
        Segnalazione segnalazione = new Segnalazione(cittadino, tratto, Categoria.OSTACOLO, "Albero caduto");
        OperatoreDellaViabilita operatore = new OperatoreDellaViabilita();

        assertTrue(segnalazione.prendiInCarico(operatore));

        assertEquals(StatoSegnalazione.IN_VERIFICA, segnalazione.getStato());
        assertEquals(operatore, segnalazione.getOperatore());
    }

    @Test
    void nonSiPuoPrendereInCaricoDueVolte() {
        Segnalazione segnalazione = new Segnalazione(cittadino, tratto, Categoria.OSTACOLO, "Albero caduto");
        OperatoreDellaViabilita primoOperatore = new OperatoreDellaViabilita();
        segnalazione.prendiInCarico(primoOperatore);

        assertFalse(segnalazione.prendiInCarico(new OperatoreDellaViabilita()));

        assertEquals(primoOperatore, segnalazione.getOperatore());
    }

    @Test
    void rifiutaOperatoreNullo() {
        Segnalazione segnalazione = new Segnalazione(cittadino, tratto, Categoria.OSTACOLO, "Albero caduto");

        assertThrows(NullPointerException.class, () -> segnalazione.prendiInCarico(null));
        assertEquals(StatoSegnalazione.INVIATA, segnalazione.getStato());
    }
}
