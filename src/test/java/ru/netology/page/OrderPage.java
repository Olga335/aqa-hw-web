package ru.netology.page;

import com.codeborne.selenide.SelenideElement;
import ru.netology.domain.UserInfo;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Condition.*;

public class OrderPage {

    private SelenideElement nameField = $("[data-test-id='name'] input");
    private SelenideElement phoneField = $("[data-test-id='phone'] input");
    private SelenideElement agreementCheckbox = $("[data-test-id='agreement']");
    private SelenideElement submitButton = $("button.button");
    private SelenideElement successMessage = $("[data-test-id='order-success']");
    private SelenideElement nameError = $("[data-test-id='name'] .input__sub");
    private SelenideElement phoneError = $("[data-test-id='phone'] .input__sub");
    private SelenideElement agreementError = $("[data-test-id='agreement'] .input__sub");

    public void fillForm(UserInfo user) {
        nameField.setValue(user.getName());
        phoneField.setValue(user.getPhone());
        agreementCheckbox.click();
    }

    public void submit() {
        submitButton.click();
    }

    public void verifySuccess() {
        successMessage.shouldBe(visible);
    }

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