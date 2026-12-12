package io.github.alekseyshibayev;

import io.github.alekseyshibayev.infrastructure.entityfinder.EntityFinderAutoConfiguration;
import io.github.alekseyshibayev.infrastructure.transactioncache.TransactionCacheAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication(exclude = {EntityFinderAutoConfiguration.class, TransactionCacheAutoConfiguration.class})
public class SpringBootApplicationConfig {

    public static void main(String[] args) {
        SpringApplication.run(SpringBootApplicationConfig.class, args);
    }

}
