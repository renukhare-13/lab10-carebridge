package com.carebridge.ui.common;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Map;

/** Data visualization: a row of number cards plus a bar chart. */
public class DashboardPanel extends JPanel {

    private static final Color[] CARD_COLORS = {UIStyle.PRIMARY, UIStyle.INFO, UIStyle.WARNING, UIStyle.SUCCESS};

    private final JPanel cardRow = new JPanel(new GridLayout(1, 0, 12, 0));
    private final BarChartPanel chart = new BarChartPanel();

    public DashboardPanel() {
        super(new BorderLayout(0, 16));
        add(cardRow, BorderLayout.NORTH);
        add(chart, BorderLayout.CENTER);
    }

    public void update(Map<String, Integer> stats, String chartTitle, Map<String, Integer> chartData) {
        cardRow.removeAll();
        int index = 0;
        for (Map.Entry<String, Integer> stat : stats.entrySet()) {
            cardRow.add(createCard(stat.getKey(), stat.getValue(), CARD_COLORS[index % CARD_COLORS.length]));
            index++;
        }
        cardRow.revalidate();
        cardRow.repaint();
        chart.setData(chartTitle, chartData);
    }

    private JPanel createCard(String label, int value, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, accent),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        card.setBackground(Color.WHITE);
        JLabel number = new JLabel(String.valueOf(value));
        number.setFont(new Font("SansSerif", Font.BOLD, 28));
        number.setForeground(accent);
        JLabel caption = new JLabel(label);
        caption.setForeground(UIStyle.NEUTRAL);
        card.add(number, BorderLayout.CENTER);
        card.add(caption, BorderLayout.SOUTH);
        return card;
    }
}
