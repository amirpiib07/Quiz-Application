package ui;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import model.User;
import service.AuthService;

public class LoginPanel extends JPanel {
    private final MainFrame   frame;
    private final AuthService auth;
    private JTextField    usernameField;
    private JPasswordField passwordField;
    private JLabel        msgLabel;

    public LoginPanel(MainFrame frame, AuthService auth) {
        this.frame = frame; this.auth = auth;
        setOpaque(false);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel outer = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                GradientPaint gp=new GradientPaint(0,0,Theme.BG_DARK,getWidth(),getHeight(),new Color(20,10,60));
                g2.setPaint(gp); g2.fillRect(0,0,getWidth(),getHeight()); g2.dispose();
            }
        };
        outer.setOpaque(false);

        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0,0,0,60));
                g2.fillRoundRect(4,4,getWidth()-2,getHeight()-2,18,18);
                g2.setColor(Theme.BG_CARD);
                g2.fillRoundRect(0,0,getWidth()-6,getHeight()-6,18,18);
                g2.setColor(Theme.BORDER);
                g2.drawRoundRect(0,0,getWidth()-7,getHeight()-7,18,18);
                g2.dispose(); super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(430, 550));
        card.setBorder(BorderFactory.createEmptyBorder(40,50,40,50));

        // Logo
        JLabel logo = new JLabel("\uD83C\uDFAF", SwingConstants.CENTER);
        logo.setFont(new Font("Serif",Font.PLAIN,52));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = Theme.label("Online Quiz System", Theme.FNT_TITLE, Theme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = Theme.label("Sign in to continue", Theme.FNT_BODY, Theme.TEXT_SECONDARY);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Fields
        usernameField = Theme.textField();
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        passwordField = Theme.pwdField();
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        msgLabel = Theme.label("", Theme.FNT_SMALL, Theme.DANGER);
        msgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton loginBtn = Theme.btn("  Sign In  ", Theme.ACCENT, Color.WHITE);
        loginBtn.setPreferredSize(new Dimension(320, 44));
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.addActionListener(e -> doLogin());

        // Register link row
        JPanel regRow = new JPanel(new FlowLayout(FlowLayout.CENTER,4,0));
        regRow.setOpaque(false);
        regRow.add(Theme.label("Don't have an account?", Theme.FNT_SMALL, Theme.TEXT_SECONDARY));
        JButton regLink = new JButton("Register");
        regLink.setFont(Theme.FNT_SMALL); regLink.setForeground(Theme.ACCENT_LIGHT);
        regLink.setOpaque(false); regLink.setContentAreaFilled(false);
        regLink.setBorderPainted(false); regLink.setFocusPainted(false);
        regLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        regLink.addActionListener(e -> frame.show(MainFrame.REGISTER));
        regRow.add(regLink);

        JLabel hint = Theme.label("\u2139  Default: admin / admin123  |  demo / demo123",
                Theme.FNT_SMALL, new Color(100,120,180));
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);

        usernameField.addKeyListener(kl(() -> passwordField.requestFocus()));
        passwordField.addKeyListener(kl(this::doLogin));

        card.add(logo);
        card.add(Box.createVerticalStrut(6));
        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(28));
        card.add(lbl("Username")); card.add(Box.createVerticalStrut(4));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(12));
        card.add(lbl("Password")); card.add(Box.createVerticalStrut(4));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(14));
        card.add(msgLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(18));
        card.add(regRow);
        card.add(Box.createVerticalStrut(14));
        card.add(hint);

        outer.add(card);
        add(outer, BorderLayout.CENTER);
    }

    private JLabel lbl(String t) {
        JLabel l = Theme.label(t, Theme.FNT_SMALL, Theme.TEXT_SECONDARY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT); return l;
    }

    private KeyAdapter kl(Runnable r) {
        return new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) r.run();
            }
        };
    }

    private void doLogin() {
        String u = usernameField.getText().trim();
        String p = new String(passwordField.getPassword());
        if (u.isEmpty() || p.isEmpty()) { msgLabel.setText("Please fill in all fields"); return; }
        User user = auth.login(u, p);
        if (user != null) {
            msgLabel.setText(""); usernameField.setText(""); passwordField.setText("");
            frame.show(MainFrame.DASHBOARD);
        } else {
            msgLabel.setText("\u274C  Invalid username or password");
        }
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2=(Graphics2D)g.create();
        GradientPaint gp=new GradientPaint(0,0,Theme.BG_DARK,getWidth(),getHeight(),new Color(20,10,60));
        g2.setPaint(gp); g2.fillRect(0,0,getWidth(),getHeight()); g2.dispose();
    }
}