package software.ulpgc.katas.domain;

import software.ulpgc.katas.domain.model.User;
import software.ulpgc.katas.domain.model.UserSummary;

import java.util.List;

public class UserSummarizer {
    public static UserSummary summarize(List<User> users) {
        List<String> names = users.stream().map(User::name).sorted().toList();
        return new UserSummary(names, names.size());
    }
}
