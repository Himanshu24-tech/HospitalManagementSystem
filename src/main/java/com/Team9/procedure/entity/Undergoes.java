package com.Team9.procedure.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Objects;

// Purva's read-only mapping for the selected procedure's patient history.
@Entity
@Immutable
@Table(name = "Undergoes")
@IdClass(Undergoes.Key.class)
public class Undergoes {

    @Id
    @Column(name = "Patient")
    private Integer patient;

    @Id
    @Column(name = "Procedures")
    private Integer procedureCode;

    @Id
    @Column(name = "Stay")
    private Integer stay;

    @Id
    @Column(name = "DateUndergoes")
    private LocalDateTime dateUndergoes;

    @Column(name = "Physician")
    private Integer physician;

    @Column(name = "AssistingNurse")
    private Integer assistingNurse;

    public Integer getPatient() {
        return patient;
    }

    public Integer getProcedureCode() {
        return procedureCode;
    }

    public Integer getStay() {
        return stay;
    }

    public LocalDateTime getDateUndergoes() {
        return dateUndergoes;
    }

    public Integer getPhysician() {
        return physician;
    }

    public Integer getAssistingNurse() {
        return assistingNurse;
    }

    public static class Key implements Serializable {

        public Integer patient;
        public Integer procedureCode;
        public Integer stay;
        public LocalDateTime dateUndergoes;

        public Key() {}

        @Override
        public boolean equals(Object obj) {

            if (!(obj instanceof Key k)) {
                return false;
            }

            return Objects.equals(patient, k.patient)
                    && Objects.equals(procedureCode, k.procedureCode)
                    && Objects.equals(stay, k.stay)
                    && Objects.equals(dateUndergoes, k.dateUndergoes);
        }

        @Override
        public int hashCode() {
            return Objects.hash(patient, procedureCode,
                    stay, dateUndergoes);
        }
    }
}