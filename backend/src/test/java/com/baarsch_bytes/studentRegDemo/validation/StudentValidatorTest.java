package com.baarsch_bytes.studentRegDemo.validation;

import com.baarsch_bytes.studentRegDemo.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the manual StudentValidator.
 * One test per decision outcome, so every branch (true and false side of each
 * condition) is exercised: boundary values for name/major length and GPA range.
 */
@DisplayName("StudentValidator")
class StudentValidatorTest {

    private StudentValidator validator;

    @BeforeEach
    void setUp() {
        validator = new StudentValidator();
    }

    private static Student valid() {
        return new Student("Ada Lovelace", "Computer Science", 3.5);
    }

    @Test
    @DisplayName("a fully valid student passes")
    void validStudentPasses() {
        assertTrue(validator.isValid(valid()));
    }

    @Test
    @DisplayName("null student fails")
    void nullStudentFails() {
        assertFalse(validator.isValid(null));
    }

    // ---- name ----------------------------------------------------------

    @Test
    @DisplayName("null name fails")
    void nullNameFails() {
        Student s = valid();
        s.setName(null);
        assertFalse(validator.isValid(s));
    }

    @Test
    @DisplayName("empty name fails")
    void emptyNameFails() {
        Student s = valid();
        s.setName("");
        assertFalse(validator.isValid(s));
    }

    @Test
    @DisplayName("name of 256 characters fails")
    void tooLongNameFails() {
        Student s = valid();
        s.setName("a".repeat(256));
        assertFalse(validator.isValid(s));
    }

    @Test
    @DisplayName("name of exactly 255 characters passes (boundary)")
    void maxLengthNamePasses() {
        Student s = valid();
        s.setName("a".repeat(255));
        assertTrue(validator.isValid(s));
    }

    // ---- gpa -----------------------------------------------------------

    @Test
    @DisplayName("negative GPA fails")
    void negativeGpaFails() {
        Student s = valid();
        s.setGpa(-0.1);
        assertFalse(validator.isValid(s));
    }

    @Test
    @DisplayName("GPA above 4.0 fails")
    void gpaAboveFourFails() {
        Student s = valid();
        s.setGpa(4.1);
        assertFalse(validator.isValid(s));
    }

    @Test
    @DisplayName("GPA of exactly 0.0 and 4.0 passes (boundaries)")
    void boundaryGpasPass() {
        Student low = valid();
        low.setGpa(0.0);
        Student high = valid();
        high.setGpa(4.0);
        assertTrue(validator.isValid(low));
        assertTrue(validator.isValid(high));
    }

    // ---- major ---------------------------------------------------------

    @Test
    @DisplayName("null major fails")
    void nullMajorFails() {
        Student s = valid();
        s.setMajor(null);
        assertFalse(validator.isValid(s));
    }

    @Test
    @DisplayName("empty major fails")
    void emptyMajorFails() {
        Student s = valid();
        s.setMajor("");
        assertFalse(validator.isValid(s));
    }

    @Test
    @DisplayName("major of 256 characters fails")
    void tooLongMajorFails() {
        Student s = valid();
        s.setMajor("m".repeat(256));
        assertFalse(validator.isValid(s));
    }

    @Test
    @DisplayName("major of exactly 255 characters passes (boundary)")
    void maxLengthMajorPasses() {
        Student s = valid();
        s.setMajor("m".repeat(255));
        assertTrue(validator.isValid(s));
    }
}
