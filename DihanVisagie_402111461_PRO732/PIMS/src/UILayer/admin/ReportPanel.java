package UILayer.admin;
/**
 *
 * @author Dihan Visagie
 */
import DAOLayer.ReportDAO;
import UtilLayer.UIStyle;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.print.PrinterException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.MessageFormat;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/* Admin tab: Sales, Item-Wise, Low Stock and Expiry reports. */
public class ReportPanel extends JPanel {

    private static final String[] REPORTS = {
            "Sales Report", "Item-Wise Report", "Low Stock Report", "Expiry Report"
    };

    private final ReportDAO dao = new ReportDAO();

    private final JComboBox<String> cboReport = new JComboBox<>(REPORTS);
    private final JCheckBox chkDates = new JCheckBox("Filter by date");
    private final JSpinner spFrom = new JSpinner(new SpinnerDateModel());
    private final JSpinner spTo = new JSpinner(new SpinnerDateModel());
    private final JLabel lblFrom = UIStyle.formLabel("From:");
    private final JLabel lblTo = UIStyle.formLabel("To:");
    private final JTable table = new JTable();
    private final JLabel lblSummary = new JLabel(" ");

    public ReportPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        add(buildToolbar(), BorderLayout.NORTH);

        UIStyle.styleTable(table);
        table.setAutoCreateRowSorter(true);
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(value instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                if (isSelected) {
                    setBackground(UIStyle.SELECTION);
                } else {
                    setBackground(Color.WHITE);
                }
                setForeground(UIStyle.TEXT);
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, cell);
        table.setDefaultRenderer(Number.class, cell);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(UIStyle.CARD);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.GRID),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        lblSummary.setFont(UIStyle.FONT_BOLD);
        lblSummary.setForeground(UIStyle.PRIMARY_DARK);
        footer.add(lblSummary, BorderLayout.WEST);
        add(footer, BorderLayout.SOUTH);

        updateDateControls();
        generate();
    }

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);
        bar.add(UIStyle.titleLabel("Reports"));
        bar.add(javax.swing.Box.createHorizontalStrut(20));

        cboReport.setFont(UIStyle.FONT_NORMAL);
        bar.add(UIStyle.formLabel("Report:"));
        bar.add(cboReport);

        chkDates.setFont(UIStyle.FONT_NORMAL);
        chkDates.setOpaque(false);
        bar.add(chkDates);

        spFrom.setEditor(new JSpinner.DateEditor(spFrom, "yyyy-MM-dd"));
        spTo.setEditor(new JSpinner.DateEditor(spTo, "yyyy-MM-dd"));
        spFrom.setValue(toDate(LocalDate.now().minusDays(30)));
        spTo.setValue(toDate(LocalDate.now()));
        bar.add(lblFrom);
        bar.add(spFrom);
        bar.add(lblTo);
        bar.add(spTo);

        JButton btnGenerate = new JButton("Generate");
        JButton btnPrint = new JButton("Print");
        UIStyle.stylePrimaryButton(btnGenerate);
        UIStyle.styleSecondaryButton(btnPrint);
        bar.add(btnGenerate);
        bar.add(btnPrint);

        cboReport.addActionListener(e -> {
            updateDateControls();
            generate();
        });
        chkDates.addActionListener(e -> updateDateControls());
        btnGenerate.addActionListener(e -> generate());
        btnPrint.addActionListener(e -> printReport());
        return bar;
    }

    /* The date filter only applies to the Sales report. */
    private void updateDateControls() {
        boolean isSales = cboReport.getSelectedIndex() == 0;
        chkDates.setEnabled(isSales);
        boolean useDates = isSales && chkDates.isSelected();
        spFrom.setEnabled(useDates);
        spTo.setEnabled(useDates);
        lblFrom.setEnabled(useDates);
        lblTo.setEnabled(useDates);
    }

    /* Reloads the selected report. Called when the tab is opened. */
    public void refresh() {
        generate();
    }

    private void generate() {
        try {
            DefaultTableModel model;
            switch (cboReport.getSelectedIndex()) {
                case 0:
                    if (chkDates.isSelected()) {
                        spFrom.commitEdit();
                        spTo.commitEdit();
                        LocalDate from = toLocalDate((Date) spFrom.getValue());
                        LocalDate to = toLocalDate((Date) spTo.getValue());
                        if (from.isAfter(to)) {
                            JOptionPane.showMessageDialog(this,
                                    "The 'From' date must be on or before the 'To' date.",
                                    "Please check", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                        model = dao.getSalesReport(from, to);
                    } else {
                        model = dao.getSalesReport();
                    }
                    break;
                case 1:
                    model = dao.getItemWiseReport();
                    break;
                case 2:
                    model = dao.getLowStockReport();
                    break;
                default:
                    model = dao.getExpiryReport();
                    break;
            }
            showModel(model);
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this, "Please enter dates in the format yyyy-MM-dd.",
                    "Please check", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showModel(DefaultTableModel model) {
        table.setModel(model);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        Comparator<Object> smart = (a, b) -> {
            if (a instanceof Number && b instanceof Number) {
                return new BigDecimal(a.toString()).compareTo(new BigDecimal(b.toString()));
            }
            return String.valueOf(a).compareToIgnoreCase(String.valueOf(b));
        };
        for (int i = 0; i < model.getColumnCount(); i++) {
            sorter.setComparator(i, smart);
        }
        table.setRowSorter(sorter);

        lblSummary.setText(buildSummary(model));
    }

    private String buildSummary(DefaultTableModel model) {
        int rows = model.getRowCount();
        if (rows == 0) {
            return "No records found for this report.";
        }
        switch (cboReport.getSelectedIndex()) {
            case 0:
                return rows + " sale(s)   |   Total sales: " + UIStyle.formatMoney(sumColumn(model, "Total (R)"));
            case 1:
                return rows + " medicine(s) sold   |   Total revenue: "
                        + UIStyle.formatMoney(sumColumn(model, "Revenue (R)"));
            case 2:
                return rows + " medicine(s) at or below their reorder level - reorder soon.";
            default:
                return rows + " medicine(s) expiring within the next month.";
        }
    }

    private BigDecimal sumColumn(DefaultTableModel model, String heading) {
        BigDecimal total = BigDecimal.ZERO;
        int col = model.findColumn(heading);
        if (col < 0) {
            return total;
        }
        for (int r = 0; r < model.getRowCount(); r++) {
            Object v = model.getValueAt(r, col);
            if (v instanceof Number) {
                total = total.add(new BigDecimal(v.toString()));
            }
        }
        return total;
    }

    private void printReport() {
        try {
            String title = (String) cboReport.getSelectedItem();
            table.print(JTable.PrintMode.FIT_WIDTH, new MessageFormat("HealthFirst Pharmacy - " + title),
                    new MessageFormat("Page {0}"));
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this, "Could not print: " + ex.getMessage(),
                    "Print error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static Date toDate(LocalDate d) {
        return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDate toLocalDate(Date d) {
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}