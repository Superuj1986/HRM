package com.hrm.events;

import lombok.*;

@Setter
@Getter
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContractEvent {
    private String Id;
    private String Name;
    private String employeeName;
    private String actorName;
    private String eventType;
}
