package com.civicpulse.servicemgmt.enums;

import java.util.List;

public enum ServiceType {

    BIRTH_CERTIFICATE("BC", 3, "HEALTH",
            List.of("childName", "dateOfBirth", "placeOfBirth", "fatherName", "motherName")),
    DEATH_CERTIFICATE("DC", 3, "HEALTH",
            List.of("deceasedName", "dateOfDeath", "placeOfDeath", "informantName")),
    INCOME_CERTIFICATE("IC", 5, "REVENUE",
            List.of("annualIncome", "occupation", "purpose")),
    RESIDENCE_CERTIFICATE("RC", 5, "REVENUE",
            List.of("address", "ward", "residingSinceYear")),
    TRADE_LICENSE("TL", 7, "LICENSING",
            List.of("businessName", "tradeCategory", "businessAddress"));

    private final String prefix;
    private final int slaDays;
    private final String departmentCode;
    private final List<String> requiredFields;

    ServiceType(String prefix, int slaDays, String departmentCode, List<String> requiredFields) {
        this.prefix = prefix;
        this.slaDays = slaDays;
        this.departmentCode = departmentCode;
        this.requiredFields = requiredFields;
    }

    public boolean isPermit() { return this == TRADE_LICENSE; }

    public String getPrefix()               { return prefix; }
    public int getSlaDays()                 { return slaDays; }
    public String getDepartmentCode()       { return departmentCode; }
    public List<String> getRequiredFields() { return requiredFields; }
}