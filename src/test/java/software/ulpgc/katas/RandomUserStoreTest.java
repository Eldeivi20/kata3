package software.ulpgc.katas;

import org.junit.jupiter.api.Test;
import software.ulpgc.katas.adapters.RandomUserStore;
import software.ulpgc.katas.domain.model.User;
import software.ulpgc.katas.ports.ConnectionFailedException;
import software.ulpgc.katas.ports.HttpStatusException;
import software.ulpgc.katas.ports.InvalidResponseException;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RandomUserStoreTest {
    private static String sample() throws IOException {
        return Files.readString(Path.of("samples/randomuser-response.json"));
    }

    @Test
    void known_response_is_converted_to_users() throws IOException {
        try (LocalServer server = LocalServer.responding(200, sample())) {
            List<User> users = new RandomUserStore(server.uri()).load();
            assertEquals(3, users.size());
            assertEquals(new User("Lucía Núñez", Instant.parse("1990-05-03T10:15:00Z")), users.getFirst());
        }
    }

    @Test
    void empty_results_give_no_users() throws IOException {
        try (LocalServer server = LocalServer.responding(200, "{\"results\": []}")) {
            assertTrue(new RandomUserStore(server.uri()).load().isEmpty());
        }
    }

    @Test
    void http_error_is_reported_before_reading_the_body() throws IOException {
        try (LocalServer server = LocalServer.responding(503, "{\"error\": \"busy\"}")) {
            HttpStatusException e = assertThrows(HttpStatusException.class, () -> new RandomUserStore(server.uri()).load());
            assertEquals(503, e.statusCode());
            assertEquals("HTTP error 503 from " + server.uri(), e.getMessage());
        }
    }

    @Test
    void body_that_is_not_json_is_reported() throws IOException {
        try (LocalServer server = LocalServer.responding(200, "<html>not json</html>")) {
            InvalidResponseException e = assertThrows(InvalidResponseException.class, () -> new RandomUserStore(server.uri()).load());
            assertTrue(e.getMessage().startsWith("Invalid JSON response"));
        }
    }

    @Test
    void json_without_results_is_reported() throws IOException {
        try (LocalServer server = LocalServer.responding(200, "{\"error\": \"Uh oh, something has gone wrong.\"}")) {
            InvalidResponseException e = assertThrows(InvalidResponseException.class, () -> new RandomUserStore(server.uri()).load());
            assertEquals("Invalid JSON response: missing \"results\" array", e.getMessage());
        }
    }

    @Test
    void user_without_date_of_birth_is_reported() throws IOException {
        try (LocalServer server = LocalServer.responding(200, "{\"results\": [{\"name\": {\"first\": \"Ana\", \"last\": \"Ruiz\"}}]}")) {
            assertThrows(InvalidResponseException.class, () -> new RandomUserStore(server.uri()).load());
        }
    }

    @Test
    void server_that_does_not_answer_in_time_is_a_timeout() throws IOException {
        try (LocalServer server = LocalServer.respondingAfter(Duration.ofSeconds(3), sample())) {
            ConnectionFailedException e = assertThrows(ConnectionFailedException.class,
                    () -> new RandomUserStore(server.uri(), Duration.ofMillis(300)).load());
            assertTrue(e.getMessage().startsWith("Timeout"));
        }
    }

    @Test
    void server_that_is_not_running_is_a_connection_failure() throws IOException {
        URI uri;
        try (LocalServer server = LocalServer.responding(200, "{}")) {
            uri = server.uri();
        }
        ConnectionFailedException e = assertThrows(ConnectionFailedException.class, () -> new RandomUserStore(uri).load());
        assertEquals("Connection failed: cannot reach " + uri, e.getMessage());
    }
}
