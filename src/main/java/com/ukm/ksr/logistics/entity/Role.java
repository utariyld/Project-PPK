package com.ukm.ksr.logistics.entity;

public enum Role {
    ADMIN("Admin - Full system access"),
    MEMBER("Member - Basic access for borrowing items"),
    LOGISTICS_OFFICER("Logistics Officer - Manage inventory and borrowing");
    
    private final String description;
    
    Role(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}