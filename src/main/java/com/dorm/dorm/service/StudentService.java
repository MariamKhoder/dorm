
package com.dorm.dorm.service;

import com.dorm.dorm.exception.ConflictException;
import com.dorm.dorm.exception.NotFoundException;
import com.dorm.dorm.model.Room;
import com.dorm.dorm.model.Student;
import com.dorm.dorm.repository.RoomRepository;
import com.dorm.dorm.repository.StudentRepository;
import com.dorm.dorm.web.dto.StudentRequest;
import com.dorm.dorm.web.dto.StudentResponse;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;
    private final RoomRepository roomRepository;
    private final JdbcTemplate jdbcTemplate;

    public StudentService(
            StudentRepository studentRepository,
            RoomRepository roomRepository,
            JdbcTemplate jdbcTemplate) {

        this.studentRepository = studentRepository;
        this.roomRepository = roomRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    // Count students in a room
    private int countOccupants(Long roomId) {

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM students WHERE room_id = ?",
                Integer.class,
                roomId
        );

        return count != null ? count : 0;
    }

    // Convert Student Entity to StudentResponse
    private StudentResponse toResponse(Student student) {

        Long roomId = student.getRoom().getId();
        String roomNumber = student.getRoom().getNumber();

        return new StudentResponse(
                student.getId(),
                student.getName(),
                student.getUniversityId(),
                student.getFaculty(),
                roomId,
                roomNumber
        );
    }

    // Get all students
    public List<StudentResponse> getAllStudents() {

        return studentRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Get student by ID
    public StudentResponse getStudentById(Long id) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException("Student not found with id: " + id));

        return toResponse(student);
    }

    // Get students by room ID
    public List<StudentResponse> getStudentsByRoomId(Long roomId) {

        if (!roomRepository.existsById(roomId)) {
            throw new NotFoundException(
                    "Room not found with id: " + roomId);
        }

        return studentRepository.findByRoomId(roomId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Create student
    public StudentResponse createStudent(StudentRequest request) {

        if (request.getRoomId() == null) {
            throw new ConflictException("Room id is required");
        }

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() ->
                        new NotFoundException(
                                "Room not found with id: " + request.getRoomId()));

        String universityId = normalize(request.getUniversityId());

        if (universityId != null &&
                studentRepository.existsByUniversityId(universityId)) {

            throw new ConflictException(
                    "University ID already exists: " + universityId);
        }

        int occupied = countOccupants(room.getId());

        if (occupied >= room.getBeds()) {
            throw new ConflictException(
                    "Room is full. No available beds");
        }

        Student student = new Student();

        student.setName(normalize(request.getName()));
        student.setUniversityId(universityId);
        student.setFaculty(normalize(request.getFaculty()));
        student.setRoom(room);

        Student saved = studentRepository.save(student);

        return toResponse(saved);
    }

    // Update student
    public StudentResponse updateStudent(Long id, StudentRequest request) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Student not found with id: " + id));

        if (request.getRoomId() == null) {
            throw new ConflictException("Room id is required");
        }

        Room newRoom = roomRepository.findById(request.getRoomId())
                .orElseThrow(() ->
                        new NotFoundException(
                                "Room not found with id: " + request.getRoomId()));

        String universityId = normalize(request.getUniversityId());

        if (universityId != null &&
                studentRepository.existsByUniversityIdAndIdNot(
                        universityId, id)) {

            throw new ConflictException(
                    "University ID already exists: " + universityId);
        }

        // Check capacity only when moving to another room
        if (!student.getRoom().getId().equals(newRoom.getId())) {

            int occupied = countOccupants(newRoom.getId());

            if (occupied >= newRoom.getBeds()) {
                throw new ConflictException(
                        "Target room is full. No available beds");
            }
        }

        student.setName(normalize(request.getName()));
        student.setUniversityId(universityId);
        student.setFaculty(normalize(request.getFaculty()));
        student.setRoom(newRoom);

        Student updated = studentRepository.save(student);

        return toResponse(updated);
    }

    // Delete student
    public void deleteStudent(Long id) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Student not found with id: " + id));

        studentRepository.delete(student);
    }

    // Remove extra spaces and convert empty text to null
    private String normalize(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}

