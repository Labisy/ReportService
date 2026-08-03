package ru.stepchenkov._util.config;

import org.jooq.impl.DefaultExecuteListenerProvider;
import org.springframework.boot.autoconfigure.jooq.DefaultConfigurationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.stepchenkov._util.listener.SqlLoggingListener;

@Configuration
public class JooqConfig {

    @Bean
    public DefaultConfigurationCustomizer jooqCustomizer() {
        return configuration -> {
            configuration.settings().withExecuteLogging(false);
            configuration.set(new DefaultExecuteListenerProvider(new SqlLoggingListener()));
        };
    }
}
