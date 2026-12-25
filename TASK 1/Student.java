import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** A student and their course scores. */
public class Student {
    private final String id;
    private String name;
    private final Map<String, Double> grades = new LinkedHashMap<>();

    public Student(String id, String name) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Student ID cannot be blank.");
        this.id = id.trim();
        setName(name);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be blank.");
        this.name = name.trim();
    }
    public Map<String, Double> getGrades() { return Collections.unmodifiableMap(grades); }
    public void setGrade(String course, double score) {
        if (course == null || course.isBlank()) throw new IllegalArgumentException("Course cannot be blank.");
        if (!Double.isFinite(score) || score < 0 || score > 100)
            throw new IllegalArgumentException("Score must be between 0 and 100.");
        grades.put(course.trim(), score);
    }
    public double getAverage() {
        return grades.values().stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }
    /** Equal-weight course GPA on the scale documented in README.md. */
    public double getGpa() {
        return grades.values().stream().mapToDouble(Student::gradePoints).average().orElse(0);
    }
    public static double gradePoints(double score) {
        if (score >= 80) return 4.0;
        if (score >= 70) return 3.0;
        if (score >= 60) return 2.0;
        if (score >= 50) return 1.0;
        return 0.0;
    }
    public static String letterGrade(double score) {
        if (score >= 80) return "A";
        if (score >= 70) return "B";
        if (score >= 60) return "C";
        if (score >= 50) return "D";
        return "F";
    }
}
