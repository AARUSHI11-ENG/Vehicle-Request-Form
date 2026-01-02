// LogoUtil.java
import javax.swing.*;
import java.awt.*;

public class LogoUtil {
    
    public static JLabel createLogoLabel(int width, int height) {
        try {
            ImageIcon icon = new ImageIcon("OrientLogo.png");
            Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            JLabel logoLabel = new JLabel(new ImageIcon(img));
            return logoLabel;
        } catch (Exception e) {
            // Fallback: create a simple colored logo
            return createFallbackLogo(width, height);
        }
    }
    
    private static JLabel createFallbackLogo(int width, int height) {
        JLabel fallback = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw a simple logo design
                g2d.setColor(new Color(0, 70, 140));
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
                FontMetrics fm = g2d.getFontMetrics();
                String text = "ORIENT";
                int textWidth = fm.stringWidth(text);
                g2d.drawString(text, (getWidth() - textWidth) / 2, getHeight() / 2 + 5);
            }
        };
        fallback.setPreferredSize(new Dimension(width, height));
        return fallback;
    }
}