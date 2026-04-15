package model;
import java.io.Serializable;
import java.util.*;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private String username, password, email;
    private boolean isAdmin;
    private List<Result> attemptHistory = new ArrayList<>();

    public User(String username, String password, String email, boolean isAdmin) {
        this.username = username; this.password = password;
        this.email = email;      this.isAdmin  = isAdmin;
    }

    public String       getUsername()        { return username; }
    public String       getPassword()        { return password; }
    public String       getEmail()           { return email;    }
    public boolean      isAdmin()            { return isAdmin;  }
    public List<Result> getAttemptHistory()  { return attemptHistory; }
    public void         setPassword(String p){ this.password = p; }
    public void         addResult(Result r)  { attemptHistory.add(r); }

    public double getAverageScore() {
        if (attemptHistory.isEmpty()) return 0;
        return attemptHistory.stream().mapToDouble(Result::getPercentage).average().orElse(0);
    }
    public int    getTotalAttempts(){ return attemptHistory.size(); }
    public double getBestScore()    {
        return attemptHistory.stream().mapToDouble(Result::getPercentage).max().orElse(0);
    }
    public String getBestCategory() {
        Map<String,List<Double>> map = new HashMap<>();
        for (Result r : attemptHistory)
            map.computeIfAbsent(r.getCategory(), k -> new ArrayList<>()).add(r.getPercentage());
        return map.entrySet().stream()
                .max(Comparator.comparingDouble(
                        e -> e.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0)))
                .map(Map.Entry::getKey).orElse("\u2014");
    }
}