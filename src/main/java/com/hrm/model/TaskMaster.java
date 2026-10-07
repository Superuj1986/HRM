package com.hrm.model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "task_master")
public class TaskMaster {
    @Id
    private String id;

    private String name;
    private String description;

    private String type;
    private String scoringType;

    private String unit;
    private String status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
