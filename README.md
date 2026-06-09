University Management System

You need to design a university system that manages students, courses, enrollments, rankings, groupings, and statistical analysis. Based on the questions asked, design the attributes and methods for each class. The questions must be answered using OOP concepts and Collections.

Classes:
• Student
• Course
• Professor
• Department
• Enrollment

Design a Collection that holds all Students. It must:
• Be fast for searching
• Have no duplicates

If we want to enforce Course capacity, which Collection would you choose? Why?

A student should not be able to enroll in the same course twice.

For each Student, keep a list of courses. Design a Nested Collection.

All students should be sorted by GPA. Which Collection is better?

Design a Comparator that compares GPA, age, and name.

Without full sorting, quickly find the Top 5 students.

Group students by major and calculate the average GPA for each major.

For each Department, keep a list of Professors.

Sort popular Courses based on the number of enrollments.

Remove duplicate students. But check for:
• Same ID
• Different name

Remove students with GPA below 12, but without causing a ConcurrentModificationException.

