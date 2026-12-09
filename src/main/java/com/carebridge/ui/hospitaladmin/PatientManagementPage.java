package com.carebridge.ui.hospitaladmin;

import com.carebridge.dao.PatientDAO;
import com.carebridge.dao.UserAccountDAO;
import com.carebridge.dao.WorkRequestDAO;
import com.carebridge.exception.DataAccessException;
import com.carebridge.exception.ValidationException;
import com.carebridge.model.Patient;
import com.carebridge.model.RequestType;
import com.carebridge.model.RoleType;
import com.carebridge.model.UserAccount;
import com.carebridge.model.enterprise.Enterprise;
import com.carebridge.model.workrequest.PatientAssignmentRequest;
import com.carebridge.ui.common.FormBuilder;
import com.carebridge.ui.common.Refreshable;
import com.carebridge.ui.common.UIStyle;
import com.carebridge.ui.common.UIUtil;
import com.carebridge.util.Validator;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/** Hospital Admin: CRUD on patients and sending Patient Assignment requests to doctors. */
public class PatientManagementPage extends JPanel implements Refreshable {

    private final UserAccount admin;
    private final Enterprise hospital;
    private final PatientDAO patientDAO = new PatientDAO();
    private final UserAccountDAO userDAO = new UserAccountDAO();
    private final WorkRequestDAO requestDAO = new WorkRequestDAO();

    private final DefaultTableModel model =
            UIUtil.readOnlyModel("ID", "Full Name", "Age", "Gender", "Phone", "Assigned Doctor");
    private final JTable table = UIUtil.createTable(model);
    private final JTextField nameField = new JTextField(16);
    private final JTextField ageField = new JTextField(16);
    private final JComboBox<String> genderBox = new JComboBox<>(Patient.GENDERS);
    private final JTextField phoneField = new JTextField(16);
    private final JComboBox<UserAccount> doctorBox = new JComboBox<>();

    private List<Patient> patients = new ArrayList<>();
    private Patient selected;

    public PatientManagementPage(UserAccount admin, Enterprise hospital) {
        super(new BorderLayout(12, 8));
        this.admin = admin;
        this.hospital = hospital;

        add(UIStyle.header("Patients",
                "Register patients, keep their details up to date and assign them to a doctor."), BorderLayout.NORTH);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(createSidePanel(), BorderLayout.EAST);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
    }

    private JPanel createSidePanel() {
        JButton addButton = UIStyle.button("Register", UIStyle.SUCCESS);
        JButton updateButton = UIStyle.button("Save changes", UIStyle.PRIMARY);
        JButton deleteButton = UIStyle.button("Delete", UIStyle.DANGER);
        JButton clearButton = UIStyle.button("Clear", UIStyle.NEUTRAL);
        addButton.addActionListener(e -> UIUtil.safely(this, this::addPatient));
        updateButton.addActionListener(e -> UIUtil.safely(this, this::updatePatient));
        deleteButton.addActionListener(e -> UIUtil.safely(this, this::deletePatient));
        clearButton.addActionListener(e -> clearForm());

        JPanel crudButtons = new JPanel(new GridLayout(2, 2, 8, 8));
        crudButtons.add(addButton);
        crudButtons.add(updateButton);
        crudButtons.add(deleteButton);
        crudButtons.add(clearButton);

        JPanel detailsForm = new FormBuilder()
                .add("Full name", nameField)
                .add("Age", ageField)
                .add("Gender", genderBox)
                .add("Phone", phoneField)
                .addFullWidth(crudButtons)
                .build();
        detailsForm.setBorder(BorderFactory.createTitledBorder("Patient details"));

        JButton assignButton = UIStyle.button("Send assignment request", UIStyle.INFO);
        assignButton.addActionListener(e -> UIUtil.safely(this, this::sendAssignment));
        JPanel assignForm = new FormBuilder()
                .add("Doctor", doctorBox)
                .addFullWidth(assignButton)
                .build();
        assignForm.setBorder(BorderFactory.createTitledBorder("Assign selected patient to a doctor"));

        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.add(detailsForm);
        side.add(assignForm);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(side, BorderLayout.NORTH);
        wrapper.setPreferredSize(new Dimension(350, 0));
        return wrapper;
    }

    @Override
    public void refresh() throws DataAccessException {
        patients = patientDAO.findByHospital(hospital.getId());
        model.setRowCount(0);
        for (Patient p : patients) {
            model.addRow(new Object[]{p.getId(), p.getFullName(), p.getAge(), p.getGender(), p.getPhone(),
                    p.getDoctorName() == null ? "Not assigned" : p.getDoctorName()});
        }
        doctorBox.removeAllItems();
        for (UserAccount doctor : userDAO.findByEnterpriseAndRole(hospital.getId(), RoleType.DOCTOR)) {
            doctorBox.addItem(doctor);
        }
        clearForm();
    }

    private void fillFormFromSelection() {
        Integer id = UIUtil.selectedId(table);
        if (id == null) {
            return;
        }
        for (Patient p : patients) {
            if (p.getId() == id) {
                selected = p;
                nameField.setText(p.getFullName());
                ageField.setText(String.valueOf(p.getAge()));
                genderBox.setSelectedItem(p.getGender());
                phoneField.setText(p.getPhone());
                return;
            }
        }
    }

    private Patient readForm() throws ValidationException {
        Patient patient = new Patient();
        patient.setFullName(Validator.requireName(nameField.getText(), "Full name"));
        patient.setAge(Validator.requireInt(ageField.getText(), "Age", 0, 120));
        patient.setGender((String) genderBox.getSelectedItem());
        patient.setPhone(Validator.requirePhone(phoneField.getText()));
        patient.setHospitalId(hospital.getId());
        return patient;
    }

    private void addPatient() throws ValidationException, DataAccessException {
        Patient patient = readForm();
        patientDAO.create(patient);
        refresh();
        UIUtil.info(this, patient.getFullName() + " is registered. Select the patient to assign a doctor.");
    }

    private void updatePatient() throws ValidationException, DataAccessException {
        Patient current = requireSelectedPatient();
        Patient patient = readForm();
        patient.setId(current.getId());
        patientDAO.update(patient);
        refresh();
        UIUtil.info(this, "Changes saved for " + patient.getFullName() + ".");
    }

    private void deletePatient() throws ValidationException, DataAccessException {
        Patient patient = requireSelectedPatient();
        if (!UIUtil.confirm(this, "Delete " + patient.getFullName() + "?\n"
                + "Their lab tests and requests will also be deleted.")) {
            return;
        }
        patientDAO.delete(patient.getId());
        refresh();
        UIUtil.info(this, "Patient deleted.");
    }

    /** Work request #1: Hospital Admin -> Doctor. */
    private void sendAssignment() throws ValidationException, DataAccessException {
        Patient patient = requireSelectedPatient();
        UserAccount doctor = (UserAccount) doctorBox.getSelectedItem();
        if (doctor == null) {
            throw new ValidationException("Add a doctor on the Doctors tab first.");
        }
        if (doctor.getId() == (patient.getDoctorId() == null ? -1 : patient.getDoctorId())) {
            throw new ValidationException(patient.getFullName() + " is already assigned to " + doctor.getFullName() + ".");
        }
        if (requestDAO.hasOpenRequestForPatient(patient.getId(), RequestType.PATIENT_ASSIGNMENT)) {
            throw new ValidationException(patient.getFullName() + " already has a pending assignment request.");
        }
        String note = UIUtil.askText(this, "Reason for the visit (optional):", "Assign " + patient.getFullName());
        if (note == null) {
            return;
        }
        PatientAssignmentRequest request = new PatientAssignmentRequest();
        request.setSenderId(admin.getId());
        request.setReceiverId(doctor.getId());
        request.setReceiverEnterpriseId(hospital.getId());
        request.setReceiverRole(RoleType.DOCTOR);
        request.setPatientId(patient.getId());
        request.setMessage(Validator.optionalText(note, "Reason", 500));
        requestDAO.create(request);
        refresh();
        UIUtil.info(this, "Assignment request sent to " + doctor.getFullName() + ".");
    }

    private Patient requireSelectedPatient() throws ValidationException {
        if (selected == null) {
            throw new ValidationException("Select a patient in the table first.");
        }
        return selected;
    }

    private void clearForm() {
        selected = null;
        table.clearSelection();
        nameField.setText("");
        ageField.setText("");
        genderBox.setSelectedIndex(0);
        phoneField.setText("");
    }
}
