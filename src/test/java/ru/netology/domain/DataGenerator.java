package ru.netology.domain;

import com.github.javafaker.Faker;

import java.util.Locale;

public class DataGenerator {
    private DataGenerator() {}  // утилитный класс, конструктор private

    private static final Faker faker = new Faker(new Locale("ru"));

    public static String generateName() {
        // Faker может выдать не русские буквы, поэтому принудительно генерируем кириллицу
        String name = faker.name().firstName() + " " + faker.name().lastName();
        // Заменяем недопустимые символы (латиницу, цифры) на кириллицу
        return name.replaceAll("[^А-Яа-яЁё\\- ]", "И");
    }

    public static String generatePhone() {
        // Генерируем 11 цифр, первая — +
        return "+" + faker.number().digits(11);
    }

    public static UserInfo generateUser() {
        return new UserInfo(generateName(), generatePhone());
    }
}