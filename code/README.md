# The Failing Test: code examples

Runnable examples for [The Failing Test](https://burakguven.is-a.dev/#issues), short notes on test automation and what test results really tell you.

## Issue #2: Fixing a test that passes on broken code

A small shop API takes an order, answers `202 Accepted`, and updates the stock a moment later on another thread. Two tests check the same feature:

- [`BeforeReviewTest`](issue-2/src/test/java/shop/BeforeReviewTest.java) checks the status codes and that the fields exist.
- [`AfterReviewTest`](issue-2/src/test/java/shop/AfterReviewTest.java) checks that the stock drops by the quantity ordered.

The shop has two bugs you can switch on. You need Java 17 or later and Maven.

```
cd code/issue-2
mvn test
mvn test -Dshop.bug=IGNORES_QUANTITY
mvn test -Dshop.bug=DELIVERED_TWICE
```

| Shop | Before review | After review |
| --- | --- | --- |
| Works | passes | passes |
| `IGNORES_QUANTITY`: takes one item, whatever the quantity | passes, bug missed | fails, bug caught |
| `DELIVERED_TWICE`: processes the same order twice | passes, bug missed | passes, bug missed |

The last row is deliberate. The reviewed test stops as soon as it sees the right number, so it never sees the second drop. Try writing the test that does.

The shop and both tests are made up for the article.
