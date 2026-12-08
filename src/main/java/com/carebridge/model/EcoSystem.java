package com.carebridge.model;

import com.carebridge.dao.EnterpriseDAO;
import com.carebridge.exception.DataAccessException;
import com.carebridge.model.enterprise.Enterprise;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Top of the hierarchy (Singleton): the whole health network with all its enterprises. */
public final class EcoSystem {

    private static final EcoSystem INSTANCE = new EcoSystem();

    private final EnterpriseDAO enterpriseDAO = new EnterpriseDAO();
    private List<Enterprise> enterprises = new ArrayList<>();

    private EcoSystem() {
    }

    public static EcoSystem getInstance() {
        return INSTANCE;
    }

    public String getName() {
        return "CareBridge Health Network";
    }

    /** Loads all enterprises from the database. */
    public void load() throws DataAccessException {
        enterprises = enterpriseDAO.findAll();
    }

    public List<Enterprise> getEnterprises() {
        return Collections.unmodifiableList(enterprises);
    }

    public List<Enterprise> getEnterprisesByType(EnterpriseType type) {
        List<Enterprise> result = new ArrayList<>();
        for (Enterprise enterprise : enterprises) {
            if (enterprise.getType() == type) {
                result.add(enterprise);
            }
        }
        return result;
    }

    public Enterprise getEnterpriseById(int id) {
        for (Enterprise enterprise : enterprises) {
            if (enterprise.getId() == id) {
                return enterprise;
            }
        }
        return null;
    }
}
