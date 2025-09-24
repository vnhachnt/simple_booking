package vtrip.vtrip.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vtrip.vtrip.booking.model.GreetingPoint;

@Repository
public interface GreetingPointRepository extends JpaRepository<GreetingPoint, Integer> {
}
