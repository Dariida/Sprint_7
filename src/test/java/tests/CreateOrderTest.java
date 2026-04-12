package tests;

import clients.OrderClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit5.AllureJunit5;
import io.restassured.response.Response;
import models.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import utils.TestDataGenerator;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.notNullValue;

@ExtendWith(AllureJunit5.class)
public class CreateOrderTest {
    private OrderClient orderClient;

    @BeforeEach
    public void setUp() {
        orderClient = new OrderClient();
    }

    private static Stream<Arguments> colorCombinations() {
        return Stream.of(
                Arguments.of(Collections.singletonList("BLACK"), "только BLACK"),
                Arguments.of(Collections.singletonList("GREY"), "только GREY"),
                Arguments.of(Arrays.asList("BLACK", "GREY"), "оба цвета"),
                Arguments.of(Collections.emptyList(), "без цвета")
        );
    }

    @ParameterizedTest(name = "Создание заказа с цветами: {1}")
    @MethodSource("colorCombinations")
    @DisplayName("Создание заказа с разными вариантами цвета")
    @Description("Проверка, что заказ создается при указании BLACK, GREY, обоих цветов и без цвета")
    public void testCreateOrderWithDifferentColors(List<String> colors, String description) {
        Order order = TestDataGenerator.randomOrderWithColors(colors);
        Response response = orderClient.createOrder(order);
        response.then().statusCode(201)
                .and().body("track", notNullValue());
    }
}