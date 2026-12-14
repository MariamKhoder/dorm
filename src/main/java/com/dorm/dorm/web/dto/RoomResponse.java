package com.dorm.dorm.web.dto;

public class RoomResponse {

    private Long id;
    private String number;
    private Integer beds;
    private Integer freeBeds;
    private Long buildingId;
    private String buildingName;

    public RoomResponse() {
    }

    public RoomResponse(Long id, String number, Integer beds, Integer freeBeds, Long buildingId, String buildingName) {
        this.id = id;
        this.number = number;
        this.beds = beds;
        this.freeBeds = freeBeds;
        this.buildingId = buildingId;
        this.buildingName = buildingName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public Integer getBeds() {
        return beds;
    }

    public void setBeds(Integer beds) {
        this.beds = beds;
    }

    public Integer getFreeBeds() {
        return freeBeds;
    }

    public void setFreeBeds(Integer freeBeds) {
        this.freeBeds = freeBeds;
    }

    public Long getBuildingId() {
        return buildingId;
    }

    public void setBuildingId(Long buildingId) {
        this.buildingId = buildingId;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public void setBuildingName(String buildingName) {
        this.buildingName = buildingName;
    }
}
