package com.Team9.procedure.dto;

import java.time.LocalDateTime;

public interface ProcedureHistory {
    String getPatientName();
    LocalDateTime getDateUndergoes();
    String getPhysicianName();
    String getAssistingNurseName();
    Integer getRoomNumber();
}
