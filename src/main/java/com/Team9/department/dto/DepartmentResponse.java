package com.Team9.department.dto;

import com.Team9.department.entity.Department;
import com.Team9.department.entity.Physician;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

/**
 * Data the server SENDS back. One class is used for every screen:
 *
 *  - Master Table row : departmentId, name, headId, headName
 *  - View screen      : all the fields (also headPosition and affiliatedPhysicians)
 *  - Head dropdown    : a list of PhysicianInfo (employeeId and name)
 *
 * Fields that are not needed for a screen are null and are left out of the JSON.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record DepartmentResponse(
        Integer departmentId,
        String name,
        Integer headId,
        String headName,
        String headPosition,
        List<PhysicianInfo> affiliatedPhysicians) {

    /**
     * Basic response (id, name and head) built from a Department entity.
     * Used for table rows, the Update screen and the result of add / update.
     */
    public static DepartmentResponse from(Department department) {
        Physician head = department.getHead();
        return new DepartmentResponse(
                department.getDepartmentId(),
                department.getName(),
                head == null ? null : head.getEmployeeId(),
                head == null ? "" : head.getName(),
                null,
                null);
    }

    /**
     * A small physician record used inside the response:
     *  - as an item of the head dropdown (employeeId, name)
     *  - as an affiliated physician on the View screen (name, position, primaryAffiliation)
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record PhysicianInfo(Integer employeeId, String name, String position, Boolean primaryAffiliation) {}
}
