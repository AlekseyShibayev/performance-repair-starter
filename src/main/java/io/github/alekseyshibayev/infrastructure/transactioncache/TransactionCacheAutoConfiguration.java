package io.github.alekseyshibayev.infrastructure.transactioncache;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Registers {@link TransactionCache} only when spring-tx is on the classpath.
 * <p>
 * spring-tx is not pulled by {@code spring-boot-starter-web} or by the starter itself,
 * so an unconditional registration breaks applications without spring-tx.
 */
@AutoConfiguration
@ConditionalOnClass(TransactionSynchronizationManager.class)
public class TransactionCacheAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public TransactionCache transactionCache() {
        return new ThreadLocalTransactionCache();
    }

}
