package vtrip.vtrip.booking.service.greeting;

import common.lib.vtrip.infrastructure.datasource.cache.provider.IRedisCacheProvider;
import common.lib.vtrip.infrastructure.datasource.properties.mapper.AppConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vtrip.vtrip.booking.model.GreetingPoint;
import vtrip.vtrip.booking.service.greeting.handlers.GreetingPointCommandHandler;
import vtrip.vtrip.booking.service.greeting.handlers.GreetingPointQueryHandler;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GreetingService implements IGreetingService {
    private final AppConfig appConfig;
    private final IRedisCacheProvider redisCache;
    private final GreetingPointQueryHandler greetingPointQueryHandler;
    private final GreetingPointCommandHandler greetingPointCommandHandler;

    @Override
    public String greet() {
        return appConfig.getGreeting() + ", welcome to " + appConfig.getName();
    }

    @Override
    public List<GreetingPoint> getGreetingPoints() {
        return greetingPointQueryHandler.getGreetingPoints();
    }

    @Override
    public List<GreetingPoint> cleanGreetingPoints() {
        greetingPointCommandHandler.deleteAll();
        return greetingPointQueryHandler.getGreetingPoints();
    }

    @Override
    public String manualCacheTest() {
        final String listKey = "myUser";
        redisCache.pushList(listKey, "user323");
        redisCache.pushList(listKey, "user423");

        final String user1 = redisCache.popListLeft(listKey, String.class);
        final String user2 = redisCache.popListLeft(listKey, String.class);

        redisCache.set("user813","user813",60);
        final String user3 = redisCache.get("user813", String.class);

        /*
        //lock

        String lockValue = redisCache.tryLock("myLock", 5000, 50000);
        if (lockValue != null) {
            try {
                System.out.println("Got the lock, doing work...");
                // critical section
            } finally {
                redisCache.unlock("myLock", lockValue);
                System.out.println("Lock released");
            }
        } else {
            System.out.println("Failed to get the lock");
        }*/
        return "Welcome user " + user1 + " and " + user2 + " and " + user3;
    }
}
