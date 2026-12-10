package com.carebridge.ui;

import com.carebridge.model.UserAccount;
import com.carebridge.model.enterprise.Enterprise;
import com.carebridge.model.organization.Organization;
import com.carebridge.ui.common.UIStyle;
import com.carebridge.ui.common.UIUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

/** Main window after login. The center shows the work area created by the user's role. */
public class MainFrame extends JFrame {

    public MainFrame(UserAccount account, Enterprise enterprise) {
        super("CareBridge - " + account.getRoleType() + " - " + enterprise.getName());
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(1000, 620));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(createTopBar(account, enterprise), BorderLayout.NORTH);
        // Polymorphism: each Role subclass returns its own work area
        add(account.getRole().createWorkArea(account, enterprise), BorderLayout.CENTER);
    }

    private JPanel createTopBar(UserAccount account, Enterprise enterprise) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UIStyle.HEADER);
        bar.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel appName = new JLabel("CareBridge");
        appName.setFont(new Font("SansSerif", Font.BOLD, 22));
        appName.setForeground(Color.WHITE);

        Organization organization = enterprise.getOrganizationFor(account.getRoleType());
        String department = organization == null ? "" : organization.getName() + ", ";
        JLabel userInfo = new JLabel("<html><b>" + account.getFullName() + "</b> (" + account.getRoleType()
                + ")<br>" + department + enterprise.getName() + "</html>");
        userInfo.setForeground(new Color(0xE0F2F1));
        userInfo.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        JButton logout = UIStyle.button("Sign out", UIStyle.PRIMARY);
        logout.addActionListener(e -> {
            if (UIUtil.confirm(this, "Sign out of CareBridge?")) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });

        bar.add(appName, BorderLayout.WEST);
        bar.add(userInfo, BorderLayout.CENTER);
        bar.add(logout, BorderLayout.EAST);
        return bar;
    }
}
