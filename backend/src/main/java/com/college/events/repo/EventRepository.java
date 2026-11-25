package com.college.events.repo;
import com.college.events.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface EventRepository extends JpaRepository<Event,Long> {
 List<Event> findByTitleContainingIgnoreCaseOrVenueContainingIgnoreCase(String title,String venue);
}
