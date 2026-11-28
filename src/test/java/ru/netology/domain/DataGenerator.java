package ru.netology.domain;

import com.github.javafaker.Faker;
import java.util.Locale;

public class DataGenerator {
    private DataGenerator() {}

    private static final Faker faker = new Faker(new Locale("ru"));

    public static String generateName() {
        // Faker сам сгенерирует нормальное русское имя (Имя Фамилия)
        return faker.name().firstName() + " " + faker.name().lastName();
    }

    public static String generatePhone() {
        // Генерируем 11 цифр, первая — +
        return "+" + faker.number().digits(11);
    }

    public static UserInfo generateUser() {
        return new UserInfo(generateName(), generatePhone());
    }
}