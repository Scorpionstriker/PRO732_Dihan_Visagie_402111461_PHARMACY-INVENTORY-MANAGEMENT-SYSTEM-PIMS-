package ModelLayer;
/**
 *
 * @author Dihan Visagie
 */
import java.math.BigDecimal;

/* One line in the cashier's shopping cart before checkout. */
public class CartItem {

    private Medicine medicine;
    private int quantity;

    public CartItem(Medicine medicine, int quantity) {
        this.medicine = medicine;
        this.quantity = quantity;
    }

    public Medicine getMedicine() { return medicine; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() {
        return medicine.getPrice();
    }

    public BigDecimal getLineTotal() {
        return medicine.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
