package com.hrm.events;
import lombok.*;

@Setter
@Getter
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeEvent {
    private String Id;
    private String Name;
    private String actorName;
    private String eventType;
}