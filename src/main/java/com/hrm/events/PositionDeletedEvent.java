package com.hrm.events;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class PositionDeletedEvent {
    private String event = "POSITION_DELETED";
    private String positionId;

    public PositionDeletedEvent() {}

    public PositionDeletedEvent(String positionId) {
        this.positionId = positionId;
    }

}