package com.carebridge.ui.hospitaladmin;

import com.carebridge.dao.PatientDAO;
import com.carebridge.dao.UserAccountDAO;
import com.carebridge.dao.WorkRequestDAO;
import com.carebridge.exception.DataAccessException;
import com.carebridge.model.RequestStatus;
import com.carebridge.model.RequestType;
import com.carebridge.model.RoleType;
import com.carebridge.model.enterprise.Enterprise;
import com.carebridge.ui.common.DashboardPanel;
import com.carebridge.ui.common.Refreshable;
import com.carebridge.ui.common.UIStyle;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.util.LinkedHashMap;
import java.util.Map;

public class HospitalDashboardPage extends JPanel implements Refreshable {

    private final Enterprise hospital;
    private final DashboardPanel dashboard = new DashboardPanel();
    private final PatientDAO patientDAO = new PatientDAO();
    private final UserAccountDAO userDAO = new UserAccountDAO();
    private final WorkRequestDAO requestDAO = new WorkRequestDAO();

    public HospitalDashboardPage(Enterprise hospital) {
        super(new BorderLayout(0, 10));
        this.hospital = hospital;
        add(UIStyle.header("Hospital overview", "Live numbers for " + hospital.getName() + "."), BorderLayout.NORTH);
        add(dashboard, BorderLayout.CENTER);
    }

    @Override
    public void refresh() throws DataAccessException {
        Map<String, Integer> labTests = requestDAO.countByStatus(RequestType.LAB_TEST, hospital.getId(), true);
        Map<String, Integer> assignments =
                requestDAO.countByStatus(RequestType.PATIENT_ASSIGNMENT, hospital.getId(), false);
        int totalLabTests = 0;
        for (int count : labTests.values()) {
            totalLabTests += count;
        }

        Map<String, Integer> stats = new LinkedHashMap<>();
        stats.put("Patients", patientDAO.countByHospital(hospital.getId()));
        stats.put("Doctors", userDAO.countByEnterpriseAndRole(hospital.getId(), RoleType.DOCTOR));
        stats.put("Pending assignments", assignments.get(RequestStatus.PENDING.toString()));
        stats.put("Lab tests ordered", totalLabTests);
        dashboard.update(stats, "Lab tests ordered by our doctors, by status", labTests);
    }
}
