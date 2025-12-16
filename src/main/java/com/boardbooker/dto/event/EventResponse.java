package com.boardbooker.dto.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventResponse {
    private UUID eventId;
    private UUID gameId;
    private Integer roomId;
    private UUID createdBy;
    private OffsetDateTime startDate;
    private OffsetDateTime endDate;
    private Integer availableSeats;
    private String status;
    private OffsetDateTime createdAt;
}
