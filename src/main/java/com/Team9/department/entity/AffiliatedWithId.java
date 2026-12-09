package com.Team9.department.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import java.io.Serializable;

// composite primary key of Affiliated_With = (Physician, Department)
@Embeddable
@Getter
@Setter
@EqualsAndHashCode
public class AffiliatedWithId implements Serializable {

    @Column(name = "Physician")
    private Integer physicianId;

    @Column(name = "Department")
    private Integer departmentId;
}
