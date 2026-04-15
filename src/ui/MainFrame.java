package ui;
import javax.swing.*;
import java.awt.*;
import model.Result;
import service.*;

public class MainFrame extends JFrame {
    public static final String LOGIN       = "LOGIN";
    public static final String REGISTER    = "REGISTER";
    public static final String DASHBOARD   = "DASHBOARD";
    public static final String QUIZ        = "QUIZ";
    public static final String RESULT      = "RESULT";
    public static final String ADMIN       = "ADMIN";
    public static final String LEADERBOARD = "LEADERBOARD";

    private final CardLayout  cardLayout = new CardLayout();
    private final JPanel      mainPanel  = new JPanel(cardLayout);
    private final AuthService authService;
    private final QuizService quizService;

    private DashboardPanel   dashboardPanel;
    private QuizPanel        quizPanel;
    private ResultPanel      resultPanel;
    private AdminPanel       adminPanel;
    private LeaderboardPanel leaderboardPanel;

    public MainFrame() {
        authService = new AuthService();
        quizService = new QuizService();

        setTitle("\uD83C\uDFAF  Online Quiz System");
        setSize(1150, 740);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(950, 640));
        mainPanel.setBackground(Theme.BG_DARK);

        dashboardPanel   = new DashboardPanel(this, authService, quizService);
        quizPanel        = new QuizPanel(this, authService, quizService);
        resultPanel      = new ResultPanel(this, authService);
        adminPanel       = new AdminPanel(this, authService, quizService);
        leaderboardPanel = new LeaderboardPanel(this, authService);

        mainPanel.add(new LoginPanel(this, authService),    LOGIN);
        mainPanel.add(new RegisterPanel(this, authService), REGISTER);
        mainPanel.add(dashboardPanel,   DASHBOARD);
        mainPanel.add(quizPanel,        QUIZ);
        mainPanel.add(resultPanel,      RESULT);
        mainPanel.add(adminPanel,       ADMIN);
        mainPanel.add(leaderboardPanel, LEADERBOARD);

        add(mainPanel);
        show(LOGIN);
    }

    public void show(String name) {
        cardLayout.show(mainPanel, name);
        switch (name) {
            case DASHBOARD:   dashboardPanel.refresh();   break;
            case ADMIN:       adminPanel.refresh();       break;
            case LEADERBOARD: leaderboardPanel.refresh(); break;
        }
    }

    public void startQuiz(String category) {
        quizPanel.startQuiz(category);
        show(QUIZ);
    }

    public void showResult(Result result) {
        resultPanel.showResult(result);
        show(RESULT);
    }

    public AuthService getAuth()  { return authService; }
    public QuizService getQuiz()  { return quizService; }
}