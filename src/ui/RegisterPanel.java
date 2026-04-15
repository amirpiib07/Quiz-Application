package ui;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import service.AuthService;

public class RegisterPanel extends JPanel {
    private final MainFrame   frame;
    private final AuthService auth;
    private JTextField    usernameField, emailField;
    private JPasswordField pwdField, confirmField;
    private JLabel        msgLabel;

    public RegisterPanel(MainFrame frame, AuthService auth) {
        this.frame = frame; this.auth = auth;
        setOpaque(false); setLayout(new BorderLayout()); buildUI();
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
        card.setPreferredSize(new Dimension(430, 600));
        card.setBorder(BorderFactory.createEmptyBorder(36,50,36,50));

        JLabel logo = new JLabel("\u270D\uFE0F", SwingConstants.CENTER);
        logo.setFont(new Font("Serif",Font.PLAIN,42)); logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = Theme.label("Create Account", Theme.FNT_TITLE, Theme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel sub = Theme.label("Join the Quiz System today", Theme.FNT_BODY, Theme.TEXT_SECONDARY);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        usernameField = Theme.textField(); usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        emailField    = Theme.textField(); emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        pwdField      = Theme.pwdField(); pwdField.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        confirmField  = Theme.pwdField(); confirmField.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));

        msgLabel = Theme.label("", Theme.FNT_SMALL, Theme.DANGER);
        msgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton regBtn = Theme.btn("  Create Account  ", Theme.SUCCESS, Color.WHITE);
        regBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        regBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        regBtn.addActionListener(e -> doRegister());

        JPanel loginRow = new JPanel(new FlowLayout(FlowLayout.CENTER,4,0));
        loginRow.setOpaque(false);
        loginRow.add(Theme.label("Already have an account?", Theme.FNT_SMALL, Theme.TEXT_SECONDARY));
        JButton loginLink = new JButton("Sign In");
        loginLink.setFont(Theme.FNT_SMALL); loginLink.setForeground(Theme.ACCENT_LIGHT);
        loginLink.setOpaque(false); loginLink.setContentAreaFilled(false);
        loginLink.setBorderPainted(false); loginLink.setFocusPainted(false);
        loginLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginLink.addActionListener(e -> frame.show(MainFrame.LOGIN));
        loginRow.add(loginLink);

        card.add(logo); card.add(Box.createVerticalStrut(6));
        card.add(title); card.add(Box.createVerticalStrut(4));
        card.add(sub); card.add(Box.createVerticalStrut(22));
        card.add(lbl("Username")); card.add(Box.createVerticalStrut(4));
        card.add(usernameField); card.add(Box.createVerticalStrut(10));
        card.add(lbl("Email")); card.add(Box.createVerticalStrut(4));
        card.add(emailField); card.add(Box.createVerticalStrut(10));
        card.add(lbl("Password")); card.add(Box.createVerticalStrut(4));
        card.add(pwdField); card.add(Box.createVerticalStrut(10));
        card.add(lbl("Confirm Password")); card.add(Box.createVerticalStrut(4));
        card.add(confirmField); card.add(Box.createVerticalStrut(14));
        card.add(msgLabel); card.add(Box.createVerticalStrut(8));
        card.add(regBtn); card.add(Box.createVerticalStrut(16));
        card.add(loginRow);

        outer.add(card);
        add(outer, BorderLayout.CENTER);
    }

    private JLabel lbl(String t) {
        JLabel l = Theme.label(t, Theme.FNT_SMALL, Theme.TEXT_SECONDARY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT); return l;
    }

    private void doRegister() {
        String u  = usernameField.getText().trim();
        String em = emailField.getText().trim();
        String p1 = new String(pwdField.getPassword());
        String p2 = new String(confirmField.getPassword());
        if (u.isEmpty()||em.isEmpty()||p1.isEmpty()||p2.isEmpty()) {
            msgLabel.setText("\u274C  All fields are required"); return;
        }
        if (u.length() < 3) {
            msgLabel.setText("\u274C  Username must be at least 3 characters"); return;
        }
        if (!em.contains("@")) {
            msgLabel.setText("\u274C  Invalid email address"); return;
        }
        if (p1.length() < 6) {
            msgLabel.setText("\u274C  Password must be at least 6 characters"); return;
        }
        if (!p1.equals(p2)) {
            msgLabel.setText("\u274C  Passwords do not match"); return;
        }
        if (auth.register(u, em, p1)) {
            JOptionPane.showMessageDialog(this,
                    "Account created successfully! You can now sign in.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            frame.show(MainFrame.LOGIN);
        } else {
            msgLabel.setText("\u274C  Username already exists");
        }
    }

    private void clearFields() {
        usernameField.setText(""); emailField.setText("");
        pwdField.setText(""); confirmField.setText(""); msgLabel.setText("");
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2=(Graphics2D)g.create();
        GradientPaint gp=new GradientPaint(0,0,Theme.BG_DARK,getWidth(),getHeight(),new Color(20,10,60));
        g2.setPaint(gp); g2.fillRect(0,0,getWidth(),getHeight()); g2.dispose();
    }
}