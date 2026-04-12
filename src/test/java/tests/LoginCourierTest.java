package tests;

import clients.CourierClient;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit5.AllureJunit5;
import io.restassured.response.Response;
import models.Courier;
import models.CourierCredentials;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import utils.TestDataGenerator;

import static org.hamcrest.Matchers.*;

@ExtendWith(AllureJunit5.class)
public class LoginCourierTest {
    private CourierClient courierClient;
    private Courier testCourier;
    private Integer courierId;

    @BeforeEach
    public void setUp() {
        courierClient = new CourierClient();
        testCourier = TestDataGenerator.randomCourier();
        courierClient.createCourier(testCourier).then().statusCode(201);
        // Получаем id курьера для удаления после тестов
        Response loginResp = courierClient.loginCourier(TestDataGenerator.credentialsFromCourier(testCourier));
        courierId = loginResp.then().extract().path("id");
    }

    @Test
    @DisplayName("Успешная авторизация курьера")
    @Description("Проверка, что курьер может авторизоваться с правильными логином и паролем")
    public void testLoginSuccess() {
        CourierCredentials creds = TestDataGenerator.credentialsFromCourier(testCourier);
        Response response = courierClient.loginCourier(creds);
        response.then().statusCode(200)
                .and().body("id", notNullValue());
    }

    @Test
    @DisplayName("Авторизация с неверным логином")
    @Description("Проверка, что при неверном логине возвращается ошибка")
    public void testLoginWrongLogin() {
        CourierCredentials wrongCreds = new CourierCredentials("wrongLogin", testCourier.getPassword());
        Response response = courierClient.loginCourier(wrongCreds);
        response.then().statusCode(404)
                .and().body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Авторизация с неверным паролем")
    @Description("Проверка, что при неверном пароле возвращается ошибка")
    public void testLoginWrongPassword() {
        CourierCredentials wrongCreds = new CourierCredentials(testCourier.getLogin(), "wrongPass");
        Response response = courierClient.loginCourier(wrongCreds);
        response.then().statusCode(404)
                .and().body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Авторизация без поля логин")
    @Description("Проверка, что запрос без login возвращает ошибку")
    public void testLoginMissingLogin() {
        CourierCredentials creds = new CourierCredentials(null, testCourier.getPassword());
        Response response = courierClient.loginCourier(creds);
        response.then().statusCode(400)
                .and().body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Сервер возвращает 504 вместо 400 при отсутствии пароля — баг API")
    @Description("Проверка, что запрос без password возвращает ошибку")
    public void testLoginMissingPassword() {
        CourierCredentials creds = new CourierCredentials(testCourier.getLogin(), null);
        Response response = courierClient.loginCourier(creds);
        response.then().statusCode(400)
                .and().body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Авторизация несуществующего пользователя")
    @Description("Проверка, что при авторизации несуществующего пользователя возвращается ошибка")
    public void testLoginNonExistentUser() {
        CourierCredentials creds = new CourierCredentials("nouser", "nopass");
        Response response = courierClient.loginCourier(creds);
        response.then().statusCode(404)
                .and().body("message", equalTo("Учетная запись не найдена"));
    }

    @AfterEach
    @Step("Удаление курьера")
    public void tearDown() {
        if (courierId != null) {
            courierClient.deleteCourier(courierId);
        }
    }
}
