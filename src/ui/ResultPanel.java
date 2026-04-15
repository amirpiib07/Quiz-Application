package ui;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;
import model.*;
import service.*;

public class ResultPanel extends JPanel {
    private final MainFrame   frame;
    private final AuthService auth;
    private Result result;
    private JPanel contentArea;

    public ResultPanel(MainFrame frame, AuthService auth) {
        this.frame = frame; this.auth = auth;
        setOpaque(false); setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        // Top bar
        JPanel topBar = new JPanel(new BorderLayout(12,0)) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Theme.BG_MEDIUM); g.fillRect(0,0,getWidth(),getHeight());
                g.setColor(Theme.BORDER); g.fillRect(0,getHeight()-1,getWidth(),1);
            }
        };
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(12,24,12,24));
        topBar.add(Theme.label("\uD83C\uDFC6  Quiz Results", Theme.FNT_SUB, Theme.TEXT_PRIMARY), BorderLayout.WEST);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        btnRow.setOpaque(false);

        JButton dashBtn = Theme.btn("\uD83C\uDFE0 Dashboard", Theme.ACCENT, Color.WHITE);
        dashBtn.setPreferredSize(new Dimension(140,36));
        dashBtn.addActionListener(e -> frame.show(MainFrame.DASHBOARD));

        JButton lbBtn = Theme.btn(" Leaderboard", Theme.BG_CARD, Theme.TEXT_PRIMARY);
        lbBtn.setPreferredSize(new Dimension(140,36));
        lbBtn.addActionListener(e -> frame.show(MainFrame.LEADERBOARD));

        btnRow.add(lbBtn); btnRow.add(dashBtn);
        topBar.add(btnRow, BorderLayout.EAST);

        contentArea = new JPanel();
        contentArea.setOpaque(false);
        contentArea.setLayout(new BoxLayout(contentArea, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(contentArea);
        scroll.setOpaque(false); scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        add(topBar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    public void showResult(Result r) {
        this.result = r;
        contentArea.removeAll();

        double pct    = r.getPercentage();
        String grade  = r.getGrade();
        Color  color  = pct>=70 ? Theme.SUCCESS : pct>=50 ? Theme.WARNING : Theme.DANGER;
        String emoji  = pct>=90?"\\uD83E\\uDD47":pct>=70?"\\uD83C\\uDF89":pct>=50?"\\uD83D\\uDC4D":"\\uD83D\\uDCA1";

        JPanel outer = new JPanel();
        outer.setOpaque(false);
        outer.setLayout(new BoxLayout(outer, BoxLayout.Y_AXIS));
        outer.setBorder(BorderFactory.createEmptyBorder(28,40,28,40));

        // ── Score circle ────────────────────────────────────────────────────────
        JPanel scoreCircle = new JPanel() {
            @Override public Dimension getPreferredSize() { return new Dimension(170,170); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                int cx=getWidth()/2, cy=getHeight()/2, r2=72;
                // BG arc
                g2.setColor(Theme.BG_CARD2); g2.setStroke(new BasicStroke(12,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                g2.drawArc(cx-r2,cy-r2,r2*2,r2*2,-90,360);
                // Score arc
                g2.setColor(color);
                int arc = (int)(pct/100.0*360);
                g2.drawArc(cx-r2,cy-r2,r2*2,r2*2,-90,arc);
                // Inner circle
                g2.setColor(Theme.BG_DARK); g2.setStroke(new BasicStroke(1));
                g2.fillOval(cx-r2+8,cy-r2+8,(r2-8)*2,(r2-8)*2);
                // Percentage text
                g2.setColor(color);
                g2.setFont(new Font("Segoe UI",Font.BOLD,32));
                String pctStr = String.format("%.0f%%", pct);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(pctStr, cx-fm.stringWidth(pctStr)/2, cy+fm.getAscent()/2-6);
                // Grade
                g2.setColor(Theme.TEXT_SECONDARY); g2.setFont(Theme.FNT_SMALL);
                String gStr="Grade: "+grade; fm=g2.getFontMetrics();
                g2.drawString(gStr, cx-fm.stringWidth(gStr)/2, cy+fm.getAscent()+14);
                g2.dispose();
            }
        };
        scoreCircle.setOpaque(false); scoreCircle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel resultTitle = Theme.label(emoji+"  "+getResultMessage(pct), Theme.FNT_TITLE, color);
        resultTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel resultSub = Theme.label(r.getCategory()+" Quiz  •  "+r.getFormattedDate(),
                Theme.FNT_BODY, Theme.TEXT_SECONDARY);
        resultSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ── Stats row ─────────────────────────────────────────────────────────
        JPanel statsRow = new JPanel(new GridLayout(1,4,12,0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        statsRow.add(miniStat("\\u2705 Correct",   r.getCorrectCount()+"/"+r.getTotalQuestions(), Theme.SUCCESS));
        statsRow.add(miniStat("\\u274C Wrong", (r.getTotalQuestions()-r.getCorrectCount())+"/"+r.getTotalQuestions(), Theme.DANGER));
        statsRow.add(miniStat("\\u23F1 Time", r.getFormattedTime(), Theme.INFO));
        statsRow.add(miniStat("\\uD83C\\uDFC5 Grade", grade, color));

        // ── Review section ────────────────────────────────────────────────────
        JLabel reviewTitle = Theme.label("\\uD83D\\uDCD6  Answer Review", Theme.FNT_SUB, Theme.TEXT_PRIMARY);
        reviewTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        reviewTitle.setBorder(BorderFactory.createEmptyBorder(0,0,10,0));

        JPanel reviewPanel = new JPanel();
        reviewPanel.setOpaque(false);
        reviewPanel.setLayout(new BoxLayout(reviewPanel, BoxLayout.Y_AXIS));

        for (int i = 0; i < r.getQuestions().size(); i++) {
            Question q = r.getQuestions().get(i);
            Set<Integer> sel = r.getUserAnswers().getOrDefault(q.getId(), new HashSet<>());
            boolean correct = q.isCorrect(sel);
            reviewPanel.add(buildReviewCard(i+1, q, sel, correct));
            reviewPanel.add(Box.createVerticalStrut(10));
        }

        outer.add(scoreCircle);
        outer.add(Box.createVerticalStrut(10));
        outer.add(resultTitle);
        outer.add(Box.createVerticalStrut(4));
        outer.add(resultSub);
        outer.add(Box.createVerticalStrut(22));
        outer.add(statsRow);
        outer.add(Box.createVerticalStrut(28));
        outer.add(reviewTitle);
        outer.add(reviewPanel);

        contentArea.add(outer);
        contentArea.revalidate(); contentArea.repaint();
    }

    private JPanel miniStat(String label, String value, Color color) {
        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(12,16,12,16));
        JLabel lbl = Theme.label(label, Theme.FNT_SMALL, Theme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel val = Theme.label(value, new Font("Segoe UI",Font.BOLD,22), color);
        val.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lbl); card.add(Box.createVerticalStrut(4)); card.add(val);
        return card;
    }

    private JPanel buildReviewCard(int num, Question q, Set<Integer> selected, boolean correct) {
        Color borderCol = correct ? Theme.SUCCESS : Theme.DANGER;
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(correct ? new Color(16,185,129,20) : new Color(239,68,68,20));
                g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
                g2.setColor(borderCol); g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0,0,getWidth()-2,getHeight()-2,12,12);
                // Left accent bar
                g2.setColor(borderCol); g2.fillRoundRect(0,0,4,getHeight()-1,4,4);
                g2.dispose(); super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BorderLayout(0,8));
        card.setBorder(BorderFactory.createEmptyBorder(14,20,14,20));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // Header row
        JPanel header = new JPanel(new BorderLayout(8,0));
        header.setOpaque(false);
        String icon = correct ? "\\u2705" : "\\u274C";
        JLabel qNum = Theme.label(icon+"  Q"+num+". "+q.getText(), Theme.FNT_BTN, Theme.TEXT_PRIMARY);
        qNum.putClientProperty("html.disable", null);
        // Use HTML for wrapping
        JLabel qNumHtml = new JLabel("<html><body style='width:480px'>"+icon+" Q"+num+". "+q.getText()+"</body></html>");
        qNumHtml.setFont(Theme.FNT_BTN); qNumHtml.setForeground(Theme.TEXT_PRIMARY);
        header.add(qNumHtml, BorderLayout.CENTER);

        // Options
        JPanel opts = new JPanel();
        opts.setOpaque(false);
        opts.setLayout(new BoxLayout(opts, BoxLayout.Y_AXIS));
        String[] labels = {"A","B","C","D","E","F"};

        for (int i = 0; i < q.getOptions().size(); i++) {
            boolean isCorrect  = q.getCorrectAnswers().contains(i);
            boolean isSelected = selected.contains(i);
            Color   optColor;
            String  prefix;
            if (isCorrect && isSelected) { optColor=Theme.SUCCESS; prefix="\\u2714 "; }
            else if (isCorrect)          { optColor=Theme.SUCCESS; prefix="\\u25CB "; }
            else if (isSelected)         { optColor=Theme.DANGER;  prefix="\\u2718 "; }
            else                         { optColor=Theme.TEXT_SECONDARY; prefix="   "; }
            String lbl2 = (i<labels.length?labels[i]:String.valueOf(i+1))+". "+q.getOptions().get(i);
            JLabel ol = Theme.label("<html>"+prefix+lbl2+"</html>", Theme.FNT_OPTION, optColor);
            ol.setBorder(BorderFactory.createEmptyBorder(2,8,2,0));
            opts.add(ol);
        }

        card.add(header, BorderLayout.NORTH);
        card.add(opts,   BorderLayout.CENTER);
        return card;
    }

    private String getResultMessage(double pct) {
        if (pct >= 90) return "Outstanding!";
        if (pct >= 80) return "Excellent Work!";
        if (pct >= 70) return "Good Job!";
        if (pct >= 60) return "Not Bad!";
        if (pct >= 50) return "Keep Practicing!";
        return "Needs Improvement";
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2=(Graphics2D)g.create();
        GradientPaint gp=new GradientPaint(0,0,Theme.BG_DARK,getWidth(),getHeight(),new Color(20,10,60));
        g2.setPaint(gp); g2.fillRect(0,0,getWidth(),getHeight()); g2.dispose();
    }
}