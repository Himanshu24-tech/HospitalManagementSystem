package com.Team9.procedure.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.hibernate.annotations.ColumnDefault;
import org.springframework.data.domain.Persistable;

@Entity
@Table(name = "Procedures")
public class Procedure implements Persistable<Integer> {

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

    // Purva: when Hibernate adds status columns, existing procedures start visible and active.
    @ColumnDefault("false")
    @Column(name = "is_deleted", nullable = false)
    private Boolean deleted = false;

    @ColumnDefault("true")
    @Column(name = "Active", nullable = false)
    private Boolean active = true;

    @Transient
    private boolean newRecord = true;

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

    // Purva: assigned codes use persist for new records, so duplicate codes fail on insert.
    @Override
    @JsonIgnore
    public Integer getId() {
        return code;
    }

    @Override
    @JsonIgnore
    public boolean isNew() {
        return newRecord;
    }

    @PostLoad
    @PostPersist
    private void markExisting() {
        newRecord = false;
    }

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
