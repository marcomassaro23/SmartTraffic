package it.unicam.cs.ids.smarttraffic.core;


import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
public class Avviso {

    private final TrattoStradale tratto;
    private final String descrizione;
    private final LocalDateTime data;

    public Avviso(TrattoStradale tratto, String descrizione) {
        this.tratto = Objects.requireNonNull(tratto, "Il tratto stradale è obbligatorio");
        this.descrizione = richiediTesto(descrizione, "La descrizione è obbligatoria");
        this.data = LocalDateTime.now();
    }

    private static String richiediTesto(String testo, String messaggio) {
        if (testo == null || testo.isBlank()) {
            throw new IllegalArgumentException(messaggio);
        }
        return testo;
    }
}
