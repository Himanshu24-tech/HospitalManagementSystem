package com.careflow.hospital.procedure.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "Procedures")
public class Procedure {

    @Id
    @NotNull
    @Positive
    @Column(name = "Code", nullable = false)
    private Integer code;

    @NotBlank
    @Size(max = 30)
    @Column(name = "Name", nullable = false, length = 30)
    private String name;

    @NotNull
    @PositiveOrZero
    @Column(name = "Cost", nullable = false)
    private Float cost;

    @Column(name = "is_deleted", nullable = false)
    private Boolean deleted = false;

    @Column(name = "Active", nullable = false)
    private Boolean active = true;

    // Default constructor
    public Procedure() {
    }

    // Parameterized constructor
    public Procedure(Integer code, String name, Float cost) {
        this.code = code;
        this.name = name;
        this.cost = cost;
        this.deleted = false;
        this.active = true;
    }

    // Getters and Setters

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Float getCost() {
        return cost;
    }

    public void setCost(Float cost) {
        this.cost = cost;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}