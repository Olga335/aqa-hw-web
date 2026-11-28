package ru.netology.test;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import ru.netology.domain.DataGenerator;
import ru.netology.domain.UserInfo;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class OrderCardTest {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless"); // запуск без графического интерфейса для CI
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--no-sandbox");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.get("http://localhost:9999");
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void shouldSubmitSuccessfullyWithValidData() {
        UserInfo user = DataGenerator.generateUser();

        driver.findElement(By.cssSelector("[data-test-id='name'] input")).sendKeys(user.getName());
        driver.findElement(By.cssSelector("[data-test-id='phone'] input")).sendKeys(user.getPhone());
        driver.findElement(By.cssSelector("[data-test-id='agreement']")).click();
        driver.findElement(By.cssSelector("button.button")).click();

        boolean isSuccess = driver.findElement(By.cssSelector("[data-test-id='order-success']")).isDisplayed();
        assertTrue(isSuccess, "Сообщение об успехе не появилось");
    }

    @Test
    void shouldRejectNameWithLatinLetters() {
        driver.findElement(By.cssSelector("[data-test-id='name'] input")).sendKeys("Ivan Petrov");
        driver.findElement(By.cssSelector("[data-test-id='phone'] input")).sendKeys(DataGenerator.generatePhone());
        driver.findElement(By.cssSelector("[data-test-id='agreement']")).click();
        driver.findElement(By.cssSelector("button.button")).click();

        boolean isError = driver.findElement(By.cssSelector("[data-test-id='name'] .input__sub")).isDisplayed();
        assertTrue(isError, "Ошибка валидации имени не появилась");
    }

    @Test
    void shouldRejectPhoneWithoutPlus() {
        driver.findElement(By.cssSelector("[data-test-id='name'] input")).sendKeys(DataGenerator.generateName());
        driver.findElement(By.cssSelector("[data-test-id='phone'] input")).sendKeys("89991234567");
        driver.findElement(By.cssSelector("[data-test-id='agreement']")).click();
        driver.findElement(By.cssSelector("button.button")).click();

        boolean isError = driver.findElement(By.cssSelector("[data-test-id='phone'] .input__sub")).isDisplayed();
        assertTrue(isError, "Ошибка валидации телефона не появилась");
    }

    @Test
    void shouldRejectFormWithoutAgreement() {
        UserInfo user = DataGenerator.generateUser();
        driver.findElement(By.cssSelector("[data-test-id='name'] input")).sendKeys(user.getName());
        driver.findElement(By.cssSelector("[data-test-id='phone'] input")).sendKeys(user.getPhone());
        // Галочку не ставим
        driver.findElement(By.cssSelector("button.button")).click();

        boolean isError = driver.findElement(By.cssSelector("[data-test-id='agreement'] .checkbox__text")).isDisplayed();
        assertTrue(isError, "Ошибка валидации чекбокса не появилась");
    }
}