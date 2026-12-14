package it.unicam.cs.ids.smarttraffic.core;

public class Rapporto {

    private final String descrizioneAttivita;
    private final boolean criticitaNonRisolte;
    private final String descrizioneCriticita;

    public Rapporto(String descrizioneAttivita, boolean criticita, String descrizioneCriticita) {
        this.descrizioneAttivita = descrizioneAttivita;
        this.criticitaNonRisolte = criticita;
        this.descrizioneCriticita = descrizioneCriticita;
    }

    public boolean haCriticita() {
        return criticitaNonRisolte;
    }

    public String getDescrizioneAttivita() {
        return descrizioneAttivita;
    }

    public String getDescrizioneCriticita() {
        return descrizioneCriticita;
    }
}