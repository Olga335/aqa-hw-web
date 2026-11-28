package ru.netology.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.netology.domain.DataGenerator;
import ru.netology.domain.UserInfo;
import ru.netology.page.OrderPage;

import static com.codeborne.selenide.Selenide.open;

public class OrderCardTest {

    private OrderPage orderPage;

    @BeforeEach
    void setUp() {
        open("http://localhost:9999");
        orderPage = new OrderPage();
    }

    @Test
    void shouldSubmitSuccessfullyWithValidData() {
        UserInfo user = DataGenerator.generateUser();
        orderPage.fillForm(user);
        orderPage.submit();
        orderPage.verifySuccess();
    }

    @Test
    void shouldRejectNameWithLatinLetters() {
        orderPage.fillForm(new UserInfo("Ivan Petrov", DataGenerator.generatePhone()));
        orderPage.submit();
        orderPage.verifyNameError();
    }

    @Test
    void shouldRejectPhoneWithoutPlus() {
        orderPage.fillForm(new UserInfo(DataGenerator.generateName(), "89991234567"));
        orderPage.submit();
        orderPage.verifyPhoneError();
    }

    @Test
    void shouldRejectFormWithoutAgreement() {
        UserInfo user = DataGenerator.generateUser();
        orderPage.fillFormWithoutAgreement(user);
        orderPage.submit();
        orderPage.verifyAgreementError();
    }
}