package com.carebridge.ui.doctor;

import com.carebridge.dao.PatientDAO;
import com.carebridge.dao.WorkRequestDAO;
import com.carebridge.exception.DataAccessException;
import com.carebridge.exception.ValidationException;
import com.carebridge.model.EcoSystem;
import com.carebridge.model.EnterpriseType;
import com.carebridge.model.Patient;
import com.carebridge.model.RoleType;
import com.carebridge.model.UserAccount;
import com.carebridge.model.enterprise.Enterprise;
import com.carebridge.model.workrequest.LabTestRequest;
import com.carebridge.ui.common.FormBuilder;
import com.carebridge.ui.common.Refreshable;
import com.carebridge.ui.common.UIStyle;
import com.carebridge.ui.common.UIUtil;
import com.carebridge.util.Validator;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/** Doctor: sees their patients and orders lab tests from a lab (cross-enterprise). */
public class DoctorPatientsPage extends JPanel implements Refreshable {

    private final UserAccount doctor;
    private final PatientDAO patientDAO = new PatientDAO();
    private final WorkRequestDAO requestDAO = new WorkRequestDAO();
    private final DefaultTableModel model = UIUtil.readOnlyModel("ID", "Full Name", "Age", "Gender", "Phone");
    private final JTable table = UIUtil.createTable(model);
    private List<Patient> patients = new ArrayList<>();

    public DoctorPatientsPage(UserAccount doctor) {
        super(new BorderLayout(0, 8));
        this.doctor = doctor;
        add(UIStyle.header("My patients", "Select a patient and order a lab test from a partner lab."),
                BorderLayout.NORTH);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton orderButton = UIStyle.button("Order lab test", UIStyle.PRIMARY);
        orderButton.addActionListener(e -> UIUtil.safely(this, this::orderLabTest));
        JButton reload = UIStyle.button("Refresh", UIStyle.NEUTRAL);
        reload.addActionListener(e -> UIUtil.safely(this, this::refresh));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        actions.add(orderButton);
        actions.add(reload);
        add(actions, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() throws DataAccessException {
        patients = patientDAO.findByDoctor(doctor.getId());
        model.setRowCount(0);
        for (Patient p : patients) {
            model.addRow(new Object[]{p.getId(), p.getFullName(), p.getAge(), p.getGender(), p.getPhone()});
        }
    }

    /** Work request #2 (cross-enterprise): Doctor (Hospital) -> Lab Technician queue (Lab). */
    private void orderLabTest() throws ValidationException, DataAccessException {
        Patient patient = requireSelectedPatient();
        EcoSystem.getInstance().load();
        List<Enterprise> labs = EcoSystem.getInstance().getEnterprisesByType(EnterpriseType.LAB);
        if (labs.isEmpty()) {
            throw new ValidationException("There are no partner labs in the network yet.");
        }

        JComboBox<Enterprise> labBox = new JComboBox<>(labs.toArray(new Enterprise[0]));
        JComboBox<String> testBox = new JComboBox<>(LabTestRequest.TEST_TYPES);
        JComboBox<String> priorityBox = new JComboBox<>(LabTestRequest.PRIORITIES);
        JTextField notesField = new JTextField(24);
        JPanel form = new FormBuilder()
                .add("Lab", labBox)
                .add("Test", testBox)
                .add("Priority", priorityBox)
                .add("Notes for the lab", notesField)
                .build();

        int choice = JOptionPane.showConfirmDialog(this, form, "Order lab test for " + patient.getFullName(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        Enterprise lab = (Enterprise) labBox.getSelectedItem();
        if (lab == null) {
            throw new ValidationException("Please choose a lab.");
        }

        LabTestRequest request = new LabTestRequest();
        request.setSenderId(doctor.getId());
        request.setReceiverId(null); // goes to the lab's technician queue
        request.setReceiverEnterpriseId(lab.getId());
        request.setReceiverRole(RoleType.LAB_TECHNICIAN);
        request.setPatientId(patient.getId());
        request.setTestType((String) testBox.getSelectedItem());
        request.setPriority((String) priorityBox.getSelectedItem());
        request.setMessage(Validator.optionalText(notesField.getText(), "Notes", 500));
        requestDAO.create(request);
        UIUtil.info(this, request.getTestType() + " ordered at " + lab.getName()
                + ". Track it on the Lab orders tab.");
    }

    private Patient requireSelectedPatient() throws ValidationException {
        Integer id = UIUtil.selectedId(table);
        if (id == null) {
            throw new ValidationException("Select a patient in the table first.");
        }
        for (Patient p : patients) {
            if (p.getId() == id) {
                return p;
            }
        }
        throw new ValidationException("That patient is no longer available. Please refresh.");
    }
}
