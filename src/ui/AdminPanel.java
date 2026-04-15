package ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;              // FIX
import java.util.List;           // FIX
import java.util.Stack;          // FIX

import model.*;
import service.*;

public class AdminPanel extends JPanel {

    private final MainFrame frame;
    private final AuthService auth;
    private final QuizService quiz;

    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel countLabel;
    private JTextField searchField;

    private static final String[] COLS =
            {"ID", "Question", "Category", "Difficulty", "Type", "Correct Answer(s)"};

    public AdminPanel(MainFrame frame, AuthService auth, QuizService quiz) {
        this.frame = frame;
        this.auth = auth;
        this.quiz = quiz;

        setOpaque(false);
        setLayout(new BorderLayout(0, 0));
        buildUI();
    }

    private void buildUI() {

        JPanel topBar = new JPanel(new BorderLayout(12, 0)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Theme.BG_MEDIUM);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Theme.BORDER);
                g.fillRect(0, getHeight() - 1, getWidth(), 1);
            }
        };

        topBar.setOpaque(true);
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));

        JLabel title = Theme.label("⚙  Admin Panel", Theme.FNT_SUB, Theme.TEXT_PRIMARY);
        countLabel = Theme.label("", Theme.FNT_SMALL, Theme.TEXT_SECONDARY);

        searchField = Theme.textField();
        searchField.setPreferredSize(new Dimension(220, 34));

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
        });

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);

        JButton addBtn = Theme.btn("+ Add Question", Theme.SUCCESS, Color.WHITE);
        JButton editBtn = Theme.btn("✎ Edit", Theme.ACCENT, Color.WHITE);
        JButton delBtn = Theme.btn("🗑 Delete", Theme.DANGER, Color.WHITE);
        JButton backBtn = Theme.btn("← Dashboard", Theme.BG_CARD, Theme.TEXT_PRIMARY);

        addBtn.addActionListener(e -> showQuestionDialog(null));
        editBtn.addActionListener(e -> editSelected());
        delBtn.addActionListener(e -> deleteSelected());
        backBtn.addActionListener(e -> frame.show(MainFrame.DASHBOARD));

        btnRow.add(searchField);
        btnRow.add(addBtn);
        btnRow.add(editBtn);
        btnRow.add(delBtn);
        btnRow.add(backBtn);

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        titleRow.setOpaque(false);
        titleRow.add(title);
        titleRow.add(countLabel);

        topBar.add(titleRow, BorderLayout.WEST);
        topBar.add(btnRow, BorderLayout.EAST);

        tableModel = new DefaultTableModel(COLS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);

        JScrollPane scroll = new JScrollPane(table);

        add(topBar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    public void refresh() {
        tableModel.setRowCount(0);

        List<Question> qs = quiz.getAllQuestions();

        for (Question q : qs) {
            tableModel.addRow(new Object[]{
                    q.getId(), q.getText(), q.getCategory(),
                    q.getDifficulty(), q.getType(), buildCorrectStr(q)
            });
        }

        countLabel.setText("Total: " + qs.size());
    }

    private void filterTable() {
        String query = searchField.getText().trim().toLowerCase();

        tableModel.setRowCount(0);

        for (Question q : quiz.getAllQuestions()) {
            if (q.getText().toLowerCase().contains(query)) {
                tableModel.addRow(new Object[]{
                        q.getId(), q.getText(), q.getCategory(),
                        q.getDifficulty(), q.getType(), buildCorrectStr(q)
                });
            }
        }
    }

    private String buildCorrectStr(Question q) {
        StringBuilder sb = new StringBuilder();

        for (int idx : new TreeSet<>(q.getCorrectAnswers())) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(idx + 1);
        }

        return sb.toString();
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        String id = (String) tableModel.getValueAt(row, 0);

        Question q = quiz.getAllQuestions()
                .stream()
                .filter(x -> x.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (q != null) showQuestionDialog(q);
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        String id = (String) tableModel.getValueAt(row, 0);
        quiz.deleteQuestion(id);

        refresh();
    }

    private void showQuestionDialog(Question existing) {
        JDialog dlg = new JDialog(frame, "Question", true);
        dlg.setSize(600, 400);
        dlg.setLocationRelativeTo(frame);
        dlg.setVisible(true);
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
    }
}