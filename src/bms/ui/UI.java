package bms.ui;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Collections;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;

/** Shared colours and components. Change PRIMARY to change the theme colour. */
public final class UI {

    public static final Color PRIMARY = new Color(0x2563EB);
    public static final Color DARK = new Color(0x1E3A8A);
    public static final Color BACKGROUND = new Color(0xF1F5F9);
    public static final Color MUTED = new Color(0x64748B);
    public static final Color LINE = new Color(0xE2E8F0);
    public static final Color GREEN = new Color(0x16A34A);
    public static final Color RED = new Color(0xDC2626);

    private UI() {
    }

    public static void setup() {
        FlatLightLaf.setGlobalExtraDefaults(Collections.singletonMap("@accentColor", "#2563EB"));
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("Component.focusWidth", 1);
    }

    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    public static JLabel label(String text, int style, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    public static JButton primary(String text) {
        JButton b = button(text);
        b.setBackground(PRIMARY);
        b.setForeground(Color.WHITE);
        return b;
    }

    public static JButton button(String text) {
        JButton b = new JButton(text);
        b.setFont(font(Font.BOLD, 13));
        b.setMargin(new Insets(8, 16, 8, 16));
        return b;
    }

    public static void placeholder(JComponent field, String text) {
        field.putClientProperty("JTextField.placeholderText", text);
    }

    /** Blue bar at the top of a window. The right component may be null. */
    public static JPanel header(String title, String subtitle, JComponent right) {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(DARK);
        bar.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        JPanel text = new JPanel(new GridLayout(0, 1, 0, 2));
        text.setOpaque(false);
        text.add(label(title, Font.BOLD, 20, Color.WHITE));
        text.add(label(subtitle, Font.PLAIN, 13, new Color(0xBFDBFE)));
        bar.add(text, BorderLayout.CENTER);
        if (right != null) {
            JPanel holder = new JPanel(new GridBagLayout());
            holder.setOpaque(false);
            holder.add(right);
            bar.add(holder, BorderLayout.EAST);
        }
        return bar;
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(14, 18, 14, 18));
    }

    public static JPanel statCard(String title, JLabel value) {
        JPanel card = new JPanel(new GridLayout(0, 1, 0, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(cardBorder());
        card.add(label(title, Font.PLAIN, 13, MUTED));
        value.setFont(font(Font.BOLD, 24));
        value.setForeground(DARK);
        card.add(value);
        return card;
    }

    /** Adds a "label above field" pair to a GridBagLayout form. */
    public static void field(JPanel form, String text, JComponent input, int x, int y, int width) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = x;
        g.gridy = y * 2;
        g.gridwidth = width;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(8, 8, 4, 8);
        form.add(label(text, Font.BOLD, 12, MUTED), g);
        g.gridy = y * 2 + 1;
        g.insets = new Insets(0, 8, 4, 8);
        g.ipady = 10;
        form.add(input, g);
    }

    public static JScrollPane table(JTable table) {
        table.setRowHeight(34);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(LINE);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(font(Font.BOLD, 13));
        table.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                    boolean focus, int row, int column) {
                Object shown = value instanceof BigDecimal ? money((BigDecimal) value) : value;
                super.getTableCellRendererComponent(t, shown, selected, false, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                Color color = selected ? t.getSelectionForeground() : t.getForeground();
                if (!selected && "ACTIVE".equals(value)) {
                    color = GREEN;
                } else if (!selected && "FROZEN".equals(value)) {
                    color = RED;
                }
                setForeground(color);
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, renderer);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(LINE));
        return scroll;
    }

    public static String money(BigDecimal amount) {
        return new DecimalFormat("#,##0.00").format(amount);
    }
}
