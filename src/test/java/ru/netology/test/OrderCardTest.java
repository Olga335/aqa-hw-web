package ru.netology.test;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import ru.netology.domain.DataGenerator;
import ru.netology.domain.UserInfo;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OrderCardTest {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless"); // запуск без графического интерфейса для CI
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

        // ЯВНОЕ ОЖИДАНИЕ: ждем до 10 секунд, пока элемент не появится
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement successMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test-id='order-success']")));

        assertTrue(successMessage.isDisplayed(), "Сообщение об успехе не появилось");

        assertEquals("Ваша заявка успешно отправлена! Наш менеджер свяжется с вами в ближайшее время.",
                successMessage.getText().trim(), "Неверный текст успешной отправки");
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

        WebElement nameError = driver.findElement(By.cssSelector("[data-test-id='name'].input_invalid .input__sub"));

        assertTrue(nameError.getText().contains("указаные неверно"),
                "Фактический текст ошибки: " + nameError.getText());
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

        assertTrue(phoneError.getText().contains("Телефон указан неверно"),
                "Фактический текст ошибки: " + phoneError.getText());
    }

    // 3. Без согласия (галочка не нажата)
    @Test
    void shouldRejectFormWithoutAgreement() {
        UserInfo user = DataGenerator.generateUser();

        driver.findElement(By.cssSelector("[data-test-id='name'] input")).sendKeys(user.getName());
        driver.findElement(By.cssSelector("[data-test-id='phone'] input")).sendKeys(user.getPhone());
        driver.findElement(By.cssSelector("button.button")).click();

        WebElement agreementBlock = driver.findElement(By.cssSelector("[data-test-id='agreement']"));
        String classAttribute = agreementBlock.getAttribute("class");

        assertTrue(classAttribute.contains("input_invalid"),
                "Блок согласия не подсветился красным. Текущие классы: " + classAttribute);
    }

    // 4. Пустое имя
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

    // 5. Пустой телефон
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