package com.baarsch_bytes.api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;

/**
 * Shared setup for the API tests.
 *
 * The backend must already be running. Its address comes from the
 * API_BASE_URL environment variable (default http://localhost:8080), so the
 * same tests run locally, against docker compose, or in the CI pipeline.
 *
 * Every test creates its own data with a unique suffix, so tests never depend
 * on each other or on what is already in the H2 database.
 */
public abstract class ApiTestBase {

    @BeforeAll
    static void configureRestAssured() {
        RestAssured.baseURI = System.getenv().getOrDefault("API_BASE_URL", "http://localhost:8080");
        // Print the full request/response only when an assertion fails,
        // so the CI log stays short but failures are easy to debug.
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    protected static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    /** Creates a student through the API and returns its generated id. */
    protected static long createStudent(String name, String major, double gpa) {
        given()
            .contentType(ContentType.JSON)
            .body(Map.of("name", name, "major", major, "gpa", gpa))
        .when()
            .post("/api/students")
        .then()
            .statusCode(200);

        return given()
            .when().get("/api/students")
            .then().statusCode(200)
            .extract().jsonPath()
            .getLong("find { it.name == '" + name + "' }.id");
    }

    /** Creates a course through the API and returns its generated id. */
    protected static long createCourse(String name, int maxSize) {
        given()
            .contentType(ContentType.JSON)
            .body(Map.of("name", name, "instructor", 1, "maxSize", maxSize, "room", "MCS 101"))
        .when()
            .post("/api/courses")
        .then()
            .statusCode(200);

        return given()
            .when().get("/api/courses")
            .then().statusCode(200)
            .extract().jsonPath()
            .getLong("find { it.name == '" + name + "' }.id");
    }
}
