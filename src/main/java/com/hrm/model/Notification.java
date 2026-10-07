package com.hrm.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.Date;

@Getter
@Setter
@Document(collection = "notifications")
public class Notification {
    @Id
    private String id;
    private String eventType;
    private String actorName;
    private Date timestamp;
    private Severity severity;
    private String message;
    @JsonProperty("isRead")
    private Boolean read = false;

    public enum Severity { INFO, WARNING, CRITICAL }
}
