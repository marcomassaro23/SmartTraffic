package it.unicam.cs.ids.smarttraffic.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class ChiusuraTest {

    private TrattoStradale tratto;
    private LocalDateTime adesso;

    @BeforeEach
    void preparaDati() {
        tratto = new TrattoStradale("Via Roma");
        adesso = LocalDateTime.now();
    }

    private Chiusura creaChiusura(long oreDaInizio, long oreDaFine) {
        return new Chiusura(tratto, "Lavori", adesso.plusHours(oreDaInizio), adesso.plusHours(oreDaFine));
    }

    @Test
    void conservaIDatiInseriti() {
        LocalDateTime inizio = adesso.minusHours(1);
        LocalDateTime fine = adesso.plusHours(1);

        Chiusura chiusura = new Chiusura(tratto, "Lavori", inizio, fine);

        assertEquals(tratto, chiusura.getTratto());
        assertEquals("Lavori", chiusura.getMotivazione());
        assertEquals(inizio, chiusura.getInizio());
        assertEquals(fine, chiusura.getFine());
    }

    @Test
    void risultaAttivaSeEInCorso() {
        assertTrue(creaChiusura(-1, 1).isAttiva());
    }

    @Test
    void nonEAttivaSeNonEAncoraIniziata() {
        assertFalse(creaChiusura(1, 2).isAttiva());
    }

    @Test
    void nonEAttivaSeEGiaFinita() {
        assertFalse(creaChiusura(-2, -1).isAttiva());
    }

    @Test
    void terminaAnticipaLaFineELaRendeNonAttiva() {
        Chiusura chiusura = creaChiusura(-1, 5);
        LocalDateTime fineProgrammata = chiusura.getFine();

        chiusura.termina();

        assertFalse(chiusura.isAttiva());
        assertTrue(chiusura.getFine().isBefore(fineProgrammata));
    }

    @Test
    void nonSiPuoTerminareDueVolte() {
        Chiusura chiusura = creaChiusura(-1, 5);
        chiusura.termina();

        assertThrows(IllegalStateException.class, chiusura::termina);
    }

    @Test
    void nonSiPuoTerminareUnaChiusuraNonInCorso() {
        assertThrows(IllegalStateException.class, () -> creaChiusura(1, 2).termina());
        assertThrows(IllegalStateException.class, () -> creaChiusura(-2, -1).termina());
    }

    @Test
    void modificaFineProlungaUnaChiusuraInCorso() {
        Chiusura chiusura = creaChiusura(-1, 1);
        LocalDateTime nuovaFine = adesso.plusHours(5);

        chiusura.modificaFine(nuovaFine);

        assertEquals(nuovaFine, chiusura.getFine());
        assertTrue(chiusura.isAttiva());
    }

    @Test
    void modificaFineAnticipaLaFine() {
        Chiusura chiusura = creaChiusura(-1, 5);
        LocalDateTime nuovaFine = adesso.plusHours(2);

        chiusura.modificaFine(nuovaFine);

        assertEquals(nuovaFine, chiusura.getFine());
    }

    @Test
    void modificaFineVaBeneAnchePerUnaChiusuraNonIniziata() {
        Chiusura chiusura = creaChiusura(1, 2);
        LocalDateTime nuovaFine = adesso.plusHours(3);

        chiusura.modificaFine(nuovaFine);

        assertEquals(nuovaFine, chiusura.getFine());
    }

    @Test
    void modificaFineNonCambiaLInizio() {
        Chiusura chiusura = creaChiusura(-1, 1);
        LocalDateTime inizio = chiusura.getInizio();

        chiusura.modificaFine(adesso.plusHours(5));

        assertEquals(inizio, chiusura.getInizio());
    }

    @Test
    void nonSiPuoModificareLaFineDiUnaChiusuraConclusa() {
        Chiusura chiusura = creaChiusura(-2, -1);

        assertThrows(IllegalStateException.class, () -> chiusura.modificaFine(adesso.plusHours(1)));
    }

    @Test
    void modificaFineRifiutaUnaFineNonSuccessivaAllInizio() {
        Chiusura chiusura = creaChiusura(-1, 1);
        LocalDateTime fineOriginale = chiusura.getFine();

        assertThrows(IllegalArgumentException.class, () -> chiusura.modificaFine(adesso.minusHours(2)));
        assertEquals(fineOriginale, chiusura.getFine());
    }

    @Test
    void modificaFineRifiutaDataNulla() {
        assertThrows(NullPointerException.class, () -> creaChiusura(-1, 1).modificaFine(null));
    }

    @Test
    void rifiutaTrattoNullo() {
        assertThrows(NullPointerException.class,
                () -> new Chiusura(null, "Lavori", adesso, adesso.plusHours(1)));
    }

    @Test
    void rifiutaMotivazioneVuota() {
        assertThrows(IllegalArgumentException.class,
                () -> new Chiusura(tratto, " ", adesso, adesso.plusHours(1)));
    }

    @Test
    void rifiutaDateNulle() {
        assertThrows(NullPointerException.class,
                () -> new Chiusura(tratto, "Lavori", null, adesso.plusHours(1)));
        assertThrows(NullPointerException.class,
                () -> new Chiusura(tratto, "Lavori", adesso, null));
    }

    @Test
    void rifiutaFineNonSuccessivaAllInizio() {
        assertThrows(IllegalArgumentException.class,
                () -> new Chiusura(tratto, "Lavori", adesso, adesso));
        assertThrows(IllegalArgumentException.class,
                () -> new Chiusura(tratto, "Lavori", adesso, adesso.minusHours(1)));
    }
}
