package software.ulpgc.katas;

import org.junit.jupiter.api.Test;
import software.ulpgc.katas.domain.UserSummarizer;
import software.ulpgc.katas.domain.model.User;
import software.ulpgc.katas.domain.model.UserSummary;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserSummarizerTest {
    @Test
    void names_are_sorted_and_counted() {
        List<User> users = List.of(
                new User("Brad Gibson", Instant.parse("1993-07-20T09:44:18Z")),
                new User("Anna Schmidt", Instant.parse("1978-11-02T22:01:12Z")));
        assertEquals(new UserSummary(List.of("Anna Schmidt", "Brad Gibson"), 2), UserSummarizer.summarize(users));
    }

    @Test
    void no_users_give_empty_summary() {
        assertEquals(new UserSummary(List.of(), 0), UserSummarizer.summarize(List.of()));
    }
}
