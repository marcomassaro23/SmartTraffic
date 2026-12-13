package it.unicam.cs.ids.smarttraffic.core;

import java.util.Objects;

public class Segnalazione {

    private final Cittadino cittadino;
    private final TrattoStradale tratto;
    private final Categoria categoria;
    private final String descrizione;
    private StatoSegnalazione stato = StatoSegnalazione.INVIATA;
    private OperatoreDellaViabilita operatore;

    public Segnalazione(Cittadino cittadino, TrattoStradale tratto,
            Categoria categoria, String descrizione) {
        this.cittadino = Objects.requireNonNull(cittadino, "Il cittadino è obbligatorio");
        this.tratto = Objects.requireNonNull(tratto, "Il tratto stradale è obbligatorio");
        this.categoria = Objects.requireNonNull(categoria, "La categoria è obbligatoria");
        this.descrizione = richiediDescrizione(descrizione);
    }

    private static String richiediDescrizione(String descrizione) {
        if (descrizione == null || descrizione.isBlank()) {
            throw new IllegalArgumentException("La descrizione è obbligatoria");
        }
        return descrizione;
    }

    public boolean prendiInCarico(OperatoreDellaViabilita operatore) {
        Objects.requireNonNull(operatore, "L'operatore è obbligatorio");
        if (stato != StatoSegnalazione.INVIATA) {
            return false;
        }
        this.operatore = operatore;
        stato = StatoSegnalazione.IN_VERIFICA;
        return true;
    }

    public void risolvi() {
        concludiVerifica(StatoSegnalazione.RISOLTA);
    }

    public void respingi() {
        concludiVerifica(StatoSegnalazione.RESPINTA);
    }

    private void concludiVerifica(StatoSegnalazione esito) {
        if (stato != StatoSegnalazione.IN_VERIFICA) {
            throw new IllegalStateException("La segnalazione non è in verifica");
        }
        stato = esito;
    }

    public Cittadino getCittadino() { return cittadino; }
    public TrattoStradale getTratto() { return tratto; }
    public Categoria getCategoria() { return categoria; }
    public String getDescrizione() { return descrizione; }
    public StatoSegnalazione getStato() { return stato; }
    public OperatoreDellaViabilita getOperatore() { return operatore; }
}
