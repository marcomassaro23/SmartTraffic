package it.unicam.cs.ids.smarttraffic.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AvvisoTest {

    private TrattoStradale tratto;

    @BeforeEach
    void preparaDati() {
        tratto = new TrattoStradale("Via Roma");
    }

    @Test
    void conservaIDatiInseriti() {
        Avviso avviso = new Avviso(tratto, "Corsia ridotta");

        assertEquals(tratto, avviso.getTratto());
        assertEquals("Corsia ridotta", avviso.getDescrizione());
        assertNotNull(avviso.getData());
    }

    @Test
    void rifiutaTrattoNullo() {
        assertThrows(NullPointerException.class, () -> new Avviso(null, "Corsia ridotta"));
    }

    @Test
    void rifiutaDescrizioneVuota() {
        assertThrows(IllegalArgumentException.class, () -> new Avviso(tratto, " "));
    }

    @Test
    void rifiutaDescrizioneNulla() {
        assertThrows(IllegalArgumentException.class, () -> new Avviso(tratto, null));
    }
}
