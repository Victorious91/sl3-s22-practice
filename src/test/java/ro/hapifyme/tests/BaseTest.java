package ro.hapifyme.tests;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.BeforeMethod;

import java.lang.reflect.Method;

/**
 * Clasa de baza pentru toate testele:
 * - Logger Log4j2 pentru clasa curenta
 * - URL-ul de baza al API-ului hapifyMe
 */
public class BaseTest {

    /** URL-ul de baza al API-ului hapifyMe (v1). */
    protected static final String BASE_URL = "https://apps.qualiadept.eu/hapifyme/api/v1";

    // Initializam Logger-ul pentru clasa curenta
    protected final Logger logger = LogManager.getLogger(getClass());

    @BeforeMethod(alwaysRun = true)
    public void setup(Method method) {
        logger.info("========================================");
        logger.info("Incepere Test: " + method.getName());
        logger.info("Base URL: " + BASE_URL);
        logger.info("========================================");
    }
}
