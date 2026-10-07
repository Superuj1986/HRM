package com.hrm.events;
import lombok.*;

import java.time.LocalDateTime;

@Setter
@Getter
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskResultRecordedEvent {
    private String assignmentId;
    private Double actualValue;
    private LocalDateTime recordedAt;
}