package ru.netology.test;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import ru.netology.domain.DataGenerator;
import ru.netology.domain.UserInfo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OrderCardTest {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless"); // обязательно для GitHub Actions
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        driver = new ChromeDriver(options);
        driver.get("http://localhost:9999");
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    // ---------- ПОЗИТИВНЫЙ ТЕСТ ----------
    @Test
    void shouldSubmitSuccessfullyWithValidData() {
        UserInfo user = DataGenerator.generateUser();

        driver.findElement(By.cssSelector("[data-test-id='name'] input")).sendKeys(user.getName());
        driver.findElement(By.cssSelector("[data-test-id='phone'] input")).sendKeys(user.getPhone());
        driver.findElement(By.cssSelector("[data-test-id='agreement']")).click();
        driver.findElement(By.cssSelector("button.button")).click();

        WebElement successMessage = driver.findElement(By.cssSelector("[data-test-id='order-success']"));
        assertTrue(successMessage.isDisplayed(), "Сообщение об успехе не появилось");
        // Примечание: текст сообщения об успехе обычно "Ваша заявка успешно отправлена!"
        assertTrue(successMessage.getText().contains("Ваша заявка успешно отправлена!"),
                "Неверный текст успешной отправки");
    }

    // ---------- НЕГАТИВНЫЕ ТЕСТЫ ----------

    // 1. Латиница в имени
    @Test
    void shouldRejectNameWithLatinLetters() {
        UserInfo user = new UserInfo("Ivan Petrov", DataGenerator.generatePhone());

        driver.findElement(By.cssSelector("[data-test-id='name'] input")).sendKeys(user.getName());
        driver.findElement(By.cssSelector("[data-test-id='phone'] input")).sendKeys(user.getPhone());
        driver.findElement(By.cssSelector("[data-test-id='agreement']")).click();
        driver.findElement(By.cssSelector("button.button")).click();

        // Ищем ошибку с учетом класса input_invalid
        WebElement nameError = driver.findElement(By.cssSelector("[data-test-id='name'].input_invalid .input__sub"));
        assertEquals("Имя и фамилия должны содержать только русские буквы, дефис и пробел",
                nameError.getText().trim());
    }

    // 2. Телефон без плюса
    @Test
    void shouldRejectPhoneWithoutPlus() {
        UserInfo user = new UserInfo(DataGenerator.generateName(), "89991234567");

        driver.findElement(By.cssSelector("[data-test-id='name'] input")).sendKeys(user.getName());
        driver.findElement(By.cssSelector("[data-test-id='phone'] input")).sendKeys(user.getPhone());
        driver.findElement(By.cssSelector("[data-test-id='agreement']")).click();
        driver.findElement(By.cssSelector("button.button")).click();

        WebElement phoneError = driver.findElement(By.cssSelector("[data-test-id='phone'].input_invalid .input__sub"));
        assertEquals("Телефон должен содержать 11 цифр и начинаться с +",
                phoneError.getText().trim());
    }

    // 3. Без согласия (галочка не нажата)
    @Test
    void shouldRejectFormWithoutAgreement() {
        UserInfo user = DataGenerator.generateUser();

        driver.findElement(By.cssSelector("[data-test-id='name'] input")).sendKeys(user.getName());
        driver.findElement(By.cssSelector("[data-test-id='phone'] input")).sendKeys(user.getPhone());
        // Чекбокс не кликаем
        driver.findElement(By.cssSelector("button.button")).click();

        // У чекбокса обычно класс ошибки висит на обертке, а input_invalid применяется к самой обертке
        WebElement agreementError = driver.findElement(By.cssSelector("[data-test-id='agreement'].input_invalid .checkbox__text"));
        assertEquals("Необходимо подтвердить согласие на обработку персональных данных",
                agreementError.getText().trim());
    }

    // 4. НОВЫЙ ТЕСТ: Пустое имя (телефон валидный)
    @Test
    void shouldRejectEmptyName() {
        UserInfo user = new UserInfo("", DataGenerator.generatePhone());

        driver.findElement(By.cssSelector("[data-test-id='name'] input")).sendKeys(user.getName());
        driver.findElement(By.cssSelector("[data-test-id='phone'] input")).sendKeys(user.getPhone());
        driver.findElement(By.cssSelector("[data-test-id='agreement']")).click();
        driver.findElement(By.cssSelector("button.button")).click();

        WebElement nameError = driver.findElement(By.cssSelector("[data-test-id='name'].input_invalid .input__sub"));
        assertEquals("Поле обязательно для заполнения", nameError.getText().trim());
    }

    // 5. НОВЫЙ ТЕСТ: Пустой телефон (имя валидное)
    @Test
    void shouldRejectEmptyPhone() {
        UserInfo user = new UserInfo(DataGenerator.generateName(), "");

        driver.findElement(By.cssSelector("[data-test-id='name'] input")).sendKeys(user.getName());
        driver.findElement(By.cssSelector("[data-test-id='phone'] input")).sendKeys(user.getPhone());
        driver.findElement(By.cssSelector("[data-test-id='agreement']")).click();
        driver.findElement(By.cssSelector("button.button")).click();

        WebElement phoneError = driver.findElement(By.cssSelector("[data-test-id='phone'].input_invalid .input__sub"));
        assertEquals("Поле обязательно для заполнения", phoneError.getText().trim());
    }
}