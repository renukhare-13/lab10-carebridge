package com.carebridge.model.enterprise;

import com.carebridge.model.EnterpriseType;
import com.carebridge.model.RoleType;
import com.carebridge.model.organization.Organization;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** An enterprise in the network (a hospital or a lab). It owns its organizations. */
public abstract class Enterprise {

    private final int id;
    private final String name;
    private final String address;
    private final List<Organization> organizations = new ArrayList<>();

    protected Enterprise(int id, String name, String address) {
        this.id = id;
        this.name = name;
        this.address = address;
    }

    public abstract EnterpriseType getType();

    /** Factory method: builds the right subclass for the type stored in the database. */
    public static Enterprise create(int id, String name, EnterpriseType type, String address) {
        return switch (type) {
            case HOSPITAL -> new Hospital(id, name, address);
            case LAB -> new Lab(id, name, address);
        };
    }

    protected void addOrganization(Organization organization) {
        organizations.add(organization);
    }

    public List<Organization> getOrganizations() {
        return Collections.unmodifiableList(organizations);
    }

    /** Finds which department a role belongs to, or null if this enterprise does not support it. */
    public Organization getOrganizationFor(RoleType roleType) {
        for (Organization organization : organizations) {
            if (organization.supports(roleType)) {
                return organization;
            }
        }
        return null;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    @Override
    public String toString() {
        return name;
    }
}
