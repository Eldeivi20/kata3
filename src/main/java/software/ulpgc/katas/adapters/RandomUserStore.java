package software.ulpgc.katas.adapters;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import software.ulpgc.katas.domain.model.User;
import software.ulpgc.katas.ports.ConnectionFailedException;
import software.ulpgc.katas.ports.HttpStatusException;
import software.ulpgc.katas.ports.InvalidResponseException;
import software.ulpgc.katas.ports.UserStore;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;


public class RandomUserStore implements UserStore {
    private static final String BASE_URL = "https://randomuser.me/api?results=";
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(10);
    private final URI uri;
    private final Duration timeout;

    public RandomUserStore(int size){
        this(URI.create(BASE_URL + size));
    }

    public RandomUserStore(URI uri){
        this(uri, DEFAULT_TIMEOUT);
    }

    public RandomUserStore(URI uri, Duration timeout){
        this.uri = uri;
        this.timeout = timeout;
    }

    @Override
    public List<User> load() {
        try {
            return loadFrom(createRequestFor(uri));
        } catch (HttpTimeoutException e){
            throw new ConnectionFailedException("Timeout: no response from " + uri + " after " + timeout.toMillis() + " ms", e);
        } catch (IOException e){
            throw new ConnectionFailedException("Connection failed: cannot reach " + uri, e);
        } catch (InterruptedException e){
            Thread.currentThread().interrupt();
            throw new ConnectionFailedException("Request to " + uri + " was interrupted", e);
        }
    }

    private List<User> loadFrom(HttpRequest request) throws IOException, InterruptedException{
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(timeout).build()){
            return loadFrom(bodyOf(client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))));
        }
    }

    private String bodyOf(HttpResponse<String> response) {
        if (response.statusCode() != 200) throw new HttpStatusException(response.statusCode(), uri);
        return response.body();
    }

    private List<User> loadFrom(String json){
        try {
            JsonObject object = new Gson().fromJson(json, JsonObject.class);
            if (object == null || !object.has("results"))
                throw new InvalidResponseException("Invalid JSON response: missing \"results\" array");
            return loadFrom(object.getAsJsonArray("results"));
        } catch (JsonParseException | ClassCastException | IllegalStateException | DateTimeParseException e){
            throw new InvalidResponseException("Invalid JSON response: " + e.getMessage(), e);
        }
    }

    private List<User> loadFrom(JsonArray array){
        return loadFrom(array.asList());
    }

    private List<User> loadFrom(List<JsonElement> list){
        return list.stream().map(this::toUser).toList();
    }

    private User toUser(JsonElement element) {
        return toUser(new Gson().fromJson(element, UserDto.class));
    }

    private User toUser(UserDto dto){
        if (dto.name == null || dto.dob == null || dto.dob.date == null)
            throw new InvalidResponseException("Invalid JSON response: user without name or date of birth");
        return new User(
                dto.name.first + " " + dto.name.last,
                Instant.parse(dto.dob.date)
        );
    }

    private HttpRequest createRequestFor(URI uri) {
        return HttpRequest.newBuilder(uri).timeout(timeout).GET().build();
    }
}
