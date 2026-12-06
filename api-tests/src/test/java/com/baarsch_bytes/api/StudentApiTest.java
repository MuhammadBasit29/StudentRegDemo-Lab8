package com.baarsch_bytes.api;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@DisplayName("Student API (/api/students)")
class StudentApiTest extends ApiTestBase {

    @Test
    @DisplayName("GET /api/students returns 200 and a JSON array")
    void listStudentsReturnsJsonArray() {
        given()
        .when()
            .get("/api/students")
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body("$", instanceOf(java.util.List.class));
    }

    @Test
    @DisplayName("POST /api/students creates a student and returns a confirmation message")
    void createStudentReturnsMessage() {
        String name = unique("Ada");

        given()
            .contentType(ContentType.JSON)
            .body(Map.of("name", name, "major", "Computer Science", "gpa", 3.7))
        .when()
            .post("/api/students")
        .then()
            .statusCode(200)
            .body("message", equalTo(name + " added successfully"));
    }

    @Test
    @DisplayName("A created student can be read back by id with the same fields")
    void createdStudentCanBeFetchedById() {
        String name = unique("Grace");
        long id = createStudent(name, "Mathematics", 3.9);

        given()
        .when()
            .get("/api/students/{id}", id)
        .then()
            .statusCode(200)
            .body("id", equalTo((int) id))
            .body("name", equalTo(name))
            .body("major", equalTo("Mathematics"))
            .body("gpa", equalTo(3.9f));
    }

    @Test
    @DisplayName("PUT /api/students/{id} updates the student")
    void updateStudentChangesFields() {
        String name = unique("Linus");
        long id = createStudent(name, "Physics", 2.5);
        String newName = name + "-updated";

        given()
            .contentType(ContentType.JSON)
            .body(Map.of("name", newName, "major", "Chemistry", "gpa", 3.1))
        .when()
            .put("/api/students/{id}", id)
        .then()
            .statusCode(200)
            .body("message", equalTo(newName + " updated successfully"));

        given()
        .when()
            .get("/api/students/{id}", id)
        .then()
            .statusCode(200)
            .body("name", equalTo(newName))
            .body("major", equalTo("Chemistry"));
    }

    @Test
    @DisplayName("DELETE /api/students/{id} removes the student from the list")
    void deleteStudentRemovesIt() {
        String name = unique("Temp");
        long id = createStudent(name, "History", 3.0);

        given()
        .when()
            .delete("/api/students/{id}", id)
        .then()
            .statusCode(200);

        given()
        .when()
            .get("/api/students")
        .then()
            .statusCode(200)
            .body("name", not(hasItem(name)));
    }

    @Test
    @DisplayName("DELETE of a student that does not exist returns 404")
    void deleteMissingStudentReturns404() {
        given()
        .when()
            .delete("/api/students/{id}", 987654321L)
        .then()
            .statusCode(404);
    }
}
