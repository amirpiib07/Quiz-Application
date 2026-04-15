package service;
import model.*;
import java.io.*;
import java.util.*;

public class DataService {
    private static final String DATA_DIR       = "data" + File.separator;
    private static final String USERS_FILE     = DATA_DIR + "users.dat";
    private static final String QUESTIONS_FILE = DATA_DIR + "questions.dat";

    static { new File(DATA_DIR).mkdirs(); }

    @SuppressWarnings("unchecked")
    public static Map<String,User> loadUsers() {
        File f = new File(USERS_FILE);
        if (!f.exists()) {
            Map<String,User> def = new HashMap<>();
            def.put("admin", new User("admin","admin123","admin@quiz.com",true));
            def.put("demo",  new User("demo", "demo123", "demo@quiz.com", false));
            saveUsers(def);
            return def;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return (Map<String,User>) ois.readObject();
        } catch (Exception e) { e.printStackTrace(); return new HashMap<>(); }
    }

    public static void saveUsers(Map<String,User> users) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USERS_FILE))) {
            oos.writeObject(users);
        } catch (IOException e) { e.printStackTrace(); }
    }

    @SuppressWarnings("unchecked")
    public static List<Question> loadQuestions() {
        File f = new File(QUESTIONS_FILE);
        if (!f.exists()) {
            List<Question> def = createDefault();
            saveQuestions(def);
            return def;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return (List<Question>) ois.readObject();
        } catch (Exception e) { return createDefault(); }
    }

    public static void saveQuestions(List<Question> questions) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(QUESTIONS_FILE))) {
            oos.writeObject(questions);
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static List<Question> createDefault() {
        List<Question> qs = new ArrayList<>();
        Question.Difficulty E = Question.Difficulty.EASY, M = Question.Difficulty.MEDIUM, H = Question.Difficulty.HARD;

        // ── Java ──────────────────────────────────────────────────────────────
        add(qs,"J1","Which is NOT a Java primitive type?",
                new String[]{"int","boolean","String","char"}, new int[]{2},"Java",E);
        add(qs,"J2","Which keyword inherits a class?",
                new String[]{"implements","extends","inherits","super"}, new int[]{1},"Java",E);
        add(qs,"J3","Valid access modifiers in Java? (Select all)",
                new String[]{"public","private","protected","external"}, new int[]{0,1,2},"Java",M);
        add(qs,"J4","Output of System.out.println(10/3)?",
                new String[]{"3.33","3","3.0","Error"}, new int[]{1},"Java",E);
        add(qs,"J5","Interface for creating a thread?",
                new String[]{"Serializable","Runnable","Cloneable","Comparable"},new int[]{1},"Java",M);
        add(qs,"J6","True statements about Java? (Select all)",
                new String[]{"Platform-independent","Supports multiple inheritance via classes",
                        "Object-oriented","Uses JVM"}, new int[]{0,2,3},"Java",M);
        add(qs,"J7","Purpose of 'finally' block?",
                new String[]{"Catch exceptions","Always execute after try-catch",
                        "Throw exceptions","Define cleanup methods"}, new int[]{1},"Java",M);
        add(qs,"J8","Collection that allows null keys?",
                new String[]{"Hashtable","TreeMap","HashMap","ConcurrentHashMap"},new int[]{2},"Java",H);
        add(qs,"J9","What is method overloading?",
                new String[]{"Same name, different params","Redefining parent method",
                        "Using multiple interfaces","Creating multiple constructors only"},new int[]{0},"Java",E);
        add(qs,"J10","Creational design patterns? (Select all)",
                new String[]{"Singleton","Observer","Factory","Builder"},new int[]{0,2,3},"Java",H);

        // ── DSA ──────────────────────────────────────────────────────────────
        add(qs,"D1","Time complexity of Binary Search?",
                new String[]{"O(n)","O(log n)","O(n²)","O(1)"},new int[]{1},"DSA",E);
        add(qs,"D2","Data structure using LIFO?",
                new String[]{"Queue","Stack","Linked List","Tree"},new int[]{1},"DSA",E);
        add(qs,"D3","Sorting with O(n log n) average? (Select all)",
                new String[]{"Bubble Sort","Merge Sort","Quick Sort","Insertion Sort"},new int[]{1,2},"DSA",M);
        add(qs,"D4","Worst-case complexity of QuickSort?",
                new String[]{"O(n log n)","O(n)","O(n²)","O(log n)"},new int[]{2},"DSA",M);
        add(qs,"D5","In a min-heap, root contains?",
                new String[]{"Maximum","Minimum","Median","Random"},new int[]{1},"DSA",E);
        add(qs,"D6","Algorithms for shortest path? (Select all)",
                new String[]{"DFS","BFS","Dijkstra's","Bellman-Ford"},new int[]{1,2,3},"DSA",H);
        add(qs,"D7","Space complexity of Merge Sort?",
                new String[]{"O(1)","O(log n)","O(n)","O(n²)"},new int[]{2},"DSA",M);
        add(qs,"D8","Height of complete binary tree with n nodes?",
                new String[]{"O(n)","O(log n)","O(n²)","O(1)"},new int[]{1},"DSA",M);
        add(qs,"D9","Structures with O(1) average lookup? (Select all)",
                new String[]{"Hash Map","BST","Hash Set","Array by index"},new int[]{0,2,3},"DSA",H);
        add(qs,"D10","What is a Deque?",
                new String[]{"Priority queue","Double-ended queue","Doubly linked list","Dynamic array"},
                new int[]{1},"DSA",E);

        // ── Aptitude ─────────────────────────────────────────────────────────
        add(qs,"A1","5 workers finish in 10 days; 10 workers take?",
                new String[]{"5 days","20 days","8 days","15 days"},new int[]{0},"Aptitude",E);
        add(qs,"A2","Train at 60 km/h travels in 2.5 hours?",
                new String[]{"120 km","150 km","180 km","100 km"},new int[]{1},"Aptitude",E);
        add(qs,"A3","Which are prime numbers? (Select all)",
                new String[]{"11","15","17","21"},new int[]{0,2},"Aptitude",E);
        add(qs,"A4","Shirt costs $80 after 20% discount; original price?",
                new String[]{"$96","$100","$90","$110"},new int[]{1},"Aptitude",M);
        add(qs,"A5","Ratio boys:girls = 3:2; 30 students total; girls?",
                new String[]{"12","15","18","10"},new int[]{0},"Aptitude",E);
        add(qs,"A6","15% of 240?",
                new String[]{"36","30","24","45"},new int[]{0},"Aptitude",E);
        add(qs,"A7","A in 12 days, B in 18 days; together?",
                new String[]{"7.2 days","8 days","6 days","10 days"},new int[]{0},"Aptitude",M);
        add(qs,"A8","Perfect squares? (Select all)",
                new String[]{"36","50","81","100"},new int[]{0,2,3},"Aptitude",E);
        add(qs,"A9","X=3, Y=4; X²+Y²?",
                new String[]{"25","7","49","14"},new int[]{0},"Aptitude",E);
        add(qs,"A10","25% profit on $200 item; selling price?",
                new String[]{"$225","$250","$240","$280"},new int[]{1},"Aptitude",E);

        // ── General Knowledge ─────────────────────────────────────────────────
        add(qs,"G1","Capital of Japan?",
                new String[]{"Beijing","Seoul","Tokyo","Bangkok"},new int[]{2},"General Knowledge",E);
        add(qs,"G2","The Red Planet?",
                new String[]{"Venus","Jupiter","Saturn","Mars"},new int[]{3},"General Knowledge",E);
        add(qs,"G3","Which are continents? (Select all)",
                new String[]{"Africa","Atlantic","Asia","Pacific"},new int[]{0,2},"General Knowledge",E);
        add(qs,"G4","Who developed Theory of Relativity?",
                new String[]{"Newton","Tesla","Einstein","Hawking"},new int[]{2},"General Knowledge",E);
        add(qs,"G5","Chemical symbol for Gold?",
                new String[]{"Go","Gd","Au","Ag"},new int[]{2},"General Knowledge",E);
        add(qs,"G6","UN system organizations? (Select all)",
                new String[]{"WHO","NATO","UNESCO","WTO"},new int[]{0,2},"General Knowledge",M);
        add(qs,"G7","Largest ocean?",
                new String[]{"Atlantic","Indian","Arctic","Pacific"},new int[]{3},"General Knowledge",E);
        add(qs,"G8","Bones in adult human body?",
                new String[]{"196","206","216","186"},new int[]{1},"General Knowledge",M);
        add(qs,"G9","Which are programming languages? (Select all)",
                new String[]{"Python","HTML","Java","CSS"},new int[]{0,2},"General Knowledge",E);
        add(qs,"G10","Element with atomic number 1?",
                new String[]{"Helium","Carbon","Hydrogen","Oxygen"},new int[]{2},"General Knowledge",E);

        // ── Mathematics ────────────────────────────────────────────────────────
        add(qs,"M1","Derivative of sin(x)?",
                new String[]{"-cos(x)","cos(x)","-sin(x)","tan(x)"},new int[]{1},"Mathematics",M);
        add(qs,"M2","√144 = ?",
                new String[]{"11","12","13","14"},new int[]{1},"Mathematics",E);
        add(qs,"M3","Properties of a triangle? (Select all)",
                new String[]{"Sum of angles = 180°","Has 3 sides","Sum = 360°",
                        "Area = base × height / 2"},new int[]{0,1,3},"Mathematics",E);
        add(qs,"M4","log₁₀(1000)?",
                new String[]{"2","3","4","10"},new int[]{1},"Mathematics",M);
        add(qs,"M5","f(x)=x²+2x+1; f(3)?",
                new String[]{"12","16","14","18"},new int[]{1},"Mathematics",M);
        add(qs,"M6","Measures of central tendency? (Select all)",
                new String[]{"Mean","Mode","Range","Median"},new int[]{0,1,3},"Mathematics",E);
        add(qs,"M7","Area of circle, r=7? (π≈22/7)",
                new String[]{"144","154","164","174"},new int[]{1},"Mathematics",M);
        add(qs,"M8","2x+5=13; x?",
                new String[]{"3","4","5","6"},new int[]{1},"Mathematics",E);
        add(qs,"M9","5! (5 factorial)?",
                new String[]{"20","60","120","720"},new int[]{2},"Mathematics",E);
        add(qs,"M10","Types of triangles? (Select all)",
                new String[]{"Equilateral","Isosceles","Rectangular","Scalene"},
                new int[]{0,1,3},"Mathematics",E);

        return qs;
    }

    private static void add(List<Question> qs, String id, String text,
                            String[] opts, int[] correct, String cat, Question.Difficulty diff) {
        Set<Integer> ca = new HashSet<>();
        for (int i : correct) ca.add(i);
        qs.add(new Question(id, text, Arrays.asList(opts), ca, cat, diff));
    }
}