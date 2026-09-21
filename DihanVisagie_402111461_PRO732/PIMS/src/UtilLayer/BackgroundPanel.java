package UtilLayer;
/**
 *
 * @author Dihan Visagie
 */
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

/*
  A panel that paints an image behind its contents. The image is scaled to
  fill the panel (cropping the edges if the shape differs) and a tinted
  overlay can be added so text on top stays readable.
 */
public class BackgroundPanel extends JPanel {

    private BufferedImage image;
    private final float overlayAlpha;
    private final Color overlayColor;

    /**
     * @param resourcePath  path inside the project, "/image/login_bg.jpg"
     * @param overlayAlpha  0.0 (image only) to 1.0 (solid overlay)
     * @param overlayColor  colour of the overlay, e.g. Color.WHITE
     */
    public BackgroundPanel(String resourcePath, float overlayAlpha, Color overlayColor) {
        this.overlayAlpha = overlayAlpha;
        this.overlayColor = overlayColor;
        try (InputStream in = BackgroundPanel.class.getResourceAsStream(resourcePath)) {
            if (in != null) {
                image = ImageIO.read(in);
            } else {
                System.err.println("Background image not found: " + resourcePath);
            }
        } catch (IOException e) {
            System.err.println("Could not load background image: " + e.getMessage());
        }
        setBackground(UIStyle.BACKGROUND);   // fallback if the image is missing
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);   // paints the fallback colour
        if (image == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);

            int pw = getWidth();
            int ph = getHeight();
            int iw = image.getWidth();
            int ih = image.getHeight();

            // "Cover" scaling: fill the whole panel, keep the aspect ratio
            double scale = Math.max((double) pw / iw, (double) ph / ih);
            int dw = (int) Math.ceil(iw * scale);
            int dh = (int) Math.ceil(ih * scale);
            int x = (pw - dw) / 2;
            int y = (ph - dh) / 2;
            g2.drawImage(image, x, y, dw, dh, null);

            // Tinted overlay for readability
            if (overlayAlpha > 0f) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, overlayAlpha));
                g2.setColor(overlayColor);
                g2.fillRect(0, 0, pw, ph);
            }
        } finally {
            g2.dispose();
        }
    }
}