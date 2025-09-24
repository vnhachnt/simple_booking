package vtrip.vtrip.booking.config.thread;

import common.lib.vtrip.infrastructure.datasource.properties.mapper.ThreadConfig;
import common.lib.vtrip.infrastructure.worker.ThreadLocalTaskDecorator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.util.concurrent.Executor;

@EnableAsync
@Configuration
public class ThreadPoolConfig {

    @Autowired
    private ThreadConfig threadConfig;

    @Bean
    public ThreadPoolTaskScheduler taskScheduler() {
        final ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(threadConfig.getMaxSize());
        scheduler.setThreadNamePrefix("scheduler-");
        scheduler.initialize();
        return scheduler;
    }

    @Bean("taskExecutor")
    public Executor taskExecutor() {
        final ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setTaskDecorator(new ThreadLocalTaskDecorator());
        executor.setCorePoolSize(threadConfig.getCoreSize());
        executor.setMaxPoolSize(threadConfig.getMaxSize());
        executor.setQueueCapacity(threadConfig.getQueueCapacity());
        executor.setThreadNamePrefix(threadConfig.getName());
        executor.initialize();
        return executor;
    }
}
