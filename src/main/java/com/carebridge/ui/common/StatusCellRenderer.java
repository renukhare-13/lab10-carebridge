package com.carebridge.ui.common;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;
import java.awt.Font;

/** Colors the Status column so users can see the state of a request at a glance. */
public class StatusCellRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        cell.setFont(cell.getFont().deriveFont(Font.BOLD));
        if (!isSelected) {
            String status = value == null ? "" : value.toString();
            switch (status) {
                case "Pending" -> cell.setForeground(UIStyle.WARNING);
                case "In Progress" -> cell.setForeground(UIStyle.INFO);
                case "Accepted", "Completed" -> cell.setForeground(UIStyle.SUCCESS);
                case "Rejected" -> cell.setForeground(UIStyle.DANGER);
                default -> cell.setForeground(table.getForeground());
            }
        }
        return cell;
    }

    /** Applies the renderer to any column named "Status". */
    public static void applyTo(JTable table) {
        for (int i = 0; i < table.getColumnCount(); i++) {
            if ("Status".equals(table.getColumnName(i))) {
                table.getColumnModel().getColumn(i).setCellRenderer(new StatusCellRenderer());
            }
        }
    }
}
