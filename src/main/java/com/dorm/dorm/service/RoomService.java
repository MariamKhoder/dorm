package com.dorm.dorm.service;

import com.dorm.dorm.web.dto.RoomRequest;
import com.dorm.dorm.web.dto.RoomResponse;
import com.dorm.dorm.model.Room;
import com.dorm.dorm.exception.ConflictException;
import com.dorm.dorm.exception.NotFoundException;
import com.dorm.dorm.model.Building;
import com.dorm.dorm.repository.BuildingRepository;
import com.dorm.dorm.repository.RoomRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final BuildingRepository buildingRepository;
    private final JdbcTemplate jdbcTemplate;

    public RoomService(RoomRepository roomRepository,
                       BuildingRepository buildingRepository,
                       JdbcTemplate jdbcTemplate) {
        this.roomRepository = roomRepository;
        this.buildingRepository = buildingRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    private int countOccupants(Long roomId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM students WHERE room_id = ?",
                Integer.class,
                roomId
        );
        return count != null ? count : 0;
    }

    private RoomResponse toResponse(Room room) {
        int occupied = countOccupants(room.getId());
        int freeBeds = Math.max(0, room.getBeds() - occupied);
        Long buildingId = room.getBuilding() != null ? room.getBuilding().getId() : null;
        String buildingName = room.getBuilding() != null ? room.getBuilding().getName() : null;
        return new RoomResponse(
                room.getId(),
                room.getNumber(),
                room.getBeds(),
                freeBeds,
                buildingId,
                buildingName
        );
    }

    public List<RoomResponse> getAllRooms(Boolean free) {
        List<RoomResponse> responses = roomRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();

        if (Boolean.TRUE.equals(free)) {
            return responses.stream()
                    .filter(r -> r.getFreeBeds() > 0)
                    .toList();
        }
        return responses;
    }

    public RoomResponse getRoomById(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Room not found with id: " + id));
        return toResponse(room);
    }

    public List<RoomResponse> getRoomsByBuildingId(Long buildingId) {
        if (!buildingRepository.existsById(buildingId)) {
            throw new NotFoundException("Building not found with id: " + buildingId);
        }
        return roomRepository.findByBuildingId(buildingId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public RoomResponse createRoom(RoomRequest request) {
        Building building = buildingRepository.findById(request.getBuildingId())
                .orElseThrow(() -> new NotFoundException("Building not found with id: " + request.getBuildingId()));

        if (roomRepository.existsByNumberIgnoreCase(request.getNumber())) {
            throw new ConflictException("Room number already exists: " + request.getNumber());
        }

        Room room = new Room();
        room.setNumber(request.getNumber().trim());
        room.setBeds(request.getBeds());
        room.setBuilding(building);

        Room saved = roomRepository.save(room);
        return toResponse(saved);
    }

    public RoomResponse updateRoom(Long id, RoomRequest request) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Room not found with id: " + id));

        Building building = buildingRepository.findById(request.getBuildingId())
                .orElseThrow(() -> new NotFoundException("Building not found with id: " + request.getBuildingId()));

        if (roomRepository.existsByNumberIgnoreCaseAndIdNot(request.getNumber(), id)) {
            throw new ConflictException("Room number already exists: " + request.getNumber());
        }

        int occupied = countOccupants(id);
        if (request.getBeds() < occupied) {
            throw new ConflictException("Cannot reduce beds below current occupants count (" + occupied + ")");
        }

        room.setNumber(request.getNumber().trim());
        room.setBeds(request.getBeds());
        room.setBuilding(building);

        Room updated = roomRepository.save(room);
        return toResponse(updated);
    }

    public void deleteRoom(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Room not found with id: " + id));

        int occupied = countOccupants(id);
        if (occupied > 0) {
            throw new ConflictException("Cannot delete room with existing students");
        }

        roomRepository.delete(room);
    }
}
