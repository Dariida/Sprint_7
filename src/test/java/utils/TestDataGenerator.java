package utils;
import models.Courier;
import models.CourierCredentials;
import models.Order;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class TestDataGenerator {
    private static final Random random = new Random();

    // Данные для курьера
    private static final List<String> FIRST_NAMES = Arrays.asList(
            "Алексей", "Мария", "Дмитрий", "Елена", "Иван", "Анна", "Сергей", "Ольга"
    );
    private static final List<String> LAST_NAMES = Arrays.asList(
            "Иванов", "Петрова", "Сидоров", "Кузнецова", "Смирнов", "Васильева"
    );
    private static final List<String> LOGIN_PREFIXES = Arrays.asList(
            "courier", "delivery", "rider", "driver", "scooter", "fast"
    );

    // Реалистичные данные для заказа
    private static final List<String> REAL_FIRST_NAMES = Arrays.asList(
            "Антон", "Виктория", "Максим", "Дарья", "Кирилл", "Полина", "Егор", "София"
    );
    private static final List<String> REAL_LAST_NAMES = Arrays.asList(
            "Козлов", "Морозова", "Новиков", "Волкова", "Зайцев", "Соколова"
    );
    private static final List<String> ADDRESSES = Arrays.asList(
            "ул. Ленина, д. 10", "пр. Мира, 25", "ул. Гагарина, 5", "Комсомольский пр., 18",
            "ул. Пушкина, 7", "Невский пр., 32", "ул. Садовая, 15"
    );
    private static final List<String> METRO_STATIONS = Arrays.asList(
            "Автово", "Площадь Восстания", "Технологический институт", "Невский проспект",
            "Горьковская", "Спортивная", "Чернышевская", "Гражданский проспект"
    );
    private static final List<String> PHONES = Arrays.asList(
            "+79111234567", "+79229876543", "+79331112233", "+79554443322"
    );
    private static final List<String> COMMENTS = Arrays.asList(
            "Позвонить за 5 минут", "Осторожно, собака", "Домофон не работает",
            "Код подъезда 123", "Вход со двора"
    );

    // Генерация случайного элемента из списка
    private static String randomFromList(List<String> list) {
        return list.get(random.nextInt(list.size()));
    }

    // Генерация логина: prefix + число (уникально)
    public static String randomLogin() {
        return randomFromList(LOGIN_PREFIXES) + "_" + System.currentTimeMillis() + random.nextInt(99);
    }

    public static String randomPassword() {
        return "Pass" + (1000 + random.nextInt(99)); // например, Pass1234
    }

    public static Courier randomCourier() {
        return new Courier(
                randomLogin(),
                randomPassword(),
                randomFromList(FIRST_NAMES) + " " + randomFromList(LAST_NAMES)
        );
    }

    public static CourierCredentials credentialsFromCourier(Courier courier) {
        return new CourierCredentials(courier.getLogin(), courier.getPassword());
    }

    // Реалистичный заказ
    public static Order randomOrderWithColors(List<String> colors) {
        return new Order(
                randomFromList(REAL_FIRST_NAMES),
                randomFromList(REAL_LAST_NAMES),
                randomFromList(ADDRESSES),
                randomFromList(METRO_STATIONS),
                randomFromList(PHONES),
                random.nextInt(10) + 1, // аренда от 1 до 10 дней
                "2025-12-31",
                randomFromList(COMMENTS),
                colors
        );
    }

    public static Order randomOrder() {
        return randomOrderWithColors(null);
    }
}