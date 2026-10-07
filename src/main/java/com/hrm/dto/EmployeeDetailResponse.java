package com.hrm.dto;

import com.hrm.model.Contract;
import com.hrm.model.Employee;
import com.hrm.model.Requital;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDetailResponse {
    private Employee employee;
    private List<Contract> contracts;
    private List<Requital> rewards;
    private List<Requital> disciplines;
    private String departmentName;
    private String positionName;
}
