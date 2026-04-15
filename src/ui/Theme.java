package ui;
import java.awt.*;
import javax.swing.*;

public class Theme {
    // Palette
    public static final Color BG_DARK        = new Color(10,  12,  35);
    public static final Color BG_MEDIUM      = new Color(18,  20,  55);
    public static final Color BG_CARD        = new Color(25,  28,  70);
    public static final Color BG_CARD2       = new Color(30,  35,  85);
    public static final Color ACCENT         = new Color(99, 102, 241);
    public static final Color ACCENT_LIGHT   = new Color(129,140,248);
    public static final Color SUCCESS        = new Color(16, 185, 129);
    public static final Color DANGER         = new Color(239, 68,  68);
    public static final Color WARNING        = new Color(245,158,  11);
    public static final Color INFO           = new Color( 59,130, 246);
    public static final Color TEXT_PRIMARY   = new Color(226,232,240);
    public static final Color TEXT_SECONDARY = new Color(148,163,184);
    public static final Color BORDER         = new Color( 51, 65,110);
    public static final Color ANSWERED       = new Color( 16,185,129);
    public static final Color UNANSWERED     = new Color( 71, 85,105);
    public static final Color FLAGGED        = new Color(245,158, 11);
    public static final Color NOT_VISITED    = new Color( 30, 35, 85);

    // Fonts
    public static final Font FNT_TITLE    = new Font("Segoe UI", Font.BOLD,  26);
    public static final Font FNT_SUB      = new Font("Segoe UI", Font.BOLD,  18);
    public static final Font FNT_CARD     = new Font("Segoe UI", Font.BOLD,  16);
    public static final Font FNT_BODY     = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FNT_SMALL    = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FNT_BTN      = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FNT_QUESTION = new Font("Segoe UI", Font.PLAIN, 15);
    public static final Font FNT_OPTION   = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FNT_MONO     = new Font("Consolas",  Font.PLAIN, 13);

    public static JButton btn(String text, Color bg, Color fg) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getModel().isPressed() ? bg.darker()
                        : getModel().isRollover() ? bg.brighter() : bg;
                g2.setColor(c);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                g2.setColor(fg);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                        (getWidth()-fm.stringWidth(getText()))/2,
                        (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        b.setFont(FNT_BTN); b.setForeground(fg);
        b.setOpaque(false); b.setContentAreaFilled(false);
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JTextField textField() {
        JTextField f = new JTextField(20);
        f.setBackground(BG_MEDIUM); f.setForeground(TEXT_PRIMARY);
        f.setFont(FNT_BODY); f.setCaretColor(ACCENT_LIGHT);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(8,12,8,12)));
        return f;
    }

    public static JPasswordField pwdField() {
        JPasswordField f = new JPasswordField(20);
        f.setBackground(BG_MEDIUM); f.setForeground(TEXT_PRIMARY);
        f.setFont(FNT_BODY); f.setCaretColor(ACCENT_LIGHT);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(8,12,8,12)));
        return f;
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text); l.setFont(font); l.setForeground(color); return l;
    }

    public static JPanel card() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                g2.setColor(BORDER);
                g2.drawRoundRect(0,0,getWidth()-2,getHeight()-2,14,14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false); return p;
    }

    public static JPanel bgPanel() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                GradientPaint gp = new GradientPaint(
                        0,0,BG_DARK, getWidth(),getHeight(), new Color(20,10,60));
                g2.setPaint(gp);
                g2.fillRect(0,0,getWidth(),getHeight());
                g2.dispose();
            }
        };
        p.setOpaque(false); return p;
    }
}