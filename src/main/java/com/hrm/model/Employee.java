package com.hrm.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@RequiredArgsConstructor
@Document(collection = "employees")
public class Employee {
    @Id
    @NonNull
    private String id;
    private String name;
    private LocalDate dob;
    private String gender;
    private String email;
    private String phone;
    private String address;
    private String status;
    private String departmentId;
    private String departmentName;
    private String positionId;
    private String positionName;
}