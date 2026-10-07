package com.hrm.events;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class DepartmentDeletedEvent {
    private String event = "DEPARTMENT_DELETED";
    private String departmentId;

    public DepartmentDeletedEvent() {}

    public DepartmentDeletedEvent(String departmentId) {
        this.departmentId = departmentId;
    }

}