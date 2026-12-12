package it.unicam.cs.ids.smarttraffic.application;

import java.util.List;
import java.util.Optional;

public interface ServizioCartografico {
    Optional<String> richiediDatiMappa();
    List<String> cercaLuogo(String nome);
}
