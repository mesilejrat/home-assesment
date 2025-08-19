package com.sportygroup.homeassesment.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EventDto extends AbstractEventPayload {
    private String eventName;
    private String eventWinnerID;
}
