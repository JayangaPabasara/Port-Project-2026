package com.targetbonus.payload.dto;

public class EmployeeLookupDTO {
    private Long id;
    private String computerNo;
    private String name;

    public EmployeeLookupDTO() {}

    public EmployeeLookupDTO(Long id, String computerNo, String name) {
        this.id = id;
        this.computerNo = computerNo;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getComputerNo() {
        return computerNo;
    }

    public void setComputerNo(String computerNo) {
        this.computerNo = computerNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
