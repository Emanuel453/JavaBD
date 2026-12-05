import model.Course;
import model.Enrollment;
import model.Student;
import repository.CourseRepository;
import repository.EnrollmentRepository;
import repository.StudentRepository;
import util.JPAUtil;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final StudentRepository studentRepo = new StudentRepository();
    private static final CourseRepository courseRepo = new CourseRepository();
    private static final EnrollmentRepository enrollmentRepo = new EnrollmentRepository();

    public static void main(String[] args) {
        int option;
        do {
            showMenu();
            option = readInt("Choose an option: ");
            System.out.println();
            try {
                switch (option) {
                    case 1:
                        registerStudent();
                        break;
                    case 2:
                        registerCourse();
                        break;
                    case 3:
                        enrollStudent();
                        break;
                    case 4:
                        listStudents();
                        break;
                    case 5:
                        listCourses();
                        break;
                    case 6:
                        listEnrollments();
                        break;
                    case 7:
                        findStudentByEmail();
                        break;
                    case 8:
                        findCourseByName();
                        break;
                    case 9:
                        engagementReport();
                        break;
                    case 0:
                        System.out.println("Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                // Um erro de banco não derruba o programa; volta ao menu
                System.out.println("Error: " + e.getMessage());
            }
        } while (option != 0);

        JPAUtil.close();
        scanner.close();
    }

    private static void showMenu() {
        System.out.println("\n===== COURSE MANAGEMENT SYSTEM =====");
        System.out.println("1 - Register student");
        System.out.println("2 - Register course");
        System.out.println("3 - Enroll student in course");
        System.out.println("4 - List students");
        System.out.println("5 - List courses");
        System.out.println("6 - List enrollments");
        System.out.println("7 - Find student by e-mail");
        System.out.println("8 - Find course by name");
        System.out.println("9 - Engagement report (bonus)");
        System.out.println("0 - Exit");
        System.out.println("====================================");
    }

    private static void registerStudent() {
        System.out.println("--- Register student ---");
        String name = readRequiredText("Name: ");
        String email = readRequiredText("E-mail: ");

        // Não permite e-mail repetido
        if (studentRepo.findByEmail(email).isPresent()) {
            System.out.println("A student with this e-mail already exists.");
            return;
        }

        LocalDate birthDate = readDate("Birth date (dd/MM/yyyy): ");

        Student student = new Student(name, email, birthDate);
        studentRepo.save(student);
        System.out.println("Student registered! ID: " + student.getId());
    }

    private static void registerCourse() {
        System.out.println("--- Register course ---");
        String name = readRequiredText("Course name: ");
        System.out.print("Description: ");
        String description = scanner.nextLine().trim();
        int workloadHours = readInt("Workload (hours): ");

        if (workloadHours <= 0) {
            System.out.println("The workload must be greater than zero.");
            return;
        }

        Course course = new Course(name, description, workloadHours);
        courseRepo.save(course);
        System.out.println("Course registered! ID: " + course.getId());
    }

    private static void enrollStudent() {
        System.out.println("--- Enroll student in course ---");
        List<Student> students = studentRepo.findAll();
        List<Course> courses = courseRepo.findAll();

        if (students.isEmpty() || courses.isEmpty()) {
            System.out.println("You need at least one student and one course registered.");
            return;
        }

        for (Student s : students) {
            System.out.println("  [" + s.getId() + "] " + s.getName());
        }
        Long studentId = (long) readInt("Student ID: ");
        Optional<Student> student = studentRepo.findById(studentId);
        if (student.isEmpty()) {
            System.out.println("Student not found.");
            return;
        }

        for (Course c : courses) {
            System.out.println("  [" + c.getId() + "] " + c.getName());
        }
        Long courseId = (long) readInt("Course ID: ");
        Optional<Course> course = courseRepo.findById(courseId);
        if (course.isEmpty()) {
            System.out.println("Course not found.");
            return;
        }

        // Não permite a mesma matrícula duas vezes
        if (enrollmentRepo.exists(studentId, courseId)) {
            System.out.println("This student is already enrolled in this course.");
            return;
        }

        Enrollment enrollment = new Enrollment(student.get(), course.get(), LocalDate.now());
        enrollmentRepo.save(enrollment);
        System.out.println("Enrollment completed: " + student.get().getName()
                + " in " + course.get().getName());
    }

    private static void listStudents() {
        System.out.println("--- Students ---");
        List<Student> students = studentRepo.findAll();
        if (students.isEmpty()) {
            System.out.println("No students registered.");
            return;
        }
        for (Student s : students) {
            printStudent(s);
        }
    }

    private static void listCourses() {
        System.out.println("--- Courses ---");
        List<Course> courses = courseRepo.findAll();
        if (courses.isEmpty()) {
            System.out.println("No courses registered.");
            return;
        }
        for (Course c : courses) {
            printCourse(c);
        }
    }

    private static void listEnrollments() {
        System.out.println("--- Enrollments ---");
        List<Enrollment> enrollments = enrollmentRepo.findAll();
        if (enrollments.isEmpty()) {
            System.out.println("No enrollments yet.");
            return;
        }
        for (Enrollment e : enrollments) {
            System.out.println("Student: " + e.getStudent().getName()
                    + " | Course: " + e.getCourse().getName()
                    + " | Date: " + e.getEnrollmentDate().format(DATE_FORMAT));
        }
    }

    private static void findStudentByEmail() {
        System.out.println("--- Find student by e-mail ---");
        String email = readRequiredText("E-mail: ");
        Optional<Student> student = studentRepo.findByEmail(email);
        if (student.isPresent()) {
            printStudent(student.get());
        } else {
            System.out.println("No student found with this e-mail.");
        }
    }

    private static void findCourseByName() {
        System.out.println("--- Find course by name ---");
        String text = readRequiredText("Name (or part of it): ");
        List<Course> courses = courseRepo.findByName(text);
        if (courses.isEmpty()) {
            System.out.println("No courses found.");
            return;
        }
        for (Course c : courses) {
            printCourse(c);
        }
    }

    private static void engagementReport() {
        System.out.println("--- Engagement report ---");
        List<Course> courses = courseRepo.findAll();
        if (courses.isEmpty()) {
            System.out.println("No courses registered.");
            return;
        }

        LocalDate today = LocalDate.now();
        LocalDate limit = today.minusDays(30);

        // Para cada curso, busca as matrículas e calcula os três números
        for (Course course : courses) {
            List<Enrollment> enrollments = enrollmentRepo.findByCourse(course.getId());

            int total = enrollments.size();
            int ageSum = 0;
            int last30Days = 0;

            for (Enrollment e : enrollments) {
                ageSum += Period.between(e.getStudent().getBirthDate(), today).getYears();
                if (!e.getEnrollmentDate().isBefore(limit)) {
                    last30Days++;
                }
            }

            // Evita dividir por zero quando o curso não tem alunos
            double average = total == 0 ? 0 : (double) ageSum / total;

            System.out.println("Course: " + course.getName());
            System.out.println("  Total students: " + total);
            System.out.printf("  Average age: %.1f years%n", average);
            System.out.println("  Enrollments in last 30 days: " + last30Days);
            System.out.println();
        }
    }

    private static void printStudent(Student s) {
        System.out.println("ID: " + s.getId() + " | Name: " + s.getName()
                + " | E-mail: " + s.getEmail()
                + " | Birth date: " + s.getBirthDate().format(DATE_FORMAT));
    }

    private static void printCourse(Course c) {
        System.out.println("ID: " + c.getId() + " | Name: " + c.getName()
                + " | Workload: " + c.getWorkloadHours() + "h"
                + " | Description: " + c.getDescription());
    }

    // Lê com nextLine() e converte depois: nextInt() deixaria o Enter no buffer
    private static int readInt(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid whole number.");
            }
        }
    }

    private static String readRequiredText(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("This field is required.");
        }
    }

    private static LocalDate readDate(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();
            try {
                return LocalDate.parse(input, DATE_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use dd/MM/yyyy (e.g. 25/03/2000).");
            }
        }
    }
}