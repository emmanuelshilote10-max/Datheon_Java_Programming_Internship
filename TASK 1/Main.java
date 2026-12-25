import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final GradeManager manager = new GradeManager();
    private static final Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Academic Grade Manager");
        while (true) {
            System.out.println("\n1. Add Student\n2. Record Marks\n3. Compute Class Average & Median\n4. Generate Report Cards\n0. Exit");
            String choice = read("Choose an option: ");
            if (choice == null || choice.equals("0")) break;
            try {
                switch (choice) {
                    case "1" -> addStudent();
                    case "2" -> recordMarks();
                    case "3" -> showStatistics();
                    case "4" -> printReports();
                    default -> System.out.println("Please choose a valid option.");
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
        System.out.println("Goodbye.");
    }
    private static String read(String prompt) {
        System.out.print(prompt);
        return input.hasNextLine() ? input.nextLine().trim() : null;
    }
    private static String required(String prompt) {
        String value = read(prompt);
        if (value == null) throw new IllegalStateException("Input ended.");
        if (value.isBlank()) throw new IllegalArgumentException("Input cannot be blank.");
        return value;
    }
    private static void addStudent() {
        String id = required("Student ID: ");
        String name = required("Student name: ");
        manager.addStudent(new Student(id, name));
        System.out.println("Student added.");
    }
    private static void recordMarks() {
        String id = required("Student ID: ");
        Student student = manager.findStudent(id).orElseThrow(() -> new IllegalArgumentException("Student not found."));
        String course = required("Course name: ");
        String raw = required("Score (0-100): ");
        double score;
        try { score = Double.parseDouble(raw); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Enter a numeric score."); }
        student.setGrade(course, score);
        System.out.println("Score recorded. An existing score for the same course is replaced.");
    }
    private static void showStatistics() {
        double[] stats = manager.classStatistics();
        System.out.printf("Class average: %.2f%%\nClass median:  %.2f%%\n", stats[0], stats[1]);
        System.out.println("Based on each graded student's average; students without scores are excluded.");
    }
    private static void printReports() {
        if (manager.getStudents().isEmpty()) { System.out.println("No students registered."); return; }
        for (Student student : manager.getStudents()) {
            System.out.printf("%nStudent: %s | ID: %s%n", student.getName(), student.getId());
            System.out.println("--------------------------------------------------------------");
            System.out.printf("%-32s %10s %8s %8s%n", "Course", "Score", "Grade", "Points");
            System.out.println("--------------------------------------------------------------");
            if (student.getGrades().isEmpty()) System.out.println("No scores recorded.");
            for (Map.Entry<String, Double> grade : student.getGrades().entrySet()) {
                double score = grade.getValue();
                System.out.printf("%-32s %10.2f %8s %8.1f%n", grade.getKey(), score,
                        Student.letterGrade(score), Student.gradePoints(score));
            }
            System.out.println("--------------------------------------------------------------");
            if (!student.getGrades().isEmpty())
                System.out.printf("Average: %.2f%% | Cumulative GPA: %.2f / 4.00%n", student.getAverage(), student.getGpa());
            else System.out.println("Average: N/A | Cumulative GPA: N/A");
        }
    }
}
