package com.carebridge.ui.common;

import com.carebridge.dao.WorkRequestDAO;
import com.carebridge.exception.DataAccessException;
import com.carebridge.exception.ValidationException;
import com.carebridge.model.UserAccount;
import com.carebridge.model.enterprise.Enterprise;
import com.carebridge.model.workrequest.WorkRequest;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Reusable page that shows a list of work requests in a table with action buttons.
 * Subclasses only decide WHICH requests to load and WHICH buttons to add.
 */
public abstract class RequestListPage extends JPanel implements Refreshable {

    protected final UserAccount account;
    protected final Enterprise enterprise;
    protected final WorkRequestDAO requestDAO = new WorkRequestDAO();

    private final DefaultTableModel model =
            UIUtil.readOnlyModel("ID", "Type", "From", "To", "Patient", "Details", "Status", "Created");
    protected final JTable table = UIUtil.createTable(model);
    private final JPanel northPanel = new JPanel();
    private final JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
    private List<WorkRequest> currentRequests = new ArrayList<>();

    protected RequestListPage(String title, String subtitle, UserAccount account, Enterprise enterprise) {
        super(new BorderLayout(0, 8));
        this.account = account;
        this.enterprise = enterprise;

        northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.add(UIStyle.header(title, subtitle), BorderLayout.WEST);
        northPanel.add(headerRow);
        add(northPanel, BorderLayout.NORTH);

        StatusCellRenderer.applyTo(table);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(5).setPreferredWidth(220);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel commonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        JButton details = UIStyle.button("View details", UIStyle.NEUTRAL);
        details.addActionListener(e -> UIUtil.safely(this, this::viewDetails));
        JButton reload = UIStyle.button("Refresh", UIStyle.NEUTRAL);
        reload.addActionListener(e -> UIUtil.safely(this, this::refresh));
        commonBar.add(details);
        commonBar.add(reload);

        JPanel south = new JPanel(new BorderLayout());
        south.add(actionBar, BorderLayout.WEST);
        south.add(commonBar, BorderLayout.EAST);
        add(south, BorderLayout.SOUTH);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    UIUtil.safely(RequestListPage.this, RequestListPage.this::viewDetails);
                }
            }
        });
    }

    /** Which requests this page shows. */
    protected abstract List<WorkRequest> loadRequests() throws DataAccessException;

    @Override
    public void refresh() throws DataAccessException {
        currentRequests = loadRequests();
        model.setRowCount(0);
        for (WorkRequest r : currentRequests) {
            model.addRow(new Object[]{
                    r.getId(), r.getRequestType().toString(), r.getSenderName(), r.getReceiverDisplay(),
                    UIUtil.orDash(r.getPatientName()), r.getSummary(), r.getStatus().toString(),
                    UIUtil.formatDate(r.getCreatedAt())
            });
        }
    }

    protected void addAction(String text, Color color, UIUtil.Action action) {
        JButton button = UIStyle.button(text, color);
        button.addActionListener(e -> UIUtil.safely(this, action));
        actionBar.add(button);
    }

    /** Extra content placed above the table (for example a form). */
    protected void addAboveTable(JComponent component) {
        northPanel.add(component);
    }

    /** Returns the selected request or explains to the user that they must select one. */
    protected WorkRequest requireSelection() throws ValidationException {
        Integer id = UIUtil.selectedId(table);
        if (id == null) {
            throw new ValidationException("Please select a request in the table first.");
        }
        for (WorkRequest request : currentRequests) {
            if (request.getId() == id) {
                return request;
            }
        }
        throw new ValidationException("That request is no longer available. Please refresh.");
    }

    private void viewDetails() throws ValidationException {
        WorkRequest request = requireSelection();
        UIUtil.showText(this, "Request #" + request.getId(), request.describe());
    }
}
