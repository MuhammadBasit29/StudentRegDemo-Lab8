package com.baarsch_bytes.api;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@DisplayName("Course API (/api/courses)")
class CourseApiTest extends ApiTestBase {

    @Test
    @DisplayName("GET /api/courses returns 200 and a JSON array")
    void listCoursesReturnsJsonArray() {
        given()
        .when()
            .get("/api/courses")
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body("$", instanceOf(java.util.List.class));
    }

    @Test
    @DisplayName("POST /api/courses creates a course that then appears in the list")
    void createCourseAppearsInList() {
        String name = unique("CSCI 4325");

        given()
            .contentType(ContentType.JSON)
            .body(Map.of("name", name, "instructor", 7, "maxSize", 30, "room", "MCS 205"))
        .when()
            .post("/api/courses")
        .then()
            .statusCode(200)
            .body(equalTo(name + " added successfully"));

        given()
        .when()
            .get("/api/courses")
        .then()
            .statusCode(200)
            .body("name", hasItem(name));
    }

    @Test
    @DisplayName("Enrolling and removing a student updates the roster and enrollment count")
    void enrollAndRemoveStudent() {
        long courseId = createCourse(unique("Enroll"), 5);
        String studentName = unique("Student");
        long studentId = createStudent(studentName, "CS", 3.2);

        given()
            .contentType(ContentType.JSON)
            .body(String.valueOf(studentId))
        .when()
            .put("/api/courses/addStudent/{courseId}", courseId)
        .then()
            .statusCode(200)
            .body(equalTo(studentName + " added successfully"));

        given()
        .when()
            .get("/api/courses/getEnrollment/{courseId}", courseId)
        .then()
            .statusCode(200)
            .body(equalTo("1"));

        given()
            .contentType(ContentType.JSON)
            .body(String.valueOf(studentId))
        .when()
            .put("/api/courses/removeStudent/{courseId}", courseId)
        .then()
            .statusCode(200)
            .body(equalTo(studentName + " removed successfully"));

        given()
        .when()
            .get("/api/courses/getEnrollment/{courseId}", courseId)
        .then()
            .statusCode(200)
            .body(equalTo("0"));
    }

    @Test
    @DisplayName("Enrolling past maxSize is rejected with 400 'Course is full'")
    void fullCourseRejectsStudent() {
        long courseId = createCourse(unique("Tiny"), 1);
        long first = createStudent(unique("First"), "CS", 3.0);
        long second = createStudent(unique("Second"), "CS", 3.0);

        given()
            .contentType(ContentType.JSON)
            .body(String.valueOf(first))
        .when()
            .put("/api/courses/addStudent/{courseId}", courseId)
        .then()
            .statusCode(200);

        given()
            .contentType(ContentType.JSON)
            .body(String.valueOf(second))
        .when()
            .put("/api/courses/addStudent/{courseId}", courseId)
        .then()
            .statusCode(400)
            .body(equalTo("Course is full"));
    }

    @Test
    @DisplayName("Removing a student who is not enrolled returns 400")
    void removeNotEnrolledStudentReturns400() {
        long courseId = createCourse(unique("Empty"), 3);
        long studentId = createStudent(unique("Outsider"), "CS", 3.0);

        given()
            .contentType(ContentType.JSON)
            .body(String.valueOf(studentId))
        .when()
            .put("/api/courses/removeStudent/{courseId}", courseId)
        .then()
            .statusCode(400)
            .body(equalTo("Student not in that course"));
    }

    @Test
    @DisplayName("Enrollment lookup for an unknown course returns 400 and -1")
    void enrollmentForUnknownCourse() {
        given()
        .when()
            .get("/api/courses/getEnrollment/{courseId}", 987654321L)
        .then()
            .statusCode(400)
            .body(equalTo("-1"));
    }
}
