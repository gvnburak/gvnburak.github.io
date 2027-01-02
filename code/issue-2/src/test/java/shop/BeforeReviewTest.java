package shop;

import static io.restassured.RestAssured.get;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

import io.restassured.http.ContentType;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** The weak version. It passes with every bug in Shop.Bug. */
class BeforeReviewTest extends ShopTest {

  @Test
  void orderReservesStock() throws Exception {
    given()
        .contentType(ContentType.JSON)
        .body(Map.of("item", "mug", "quantity", 3))
    .when()
        .post("/orders")
    .then()
        .statusCode(202)
        .body("orderId", notNullValue());

    // Wait for the order to be processed
    Thread.sleep(3000);

    get("/stock/mug")
    .then()
        .statusCode(200)
        .body("available", notNullValue());
  }
}
