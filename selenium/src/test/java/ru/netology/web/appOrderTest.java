package ru.netology.web;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

public class appOrderTest {

    private WebDriver driver;

    @BeforeAll
    static void setUpAll() {
        WebDriverManager.chromedriver().setup();
    }

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--no-sandbox");
        if (System.getenv("CI") != null) {
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options);
        driver.get("http://localhost:9999");
    }

    @AfterEach
    void tearDown() {
        driver.quit();
        driver = null;
    }

    @Test
    void shouldHappyPathTest() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Василий Иванов");
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("+79271234567");
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        // ждём появления сообщения об успехе
        WebElement success = new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("[data-test-id=order-success]")));

        assertEquals("Ваша заявка успешно отправлена! Наш менеджер свяжется с вами в ближайшее время.", success.getText().trim());
    }

    @Test
    void shouldShowValidationOnInvalidPhone() {
        WebElement form = driver.findElement(By.tagName("form"));
        form.findElement(By.cssSelector("[data-test-id=name] input")).sendKeys("Василий Иванов");
        form.findElement(By.cssSelector("[data-test-id=phone] input")).sendKeys("12345"); // невалидный телефон
        form.findElement(By.cssSelector("[data-test-id=agreement]")).click();
        form.findElement(By.tagName("button")).click();

        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".input_invalid")));

        // телефон должен быть подсвечен
        assertTrue(form.findElement(By.cssSelector("[data-test-id=phone]"))
                .getAttribute("class").contains("input_invalid"));

        // имя при этом должно остаться валидным (без класса)
        assertFalse(form.findElement(By.cssSelector("[data-test-id=name]"))
                .getAttribute("class").contains("input_invalid"));
    }
}
