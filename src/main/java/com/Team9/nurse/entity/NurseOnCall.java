package com.Team9.nurse.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Immutable
@Table(name = "On_Call")
@IdClass(NurseOnCall.Key.class)
public class NurseOnCall {

    @Id
    @Column(name = "Nurse")
    private Integer nurse;

    @Id
    @Column(name = "BlockFloor")
    private Integer blockFloor;

    @Id
    @Column(name = "BlockCode")
    private Integer blockCode;

    @Id
    @Column(name = "OnCallStart")
    private LocalDateTime onCallStart;

    @Id
    @Column(name = "OnCallEnd")
    private LocalDateTime onCallEnd;

    public Integer getNurse() {
        return nurse;
    }

    public Integer getBlockFloor() {
        return blockFloor;
    }

    public Integer getBlockCode() {
        return blockCode;
    }

    public LocalDateTime getOnCallStart() {
        return onCallStart;
    }

    public LocalDateTime getOnCallEnd() {
        return onCallEnd;
    }

    public static class Key implements Serializable {

        public Integer nurse;
        public Integer blockFloor;
        public Integer blockCode;
        public LocalDateTime onCallStart;
        public LocalDateTime onCallEnd;

        public Key() {}

        @Override
        public boolean equals(Object obj) {

            if (!(obj instanceof Key k)) {
                return false;
            }

            return Objects.equals(nurse, k.nurse)
                    && Objects.equals(blockFloor, k.blockFloor)
                    && Objects.equals(blockCode, k.blockCode)
                    && Objects.equals(onCallStart, k.onCallStart)
                    && Objects.equals(onCallEnd, k.onCallEnd);
        }

        @Override
        public int hashCode() {
            return Objects.hash(nurse, blockFloor, blockCode,
                    onCallStart, onCallEnd);
        }
    }
}