package ro.hapifyme.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

/**
 * Test fara credentiale: trece si in CI chiar daca secretele nu sunt (inca) configurate.
 */
public class HealthCheckTest extends BaseTest {

    @Test(description = "API-ul hapifyMe raspunde si este sanatos")
    @Severity(SeverityLevel.CRITICAL)
    @Description("GET /health trebuie sa intoarca 200 si data.status = healthy.")
    public void testApiIsHealthy() {
        given()
            .baseUri(BASE_URL)
            .log().ifValidationFails()
        .when()
            .get("/health")
        .then()
            .statusCode(200)
            .body("success", equalTo(true))
            .body("data.status", equalTo("healthy"));

        logger.info("Health check reusit.");
    }
}
