package vtrip.vtrip.booking.service.greeting;

import vtrip.vtrip.booking.model.GreetingPoint;

import java.util.List;

public interface IGreetingService {
    String greet();
    List<GreetingPoint> getGreetingPoints();
    List<GreetingPoint> cleanGreetingPoints();
    String manualCacheTest();
}
