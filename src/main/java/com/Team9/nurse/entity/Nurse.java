package com.Team9.nurse.entity;

import jakarta.persistence.*;
import org.springframework.data.domain.Persistable;

@Entity
@Table(name = "Nurse")
public class Nurse implements Persistable<Integer> {

    @Id
    @Column(name = "EmployeeID", updatable = false)
    private Integer employeeId;

    @Column(name = "Name", nullable = false, length = 30)
    private String name;

    @Column(name = "Position", nullable = false, length = 30)
    private String position;

    @Column(name = "Registered", nullable = false)
    private boolean registered;

    @Column(name = "SSN", nullable = false, updatable = false)
    private Integer ssn;

    @Column(name = "Active", nullable = false)
    private boolean active = true;

    @Transient
    private boolean newRecord = true;

    protected Nurse() {}

    public Nurse(Integer id, String name, String position,
                 boolean registered, Integer ssn) {

        this.employeeId = id;
        this.name = name;
        this.position = position;
        this.registered = registered;
        this.ssn = ssn;
    }

    public Integer getId() {
        return employeeId;
    }

    public boolean isNew() {
        return newRecord;
    }

    @PostLoad
    @PostPersist
    private void markExisting() {
        newRecord = false;
    }

    public Integer getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public String getPosition() {
        return position;
    }

    public boolean isRegistered() {
        return registered;
    }

    public boolean isActive() {
        return active;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public void setRegistered(boolean registered) {
        this.registered = registered;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}