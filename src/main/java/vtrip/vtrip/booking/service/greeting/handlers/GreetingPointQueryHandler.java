package vtrip.vtrip.booking.service.greeting.handlers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vtrip.vtrip.booking.model.GreetingPoint;
import vtrip.vtrip.booking.repository.GreetingPointRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GreetingPointQueryHandler {

    private final GreetingPointRepository greetingPointRepository;

    @Transactional(readOnly = true)
    public List<GreetingPoint> getGreetingPoints() {
        return greetingPointRepository.findAll();
    }
}
