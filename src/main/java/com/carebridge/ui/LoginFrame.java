package com.carebridge.ui;

import com.carebridge.dao.UserAccountDAO;
import com.carebridge.exception.DataAccessException;
import com.carebridge.exception.ValidationException;
import com.carebridge.model.EcoSystem;
import com.carebridge.model.UserAccount;
import com.carebridge.model.enterprise.Enterprise;
import com.carebridge.ui.common.FormBuilder;
import com.carebridge.ui.common.UIStyle;
import com.carebridge.ui.common.UIUtil;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final UserAccountDAO userDAO = new UserAccountDAO();

    public LoginFrame() {
        super("CareBridge - Sign in");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(820, 480);
        setMinimumSize(new Dimension(720, 440));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(createBrandPanel());
        root.add(createFormPanel());
        setContentPane(root);
    }

    private JPanel createBrandPanel() {
        JPanel brand = new JPanel();
        brand.setBackground(UIStyle.HEADER);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(BorderFactory.createEmptyBorder(80, 40, 40, 40));

        JLabel name = new JLabel("CareBridge");
        name.setFont(new Font("SansSerif", Font.BOLD, 40));
        name.setForeground(Color.WHITE);
        JLabel tagline = new JLabel("<html>Hospitals and labs working as one network:<br>"
                + "patients assigned, tests ordered and results returned without paper.</html>");
        tagline.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tagline.setForeground(new Color(0xB2DFDB));
        tagline.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));

        brand.add(name);
        brand.add(tagline);
        return brand;
    }

    private JPanel createFormPanel() {
        JButton loginButton = UIStyle.button("Sign in", UIStyle.PRIMARY);
        loginButton.addActionListener(e -> UIUtil.safely(this, this::login));
        getRootPane().setDefaultButton(loginButton);

        JLabel title = new JLabel("Sign in");
        title.setFont(UIStyle.TITLE_FONT);
        title.setForeground(UIStyle.HEADER);

        JLabel hint = new JLabel("<html><small>Demo accounts: hadmin / admin123, doctor1 / doctor123,<br>"
                + "labadmin / admin123, labtech1 / tech123</small></html>");
        hint.setForeground(UIStyle.NEUTRAL);

        JPanel form = new FormBuilder()
                .addFullWidth(title)
                .add("Username", usernameField)
                .add("Password", passwordField)
                .addFullWidth(loginButton)
                .addFullWidth(hint)
                .build();
        form.setPreferredSize(new Dimension(300, 260));

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.add(form);
        JPanel container = new JPanel(new BorderLayout());
        container.add(wrapper, BorderLayout.CENTER);
        return container;
    }

    private void login() throws ValidationException, DataAccessException {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            throw new ValidationException("Enter your username and password.");
        }
        UserAccount account = userDAO.authenticate(username, password);
        if (account == null) {
            passwordField.setText("");
            throw new ValidationException("Username or password is incorrect.");
        }
        EcoSystem.getInstance().load();
        Enterprise enterprise = EcoSystem.getInstance().getEnterpriseById(account.getEnterpriseId());
        if (enterprise == null) {
            throw new ValidationException("Your account is not linked to a valid hospital or lab.");
        }
        new MainFrame(account, enterprise).setVisible(true);
        dispose();
    }
}
