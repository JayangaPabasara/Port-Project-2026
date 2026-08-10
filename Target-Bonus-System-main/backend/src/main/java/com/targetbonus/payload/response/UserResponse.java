package com.targetbonus.payload.response;

import com.targetbonus.model.User;

public class UserResponse {
    private Long id;
    private String username;
    private String fullName;
    private String userId;
    private String payOffice;
    private User.Role role;
    private boolean enabled;

    public static UserResponse fromEntity(User user) {
        UserResponse r = new UserResponse();
        r.id = user.getId();
        r.username = user.getUsername();
        r.fullName = user.getFullName();
        r.userId = user.getUserId();
        r.payOffice = user.getPayOffice();
        r.role = user.getRole();
        r.enabled = user.isEnabled();
        return r;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getPayOffice() { return payOffice; }
    public void setPayOffice(String payOffice) { this.payOffice = payOffice; }

    public User.Role getRole() { return role; }
    public void setRole(User.Role role) { this.role = role; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}
