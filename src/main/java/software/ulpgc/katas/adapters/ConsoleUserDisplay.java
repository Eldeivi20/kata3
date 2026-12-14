package software.ulpgc.katas.adapters;

import software.ulpgc.katas.domain.model.User;
import software.ulpgc.katas.ports.UserDisplay;

import java.time.LocalDate;
import java.time.ZoneOffset;

public class ConsoleUserDisplay implements UserDisplay {
    @Override
    public void show(User user) {
        System.out.println(user.name() + " (born " + birthdayOf(user) + ")");
    }

    private LocalDate birthdayOf(User user) {
        return user.birthday().atZone(ZoneOffset.UTC).toLocalDate();
    }
}
