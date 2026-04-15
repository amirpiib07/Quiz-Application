package service;
import model.*;
import java.util.*;
import java.util.stream.*;

public class QuizService {
    private List<Question> all;

    public QuizService() { all = DataService.loadQuestions(); }

    public List<String> getCategories() {
        return all.stream().map(Question::getCategory).distinct().sorted().collect(Collectors.toList());
    }

    public List<Question> getQuestions(String category, int count) {
        List<Question> filtered = all.stream()
                .filter(q -> q.getCategory().equals(category))
                .collect(Collectors.toList());
        Collections.shuffle(filtered);
        return new ArrayList<>(filtered.subList(0, Math.min(count, filtered.size())));
    }

    public List<Question> getAllQuestions()  { return all; }

    public void addQuestion(Question q)     { all.add(q); DataService.saveQuestions(all); }

    public void updateQuestion(String id, Question updated) {
        for (int i = 0; i < all.size(); i++)
            if (all.get(i).getId().equals(id)) { all.set(i, updated); break; }
        DataService.saveQuestions(all);
    }

    public void deleteQuestion(String id) {
        all.removeIf(q -> q.getId().equals(id));
        DataService.saveQuestions(all);
    }

    public void reload() { all = DataService.loadQuestions(); }

    public String generateId() { return "Q" + System.currentTimeMillis(); }

    public Map<String,Long> countByCategory() {
        return all.stream().collect(Collectors.groupingBy(Question::getCategory, Collectors.counting()));
    }
}