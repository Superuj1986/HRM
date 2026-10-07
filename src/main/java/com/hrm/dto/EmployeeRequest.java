package com.hrm.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDate;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeRequest {
    private String name;
    private LocalDate dob;
    private String gender;
    private String email;
    private String phone;
    private String address;
    private String status;
    private String departmentId;
    private String positionId;
}