package UtilLayer;
/**
 *
 * @author Dihan Visagie
 */
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.math.BigDecimal;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

/* Shared colours, fonts and styling helpers so all screens look the same. */
public class UIStyle {

    // Colours
    public static final Color PRIMARY    = new Color(1, 60, 193);   // teal
    public static final Color PRIMARY_DARK = new Color(43, 95, 253);
    public static final Color DANGER     = new Color(185, 28, 28);    // red
    public static final Color SECONDARY  = new Color(100, 116, 139);  // grey-blue
    public static final Color BACKGROUND = new Color(243, 244, 246);  // light grey
    public static final Color CARD       = Color.WHITE;
    public static final Color TEXT       = new Color(31, 41, 55);
    public static final Color GRID       = new Color(229, 231, 235);
    public static final Color SELECTION  = new Color(9, 159, 174);

    // Fonts
    public static final Font FONT_NORMAL = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONT_BOLD   = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_TITLE  = new Font("SansSerif", Font.BOLD, 24);
    public static final Font FONT_HEADING = new Font("SansSerif", Font.BOLD, 16);

    private UIStyle() {
    }

    // Buttons

    public static void stylePrimaryButton(JButton b)   { styleButton(b, PRIMARY, Color.WHITE); }
    public static void styleDangerButton(JButton b)    { styleButton(b, DANGER, Color.WHITE); }
    public static void styleSecondaryButton(JButton b) { styleButton(b, SECONDARY, Color.WHITE); }

    private static void styleButton(JButton b, Color background, Color foreground) {
        b.setBackground(background);
        b.setForeground(foreground);
        b.setFont(FONT_BOLD);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
    }

    // Labels

    /* Large screen title */
    public static JLabel titleLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_TITLE);
        l.setForeground(PRIMARY_DARK);
        return l;
    }

    /* Normal form label */
    public static JLabel formLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BOLD);
        l.setForeground(TEXT);
        return l;
    }

    // Tables

    /* Applies the app's table look: coloured header, taller rows, light grid. */
    public static void styleTable(JTable table) {
        table.setFont(FONT_NORMAL);
        table.setForeground(TEXT);
        table.setRowHeight(28);
        table.setGridColor(GRID);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setIntercellSpacing(new Dimension(0, 1));

        // Custom header renderer, so the colours show on every look and feel
        DefaultTableCellRenderer header = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                setBackground(PRIMARY);
                setForeground(Color.WHITE);
                setFont(FONT_BOLD);
                setHorizontalAlignment(SwingConstants.LEFT);
                setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
                return this;
            }
        };
        table.getTableHeader().setDefaultRenderer(header);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
    }

    // Formatting

    /* Formats money as "R 1,234.50". */
    public static String formatMoney(BigDecimal amount) {
        if (amount == null) {
            return "R 0.00";
        }
        return String.format(Locale.US, "R %,.2f", amount);
    }
}