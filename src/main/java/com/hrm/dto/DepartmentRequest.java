package com.hrm.dto;

import lombok.Data;
import java.util.List;

@Data
public class DepartmentRequest {
    private String name;
    private String description;
    private String managerId;
    private List<String> positionIds;
}