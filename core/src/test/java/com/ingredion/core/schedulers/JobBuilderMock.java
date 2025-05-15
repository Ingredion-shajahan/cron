package com.ingredion.core.schedulers;

import java.util.Map;

public interface JobBuilderMock {
    JobBuilderMock properties(Map<String, Object> props);
    JobBuilderMock schedule();
    JobBuilderMock cron(String cronExpr);
    void add();
}
