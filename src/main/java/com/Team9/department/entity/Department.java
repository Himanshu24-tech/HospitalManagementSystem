package com.Team9.department.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "Department")
@Getter
@Setter
public class Department {

    @Id
    @Column(name = "DepartmentID")
    private Integer departmentId;

    @Column(name = "Name")
    private String name;

    @ManyToOne
    @JoinColumn(name = "Head")
    private Physician head;
}
