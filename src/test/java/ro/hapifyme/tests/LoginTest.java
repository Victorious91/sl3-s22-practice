package ro.hapifyme.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.http.ContentType;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Testele de login din Curs 22 (Capitolul 1.3).
 * Credentialele vin din variabilele de mediu HAPIFY_USER / HAPIFY_PASS:
 * - local: IntelliJ (Environment variables) sau PowerShell
 * - Jenkins: credentialul 'hapify-creds' + withCredentials
 * - GitHub Actions: Secrets (secrets.HAPIFY_USER / secrets.HAPIFY_PASS)
 */
public class LoginTest extends BaseTest {

    @Test(description = "Login reusit cu credentialele de test")
    @Severity(SeverityLevel.BLOCKER)
    @Description("POST /auth/login cu user corect: se asteapta 200 si un token JWT in data.token.")
    public void testLogin() {
        // Credentialele vin din variabile de mediu - nu le scriem niciodata in cod!
        String username = System.getenv("HAPIFY_USER");
        String password = System.getenv("HAPIFY_PASS");
        // In GitHub Actions, un secret lipsa devine string gol (nu null) - verificam ambele cazuri
        Assert.assertTrue(username != null && !username.isBlank(), "Lipseste variabila de mediu HAPIFY_USER!");
        Assert.assertTrue(password != null && !password.isBlank(), "Lipseste variabila de mediu HAPIFY_PASS!");

        String payload = String.format("{\"log_email\": \"%s\", \"log_password\": \"%s\"}", username, password);
        logger.info("Login pentru user: " + username); // Parola NU se logheaza!

        given()
            .baseUri(BASE_URL)
            .contentType(ContentType.JSON)
            .body(payload)
        .when()
            .post("/auth/login")
        .then()
            .statusCode(200)
            .body("data.token", notNullValue());

        logger.info("Login reusit. Token primit.");
    }

    @Test(description = "Login respins cu parola gresita")
    @Severity(SeverityLevel.NORMAL)
    @Description("POST /auth/login cu date invalide: se asteapta 401 si mesajul 'Invalid credentials'.")
    public void testLoginWithWrongPassword() {
        String payload = "{\"log_email\": \"nu.exista@example.com\", \"log_password\": \"parola-gresita\"}";

        given()
            .baseUri(BASE_URL)
            .contentType(ContentType.JSON)
            .body(payload)
        .when()
            .post("/auth/login")
        .then()
            .statusCode(401)
            .body("success", equalTo(false))
            .body("message", equalTo("Invalid credentials"));

        logger.info("Login respins corect (401).");
    }
}
