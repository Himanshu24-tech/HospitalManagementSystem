package com.Team9.department.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "Affiliated_With")
@Getter
@Setter
public class AffiliatedWith {

    @EmbeddedId
    private AffiliatedWithId id;

    @ManyToOne
    @MapsId("physicianId")
    @JoinColumn(name = "Physician")
    private Physician physician;

    @ManyToOne
    @MapsId("departmentId")
    @JoinColumn(name = "Department")
    private Department department;

    @Column(name = "PrimaryAffiliation")
    private Boolean primaryAffiliation;
}
