package shop;

import io.restassured.RestAssured;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

/** Starts a fresh shop for every test, with the bug chosen by -Dshop.bug. */
abstract class ShopTest {

  private Shop shop;

  @BeforeEach
  void startShop() throws Exception {
    shop = new Shop(Shop.Bug.valueOf(System.getProperty("shop.bug", "NONE")));
    RestAssured.baseURI = "http://localhost";
    RestAssured.port = shop.port();
  }

  @AfterEach
  void stopShop() {
    shop.close();
  }
}
