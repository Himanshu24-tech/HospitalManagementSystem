package com.careflow.hospital.nurse.repository;
import com.careflow.hospital.nurse.entity.Nurse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface NurseRepository extends JpaRepository<Nurse,Integer> {
    Page<Nurse> findByActiveTrue(Pageable pageable);
    Page<Nurse> findByActiveFalse(Pageable pageable);
    Page<Nurse> findByActiveTrueAndNameContainingIgnoreCaseOrActiveTrueAndPositionContainingIgnoreCase(
            String name, String position, Pageable pageable);
    Optional<Nurse> findByEmployeeIdAndActiveTrue(Integer employeeId);
    Optional<Nurse> findByEmployeeIdAndActiveFalse(Integer employeeId);
}
