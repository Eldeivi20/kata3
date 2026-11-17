package software.ulpgc.katas;

import software.ulpgc.katas.adapters.ConsoleUserDisplay;
import software.ulpgc.katas.adapters.RandomUserStore;
import software.ulpgc.katas.domain.model.User;
import software.ulpgc.katas.ports.UserDisplay;
import software.ulpgc.katas.ports.UserStore;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        UserStore userStore = new RandomUserStore(20);
        UserDisplay userDisplay = new ConsoleUserDisplay();
        List<User> users = userStore.load();
        users.forEach(userDisplay::show);
    }
}
