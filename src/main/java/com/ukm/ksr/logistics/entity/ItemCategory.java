package com.ukm.ksr.logistics.entity;

public enum ItemCategory {
    MEDICAL_EQUIPMENT("Alat Medis"),
    LOGISTICS("Logistik"),
    UNIFORM("Seragam"),
    EVENT_EQUIPMENT("Perlengkapan Kegiatan"),
    OFFICE_SUPPLIES("Perlengkapan Kantor"),
    TRAINING_EQUIPMENT("Perlengkapan Pelatihan");
    
    private final String displayName;
    
    ItemCategory(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}