package it.unicam.cs.ids.smarttraffic.core;

import java.time.LocalDateTime;

// TODO(Marco): record provvisorio, da allineare con SistemaNotifiche
public record Notifica(Cittadino destinatario, String messaggio, LocalDateTime data) {}
