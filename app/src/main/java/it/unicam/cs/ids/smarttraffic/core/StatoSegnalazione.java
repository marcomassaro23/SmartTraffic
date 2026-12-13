package it.unicam.cs.ids.smarttraffic.core;

public enum StatoSegnalazione {
    INVIATA,
    IN_VERIFICA,
    RISOLTA {
        @Override
        public void applicaEsito(Segnalazione segnalazione) { segnalazione.risolvi(); }
    },
    RESPINTA {
        @Override
        public void applicaEsito(Segnalazione segnalazione) { segnalazione.respingi(); }
    };

    public void applicaEsito(Segnalazione segnalazione) {
        throw new IllegalArgumentException("Esito non valido: " + this);
    }
}
