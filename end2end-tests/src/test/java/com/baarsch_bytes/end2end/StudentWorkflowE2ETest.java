package com.baarsch_bytes.end2end;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Full-stack workflow: browser -> React UI -> Vite proxy -> Spring Boot -> H2 and back.
 * If this passes, every layer of the application is wired together correctly.
 */
@DisplayName("E2E: student workflow through the UI")
public class StudentWorkflowE2ETest {

    private static final String FRONTEND_URL =
            System.getenv().getOrDefault("FRONTEND_URL", "http://frontend:5173");
    private static final String SCREENSHOT_DIR =
            System.getenv().getOrDefault("SCREENSHOT_DIR", "/tests/screenshots");
    private static final Duration MAX_WAIT = Duration.ofSeconds(15);

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1920,1080");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, MAX_WAIT);
    }

    @Test
    @DisplayName("Navigating from Courses to Students shows the student table")
    public void navBarNavigatesToStudents() {
        try {
            driver.get(FRONTEND_URL + "/");
            wait.until(ExpectedConditions.elementToBeClickable(By.id("nav-student-list-link"))).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("student-list-table")));

            assertTrue(driver.getCurrentUrl().endsWith("/students"),
                    "URL should end with /students but was " + driver.getCurrentUrl());
            takeScreenshot("nav-to-students-success.png");
        } catch (RuntimeException | AssertionError e) {
            takeScreenshot("nav-to-students-FAILED.png");
            throw e;
        }
    }

    @Test
    @DisplayName("Adding a student through the form shows them in the table")
    public void addStudentThroughUi() {
        String name = "E2E-" + UUID.randomUUID().toString().substring(0, 8);
        try {
            driver.get(FRONTEND_URL + "/students");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("new-student-name")));

            driver.findElement(By.id("new-student-name")).sendKeys(name);
            driver.findElement(By.id("new-student-major")).sendKeys("Software Testing");
            driver.findElement(By.id("new-student-gpa")).sendKeys("3.5");
            driver.findElement(By.id("add-student-button")).click();

            // The list reloads from the backend after saving; wait for the new row.
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//table[@id='student-list-table']//td[text()='" + name + "']")));

            takeScreenshot("add-student-success.png");
        } catch (RuntimeException | AssertionError e) {
            takeScreenshot("add-student-FAILED.png");
            throw e;
        }
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private void takeScreenshot(String filename) {
        try {
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path destination = Paths.get(SCREENSHOT_DIR, filename);
            Files.createDirectories(destination.getParent());
            Files.copy(screenshot.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Screenshot saved to: " + destination.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("Failed to save screenshot: " + e.getMessage());
        }
    }
}
