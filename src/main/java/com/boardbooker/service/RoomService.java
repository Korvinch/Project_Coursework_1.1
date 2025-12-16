package com.boardbooker.service;

import com.boardbooker.dto.room.RoomCreateRequest;
import com.boardbooker.dto.room.RoomResponse;
import com.boardbooker.dto.room.RoomUpdateRequest;
import com.boardbooker.exception.ConflictException;
import com.boardbooker.exception.ResourceNotFoundException;
import com.boardbooker.model.Room;
import com.boardbooker.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;

    public List<RoomResponse> getAllRooms() {
        return roomRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public RoomResponse getRoomById(Integer roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Помещение", roomId));
        return mapToResponse(room);
    }

    @Transactional
    public RoomResponse createRoom(RoomCreateRequest request) {
        Room room = Room.builder()
                .name(request.getName())
                .capacity(request.getCapacity())
                .description(request.getDescription())
                .build();

        room = roomRepository.save(room);
        return mapToResponse(room);
    }

    @Transactional
    public RoomResponse updateRoom(Integer roomId, RoomUpdateRequest request) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Помещение", roomId));

        if (request.getName() != null) {
            room.setName(request.getName());
        }
        if (request.getCapacity() != null) {
            room.setCapacity(request.getCapacity());
        }
        if (request.getDescription() != null) {
            room.setDescription(request.getDescription());
        }

        room = roomRepository.save(room);
        return mapToResponse(room);
    }

    @Transactional
    public void deleteRoom(Integer roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Помещение", roomId));

        if (!room.getEvents().isEmpty()) {
            throw new ConflictException(
                    "Невозможно удалить помещение, так как оно используется в мероприятиях");
        }

        roomRepository.delete(room);
    }

    private RoomResponse mapToResponse(Room room) {
        return RoomResponse.builder()
                .roomId(room.getRoomId())
                .name(room.getName())
                .capacity(room.getCapacity())
                .description(room.getDescription())
                .build();
    }
}
