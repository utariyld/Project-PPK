package com.ukm.ksr.logistics.entity;

public enum ItemStatus {
    AVAILABLE("Tersedia"),
    BORROWED("Dipinjam"),
    DAMAGED("Rusak"),
    LOST("Hilang"),
    MAINTENANCE("Dalam Perawatan");
    
    private final String displayName;
    
    ItemStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}