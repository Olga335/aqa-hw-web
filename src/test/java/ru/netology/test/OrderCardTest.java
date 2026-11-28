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
        open("http://localhost:9999");  // адрес и порт уточняются по app-order.jar
        orderPage = new OrderPage();
    }

    @Test
    void shouldSubmitSuccessfullyWithValidData() {
        UserInfo user = DataGenerator.generateUser();
        orderPage.fillForm(user);
        orderPage.submit();
        orderPage.verifySuccess();
    }
}