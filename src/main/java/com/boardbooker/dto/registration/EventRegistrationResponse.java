package com.boardbooker.dto.registration;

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
public class EventRegistrationResponse {
    private UUID eventRegistrationId;
    private UUID eventId;
    private UUID userId;
    private String fullName;
    private Integer seatsReserve;
    private OffsetDateTime registeredAt;
}
