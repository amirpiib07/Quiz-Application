package ui;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.*;
import model.*;
import service.*;

public class LeaderboardPanel extends JPanel {
    private final MainFrame   frame;
    private final AuthService auth;
    private JPanel listPanel;

    public LeaderboardPanel(MainFrame frame, AuthService auth) {
        this.frame=frame; this.auth=auth;
        setOpaque(false); setLayout(new BorderLayout()); buildUI();
    }

    private void buildUI() {
        JPanel topBar = new JPanel(new BorderLayout(12,0)) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Theme.BG_MEDIUM); g.fillRect(0,0,getWidth(),getHeight());
                g.setColor(Theme.BORDER); g.fillRect(0,getHeight()-1,getWidth(),1);
            }
        };
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(12,24,12,24));
        topBar.add(Theme.label("\uD83C\uDFC6  Leaderboard", Theme.FNT_SUB, Theme.TEXT_PRIMARY), BorderLayout.WEST);

        JButton backBtn = Theme.btn("\u2190 Dashboard", Theme.BG_CARD, Theme.TEXT_PRIMARY);
        backBtn.setPreferredSize(new Dimension(130,36));
        backBtn.addActionListener(e -> frame.show(MainFrame.DASHBOARD));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        btnRow.setOpaque(false); btnRow.add(backBtn);
        topBar.add(btnRow, BorderLayout.EAST);

        listPanel = new JPanel();
        listPanel.setOpaque(false);
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBorder(BorderFactory.createEmptyBorder(24,40,24,40));

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setOpaque(false); scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        add(topBar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    public void refresh() {
        listPanel.removeAll();

        // Header
        JLabel subTitle = Theme.label("Top performers across all categories", Theme.FNT_BODY, Theme.TEXT_SECONDARY);
        subTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        listPanel.add(subTitle);
        listPanel.add(Box.createVerticalStrut(24));

        // Collect all users with at least one attempt
        List<User> users = auth.getAllUsers().values().stream()
                .filter(u -> !u.getAttemptHistory().isEmpty())
                .sorted(Comparator.comparingDouble(User::getBestScore).reversed())
                .collect(Collectors.toList());

        if (users.isEmpty()) {
            JLabel empty = Theme.label("\uD83D\uDCCA No quiz attempts yet. Be the first!", Theme.FNT_SUB, Theme.TEXT_SECONDARY);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            listPanel.add(empty);
        } else {
            // Column headers
            JPanel header = buildHeaderRow();
            listPanel.add(header);
            listPanel.add(Box.createVerticalStrut(8));

            String[] medals = {"\uD83E\uDD47","\uD83E\uDD48","\uD83E\uDD49"};
            User currentUser = auth.getCurrentUser();

            for (int i=0; i<users.size(); i++) {
                User u = users.get(i);
                boolean isMe = currentUser!=null && currentUser.getUsername().equals(u.getUsername());
                String rank = i<3 ? medals[i] : "#"+(i+1);
                listPanel.add(buildUserRow(rank, u, isMe));
                listPanel.add(Box.createVerticalStrut(6));
            }
        }

        listPanel.revalidate(); listPanel.repaint();
    }

    private JPanel buildHeaderRow() {
        JPanel row = new JPanel(new GridLayout(1,5,12,0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        String[] hdrs = {"Rank","User","Attempts","Best Score","Avg Score"};
        for (String h : hdrs) {
            JLabel l = Theme.label(h.toUpperCase(), Theme.FNT_SMALL, Theme.TEXT_SECONDARY);
            row.add(l);
        }
        return row;
    }

    private JPanel buildUserRow(String rank, User u, boolean isMe) {
        Color accent = isMe ? Theme.ACCENT : Theme.BG_CARD;
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isMe ? new Color(99,102,241,25) : Theme.BG_CARD);
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
                g2.setColor(isMe ? Theme.ACCENT : Theme.BORDER);
                g2.setStroke(new BasicStroke(isMe?2:1));
                g2.drawRoundRect(0,0,getWidth()-2,getHeight()-2,12,12);
                g2.dispose(); super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new GridLayout(1,5,12,0));
        card.setBorder(BorderFactory.createEmptyBorder(12,16,12,16));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        JLabel rankLbl = Theme.label(rank, new Font("Segoe UI",Font.BOLD,18), Theme.WARNING);
        JLabel nameLbl = Theme.label(cap(u.getUsername())+(isMe?" (You)":""),
                Theme.FNT_BTN, isMe?Theme.ACCENT_LIGHT:Theme.TEXT_PRIMARY);
        JLabel attLbl  = Theme.label(String.valueOf(u.getTotalAttempts()), Theme.FNT_BODY, Theme.TEXT_SECONDARY);
        JLabel bestLbl = Theme.label(String.format("%.1f%%",u.getBestScore()), Theme.FNT_BTN, Theme.SUCCESS);
        JLabel avgLbl  = Theme.label(String.format("%.1f%%",u.getAverageScore()), Theme.FNT_BODY, Theme.INFO);

        card.add(rankLbl); card.add(nameLbl); card.add(attLbl); card.add(bestLbl); card.add(avgLbl);
        return card;
    }

    private String cap(String s) {
        if (s==null||s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0))+s.substring(1);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2=(Graphics2D)g.create();
        GradientPaint gp=new GradientPaint(0,0,Theme.BG_DARK,getWidth(),getHeight(),new Color(20,10,60));
        g2.setPaint(gp); g2.fillRect(0,0,getWidth(),getHeight()); g2.dispose();
    }
}