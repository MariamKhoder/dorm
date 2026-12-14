package com.dorm.dorm.repository;

import com.dorm.dorm.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {

    boolean existsByBuildingId(Long buildingId);

    List<Room> findByBuildingId(Long buildingId);

    boolean existsByNumberIgnoreCase(String number);

    boolean existsByNumberIgnoreCaseAndIdNot(String number, Long id);
}
