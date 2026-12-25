import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Stores and summarizes the current cohort. */
public class GradeManager {
    private final ArrayList<Student> students = new ArrayList<>();

    public void addStudent(Student student) {
        if (student == null) throw new IllegalArgumentException("Student cannot be null.");
        if (findStudent(student.getId()).isPresent()) throw new IllegalArgumentException("Student ID already exists.");
        students.add(student);
    }
    public Optional<Student> findStudent(String id) {
        if (id == null) return Optional.empty();
        return students.stream().filter(s -> s.getId().equalsIgnoreCase(id.trim())).findFirst();
    }
    public List<Student> getStudents() { return List.copyOf(students); }

    /** Each student with at least one score contributes one equally weighted average. */
    public double[] classStatistics() {
        double[] averages = students.stream().filter(s -> !s.getGrades().isEmpty())
                .mapToDouble(Student::getAverage).sorted().toArray();
        if (averages.length == 0) throw new IllegalStateException("No recorded scores are available.");
        double mean = java.util.Arrays.stream(averages).average().orElseThrow();
        int middle = averages.length / 2;
        double median = averages.length % 2 == 0 ? (averages[middle - 1] + averages[middle]) / 2 : averages[middle];
        return new double[]{mean, median};
    }
}
