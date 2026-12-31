package it.unicam.cs.ids.smarttraffic.core;

import java.time.LocalDateTime;

public record Notifica(String messaggio, LocalDateTime data, Cittadino destinatario) {}
