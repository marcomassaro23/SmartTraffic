package it.unicam.cs.ids.smarttraffic.core;

import lombok.Getter;

import java.util.Objects;

@Getter
public class Segnalazione {

    private final Cittadino cittadino;
    private final TrattoStradale tratto;
    private final Categoria categoria;
    private final String descrizione;
    private StatoSegnalazione stato;
    private OperatoreDellaViabilita operatore;

    public Segnalazione(Cittadino cittadino, TrattoStradale tratto, Categoria categoria, String descrizione) {
        this.cittadino = Objects.requireNonNull(cittadino, "Il cittadino è obbligatorio");
        this.tratto = Objects.requireNonNull(tratto, "Il tratto stradale è obbligatorio");
        this.categoria = Objects.requireNonNull(categoria, "La categoria è obbligatoria");
        if (descrizione == null || descrizione.isBlank()) {
            throw new IllegalArgumentException("La descrizione è obbligatoria");
        }
        this.descrizione = descrizione;
        this.stato = StatoSegnalazione.INVIATA;
    }

    public boolean prendiInCarico(OperatoreDellaViabilita operatore) {
        Objects.requireNonNull(operatore, "L'operatore della viabilità è obbligatorio");
        if (stato != StatoSegnalazione.INVIATA) {
            return false;
        }
        this.operatore = operatore;
        this.stato = StatoSegnalazione.IN_VERIFICA;
        return true;
    }
}
