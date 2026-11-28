package ru.netology.page;

import com.codeborne.selenide.SelenideElement;
import ru.netology.domain.UserInfo;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Condition.*;

public class OrderPage {

    // Локаторы элементов формы
    private SelenideElement nameField = $("[data-test-id='name'] input");
    private SelenideElement phoneField = $("[data-test-id='phone'] input");
    private SelenideElement agreementCheckbox = $("[data-test-id='agreement']");
    private SelenideElement submitButton = $("button.button");

    // Локаторы для проверки сообщений об успехе и ошибках
    private SelenideElement successMessage = $("[data-test-id='order-success']");
    private SelenideElement nameError = $("[data-test-id='name'] .input__sub");
    private SelenideElement phoneError = $("[data-test-id='phone'] .input__sub");
    private SelenideElement agreementError = $("[data-test-id='agreement'] .checkbox__text");

    // 1. Метод для позитивного теста (заполняет всё и ставит галочку)
    public void fillForm(UserInfo user) {
        nameField.setValue(user.getName());
        phoneField.setValue(user.getPhone());
        agreementCheckbox.click();
    }

    // 2. Метод для негативного теста (заполняет поля, но НЕ ставит галочку)
    public void fillFormWithoutAgreement(UserInfo user) {
        nameField.setValue(user.getName());
        phoneField.setValue(user.getPhone());
        // Чекбокс согласия сознательно не трогаем
    }

    // 3. Метод для нажатия на кнопку отправки
    public void submit() {
        submitButton.click();
    }

    // 4. Проверка успешной отправки
    public void verifySuccess() {
        successMessage.shouldBe(visible);
    }

    // 5. Проверки текстов ошибок
    public void verifyNameError(String expectedText) {
        nameError.shouldBe(visible).shouldHave(text(expectedText));
    }

    public void verifyPhoneError(String expectedText) {
        phoneError.shouldBe(visible).shouldHave(text(expectedText));
    }

    public void verifyAgreementError(String expectedText) {
        agreementError.shouldBe(visible).shouldHave(text(expectedText));
    }
}