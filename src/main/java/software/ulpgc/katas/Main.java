package software.ulpgc.katas;

import software.ulpgc.katas.adapters.ConsoleUserDisplay;
import software.ulpgc.katas.adapters.JsonUserSummaryWriter;
import software.ulpgc.katas.adapters.RandomUserStore;
import software.ulpgc.katas.domain.UserSummarizer;
import software.ulpgc.katas.domain.model.User;
import software.ulpgc.katas.ports.ConnectionFailedException;
import software.ulpgc.katas.ports.HttpStatusException;
import software.ulpgc.katas.ports.InvalidResponseException;
import software.ulpgc.katas.ports.UserDisplay;
import software.ulpgc.katas.ports.UserStore;
import software.ulpgc.katas.ports.UserSummaryWriter;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.util.List;

public class Main {
    private static final String DEFAULT_URL = "https://randomuser.me/api?results=20";
    private static final String DEFAULT_OUTPUT = "users.json";

    public static void main(String[] args) {
        String url = args.length > 0 ? args[0] : DEFAULT_URL;
        Path output = Path.of(args.length > 1 ? args[1] : DEFAULT_OUTPUT);
        try {
            run(new RandomUserStore(URI.create(url)), new ConsoleUserDisplay(), new JsonUserSummaryWriter(output));
            System.out.println("Summary written to " + output);
        } catch (HttpStatusException | ConnectionFailedException | InvalidResponseException e) {
            System.err.println("Error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("Error: invalid URL " + url);
        } catch (IOException e) {
            System.err.println("Error: cannot write " + output + " (" + e.getMessage() + ")");
        }
    }

    static void run(UserStore userStore, UserDisplay userDisplay, UserSummaryWriter summaryWriter) throws IOException {
        List<User> users = userStore.load();
        users.forEach(userDisplay::show);
        summaryWriter.write(UserSummarizer.summarize(users));
    }
}
