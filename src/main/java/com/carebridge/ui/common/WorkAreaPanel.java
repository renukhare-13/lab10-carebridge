package com.carebridge.ui.common;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

/** Base class for every role's work area: a set of tabs that reload their data when opened. */
public abstract class WorkAreaPanel extends JPanel {

    private final JTabbedPane tabs = new JTabbedPane();
    private final List<Refreshable> pages = new ArrayList<>();

    protected WorkAreaPanel() {
        super(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));
        add(tabs, BorderLayout.CENTER);
        tabs.addChangeListener(e -> refreshSelectedTab());
    }

    protected <T extends JComponent & Refreshable> void addPage(String title, T page) {
        page.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        pages.add(page);
        tabs.addTab(title, page);
    }

    private void refreshSelectedTab() {
        int index = tabs.getSelectedIndex();
        if (index >= 0 && index < pages.size()) {
            UIUtil.safely(this, pages.get(index)::refresh);
        }
    }
}
