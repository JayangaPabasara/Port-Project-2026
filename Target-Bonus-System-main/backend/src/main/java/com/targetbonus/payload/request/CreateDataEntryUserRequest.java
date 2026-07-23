package com.targetbonus.payload.request;

import jakarta.validation.constraints.NotBlank;

public class CreateDataEntryUserRequest {
    @NotBlank
    private String fullName;

    @NotBlank
    private String payOffice;

    @NotBlank
    private String username;

    @NotBlank
    private String password;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPayOffice() { return payOffice; }
    public void setPayOffice(String payOffice) { this.payOffice = payOffice; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
