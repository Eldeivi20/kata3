package software.ulpgc.katas.ports;

import java.net.URI;

public class HttpStatusException extends RuntimeException {
    private final int statusCode;

    public HttpStatusException(int statusCode, URI uri) {
        super("HTTP error " + statusCode + " from " + uri);
        this.statusCode = statusCode;
    }

    public int statusCode() {
        return statusCode;
    }
}
