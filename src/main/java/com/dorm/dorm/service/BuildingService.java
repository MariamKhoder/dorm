package com.dorm.dorm.service;

import com.dorm.dorm.exception.NotFoundException;
import com.dorm.dorm.model.Building;
import com.dorm.dorm.repository.BuildingRepository;
import com.dorm.dorm.web.dto.BuildingRequest;
import com.dorm.dorm.web.dto.BuildingResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import com.dorm.dorm.exception.ConflictException;
import com.dorm.dorm.repository.RoomRepository;

@Service
public class BuildingService {

    private final BuildingRepository buildingRepository;
    private final RoomRepository roomRepository;

    public BuildingService(BuildingRepository buildingRepository, RoomRepository roomRepository) {
        this.buildingRepository = buildingRepository;
        this.roomRepository = roomRepository;
    }

    public List<BuildingResponse> findAll() {
        return buildingRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public BuildingResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    public BuildingResponse create(BuildingRequest request) {
        Building building = new Building(request.name(), request.floors());
        return toResponse(buildingRepository.save(building));
    }

    public BuildingResponse update(Long id, BuildingRequest request) {
        Building building = getOrThrow(id);
        building.setName(request.name());
        building.setFloors(request.floors());
        return toResponse(buildingRepository.save(building));
    }

    public void delete(Long id) {
        Building building = getOrThrow(id);
        if (roomRepository.existsByBuildingId(id)) {
            throw new ConflictException("Building " + id + " has rooms and cannot be deleted");
        }
        buildingRepository.delete(building);
    }

    private Building getOrThrow(Long id) {
        return buildingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Building " + id + " not found"));
    }

    private BuildingResponse toResponse(Building building) {
        return new BuildingResponse(building.getId(), building.getName(), building.getFloors());
    }
}
