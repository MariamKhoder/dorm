
package com.dorm.dorm.web.dto;

public class StudentResponse {

    private Long id;
    private String name;
    private String universityId;
    private String faculty;
    private Long roomId;
    private String roomNumber;

    public StudentResponse() {
    }

    public StudentResponse(
            Long id,
            String name,
            String universityId,
            String faculty,
            Long roomId,
            String roomNumber) {

        this.id = id;
        this.name = name;
        this.universityId = universityId;
        this.faculty = faculty;
        this.roomId = roomId;
        this.roomNumber = roomNumber;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUniversityId() {
        return universityId;
    }

    public void setUniversityId(String universityId) {
        this.universityId = universityId;
    }

    public String getFaculty() {
        return faculty;
    }

    public void setFaculty(String faculty) {
        this.faculty = faculty;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }
}

