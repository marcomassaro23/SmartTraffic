package it.unicam.cs.ids.smarttraffic.core;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InterventoTest {

    private Intervento intervento;
    private SquadraOperativa squadra;

    @BeforeEach
    void setUp() {
        TrattoStradale tratto = new TrattoStradale("Via Roma");
        Cittadino cittadino = new Cittadino("Mario Rossi"); // adatta al costruttore reale
        Segnalazione s = new Segnalazione(cittadino, tratto, Categoria.INCIDENTE, "Auto ferma");
        intervento = new Intervento(s, tratto, "Rimozione veicolo");
        squadra = new SquadraOperativa("Squadra A");
    }

    @Test
    void cicloDiVitaCompleto() {
        assertEquals(StatoIntervento.PROGRAMMATO, intervento.getStato());
        intervento.assegna(squadra);
        assertEquals(StatoIntervento.ASSEGNATO, intervento.getStato());
        assertFalse(squadra.isLibera());
        intervento.avvia();
        intervento.completa(new Rapporto("Veicolo rimosso", false, null));
        assertEquals(StatoIntervento.COMPLETATO, intervento.getStato());
        assertTrue(squadra.isLibera());
    }

    @Test
    void nonSiPuoAvviareUnInterventoNonAssegnato() {
        assertThrows(IllegalStateException.class, () -> intervento.avvia());
    }

    @Test
    void unaSquadraOccupataNonPuoRicevereAltriInterventi() {
        intervento.assegna(squadra);
        TrattoStradale t2 = new TrattoStradale("Via Verdi");
        Segnalazione s2 = new Segnalazione(new Cittadino("Anna Bianchi"), t2, Categoria.OSTACOLO, "Albero caduto");
        Intervento secondo = new Intervento(s2, t2, "Rimozione albero");
        assertThrows(IllegalStateException.class, () -> secondo.assegna(squadra));
    }
}