package ui;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import model.*;
import service.*;

public class QuizPanel extends JPanel {
    private static final int QUIZ_COUNT     = 10;
    private static final int QUIZ_SECONDS   = 600; // 10 min

    private final MainFrame   frame;
    private final AuthService auth;
    private final QuizService quizSvc;

    // Quiz state
    private List<Question>            questions;
    private Map<String, Set<Integer>> userAnswers = new HashMap<>();
    private Set<String>               flagged     = new HashSet<>();
    private int                       current     = 0;
    private int                       timeLeft;
    private long                      startTime;
    private String                    category;
    private javax.swing.Timer         timer;

    // UI
    private JLabel       categoryLabel, questionCounter, timerLabel, questionText;
    private JPanel       optionsPanel, palettePanel;
    private JProgressBar progressBar;
    private JButton      prevBtn, nextBtn, submitBtn, flagBtn;
    private ButtonGroup  radioGroup;
    private List<JCheckBox>    checkBoxes   = new ArrayList<>();
    private List<JRadioButton> radioButtons = new ArrayList<>();

    public QuizPanel(MainFrame frame, AuthService auth, QuizService quiz) {
        this.frame = frame; this.auth = auth; this.quizSvc = quiz;
        setOpaque(false); setLayout(new BorderLayout(0,0));
        buildUI();
    }

    private void buildUI() {
        // ── Top bar ────────────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout(16,0)) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Theme.BG_MEDIUM); g.fillRect(0,0,getWidth(),getHeight());
                g.setColor(Theme.BORDER); g.fillRect(0,getHeight()-1,getWidth(),1);
            }
        };
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(10,20,10,20));

        categoryLabel   = Theme.label("", Theme.FNT_SUB,  Theme.TEXT_PRIMARY);
        questionCounter = Theme.label("", Theme.FNT_BODY, Theme.TEXT_SECONDARY);
        timerLabel      = Theme.label("", new Font("Consolas",Font.BOLD,16), Theme.SUCCESS);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(false);
        progressBar.setForeground(Theme.ACCENT);
        progressBar.setBackground(Theme.BG_CARD);
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(300, 8));

        JPanel topLeft = new JPanel();
        topLeft.setOpaque(false);
        topLeft.setLayout(new BoxLayout(topLeft, BoxLayout.Y_AXIS));
        topLeft.add(categoryLabel);
        topLeft.add(Box.createVerticalStrut(4));
        topLeft.add(progressBar);

        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT,12,0));
        topRight.setOpaque(false);
        topRight.add(questionCounter);

        JPanel timerBox = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_CARD2); g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                g2.dispose(); super.paintComponent(g);
            }
        };
        timerBox.setOpaque(false);
        timerBox.setBorder(BorderFactory.createEmptyBorder(6,14,6,14));
        timerBox.add(new JLabel("\u23F1 ") {{ setFont(Theme.FNT_BODY); setForeground(Theme.TEXT_SECONDARY); }});
        timerBox.add(timerLabel);

        topRight.add(timerBox);
        topBar.add(topLeft,  BorderLayout.WEST);
        topBar.add(topRight, BorderLayout.EAST);

        // ── Main content (left = question, right = palette) ─────────────────────
        JPanel main = new JPanel(new BorderLayout(16,0));
        main.setOpaque(false);
        main.setBorder(BorderFactory.createEmptyBorder(20,20,16,20));

        // ─ Left: question + options ──────────────────────────────────────────
        JPanel left = new JPanel(new BorderLayout(0,16));
        left.setOpaque(false);

        JPanel qCard = Theme.card();
        qCard.setLayout(new BorderLayout(0,16));
        qCard.setBorder(BorderFactory.createEmptyBorder(24,28,24,28));

        questionText = new JLabel();
        questionText.setFont(Theme.FNT_QUESTION);
        questionText.setForeground(Theme.TEXT_PRIMARY);
        questionText.setVerticalAlignment(SwingConstants.TOP);
        questionText.setBorder(BorderFactory.createEmptyBorder(0,0,10,0));

        JScrollPane qScroll = new JScrollPane(questionText);
        qScroll.setOpaque(false); qScroll.getViewport().setOpaque(false);
        qScroll.setBorder(BorderFactory.createEmptyBorder());
        qScroll.setPreferredSize(new Dimension(0, 90));

        optionsPanel = new JPanel();
        optionsPanel.setOpaque(false);
        optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));

        qCard.add(qScroll,       BorderLayout.NORTH);
        qCard.add(optionsPanel,  BorderLayout.CENTER);
        left.add(qCard, BorderLayout.CENTER);

        // Navigation buttons
        JPanel navRow = new JPanel(new BorderLayout(8,0));
        navRow.setOpaque(false);

        prevBtn  = Theme.btn("\u25C0 Previous", Theme.BG_CARD, Theme.TEXT_PRIMARY);
        nextBtn  = Theme.btn("Next \u25B6", Theme.ACCENT, Color.WHITE);
        flagBtn  = Theme.btn("\uD83D\uDEA9 Flag", Theme.WARNING, Color.WHITE);
        submitBtn = Theme.btn("\u2713 Submit Quiz", Theme.SUCCESS, Color.WHITE);
        prevBtn.setPreferredSize(new Dimension(130,40));
        nextBtn.setPreferredSize(new Dimension(130,40));
        flagBtn.setPreferredSize(new Dimension(120,40));
        submitBtn.setPreferredSize(new Dimension(150,40));

        prevBtn.addActionListener(e -> navigate(-1));
        nextBtn.addActionListener(e -> navigate(1));
        flagBtn.addActionListener(e -> toggleFlag());
        submitBtn.addActionListener(e -> confirmSubmit());

        JPanel navLeft  = new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));
        navLeft.setOpaque(false); navLeft.add(prevBtn); navLeft.add(flagBtn);
        JPanel navRight = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        navRight.setOpaque(false); navRight.add(nextBtn); navRight.add(submitBtn);

        navRow.add(navLeft,  BorderLayout.WEST);
        navRow.add(navRight, BorderLayout.EAST);
        left.add(navRow, BorderLayout.SOUTH);

        // ─ Right: palette ─────────────────────────────────────────────────────
        JPanel right = new JPanel(new BorderLayout(0,12));
        right.setOpaque(false);
        right.setPreferredSize(new Dimension(220, 0));

        JPanel rightCard = Theme.card();
        rightCard.setLayout(new BoxLayout(rightCard, BoxLayout.Y_AXIS));
        rightCard.setBorder(BorderFactory.createEmptyBorder(16,14,16,14));

        JLabel palTitle = Theme.label("Question Palette", Theme.FNT_BTN, Theme.TEXT_PRIMARY);
        palTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        palettePanel = new JPanel(new GridLayout(0,5,6,6));
        palettePanel.setOpaque(false);
        palettePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // Legend
        JPanel legend = new JPanel();
        legend.setOpaque(false);
        legend.setLayout(new BoxLayout(legend, BoxLayout.Y_AXIS));
        legend.setAlignmentX(Component.LEFT_ALIGNMENT);
        legend.add(legendItem(Theme.ANSWERED,   "Answered"));
        legend.add(Box.createVerticalStrut(4));
        legend.add(legendItem(Theme.UNANSWERED, "Not Answered"));
        legend.add(Box.createVerticalStrut(4));
        legend.add(legendItem(Theme.FLAGGED,    "Flagged"));
        legend.add(Box.createVerticalStrut(4));
        legend.add(legendItem(Theme.NOT_VISITED,"Not Visited"));

        JButton submitBig = Theme.btn("Submit Quiz", Theme.SUCCESS, Color.WHITE);
        submitBig.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        submitBig.setAlignmentX(Component.CENTER_ALIGNMENT);
        submitBig.addActionListener(e -> confirmSubmit());

        rightCard.add(palTitle);
        rightCard.add(Box.createVerticalStrut(12));
        rightCard.add(palettePanel);
        rightCard.add(Box.createVerticalStrut(14));
        rightCard.add(new JSeparator() {{ setMaximumSize(new Dimension(Integer.MAX_VALUE,1)); setForeground(Theme.BORDER); }});
        rightCard.add(Box.createVerticalStrut(10));
        rightCard.add(legend);
        rightCard.add(Box.createVerticalStrut(14));
        rightCard.add(submitBig);

        right.add(rightCard, BorderLayout.CENTER);

        main.add(left,  BorderLayout.CENTER);
        main.add(right, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);
        add(main,   BorderLayout.CENTER);
    }

    private JPanel legendItem(Color color, String text) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT,6,0));
        row.setOpaque(false);
        JPanel dot = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color); g2.fillRoundRect(0,0,14,14,6,6);
                g2.dispose();
            }
        };
        dot.setOpaque(false); dot.setPreferredSize(new Dimension(14,14));
        row.add(dot);
        row.add(Theme.label(text, Theme.FNT_SMALL, Theme.TEXT_SECONDARY));
        return row;
    }

    public void startQuiz(String category) {
        this.category = category;
        questions   = quizSvc.getQuestions(category, QUIZ_COUNT);
        userAnswers = new HashMap<>();
        flagged     = new HashSet<>();
        current     = 0;
        timeLeft    = QUIZ_SECONDS;
        startTime   = System.currentTimeMillis();

        if (timer != null) timer.stop();
        timer = new javax.swing.Timer(1000, e -> {
            timeLeft--;
            updateTimer();
            if (timeLeft <= 0) { timer.stop(); submitQuiz(); }
        });
        timer.start();

        categoryLabel.setText("\uD83D\uDCDA  " + category + " Quiz");
        rebuildPalette();
        showQuestion(0);
    }

    private void showQuestion(int idx) {
        if (questions == null || idx < 0 || idx >= questions.size()) return;
        current = idx;
        Question q = questions.get(idx);

        // Update question text with type badge
        String typeBadge = q.getType() == Question.Type.MULTIPLE
                ? " \u2b50 (Select all that apply)" : "";
        questionText.setText("<html><body style='width:440px;font-size:11pt;'><b>Q" +
                (idx+1) + ".</b> " + q.getText() + "<br><span style='color:#6366f1;font-size:9pt;'>" +
                typeBadge + "</span></body></html>");

        questionCounter.setText("Question " + (idx+1) + " of " + questions.size());
        progressBar.setValue((int)(((double)(idx+1)/questions.size())*100));

        // Rebuild options
        optionsPanel.removeAll();
        radioButtons.clear();
        checkBoxes.clear();

        Set<Integer> selected = userAnswers.getOrDefault(q.getId(), new HashSet<>());

        if (q.getType() == Question.Type.SINGLE) {
            radioGroup = new ButtonGroup();
            for (int i = 0; i < q.getOptions().size(); i++) {
                final int idx2 = i;
                JPanel optRow = buildOptionRow(q.getOptions().get(idx2), i, q.getType(), selected.contains(i));
                optionsPanel.add(optRow);
                optionsPanel.add(Box.createVerticalStrut(8));
            }
        } else {
            for (int i = 0; i < q.getOptions().size(); i++) {
                final int idx2 = i;
                JPanel optRow = buildOptionRow(q.getOptions().get(idx2), i, q.getType(), selected.contains(i));
                optionsPanel.add(optRow);
                optionsPanel.add(Box.createVerticalStrut(8));
            }
        }

        // Update flag button
        flagBtn.setText(flagged.contains(q.getId()) ? "\uD83D\uDEA9 Unflag" : "\uD83D\uDEA9 Flag");

        prevBtn.setEnabled(idx > 0);
        nextBtn.setEnabled(idx < questions.size()-1);

        updatePalette();
        optionsPanel.revalidate();
        optionsPanel.repaint();
    }

    private JPanel buildOptionRow(String optText, int optIdx, Question.Type type, boolean selected) {
        Color[] border = {Theme.BORDER};
        Color[] bg     = {Theme.BG_CARD};

        JPanel row = new JPanel(new BorderLayout(12,0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg[0]); g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                g2.setColor(border[0]); g2.drawRoundRect(0,0,getWidth()-2,getHeight()-2,10,10);
                g2.dispose(); super.paintComponent(g);
            }
        };
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(10,14,10,14));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        String[] labels = {"A","B","C","D","E","F"};
        JPanel badge = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(border[0]); g2.fillRoundRect(0,0,26,26,8,8);
                g2.setColor(Theme.TEXT_PRIMARY); g2.setFont(Theme.FNT_BTN);
                FontMetrics fm=g2.getFontMetrics();
                String lbl=optIdx<labels.length?labels[optIdx]:String.valueOf(optIdx+1);
                g2.drawString(lbl,(26-fm.stringWidth(lbl))/2,(26+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        badge.setOpaque(false); badge.setPreferredSize(new Dimension(28,28));

        JLabel optLabel = Theme.label("<html>"+optText+"</html>", Theme.FNT_OPTION, Theme.TEXT_PRIMARY);

        row.add(badge,    BorderLayout.WEST);
        row.add(optLabel, BorderLayout.CENTER);

        // Initial selection state
        if (selected) {
            border[0] = Theme.ACCENT; bg[0] = new Color(99,102,241,30);
        }

        if (type == Question.Type.SINGLE) {
            JRadioButton rb = new JRadioButton();
            rb.setOpaque(false); rb.setVisible(false);
            radioGroup.add(rb);
            radioButtons.add(rb);
            if (selected) rb.setSelected(true);

            row.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    for (JRadioButton r : radioButtons) r.setSelected(false);
                    rb.setSelected(true);
                    recordSingleAnswer(optIdx);
                    // Reset all rows, highlight this
                    refreshSingleHighlights(optIdx, border, bg, row);
                }
                @Override public void mouseEntered(MouseEvent e) {
                    if (!rb.isSelected()) { border[0]=Theme.ACCENT_LIGHT; row.repaint(); }
                }
                @Override public void mouseExited(MouseEvent e) {
                    if (!rb.isSelected()) { border[0]=Theme.BORDER; bg[0]=Theme.BG_CARD; row.repaint(); }
                }
            });
        } else {
            JCheckBox cb = new JCheckBox();
            cb.setOpaque(false); cb.setVisible(false);
            checkBoxes.add(cb);
            if (selected) cb.setSelected(true);

            row.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    cb.setSelected(!cb.isSelected());
                    recordMultiAnswer(optIdx, cb.isSelected());
                    if (cb.isSelected()) {
                        border[0]=Theme.ACCENT; bg[0]=new Color(99,102,241,30);
                    } else {
                        border[0]=Theme.BORDER; bg[0]=Theme.BG_CARD;
                    }
                    row.repaint(); updatePalette();
                }
                @Override public void mouseEntered(MouseEvent e) {
                    if (!cb.isSelected()) { border[0]=Theme.ACCENT_LIGHT; row.repaint(); }
                }
                @Override public void mouseExited(MouseEvent e) {
                    if (!cb.isSelected()) { border[0]=Theme.BORDER; bg[0]=Theme.BG_CARD; row.repaint(); }
                }
            });
        }

        return row;
    }

    // hacky but works for radio single selection visual reset
    private void refreshSingleHighlights(int selectedIdx, Color[] selBorder, Color[] selBg, JPanel selRow) {
        // We just refresh the whole question view to reset colors
        // Store answer first
        Question q = questions.get(current);
        Set<Integer> ans = new HashSet<>();
        ans.add(selectedIdx);
        userAnswers.put(q.getId(), ans);
        updatePalette();
        SwingUtilities.invokeLater(() -> showQuestion(current));
    }

    private void recordSingleAnswer(int idx) {
        Question q = questions.get(current);
        Set<Integer> ans = new HashSet<>();
        ans.add(idx);
        userAnswers.put(q.getId(), ans);
        updatePalette();
    }

    private void recordMultiAnswer(int idx, boolean add) {
        Question q = questions.get(current);
        Set<Integer> ans = userAnswers.computeIfAbsent(q.getId(), k -> new HashSet<>());
        if (add) ans.add(idx); else ans.remove(idx);
        if (ans.isEmpty()) userAnswers.remove(q.getId());
        updatePalette();
    }

    private void navigate(int delta) {
        int next = current + delta;
        if (next >= 0 && next < questions.size()) showQuestion(next);
    }

    private void toggleFlag() {
        if (questions == null || questions.isEmpty()) return;
        String id = questions.get(current).getId();
        if (flagged.contains(id)) flagged.remove(id); else flagged.add(id);
        flagBtn.setText(flagged.contains(id) ? "\uD83D\uDEA9 Unflag" : "\uD83D\uDEA9 Flag");
        updatePalette();
    }

    private void updatePalette() {
        palettePanel.removeAll();
        for (int i = 0; i < questions.size(); i++) {
            final int idx = i;
            Question q = questions.get(i);
            boolean answered = userAnswers.containsKey(q.getId()) && !userAnswers.get(q.getId()).isEmpty();
            boolean isFlagged = flagged.contains(q.getId());
            Color col = isFlagged ? Theme.FLAGGED : answered ? Theme.ANSWERED : Theme.UNANSWERED;

            JButton btn = new JButton(String.valueOf(i+1)) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2=(Graphics2D)g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    Color c = idx==current ? col.brighter() : col;
                    g2.setColor(c); g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,8,8);
                    if (idx==current) {
                        g2.setColor(Color.WHITE); g2.setStroke(new BasicStroke(2));
                        g2.drawRoundRect(1,1,getWidth()-3,getHeight()-3,8,8);
                    }
                    g2.setColor(Color.WHITE); g2.setFont(Theme.FNT_SMALL);
                    FontMetrics fm=g2.getFontMetrics();
                    String t=String.valueOf(idx+1);
                    g2.drawString(t,(getWidth()-fm.stringWidth(t))/2,(getHeight()+fm.getAscent()-fm.getDescent())/2);
                    g2.dispose();
                }
            };
            btn.setOpaque(false); btn.setContentAreaFilled(false); btn.setBorderPainted(false);
            btn.setFocusPainted(false); btn.setPreferredSize(new Dimension(32,32));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> showQuestion(idx));
            palettePanel.add(btn);
        }
        palettePanel.revalidate(); palettePanel.repaint();
    }

    private void rebuildPalette() { updatePalette(); }

    private void updateTimer() {
        int m = timeLeft/60, s = timeLeft%60;
        timerLabel.setText(String.format("%02d:%02d", m, s));
        if (timeLeft <= 60) timerLabel.setForeground(Theme.DANGER);
        else if (timeLeft <= 180) timerLabel.setForeground(Theme.WARNING);
        else timerLabel.setForeground(Theme.SUCCESS);
    }

    private void confirmSubmit() {
        long unanswered = questions.stream()
                .filter(q -> !userAnswers.containsKey(q.getId()) || userAnswers.get(q.getId()).isEmpty())
                .count();
        String msg = unanswered > 0
                ? unanswered + " question(s) unanswered. Submit anyway?"
                : "Submit the quiz?";
        int opt = JOptionPane.showConfirmDialog(frame, msg, "Submit Quiz",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (opt == JOptionPane.YES_OPTION) submitQuiz();
    }

    private void submitQuiz() {
        if (timer != null) timer.stop();
        long taken = QUIZ_SECONDS - timeLeft;
        Result result = new Result(
                auth.getCurrentUser().getUsername(), category,
                questions, userAnswers, taken);
        auth.saveResult(result);
        frame.showResult(result);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2=(Graphics2D)g.create();
        GradientPaint gp=new GradientPaint(0,0,Theme.BG_DARK,getWidth(),getHeight(),new Color(20,10,60));
        g2.setPaint(gp); g2.fillRect(0,0,getWidth(),getHeight()); g2.dispose();
    }
}