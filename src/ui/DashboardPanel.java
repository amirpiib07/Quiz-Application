package ui;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import model.User;
import service.*;

public class DashboardPanel extends JPanel {
    private final MainFrame   frame;
    private final AuthService auth;
    private final QuizService quiz;

    private JLabel greetLabel;
    private JPanel categoryGrid;
    // FIX: statsCards stored as a field - no more fragile component-tree search
    private JPanel statsCards;

    private static final String[][] CATEGORIES = {
            {"\uD83C\uDF0A", "Java",             "#6366f1"},
            {"\uD83D\uDD17", "DSA",               "#8b5cf6"},
            {"\uD83E\uDDE0", "Aptitude",          "#06b6d4"},
            {"\uD83C\uDF0D", "General Knowledge", "#10b981"},
            {"\u2211",        "Mathematics",       "#f59e0b"}
    };

    public DashboardPanel(MainFrame frame, AuthService auth, QuizService quiz) {
        this.frame = frame; this.auth = auth; this.quiz = quiz;
        setOpaque(false);
        setLayout(new BorderLayout(0, 0));
        buildUI();
    }

    private void buildUI() {
        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout(12, 0)) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Theme.BG_MEDIUM); g.fillRect(0,0,getWidth(),getHeight());
                g.setColor(Theme.BORDER); g.fillRect(0,getHeight()-1,getWidth(),1);
            }
        };
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(14,24,14,24));

        JLabel appIcon = Theme.label("\uD83C\uDFAF  Online Quiz System", Theme.FNT_SUB, Theme.TEXT_PRIMARY);
        greetLabel     = Theme.label("", Theme.FNT_BODY, Theme.TEXT_SECONDARY);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);

        JButton lbBtn = Theme.btn("\uD83C\uDFC6 Leaderboard", Theme.BG_CARD, Theme.TEXT_PRIMARY);
        lbBtn.setPreferredSize(new Dimension(145, 36));
        lbBtn.addActionListener(e -> frame.show(MainFrame.LEADERBOARD));

        JButton adminBtn = Theme.btn("\u2699 Admin", new Color(90,60,180), Color.WHITE);
        adminBtn.setPreferredSize(new Dimension(100, 36));
        adminBtn.addActionListener(e -> {
            if (auth.getCurrentUser() != null && auth.getCurrentUser().isAdmin())
                frame.show(MainFrame.ADMIN);
            else
                JOptionPane.showMessageDialog(frame,"Admin access only.","Access Denied",JOptionPane.ERROR_MESSAGE);
        });

        JButton logoutBtn = Theme.btn("\uD83D\uDEAA Logout", Theme.DANGER, Color.WHITE);
        logoutBtn.setPreferredSize(new Dimension(100, 36));
        logoutBtn.addActionListener(e -> { auth.logout(); frame.show(MainFrame.LOGIN); });

        btnRow.add(lbBtn); btnRow.add(adminBtn); btnRow.add(logoutBtn);
        topBar.add(appIcon,    BorderLayout.WEST);
        topBar.add(greetLabel, BorderLayout.CENTER);
        topBar.add(btnRow,     BorderLayout.EAST);

        // Scrollable content area
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(30,40,30,40));

        JLabel pickLabel = Theme.label("Choose a Quiz Category", Theme.FNT_TITLE, Theme.TEXT_PRIMARY);
        pickLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel pickSub = Theme.label("Select a topic to start your quiz", Theme.FNT_BODY, Theme.TEXT_SECONDARY);
        pickSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        categoryGrid = new JPanel(new GridLayout(1, 5, 16, 0));
        categoryGrid.setOpaque(false);
        categoryGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));

        // Stats section header
        JLabel sTitle = Theme.label("Your Statistics", Theme.FNT_SUB, Theme.TEXT_PRIMARY);
        sTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sTitle.setBorder(BorderFactory.createEmptyBorder(0,0,12,0));

        // FIX: statsCards is a field — assigned here once during construction
        statsCards = new JPanel(new GridLayout(1, 3, 16, 0));
        statsCards.setOpaque(false);
        statsCards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        content.add(pickLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(pickSub);
        content.add(Box.createVerticalStrut(28));
        content.add(categoryGrid);
        content.add(Box.createVerticalStrut(34));
        content.add(sTitle);
        content.add(statsCards);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(topBar, BorderLayout.NORTH);
        add(scroll,  BorderLayout.CENTER);
    }

    public void refresh() {
        User u = auth.getCurrentUser();
        if (u == null) return;

        greetLabel.setText("  Welcome, " + cap(u.getUsername()) + (u.isAdmin() ? " \u2b50" : ""));

        // Rebuild category cards
        categoryGrid.removeAll();
        Map<String,Long> counts = quiz.countByCategory();
        for (String[] cat : CATEGORIES)
            categoryGrid.add(buildCategoryCard(cat[0], cat[1], cat[2], counts.getOrDefault(cat[1],0L)));

        // FIX: directly update statsCards field - zero risk of NPE
        statsCards.removeAll();
        statsCards.add(statCard("\uD83D\uDCDD","Total Attempts",  String.valueOf(u.getTotalAttempts()), Theme.INFO));
        statsCards.add(statCard("\uD83C\uDFAF","Best Score",      String.format("%.1f%%",u.getBestScore()), Theme.SUCCESS));
        statsCards.add(statCard("\uD83D\uDCC8","Average Score",   String.format("%.1f%%",u.getAverageScore()), Theme.WARNING));

        revalidate(); repaint();
    }



    private JPanel buildCategoryCard(String icon, String name, String hexColor, long count) {
        Color col = hex(hexColor);
        JPanel card = new JPanel() {
            boolean hover = false;
            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hover=true;  repaint(); }
                    @Override public void mouseExited(MouseEvent e)  { hover=false; repaint(); }
                    @Override public void mouseClicked(MouseEvent e) { frame.startQuiz(name); }
                });
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hover ? Theme.BG_CARD2 : Theme.BG_CARD);
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,16,16);
                g2.setColor(hover ? col.brighter() : col);
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(0,0,getWidth()-2,getHeight()-2,16,16);
                g2.setColor(col);
                g2.fillRoundRect(0,0,getWidth()-1,6,4,4);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(24,16,20,16));

        JLabel iconLbl = new JLabel(icon, SwingConstants.CENTER);
        iconLbl.setFont(new Font("Serif", Font.PLAIN, 38));
        iconLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nameLbl  = Theme.label(name,            Theme.FNT_CARD,  Theme.TEXT_PRIMARY);
        nameLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel countLbl = Theme.label(count+" Questions", Theme.FNT_SMALL, Theme.TEXT_SECONDARY);
        countLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel startLbl = Theme.label("\u25B6  Start Quiz", Theme.FNT_SMALL, col);
        startLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(iconLbl);
        card.add(Box.createVerticalStrut(10));
        card.add(nameLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(countLbl);
        card.add(Box.createVerticalStrut(12));
        card.add(startLbl);
        return card;
    }

    private JPanel statCard(String icon, String title, String value, Color accent) {
        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(18,20,18,20));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));
        row.setOpaque(false);
        JLabel ico = new JLabel(icon);
        ico.setFont(new Font("Serif",Font.PLAIN,22));
        JLabel ttl = Theme.label(title, Theme.FNT_SMALL, Theme.TEXT_SECONDARY);
        row.add(ico); row.add(ttl);

        JLabel val = Theme.label(value, new Font("Segoe UI",Font.BOLD,28), accent);
        val.setAlignmentX(Component.LEFT_ALIGNMENT);
        val.setBorder(BorderFactory.createEmptyBorder(4,4,0,0));

        card.add(row); card.add(val);
        return card;
    }

    private Color hex(String h) {
        try { return Color.decode(h); } catch (Exception e) { return Theme.ACCENT; }
    }

    private String cap(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2=(Graphics2D)g.create();
        GradientPaint gp=new GradientPaint(
                0,0,Theme.BG_DARK, getWidth(),getHeight(),new Color(20,10,60));
        g2.setPaint(gp); g2.fillRect(0,0,getWidth(),getHeight()); g2.dispose();
    }
}