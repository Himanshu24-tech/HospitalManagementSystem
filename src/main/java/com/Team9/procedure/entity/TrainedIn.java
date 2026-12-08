package com.Team9.procedure.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.hibernate.annotations.Immutable;

// Purva: each training record is identified by both physician and procedure.
@Entity
@Immutable
@Getter
@Table(name = "Trained_In")
@IdClass(TrainedIn.Key.class)
public class TrainedIn {
    @Id
    @Column(name = "Physician")
    private Integer physician;

    @Id
    @Column(name = "Treatment")
    private Integer treatment;

    @Column(name = "CertificationDate")
    private LocalDateTime certificationDate;

    @Column(name = "CertificationExpires")
    private LocalDateTime certificationExpires;

    @EqualsAndHashCode
    public static class Key implements Serializable {
        private Integer physician;
        private Integer treatment;
    }
}
