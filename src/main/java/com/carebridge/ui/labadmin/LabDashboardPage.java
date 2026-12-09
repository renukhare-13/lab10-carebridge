package com.carebridge.ui.labadmin;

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

public class LabDashboardPage extends JPanel implements Refreshable {

    private final Enterprise lab;
    private final DashboardPanel dashboard = new DashboardPanel();
    private final UserAccountDAO userDAO = new UserAccountDAO();
    private final WorkRequestDAO requestDAO = new WorkRequestDAO();

    public LabDashboardPage(Enterprise lab) {
        super(new BorderLayout(0, 10));
        this.lab = lab;
        add(UIStyle.header("Lab overview", "Workload and supplies for " + lab.getName() + "."), BorderLayout.NORTH);
        add(dashboard, BorderLayout.CENTER);
    }

    @Override
    public void refresh() throws DataAccessException {
        Map<String, Integer> tests = requestDAO.countByStatus(RequestType.LAB_TEST, lab.getId(), false);
        Map<String, Integer> equipment = requestDAO.countByStatus(RequestType.EQUIPMENT, lab.getId(), false);

        Map<String, Integer> stats = new LinkedHashMap<>();
        stats.put("Technicians", userDAO.countByEnterpriseAndRole(lab.getId(), RoleType.LAB_TECHNICIAN));
        stats.put("Tests waiting", tests.get(RequestStatus.PENDING.toString()));
        stats.put("Tests in progress", tests.get(RequestStatus.IN_PROGRESS.toString()));
        stats.put("Supply requests waiting", equipment.get(RequestStatus.PENDING.toString()));
        dashboard.update(stats, "Lab tests received, by status", tests);
    }
}
