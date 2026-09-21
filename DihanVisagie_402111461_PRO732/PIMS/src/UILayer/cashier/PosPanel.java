package UILayer.cashier;
/**
 *
 * @author Dihan Visagie
 */
import DAOLayer.MedicineDAO;
import DAOLayer.SaleDAO;
import ModelLayer.CartItem;
import ModelLayer.Medicine;
import ModelLayer.Sale;
import UtilLayer.Session;
import UtilLayer.UIStyle;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/* Cashier tab: Point of Sale. Pick medicines, build a cart, check out and print the bill. */
public class PosPanel extends JPanel {

    private static final String[] MED_COLUMNS = {"Name", "Type", "Price (R)", "In Stock", "Expiry"};
    private static final String[] CART_COLUMNS = {"Medicine", "Qty", "Unit Price (R)", "Line Total (R)"};

    private final MedicineDAO medicineDAO = new MedicineDAO();
    private final SaleDAO saleDAO = new SaleDAO();

    private List<Medicine> sellable = new ArrayList<>();   // in stock and not expired
    private List<Medicine> shown = new ArrayList<>();      // after the search filter
    private final List<CartItem> cart = new ArrayList<>();

    // left side
    private final JTextField txtSearch = new JTextField(18);
    private final DefaultTableModel medModel = new DefaultTableModel(MED_COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int col) {
            switch (col) {
                case 2: return BigDecimal.class;
                case 3: return Integer.class;
                default: return String.class;
            }
        }
    };
    private final JTable medTable = new JTable(medModel);
    private final JSpinner spQty = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));

    // right side
    private final DefaultTableModel cartModel = new DefaultTableModel(CART_COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int col) {
            return col == 1 ? Integer.class : String.class;
        }
    };
    private final JTable cartTable = new JTable(cartModel);
    private final JLabel lblTotal = new JLabel("Total: R 0.00", SwingConstants.RIGHT);

    public PosPanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildLeft(), buildRight());
        split.setResizeWeight(0.55);
        split.setDividerLocation(620);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);

        refresh();
    }

    // UI Builder

    private JPanel buildLeft() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        top.add(UIStyle.titleLabel("Point of Sale"));
        top.add(javax.swing.Box.createHorizontalStrut(10));
        top.add(UIStyle.formLabel("Search:"));
        txtSearch.setFont(UIStyle.FONT_NORMAL);
        top.add(txtSearch);
        p.add(top, BorderLayout.NORTH);

        UIStyle.styleTable(medTable);
        medTable.setAutoCreateRowSorter(true);
        medTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        medTable.setDefaultRenderer(Object.class, new PlainRenderer());
        medTable.setDefaultRenderer(Number.class, new PlainRenderer());
        medTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        p.add(new JScrollPane(medTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bottom.setOpaque(false);
        bottom.add(UIStyle.formLabel("Quantity:"));
        spQty.setFont(UIStyle.FONT_NORMAL);
        bottom.add(spQty);
        JButton btnAdd = new JButton("Add to Cart");
        UIStyle.stylePrimaryButton(btnAdd);
        bottom.add(btnAdd);
        JLabel tip = new JLabel("Tip: double-click a medicine to add one");
        tip.setFont(UIStyle.FONT_NORMAL.deriveFont(12f));
        tip.setForeground(UIStyle.SECONDARY);
        bottom.add(tip);
        p.add(bottom, BorderLayout.SOUTH);

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
        btnAdd.addActionListener(e -> addToCart(false));
        medTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    addToCart(true);
                }
            }
        });
        return p;
    }

    private JPanel buildRight() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));

        JLabel heading = new JLabel("Current Bill (Cart)");
        heading.setFont(UIStyle.FONT_TITLE.deriveFont(20f));
        heading.setForeground(UIStyle.PRIMARY_DARK);
        p.add(heading, BorderLayout.NORTH);

        UIStyle.styleTable(cartTable);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cartTable.setDefaultRenderer(Object.class, new PlainRenderer());
        cartTable.setDefaultRenderer(Number.class, new PlainRenderer());
        cartTable.getColumnModel().getColumn(0).setPreferredWidth(190);
        cartTable.getColumnModel().getColumn(1).setPreferredWidth(50);
        p.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(0, 10));
        south.setOpaque(false);

        JPanel totalCard = new JPanel(new BorderLayout());
        totalCard.setBackground(UIStyle.CARD);
        totalCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.GRID),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        lblTotal.setFont(UIStyle.FONT_TITLE);
        lblTotal.setForeground(UIStyle.PRIMARY_DARK);
        totalCard.add(lblTotal, BorderLayout.CENTER);
        south.add(totalCard, BorderLayout.NORTH);

        JButton btnRemove = new JButton("Remove Selected");
        JButton btnClear = new JButton("Clear Cart");
        JButton btnCheckout = new JButton("Checkout");
        UIStyle.styleSecondaryButton(btnRemove);
        UIStyle.styleDangerButton(btnClear);
        UIStyle.stylePrimaryButton(btnCheckout);
        btnCheckout.setFont(UIStyle.FONT_HEADING);

        JPanel buttons = new JPanel(new GridLayout(1, 3, 8, 0));
        buttons.setOpaque(false);
        buttons.add(btnRemove);
        buttons.add(btnClear);
        buttons.add(btnCheckout);
        south.add(buttons, BorderLayout.CENTER);
        p.add(south, BorderLayout.SOUTH);

        btnRemove.addActionListener(e -> removeSelected());
        btnClear.addActionListener(e -> clearCart());
        btnCheckout.addActionListener(e -> checkout());
        return p;
    }

    // Data

    /* Reloads stock from the database. Called when the tab is opened and after each sale. */
    public void refresh() {
        try {
            sellable = new ArrayList<>();
            for (Medicine m : medicineDAO.getAll()) {
                if (m.getQuantityInStock() > 0 && !m.isExpired()) {
                    sellable.add(m);
                }
            }
            applyFilter();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void applyFilter() {
        String k = txtSearch.getText().trim().toLowerCase();
        shown = new ArrayList<>();
        medModel.setRowCount(0);
        for (Medicine m : sellable) {
            if (k.isEmpty() || contains(m.getName(), k) || contains(m.getCompany(), k)
                    || contains(m.getMedicineType(), k)) {
                shown.add(m);
                medModel.addRow(new Object[]{
                        m.getName(), m.getMedicineType(), m.getPrice(),
                        m.getQuantityInStock(), m.getExpiryDate().toString()
                });
            }
        }
    }

    private static boolean contains(String text, String keyword) {
        return text != null && text.toLowerCase().contains(keyword);
    }

    // Cart actions

    private void addToCart(boolean singleUnit) {
        int viewRow = medTable.getSelectedRow();
        if (viewRow < 0) {
            warn("Select a medicine from the list first.");
            return;
        }
        Medicine m = shown.get(medTable.convertRowIndexToModel(viewRow));

        int qty = 1;
        if (!singleUnit) {
            try {
                spQty.commitEdit();
            } catch (ParseException ex) {
                warn("Please enter a whole number for the quantity.");
                return;
            }
            qty = (Integer) spQty.getValue();
        }

        CartItem existing = findInCart(m);
        int alreadyInCart = existing == null ? 0 : existing.getQuantity();
        int stillAvailable = m.getQuantityInStock() - alreadyInCart;

        if (qty > stillAvailable) {
            warn("Only " + stillAvailable + " more unit(s) of \"" + m.getName() + "\" available.");
            return;
        }

        if (existing == null) {
            cart.add(new CartItem(m, qty));
        } else {
            existing.setQuantity(existing.getQuantity() + qty);
        }
        spQty.setValue(1);
        refreshCart();
    }

    private CartItem findInCart(Medicine m) {
        for (CartItem ci : cart) {
            if (ci.getMedicine().getMedicineId() == m.getMedicineId()) {
                return ci;
            }
        }
        return null;
    }

    private void removeSelected() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            warn("Select a cart line to remove.");
            return;
        }
        cart.remove(row);
        refreshCart();
    }

    private void clearCart() {
        cart.clear();
        refreshCart();
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem ci : cart) {
            cartModel.addRow(new Object[]{
                    ci.getMedicine().getName(), ci.getQuantity(),
                    ci.getUnitPrice().toPlainString(), ci.getLineTotal().toPlainString()
            });
            total = total.add(ci.getLineTotal());
        }
        lblTotal.setText("Total: " + UIStyle.formatMoney(total));
    }

    private BigDecimal cartTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem ci : cart) {
            total = total.add(ci.getLineTotal());
        }
        return total;
    }

    // Checkout

    private void checkout() {
        if (cart.isEmpty()) {
            warn("The cart is empty. Add at least one medicine first.");
            return;
        }
        if (!Session.isLoggedIn()) {
            warn("No user is logged in. Please log in again.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Complete this sale for " + UIStyle.formatMoney(cartTotal()) + "?",
                "Confirm checkout", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Sale sale = saleDAO.saveSale(new ArrayList<>(cart), Session.getCurrentUser().getUserId());
            String cashier = Session.getCurrentUser().getFullName();
            sale.setCashierName(cashier);

            cart.clear();
            refreshCart();
            refresh();   // stock has changed

            Window owner = SwingUtilities.getWindowAncestor(this);
            new BillDialog(owner, sale, cashier).setVisible(true);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "The sale could not be completed and nothing was saved.\n\n" + ex.getMessage(),
                    "Checkout failed", JOptionPane.ERROR_MESSAGE);
            refresh();   // stock may be out of date
        }
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    /* Simple renderer: padding, numbers right-aligned, teal selection. */
    private static class PlainRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
            boolean numeric = value instanceof Number
                    || (column >= 2 && t.getColumnCount() == 4);   // money columns in the cart
            setHorizontalAlignment(numeric ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            setBackground(isSelected ? UIStyle.SELECTION : Color.WHITE);
            setForeground(UIStyle.TEXT);
            return this;
        }
    }
}