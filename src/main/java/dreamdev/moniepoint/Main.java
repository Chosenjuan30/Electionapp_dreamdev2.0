package dreamdev.moniepoint;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Dreamdev Moniepoint Election System.
 *
 * <p>Spring Boot auto-configures the embedded Tomcat server, component scanning,
 * and Jackson JSON serialisation. The server starts on port 8080 by default.</p>
 *
 * <p>Architecture:
 * <pre>
 *   HTTP Request → @RestController → @Service → @Repository → Model
 * </pre>
 * </p>
 */
@SpringBootApplication
public class Main {

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }
}
