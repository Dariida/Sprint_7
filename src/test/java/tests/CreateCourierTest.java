package tests;
import clients.CourierClient;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit5.AllureJunit5;
import io.restassured.response.Response;
import models.Courier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import utils.TestDataGenerator;

import static org.hamcrest.Matchers.*;

@ExtendWith(AllureJunit5.class)
public class CreateCourierTest {
    private CourierClient courierClient;
    private Courier createdCourier;
    private Integer courierId;

    @BeforeEach
    public void setUp() {
        courierClient = new CourierClient();
    }

    @AfterEach
    @Step("Удаление созданного курьера")
    public void tearDown() {
        if (courierId != null) {
            courierClient.deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Курьера можно создать")
    @Description("Проверка успешного создания нового курьера")
    public void testCreateCourierSuccess() {
        Courier courier = TestDataGenerator.randomCourier();
        Response response = courierClient.createCourier(courier);
        response.then().statusCode(201)
                .and().body("ok", equalTo(true));

        // Логинимся, чтобы получить id для удаления
        Response loginResponse = courierClient.loginCourier(TestDataGenerator.credentialsFromCourier(courier));
        courierId = loginResponse.then().extract().path("id");
        createdCourier = courier;
    }

    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров")
    @Description("Проверка, что повторное создание курьера с теми же данными возвращает ошибку")
    public void testCannotCreateDuplicateCourier() {
        Courier courier = TestDataGenerator.randomCourier();
        courierClient.createCourier(courier).then().statusCode(201);
        Response duplicateResponse = courierClient.createCourier(courier);
        duplicateResponse.then().statusCode(409)
                .and().body("message", equalTo("Этот логин уже используется. Попробуйте другой."));

        // Получаем id для удаления
        Response loginResponse = courierClient.loginCourier(TestDataGenerator.credentialsFromCourier(courier));
        courierId = loginResponse.then().extract().path("id");
        createdCourier = courier;
    }

    @Test
    @DisplayName("Создание курьера без обязательного поля логин")
    @Description("Проверка, что запрос без поля login возвращает ошибку")
    public void testCreateCourierWithoutLogin() {
        Courier courier = new Courier(null, "pass123", "name");
        Response response = courierClient.createCourier(courier);
        response.then().statusCode(400)
                .and().body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание курьера без обязательного поля пароль")
    @Description("Проверка, что запрос без поля password возвращает ошибку")
    public void testCreateCourierWithoutPassword() {
        Courier courier = new Courier("login123", null, "name");
        Response response = courierClient.createCourier(courier);
        response.then().statusCode(400)
                .and().body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание курьера с уже существующим логином")
    @Description("Проверка, что при попытке создать курьера с логином, который уже существует, возвращается ошибка")
    public void testCreateCourierWithExistingLogin() {
        Courier courier = TestDataGenerator.randomCourier();
        courierClient.createCourier(courier).then().statusCode(201);

        Courier sameLoginCourier = new Courier(courier.getLogin(), "differentPass", "differentName");
        Response response = courierClient.createCourier(sameLoginCourier);
        response.then().statusCode(409)
                .and().body("message", equalTo("Этот логин уже используется. Попробуйте другой."));

        Response loginResponse = courierClient.loginCourier(TestDataGenerator.credentialsFromCourier(courier));
        courierId = loginResponse.then().extract().path("id");
        createdCourier = courier;
    }
}