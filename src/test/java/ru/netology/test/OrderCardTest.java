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

    // ---------- ПОЗИТИВНЫЙ ТЕСТ ----------
    @Test
    void shouldSubmitSuccessfullyWithValidData() {
        UserInfo user = DataGenerator.generateUser();
        orderPage.fillForm(user);
        orderPage.submit();
        orderPage.verifySuccess();
    }

    // ---------- НЕГАТИВНЫЕ ТЕСТЫ ----------

    @Test
    void shouldRejectNameWithLatinLetters() {
        // Передаем имя на латинице
        orderPage.fillForm(new UserInfo("Ivan Petrov", DataGenerator.generatePhone()));
        orderPage.submit();
        // Текст ошибки, который обычно выдает приложение при латинице
        orderPage.verifyNameError("Имя и фамилия должны содержать только русские буквы, дефис и пробел");
    }

    @Test
    void shouldRejectPhoneWithoutPlus() {
        // Передаем телефон без плюса в начале
        orderPage.fillForm(new UserInfo(DataGenerator.generateName(), "89991234567"));
        orderPage.submit();
        // Текст ошибки для неверного формата телефона
        orderPage.verifyPhoneError("Телефон должен содержать 11 цифр и начинаться с +");
    }

    @Test
    void shouldRejectFormWithoutAgreement() {
        UserInfo user = DataGenerator.generateUser();
        // Заполняем форму, но НЕ ставим галочку
        orderPage.fillFormWithoutAgreement(user);
        orderPage.submit();
        // Текст ошибки, если не нажата галочка
        orderPage.verifyAgreementError("Необходимо подтвердить согласие на обработку персональных данных");
    }
}