package com.hrm.dto;

import lombok.Data;
import com.hrm.dto.PositionCreateRequest;
import java.util.List;

@Data
public class DepartmentCreateRequest {
    private String departmentName;
    private String departmentCode;
    private String parentId;
    private List<PositionCreateRequest> positions;

}
