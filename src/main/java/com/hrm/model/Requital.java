package com.hrm.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "requitals")
public class Requital {

    @Id
    private String id;

    @DBRef
    private Employee employee;

    private String reason;
    private Double amount;
    private Date date;
    private String period;
    private Type type;
    private Date createdAt;
    private Date updatedAt;

    public enum Type {
        REWARD, DISCIPLINE
    }
}