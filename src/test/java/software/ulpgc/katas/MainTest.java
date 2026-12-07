package software.ulpgc.katas;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.katas.adapters.JsonUserSummaryWriter;
import software.ulpgc.katas.adapters.RandomUserStore;
import software.ulpgc.katas.domain.model.User;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MainTest {
    @Test
    void known_response_produces_the_expected_json_file(@TempDir Path dir) throws IOException {
        Path output = dir.resolve("users.json");
        List<User> shown = new ArrayList<>();
        try (LocalServer server = LocalServer.responding(200, Files.readString(Path.of("samples/randomuser-response.json")))) {
            Main.run(new RandomUserStore(server.uri()), shown::add, new JsonUserSummaryWriter(output));
        }
        assertEquals(3, shown.size());
        assertEquals(
                JsonParser.parseString(Files.readString(Path.of("samples/expected-users.json"), StandardCharsets.UTF_8)),
                JsonParser.parseString(Files.readString(output, StandardCharsets.UTF_8)));
    }
}
