package com.carebridge.model.role;

import com.carebridge.model.RoleType;
import com.carebridge.model.UserAccount;
import com.carebridge.model.enterprise.Enterprise;

import javax.swing.JPanel;

/**
 * A role decides what a user can do. Each subclass builds its own work area (polymorphism):
 * after login the app simply calls role.createWorkArea(...) without knowing which role it is.
 */
public abstract class Role {

    public abstract RoleType getType();

    public abstract JPanel createWorkArea(UserAccount account, Enterprise enterprise);

    public boolean isAdmin() {
        return getType().isAdmin();
    }

    /** Factory method: builds the right Role subclass for a role stored in the database. */
    public static Role of(RoleType type) {
        return switch (type) {
            case HOSPITAL_ADMIN -> new HospitalAdminRole();
            case DOCTOR -> new DoctorRole();
            case LAB_ADMIN -> new LabAdminRole();
            case LAB_TECHNICIAN -> new LabTechnicianRole();
        };
    }

    @Override
    public String toString() {
        return getType().toString();
    }
}
