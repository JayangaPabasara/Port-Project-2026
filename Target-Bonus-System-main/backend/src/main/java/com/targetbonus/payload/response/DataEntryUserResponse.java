package com.targetbonus.payload.response;

import com.targetbonus.model.User;

public class DataEntryUserResponse {
    private Long id;
    private String username;
    private String userId;
    private String fullName;
    private String payOffice;
    private User.Role role;
    private String plainPassword;

    public static DataEntryUserResponse fromEntity(User user, String plainPassword) {
        DataEntryUserResponse r = new DataEntryUserResponse();
        r.id = user.getId();
        r.username = user.getUsername();
        r.userId = user.getUserId();
        r.fullName = user.getFullName();
        r.payOffice = user.getPayOffice();
        r.role = user.getRole();
        r.plainPassword = plainPassword;
        return r;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPayOffice() { return payOffice; }
    public void setPayOffice(String payOffice) { this.payOffice = payOffice; }

    public User.Role getRole() { return role; }
    public void setRole(User.Role role) { this.role = role; }

    public String getPlainPassword() { return plainPassword; }
    public void setPlainPassword(String plainPassword) { this.plainPassword = plainPassword; }
}
