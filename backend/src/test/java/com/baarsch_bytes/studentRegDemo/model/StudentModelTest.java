package com.baarsch_bytes.studentRegDemo.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the Student entity's own logic: getCourses() wraps the set
 * in an Optional, and addCourse() lazily creates the set if it is null.
 */
@DisplayName("Student model")
class StudentModelTest {

    private static Course course(String name) {
        Course c = new Course();
        c.setName(name);
        return c;
    }

    @Test
    @DisplayName("constructor sets name, major and GPA")
    void constructorSetsFields() {
        Student s = new Student("Grace", "Mathematics", 3.9);
        assertEquals("Grace", s.getName());
        assertEquals("Mathematics", s.getMajor());
        assertEquals(3.9, s.getGpa());
    }

    @Test
    @DisplayName("getCourses() is empty for a new student (empty set)")
    void getCoursesEmptyWhenSetIsEmpty() {
        assertTrue(new Student().getCourses().isEmpty());
    }

    @Test
    @DisplayName("getCourses() is empty when the set is null")
    void getCoursesEmptyWhenSetIsNull() {
        Student s = new Student();
        s.setCourses(null);
        assertTrue(s.getCourses().isEmpty());
    }

    @Test
    @DisplayName("getCourses() returns the set when the student has courses")
    void getCoursesPresentWhenNotEmpty() {
        Student s = new Student();
        Set<Course> courses = new HashSet<>();
        courses.add(course("CSCI 4325"));
        s.setCourses(courses);

        Optional<Set<Course>> result = s.getCourses();
        assertTrue(result.isPresent());
        assertEquals(1, result.get().size());
    }

    @Test
    @DisplayName("addCourse() adds to the existing set")
    void addCourseToExistingSet() {
        Student s = new Student();
        s.addCourse(course("CSCI 4325"));
        s.addCourse(course("CSCI 3330"));
        assertEquals(2, s.getCourses().orElseThrow().size());
    }

    @Test
    @DisplayName("addCourse() creates the set first if it is null")
    void addCourseWhenSetIsNull() {
        Student s = new Student();
        s.setCourses(null);
        s.addCourse(course("CSCI 4325"));
        assertEquals(1, s.getCourses().orElseThrow().size());
    }
}
