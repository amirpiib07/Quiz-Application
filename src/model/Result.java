package model;
import java.io.Serializable;
import java.util.*;
import java.time.*;
import java.time.format.*;

public class Result implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String   username, category;
    private final int      totalQuestions;
    private int            correctCount, score;
    private double         percentage;
    private final long     timeTakenSeconds;
    private final LocalDateTime attemptDate;
    private final Map<String, Set<Integer>> userAnswers;
    private final List<Question>            questions;

    public Result(String username, String category,
                  List<Question> questions, Map<String, Set<Integer>> userAnswers,
                  long timeTakenSeconds) {
        this.username         = username;
        this.category         = category;
        this.questions        = new ArrayList<>(questions);
        this.userAnswers      = new HashMap<>(userAnswers);
        this.timeTakenSeconds = timeTakenSeconds;
        this.totalQuestions   = questions.size();
        this.attemptDate      = LocalDateTime.now();
        calculate();
    }

    private void calculate() {
        correctCount = 0;
        for (Question q : questions) {
            Set<Integer> sel = userAnswers.getOrDefault(q.getId(), new HashSet<>());
            if (q.isCorrect(sel)) correctCount++;
        }
        score      = correctCount;
        percentage = totalQuestions > 0 ? (double) correctCount / totalQuestions * 100 : 0;
    }

    public String getGrade() {
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B";
        if (percentage >= 60) return "C";
        if (percentage >= 50) return "D";
        return "F";
    }

    public String getFormattedDate() {
        return attemptDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm"));
    }

    public String getFormattedTime() {
        long m = timeTakenSeconds / 60, s = timeTakenSeconds % 60;
        return String.format("%02d:%02d", m, s);
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public String   getUsername()        { return username;        }
    public String   getCategory()        { return category;        }
    public int      getTotalQuestions()  { return totalQuestions;  }
    public int      getCorrectCount()    { return correctCount;    }
    public int      getScore()           { return score;           }
    public double   getPercentage()      { return percentage;      }
    public long     getTimeTakenSeconds(){ return timeTakenSeconds;}
    public LocalDateTime getAttemptDate(){ return attemptDate;     }
    public Map<String, Set<Integer>> getUserAnswers() { return userAnswers; }
    public List<Question>            getQuestions()   { return questions;   }
}