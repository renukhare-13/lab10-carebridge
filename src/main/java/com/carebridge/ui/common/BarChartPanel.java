package com.carebridge.ui.common;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** A simple bar chart drawn with Java2D (no external library needed). */
public class BarChartPanel extends JPanel {

    private static final Color[] COLORS = {
            UIStyle.WARNING, UIStyle.SUCCESS, UIStyle.INFO, UIStyle.PRIMARY, UIStyle.DANGER, UIStyle.NEUTRAL
    };

    private String title = "";
    private Map<String, Integer> data = new LinkedHashMap<>();

    public BarChartPanel() {
        setPreferredSize(new Dimension(500, 300));
        setOpaque(false);
    }

    public void setData(String title, Map<String, Integer> data) {
        this.title = title == null ? "" : title;
        this.data = data == null ? new LinkedHashMap<>() : new LinkedHashMap<>(data);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int left = 50;
            int right = 20;
            int top = 50;
            int bottom = 45;
            int chartWidth = getWidth() - left - right;
            int chartHeight = getHeight() - top - bottom;

            g2.setColor(UIStyle.HEADER);
            g2.setFont(getFont().deriveFont(Font.BOLD, 15f));
            g2.drawString(title, left, 28);

            if (data.isEmpty() || chartWidth <= 0 || chartHeight <= 20) {
                return;
            }
            int max = Math.max(1, Collections.max(data.values()));

            g2.setColor(new Color(0xD5DBDB));
            g2.drawLine(left, top + chartHeight, left + chartWidth, top + chartHeight);

            g2.setFont(getFont().deriveFont(12f));
            FontMetrics metrics = g2.getFontMetrics();
            int slot = chartWidth / data.size();
            int barWidth = Math.max(12, slot * 3 / 5);
            int index = 0;
            for (Map.Entry<String, Integer> entry : data.entrySet()) {
                int value = entry.getValue() == null ? 0 : entry.getValue();
                int barHeight = (int) Math.round((double) value / max * (chartHeight - 20));
                int x = left + index * slot + (slot - barWidth) / 2;
                int y = top + chartHeight - barHeight;

                g2.setColor(COLORS[index % COLORS.length]);
                g2.fillRoundRect(x, y, barWidth, barHeight, 6, 6);

                g2.setColor(UIStyle.HEADER);
                String valueText = String.valueOf(value);
                g2.drawString(valueText, x + (barWidth - metrics.stringWidth(valueText)) / 2, y - 5);

                g2.setColor(UIStyle.NEUTRAL);
                String label = entry.getKey();
                g2.drawString(label, x + (barWidth - metrics.stringWidth(label)) / 2, top + chartHeight + 18);
                index++;
            }
        } finally {
            g2.dispose();
        }
    }
}
