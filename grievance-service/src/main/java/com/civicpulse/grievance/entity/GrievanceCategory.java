package com.civicpulse.grievance.entity;

public enum GrievanceCategory {
    WATER_SUPPLY(Department.WATER, 48),
    DRAINAGE(Department.SANITATION, 48),
    ELECTRICITY(Department.ELECTRICITY, 24),
    STREET_LIGHT(Department.ELECTRICITY, 72),
    ROADS(Department.ROADS, 120),
    SANITATION(Department.SANITATION, 72),
    PUBLIC_HEALTH(Department.HEALTH, 24),
    OTHER(Department.GENERAL, 168);

    private final Department department;
    private final int baseSlaHours;

    GrievanceCategory(Department department, int baseSlaHours) {
        this.department = department;
        this.baseSlaHours = baseSlaHours;
    }

    public Department getDepartment() { return department; }
    public int getBaseSlaHours() { return baseSlaHours; }
}