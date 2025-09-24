package vtrip.vtrip.booking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {
        "common.lib.vtrip",
        "vtrip.vtrip.booking",
})
@EnableKafka
@EnableCaching
@EnableScheduling
public class Demo01Application {
    public static void main(final String[] args) {
        SpringApplication.run(Demo01Application.class, args);
    }
}
