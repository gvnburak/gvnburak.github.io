package shop;

import static io.restassured.RestAssured.get;
import static io.restassured.RestAssured.given;
import static java.time.Duration.ofSeconds;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.is;

import io.restassured.http.ContentType;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** The reviewed version. It fails when the stock drops by the wrong amount. */
class AfterReviewTest extends ShopTest {

  @Test
  void orderReservesStock() {
    int before = available("mug");

    order("mug", 3);

    await("stock after ordering 3 mugs")
        .atMost(ofSeconds(6))
        .until(() -> available("mug"), is(before - 3));
  }

  private void order(String item, int quantity) {
    given()
        .contentType(ContentType.JSON)
        .body(Map.of("item", item, "quantity", quantity))
    .when()
        .post("/orders")
    .then()
        .statusCode(202);
  }

  private int available(String item) {
    return get("/stock/" + item)
        .then()
        .statusCode(200)
        .extract().path("available");
  }
}
