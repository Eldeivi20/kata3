package software.ulpgc.katas.adapters;

import com.google.gson.GsonBuilder;
import software.ulpgc.katas.domain.model.UserSummary;
import software.ulpgc.katas.ports.UserSummaryWriter;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class JsonUserSummaryWriter implements UserSummaryWriter {
    private final Path file;

    public JsonUserSummaryWriter(Path file) {
        this.file = file;
    }

    @Override
    public void write(UserSummary summary) throws IOException {
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            new GsonBuilder().setPrettyPrinting().create().toJson(summary, writer);
        }
    }
}
