package com.Team9.department.entity;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(name = "Physician")
@Getter
public class Physician {

    @Id
    @Column(name = "EmployeeID")
    private Integer employeeId;

    @Column(name = "Name")
    private String name;
}
