package ma.emsi.lab30;

import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;

class HelloControllerTest {
    private final HelloController controller = new HelloController();

    @Test void homeReturnsApplicationStatus() {
        Map<String, String> response = controller.home();
        assertEquals("MLIAEdu Jenkins CI/CD Lab 30", response.get("application"));
        assertEquals("UP", response.get("status"));
    }

    @Test void healthEndpointReturnsUp() {
        assertEquals(Map.of("status", "UP"), controller.health());
    }
}
