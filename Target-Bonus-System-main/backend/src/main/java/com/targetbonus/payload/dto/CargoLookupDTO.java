package com.targetbonus.payload.dto;

public class CargoLookupDTO {
    private String cargoCode;
    private String cargoName;
    private Double weight;

    public CargoLookupDTO() {}

    public CargoLookupDTO(String cargoCode, String cargoName, Double weight) {
        this.cargoCode = cargoCode;
        this.cargoName = cargoName;
        this.weight = weight;
    }

    public String getCargoCode() {
        return cargoCode;
    }

    public void setCargoCode(String cargoCode) {
        this.cargoCode = cargoCode;
    }

    public String getCargoName() {
        return cargoName;
    }

    public void setCargoName(String cargoName) {
        this.cargoName = cargoName;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }
}
