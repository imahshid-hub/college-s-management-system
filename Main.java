import java.util.*;
import java.util.stream.Collectors;

class Student {
    private int id;
    private String name;
    private int age;
    private double gpa;
    private String major;

    public Student(int id, String name, int age, double gpa, String major) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.gpa = gpa;
        this.major = major;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public double getGpa() { return gpa; }
    public String getMajor() { return major; }

    public void setName(String name) { this.name = name; }
    public void setGpa(double gpa) { this.gpa = gpa; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student)) return false;
        Student student = (Student) o;
        return id == student.id; // فقط id یکسان = duplicate
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Student{id=" + id + ", name='" + name + "', age=" + age + ", gpa=" + gpa + ", major='" + major + "'}";
    }
}

class Professor {
    private int id;
    private String name;
    private Department department;

    public Professor(int id, String name, Department department) {
        this.id = id;
        this.name = name;
        this.department = department;
    }

    public Department getDepartment() { return department; }
    public String getName() { return name; }
    public int getId() { return id; }

    @Override
    public String toString() {
        return "Professor{id=" + id + ", name='" + name + "', dept=" + department.getName() + "}";
    }
}

class Course {
    private int code;
    private String title;
    private int capacity;
    private int enrolledCount;

    public Course(int code, String title, int capacity) {
        this.code = code;
        this.title = title;
        this.capacity = capacity;
        this.enrolledCount = 0;
    }

    public int getCode() { return code; }
    public String getTitle() { return title; }
    public int getCapacity() { return capacity; }
    public int getEnrolledCount() { return enrolledCount; }

    public boolean canEnroll() {
        return enrolledCount < capacity;
    }

    public boolean addStudent() {
        if (canEnroll()) {
            enrolledCount++;
            return true;
        }
        return false;
    }

    public void removeStudent() {
        if (enrolledCount > 0) enrolledCount--;
    }

    @Override
    public String toString() {
        return "Course{" + title + ", enrolled=" + enrolledCount + "/" + capacity + "}";
    }
}

class Department {
    private String name;
    private List<Professor> professors; 

    public Department(String name) {
        this.name = name;
        this.professors = new ArrayList<>();
    }

    public String getName() { return name; }
    public List<Professor> getProfessors() { return professors; }
    public void addProfessor(Professor p) { professors.add(p); }

    @Override
    public String toString() {
        return "Department{" + name + ", professors=" + professors.size() + "}";
    }
}

class Enrollment {
    private Student student;
    private Course course;

    public Enrollment(Student student, Course course) {
        this.student = student;
        this.course = course;
    }

    public Student getStudent() { return student; }
    public Course getCourse() { return course; }
}
    class UniversitySystem {
    private Set<Student> studentsSet = new HashSet<>();

    private Map<Integer, Student> studentMap = new HashMap<>();

    private Map<Student, List<Course>> studentCourses = new HashMap<>();

    private List<Course> allCourses = new ArrayList<>();
    private List<Department> departments = new ArrayList<>();

    public void addStudent(Student s) {
        if (studentsSet.add(s)) {
            studentMap.put(s.getId(), s);
            studentCourses.putIfAbsent(s, new ArrayList<>());
            System.out.println("Student added: " + s.getName());
        } else {
            System.out.println("Duplicate student (id=" + s.getId() + ") rejected.");
        }
    }

    public boolean enrollStudent(Student student, Course course) {
        if (!course.canEnroll()) {
            System.out.println("Course is full!");
            return false;
        }

        List<Course> courses = studentCourses.get(student);
        if (courses == null) {
            System.out.println("Student not found.");
            return false;
        }

        if (courses.contains(course)) {
            System.out.println("Already enrolled in this course!");
            return false;
        }

        courses.add(course);
        course.addStudent();
        System.out.println(student.getName() + " enrolled in " + course.getTitle());
        return true;
    }

    public Set<Student> getStudentsSortedByGPA() {
        Set<Student> sortedSet = new TreeSet<>((s1, s2) -> {
            int cmp = Double.compare(s2.getGpa(), s1.getGpa()); 
            if (cmp != 0) return cmp;
            return Integer.compare(s1.getId(), s2.getId());
        });
        sortedSet.addAll(studentsSet);
        return sortedSet;
    }

    public static class MultiComparator implements Comparator<Student> {
        @Override
        public int compare(Student s1, Student s2) {
            int gpaCmp = Double.compare(s2.getGpa(), s1.getGpa());
            if (gpaCmp != 0) return gpaCmp;
            int ageCmp = Integer.compare(s2.getAge(), s1.getAge());
            if (ageCmp != 0) return ageCmp;
            return s1.getName().compareTo(s2.getName());
        }
    }

    public List<Student> getTop5Students() {
        PriorityQueue<Student> minHeap = new PriorityQueue<>(
            Comparator.comparingDouble(Student::getGpa)
        );
        for (Student s : studentsSet) {
            minHeap.offer(s);
            if (minHeap.size() > 5) minHeap.poll();
        }
        List<Student> top5 = new ArrayList<>();
        while (!minHeap.isEmpty()) top5.add(minHeap.poll());
        Collections.reverse(top5);
        return top5;
    }

    public Map<String, Double> averageGpaByMajor() {
        Map<String, List<Double>> gpaListByMajor = new HashMap<>();
        for (Student s : studentsSet) {
            gpaListByMajor.computeIfAbsent(s.getMajor(), k -> new ArrayList<>()).add(s.getGpa());
        }
        Map<String, Double> avgMap = new HashMap<>();
        for (Map.Entry<String, List<Double>> entry : gpaListByMajor.entrySet()) {
            double avg = entry.getValue().stream().mapToDouble(d -> d).average().orElse(0);
            avgMap.put(entry.getKey(), avg);
        }
        return avgMap;
    }

    public List<Course> getPopularCourses() {
        return allCourses.stream()
            .sorted(Comparator.comparingInt(Course::getEnrolledCount).reversed())
            .collect(Collectors.toList());
    }

    public void removeDuplicateStudentsById() {
        Map<Integer, Student> uniqueById = new LinkedHashMap<>();
        for (Student s : studentsSet) {
            uniqueById.putIfAbsent(s.getId(), s);
        }
        studentsSet.clear();
        studentsSet.addAll(uniqueById.values());
        studentCourses.keySet().retainAll(studentsSet);
    }

    public void removeLowGpaStudents() {
        Iterator<Student> iterator = studentsSet.iterator();
        while (iterator.hasNext()) {
            Student s = iterator.next();
            if (s.getGpa() < 12) {
                iterator.remove();
                studentCourses.remove(s);
                studentMap.remove(s.getId());
                System.out.println("Removed student: " + s.getName());
            }
        }
    }

    public void addCourse(Course c) { allCourses.add(c); }
    public void addDepartment(Department d) { departments.add(d); }
    public Set<Student> getAllStudents() { return studentsSet; }

    public void showProfessorsByDept() {
        for (Department dept : departments) {
            System.out.println(dept);
            for (Professor p : dept.getProfessors()) {
                System.out.println("  - " + p);
            }
        }
    }
}
public class Main {
    public static void main(String[] args) {
        UniversitySystem uni = new UniversitySystem();

        Student s1 = new Student(1, "Ali", 20, 17.5, "CS");
        Student s2 = new Student(2, "Sara", 21, 19.2, "CS");
        Student s3 = new Student(3, "Reza", 22, 14.3, "Math");
        Student s4 = new Student(4, "Neda", 20, 10.5, "CS");
        Student s5 = new Student(5, "Mahdi", 23, 9.8, "Math");
        Student s6_duplicate = new Student(1, "Alireza", 20, 17.5, "CS"); // id تکراری

        uni.addStudent(s1);
        uni.addStudent(s2);
        uni.addStudent(s3);
        uni.addStudent(s4);
        uni.addStudent(s5);
        uni.addStudent(s6_duplicate); 

        Course math101 = new Course(101, "Math I", 2);
        Course cs201 = new Course(201, "OOP", 2);
        uni.addCourse(math101);
        uni.addCourse(cs201);

        uni.enrollStudent(s1, math101);
        uni.enrollStudent(s1, math101); 
        uni.enrollStudent(s2, math101);
        uni.enrollStudent(s3, math101); 

        System.out.println("\nSorted by GPA:");
        for (Student s : uni.getStudentsSortedByGPA()) {
            System.out.println(s.getName() + " GPA=" + s.getGpa());
        }

        System.out.println("\nTop 5 Students:");
        uni.getTop5Students().forEach(s -> System.out.println(s.getName() + " GPA=" + s.getGpa()));

        System.out.println("\nAverage GPA by Major:");
        uni.averageGpaByMajor().forEach((major, avg) -> System.out.println(major + ": " + avg));

        System.out.println("\nPopular Courses:");
        uni.getPopularCourses().forEach(c -> System.out.println(c.getTitle() + " -> " + c.getEnrolledCount()));

        System.out.println("\nRemoving low GPA students (<12):");
        uni.removeLowGpaStudents();
        System.out.println("Remaining Students:");
        uni.getAllStudents().forEach(System.out::println);
    }
}
