package ru.jdevflow.patterns.toutbox;

import org.springframework.transaction.annotation.Transactional;

public interface OutboxRestore {

    void execute();
}
