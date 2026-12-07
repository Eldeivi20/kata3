package software.ulpgc.katas.ports;

import software.ulpgc.katas.domain.model.UserSummary;

import java.io.IOException;

public interface UserSummaryWriter {
    void write(UserSummary summary) throws IOException;
}
