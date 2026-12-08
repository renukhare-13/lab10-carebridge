package com.carebridge.model;

/** The four roles of the system: two admin roles and two normal roles. */
public enum RoleType {
    HOSPITAL_ADMIN("Hospital Admin", true, EnterpriseType.HOSPITAL),
    DOCTOR("Doctor", false, EnterpriseType.HOSPITAL),
    LAB_ADMIN("Lab Admin", true, EnterpriseType.LAB),
    LAB_TECHNICIAN("Lab Technician", false, EnterpriseType.LAB);

    private final String displayName;
    private final boolean admin;
    private final EnterpriseType enterpriseType;

    RoleType(String displayName, boolean admin, EnterpriseType enterpriseType) {
        this.displayName = displayName;
        this.admin = admin;
        this.enterpriseType = enterpriseType;
    }

    public boolean isAdmin() {
        return admin;
    }

    public EnterpriseType getEnterpriseType() {
        return enterpriseType;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
