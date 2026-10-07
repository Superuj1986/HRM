package com.hrm.model;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "organization_tree")
public class OrganizationalTree {
    @Id
    private String id;
    @Indexed
    private String parentId;
    @Indexed
    private List<String> ancestors;
    @Indexed(unique = true)
    private String code;
    private String name;
    @Indexed
    private NodeType type;
    @Indexed
    private PositionStatus status;
    @Indexed
    private String path;
    @CreatedDate
    private LocalDateTime createdAt;
    @LastModifiedDate
    private LocalDateTime updatedAt;

    public enum NodeType{
        DIRECTOR, DEPARTMENT, POSITION
    }

    public enum PositionStatus {
        ACTIVE, INACTIVE
    }
}
