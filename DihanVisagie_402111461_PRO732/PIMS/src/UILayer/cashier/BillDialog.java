package UILayer.cashier;
/**
 *
 * @author Dihan Visagie
 */
import ModelLayer.Sale;
import ModelLayer.SaleItem;
import UtilLayer.UIStyle;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/* Shows the customer's bill after checkout, with Print and Save options. */
public class BillDialog extends JDialog {

    private static final int W = 45;   // characters per line on the receipt

    private final Sale sale;
    private final JTextArea area = new JTextArea();

    public BillDialog(Window owner, Sale sale, String cashierName) {
        super(owner, "Bill #" + sale.getSaleId(), ModalityType.APPLICATION_MODAL);
        this.sale = sale;

        setSize(470, 640);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UIStyle.BACKGROUND);

        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBackground(Color.WHITE);
        area.setForeground(Color.BLACK);
        area.setMargin(new java.awt.Insets(16, 16, 16, 16));
        area.setText(buildBillText(sale, cashierName));
        area.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
        add(scroll, BorderLayout.CENTER);

        JButton btnPrint = new JButton("Print");
        JButton btnSave = new JButton("Save as Text File");
        JButton btnClose = new JButton("Close");
        UIStyle.stylePrimaryButton(btnPrint);
        UIStyle.stylePrimaryButton(btnSave);
        UIStyle.styleSecondaryButton(btnClose);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttons.setOpaque(false);
        buttons.add(btnPrint);
        buttons.add(btnSave);
        buttons.add(btnClose);
        add(buttons, BorderLayout.SOUTH);

        btnPrint.addActionListener(e -> print());
        btnSave.addActionListener(e -> save());
        btnClose.addActionListener(e -> dispose());
    }

    // Bill text

    private static String buildBillText(Sale sale, String cashierName) {
        String sep = "-".repeat(W);
        String dbl = "=".repeat(W);

        LocalDateTime when = sale.getSaleDate() != null
                ? sale.getSaleDate().toLocalDateTime() : LocalDateTime.now();
        String date = when.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

        StringBuilder sb = new StringBuilder();
        sb.append(dbl).append('\n');
        sb.append(center("HEALTHFIRST PHARMACY")).append('\n');
        sb.append(center("Customer Bill")).append('\n');
        sb.append(dbl).append('\n');
        sb.append("Bill No : ").append(sale.getSaleId()).append('\n');
        sb.append("Date    : ").append(date).append('\n');
        sb.append("Cashier : ").append(cashierName == null ? "-" : cashierName).append('\n');
        sb.append(sep).append('\n');

        int units = 0;
        for (SaleItem it : sale.getItems()) {
            String name = it.getMedicineName() == null ? "Item" : it.getMedicineName();
            if (name.length() > W) {
                name = name.substring(0, W - 1) + ".";
            }
            sb.append(name).append('\n');
            sb.append(line("    " + it.getQuantitySold() + " x " + money(it.getPriceAtSale()),
                    money(it.getLineTotal()))).append('\n');
            units += it.getQuantitySold();
        }

        sb.append(sep).append('\n');
        sb.append(line("Items", String.valueOf(units))).append('\n');
        sb.append(line("TOTAL (R)", money(sale.getTotalAmount()))).append('\n');
        sb.append(dbl).append('\n');
        sb.append(center("Thank you for your purchase!")).append('\n');
        sb.append(center("Get well soon.")).append('\n');
        sb.append(dbl).append('\n');
        return sb.toString();
    }

    private static String money(java.math.BigDecimal v) {
        return String.format(Locale.US, "%.2f", v);
    }

    private static String center(String s) {
        int pad = Math.max(0, (W - s.length()) / 2);
        return " ".repeat(pad) + s;
    }

    /* Left text and right text on one line, right text aligned to the edge. */
    private static String line(String left, String right) {
        int gap = Math.max(1, W - left.length() - right.length());
        return left + " ".repeat(gap) + right;
    }

    // Actions

    private void print() {
        try {
            area.print();
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this, "Could not print: " + ex.getMessage(),
                    "Print error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void save() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save bill");
        chooser.setSelectedFile(new File("Bill_" + sale.getSaleId() + ".txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".txt")) {
            file = new File(file.getParentFile(), file.getName() + ".txt");
        }
        if (file.exists()) {
            int overwrite = JOptionPane.showConfirmDialog(this,
                    "\"" + file.getName() + "\" already exists. Replace it?",
                    "Confirm", JOptionPane.YES_NO_OPTION);
            if (overwrite != JOptionPane.YES_OPTION) {
                return;
            }
        }
        try {
            Files.writeString(file.toPath(), area.getText(), StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(this, "Bill saved to:\n" + file.getAbsolutePath(),
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save the file: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}