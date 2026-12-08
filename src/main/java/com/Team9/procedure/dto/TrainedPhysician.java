package com.Team9.procedure.dto;

import java.time.LocalDateTime;

public interface TrainedPhysician {
    String getPhysicianName();
    LocalDateTime getCertificationDate();
    LocalDateTime getCertificationExpires();
}
