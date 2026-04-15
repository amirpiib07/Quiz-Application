package model;
import java.io.Serializable;
import java.util.*;

public class Question implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Difficulty { EASY, MEDIUM, HARD }
    public enum Type       { SINGLE, MULTIPLE   }

    private String id, text, category, explanation;
    private List<String> options;
    private Set<Integer> correctAnswers;
    private Difficulty   difficulty;
    private Type         type;

    public Question(String id, String text, List<String> options,
                    Set<Integer> correctAnswers, String category, Difficulty difficulty) {
        this.id       = id;
        this.text     = text;
        this.options  = new ArrayList<>(options);
        this.correctAnswers = new HashSet<>(correctAnswers);
        this.category = category;
        this.difficulty = difficulty;
        this.type = correctAnswers.size() > 1 ? Type.MULTIPLE : Type.SINGLE;
    }

    public boolean isCorrect(Set<Integer> selected) {
        return selected != null && correctAnswers.equals(selected);
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public String       getId()             { return id;             }
    public String       getText()           { return text;           }
    public List<String> getOptions()        { return options;        }
    public Set<Integer> getCorrectAnswers() { return correctAnswers; }
    public String       getCategory()       { return category;       }
    public Difficulty   getDifficulty()     { return difficulty;     }
    public Type         getType()           { return type;           }
    public String       getExplanation()    { return explanation;    }

    // ── Setters ───────────────────────────────────────────────────────────────
    public void setId(String id)                    { this.id = id;   }
    public void setText(String text)                { this.text = text; }
    public void setOptions(List<String> options)    { this.options = new ArrayList<>(options); }
    public void setCorrectAnswers(Set<Integer> ca)  {
        this.correctAnswers = new HashSet<>(ca);
        this.type = ca.size() > 1 ? Type.MULTIPLE : Type.SINGLE;
    }
    public void setCategory(String category)        { this.category = category; }
    public void setDifficulty(Difficulty difficulty){ this.difficulty = difficulty; }
    public void setExplanation(String exp)          { this.explanation = exp; }
}