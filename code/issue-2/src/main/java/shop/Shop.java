package shop;

import static java.util.concurrent.TimeUnit.MILLISECONDS;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

/**
 * A made-up shop, small enough to read in one sitting.
 *
 * POST /orders       accepts an order and returns 202 straight away
 * GET  /stock/{item} returns how many are available
 *
 * The stock is updated later, on another thread, the way a message consumer
 * would do it.
 */
public class Shop implements AutoCloseable {

  /** The bugs you can switch on with -Dshop.bug=... */
  public enum Bug { NONE, IGNORES_QUANTITY, DELIVERED_TWICE }

  private static final int PROCESSING_MS = 1200;

  private final ObjectMapper json = new ObjectMapper();
  private final Map<String, Integer> stock = new ConcurrentHashMap<>(Map.of("mug", 10));
  private final ScheduledExecutorService consumer = Executors.newSingleThreadScheduledExecutor();
  private final HttpServer server;
  private final Bug bug;

  public Shop(Bug bug) throws IOException {
    this.bug = bug;
    server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    server.createContext("/orders", this::placeOrder);
    server.createContext("/stock/", this::getStock);
    server.start();
  }

  public int port() {
    return server.getAddress().getPort();
  }

  private void placeOrder(HttpExchange http) throws IOException {
    var order = json.readTree(http.getRequestBody());
    String item = order.get("item").asText();
    int quantity = order.get("quantity").asInt();

    consumer.schedule(() -> reserve(item, quantity), PROCESSING_MS, MILLISECONDS);
    if (bug == Bug.DELIVERED_TWICE) {
      consumer.schedule(() -> reserve(item, quantity), 2 * PROCESSING_MS, MILLISECONDS);
    }
    send(http, 202, Map.of("orderId", UUID.randomUUID().toString()));
  }

  private void reserve(String item, int quantity) {
    int reserved = bug == Bug.IGNORES_QUANTITY ? 1 : quantity;
    stock.computeIfPresent(item, (name, available) -> available - reserved);
  }

  private void getStock(HttpExchange http) throws IOException {
    String item = http.getRequestURI().getPath().substring("/stock/".length());
    Integer available = stock.get(item);
    if (available == null) {
      send(http, 404, Map.of("error", "unknown item"));
    } else {
      send(http, 200, Map.of("item", item, "available", available));
    }
  }

  private void send(HttpExchange http, int status, Map<String, ?> body) throws IOException {
    byte[] bytes = json.writeValueAsBytes(body);
    http.getResponseHeaders().set("Content-Type", "application/json");
    http.sendResponseHeaders(status, bytes.length);
    http.getResponseBody().write(bytes);
    http.close();
  }

  @Override
  public void close() {
    consumer.shutdownNow();
    server.stop(0);
  }
}
