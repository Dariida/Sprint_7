package clients;

import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class CourierClient {
    private static final String BASE_URI = "https://qa-scooter.praktikum-services.ru";
    private static final String COURIER_PATH = "/api/v1/courier";
    private static final String LOGIN_PATH = "/api/v1/courier/login";

    @Step("Создание курьера: {courier}")
    public Response createCourier(Object courier) {
        return given()
                .log().all()
                .contentType(ContentType.JSON)
                .baseUri(BASE_URI)
                .body(courier)
                .when()
                .post(COURIER_PATH);
    }

    @Step("Логин курьера: {credentials}")
    public Response loginCourier(Object credentials) {
        return given()
                .log().all()
                .contentType(ContentType.JSON)
                .baseUri(BASE_URI)
                .body(credentials)
                .when()
                .post(LOGIN_PATH);
    }

    @Step("Удаление курьера с id = {courierId}")
    public Response deleteCourier(int courierId) {
        return given()
                .log().all()
                .baseUri(BASE_URI)
                .when()
                .delete(COURIER_PATH + "/" + courierId);
    }
}
