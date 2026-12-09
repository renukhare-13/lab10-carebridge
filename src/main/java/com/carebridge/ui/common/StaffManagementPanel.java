package com.carebridge.ui.common;

import com.carebridge.dao.UserAccountDAO;
import com.carebridge.exception.DataAccessException;
import com.carebridge.exception.ValidationException;
import com.carebridge.model.RoleType;
import com.carebridge.model.UserAccount;
import com.carebridge.model.enterprise.Enterprise;
import com.carebridge.model.role.Role;
import com.carebridge.util.PasswordUtil;
import com.carebridge.util.Validator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;

/**
 * Admin screen for full CRUD on staff accounts of one role (doctors or lab technicians).
 * Used by both the Hospital Admin and the Lab Admin.
 */
public class StaffManagementPanel extends JPanel implements Refreshable {

    private final Enterprise enterprise;
    private final RoleType roleType;
    private final UserAccountDAO userDAO = new UserAccountDAO();

    private final DefaultTableModel model = UIUtil.readOnlyModel("ID", "Full Name", "Username", "Email", "Created");
    private final JTable table = UIUtil.createTable(model);
    private final JTextField nameField = new JTextField(18);
    private final JTextField usernameField = new JTextField(18);
    private final JTextField emailField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private Integer selectedId;

    public StaffManagementPanel(Enterprise enterprise, RoleType roleType) {
        super(new BorderLayout(12, 8));
        this.enterprise = enterprise;
        this.roleType = roleType;

        add(UIStyle.header(roleType + " accounts",
                "Create, update and delete " + roleType.toString().toLowerCase() + " accounts of "
                        + enterprise.getName() + "."), BorderLayout.NORTH);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton addButton = UIStyle.button("Add", UIStyle.SUCCESS);
        JButton updateButton = UIStyle.button("Save changes", UIStyle.PRIMARY);
        JButton deleteButton = UIStyle.button("Delete", UIStyle.DANGER);
        JButton clearButton = UIStyle.button("Clear", UIStyle.NEUTRAL);
        addButton.addActionListener(e -> UIUtil.safely(this, this::addAccount));
        updateButton.addActionListener(e -> UIUtil.safely(this, this::updateAccount));
        deleteButton.addActionListener(e -> UIUtil.safely(this, this::deleteAccount));
        clearButton.addActionListener(e -> clearForm());

        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel form = new FormBuilder()
                .add("Full name", nameField)
                .add("Username", usernameField)
                .add("Email", emailField)
                .add("Password", passwordField)
                .addFullWidth(buttons)
                .build();
        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setBorder(BorderFactory.createTitledBorder("Account details"));
        formWrapper.add(form, BorderLayout.NORTH);
        formWrapper.setPreferredSize(new Dimension(340, 0));
        add(formWrapper, BorderLayout.EAST);

        passwordField.setToolTipText("When editing, leave empty to keep the current password");
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
    }

    @Override
    public void refresh() throws DataAccessException {
        List<UserAccount> users = userDAO.findByEnterpriseAndRole(enterprise.getId(), roleType);
        model.setRowCount(0);
        for (UserAccount user : users) {
            model.addRow(new Object[]{user.getId(), user.getFullName(), user.getUsername(),
                    UIUtil.orDash(user.getEmail()), UIUtil.formatDate(user.getCreatedAt())});
        }
        clearForm();
    }

    private void fillFormFromSelection() {
        Integer id = UIUtil.selectedId(table);
        if (id == null) {
            return;
        }
        int row = table.convertRowIndexToModel(table.getSelectedRow());
        selectedId = id;
        nameField.setText(String.valueOf(model.getValueAt(row, 1)));
        usernameField.setText(String.valueOf(model.getValueAt(row, 2)));
        String email = String.valueOf(model.getValueAt(row, 3));
        emailField.setText("-".equals(email) ? "" : email);
        passwordField.setText("");
    }

    private void addAccount() throws ValidationException, DataAccessException {
        String name = Validator.requireName(nameField.getText(), "Full name");
        String username = Validator.requireUsername(usernameField.getText());
        String email = Validator.optionalEmail(emailField.getText());
        String password = Validator.requirePassword(passwordField.getPassword());
        if (userDAO.usernameExists(username, 0)) {
            throw new ValidationException("The username \"" + username + "\" is already taken.");
        }
        UserAccount user = new UserAccount();
        user.setFullName(name);
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(PasswordUtil.hash(password));
        user.setRole(Role.of(roleType));
        user.setEnterpriseId(enterprise.getId());
        userDAO.create(user);
        refresh();
        UIUtil.info(this, roleType + " account created for " + name + ".");
    }

    private void updateAccount() throws ValidationException, DataAccessException {
        if (selectedId == null) {
            throw new ValidationException("Select an account in the table to edit it.");
        }
        String name = Validator.requireName(nameField.getText(), "Full name");
        String username = Validator.requireUsername(usernameField.getText());
        String email = Validator.optionalEmail(emailField.getText());
        String newPassword = null;
        if (passwordField.getPassword().length > 0) {
            newPassword = Validator.requirePassword(passwordField.getPassword());
        }
        if (userDAO.usernameExists(username, selectedId)) {
            throw new ValidationException("The username \"" + username + "\" is already taken.");
        }
        UserAccount user = userDAO.findById(selectedId);
        if (user == null) {
            throw new ValidationException("This account no longer exists. Please refresh.");
        }
        user.setFullName(name);
        user.setUsername(username);
        user.setEmail(email);
        userDAO.update(user);
        if (newPassword != null) {
            userDAO.updatePassword(user.getId(), PasswordUtil.hash(newPassword));
        }
        refresh();
        UIUtil.info(this, "Changes saved for " + name + ".");
    }

    private void deleteAccount() throws ValidationException, DataAccessException {
        if (selectedId == null) {
            throw new ValidationException("Select an account in the table to delete it.");
        }
        if (!UIUtil.confirm(this, "Delete the account of " + nameField.getText() + "?")) {
            return;
        }
        userDAO.delete(selectedId);
        refresh();
        UIUtil.info(this, "Account deleted.");
    }

    private void clearForm() {
        selectedId = null;
        table.clearSelection();
        nameField.setText("");
        usernameField.setText("");
        emailField.setText("");
        passwordField.setText("");
    }
}
