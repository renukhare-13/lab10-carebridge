package com.carebridge.ui.common;

import com.carebridge.exception.DataAccessException;
import com.carebridge.exception.ValidationException;

import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.awt.Dimension;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Helpers for dialogs and tables. safely(...) makes sure no action can crash the app. */
public final class UIUtil {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FunctionalInterface
    public interface Action {
        void run() throws Exception;
    }

    private UIUtil() {
    }

    /** Runs an action and turns any error into a clear dialog instead of a crash. */
    public static void safely(Component parent, Action action) {
        try {
            action.run();
        } catch (ValidationException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Please check", JOptionPane.WARNING_MESSAGE);
        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent, "Something went wrong: " + e.getMessage(),
                    "Unexpected error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Done", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Asks for multi-line text. Returns null when the user cancels. */
    public static String askText(Component parent, String prompt, String title) {
        JTextArea area = new JTextArea(5, 32);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        Object[] content = {prompt, new JScrollPane(area)};
        int choice = JOptionPane.showConfirmDialog(parent, content, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return choice == JOptionPane.OK_OPTION ? area.getText().trim() : null;
    }

    public static void showText(Component parent, String title, String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setCaretPosition(0);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(460, 300));
        JOptionPane.showMessageDialog(parent, scroll, title, JOptionPane.PLAIN_MESSAGE);
    }

    public static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.setFillsViewportHeight(true);
        return table;
    }

    /** The ID (first column) of the selected row, or null when nothing is selected. */
    public static Integer selectedId(JTable table) {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        Object value = table.getModel().getValueAt(modelRow, 0);
        return value instanceof Integer id ? id : null;
    }

    public static String formatDate(LocalDateTime time) {
        return time == null ? "-" : time.format(DATE_FORMAT);
    }

    public static String orDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }
}
