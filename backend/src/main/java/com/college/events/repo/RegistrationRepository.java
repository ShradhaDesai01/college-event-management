package com.college.events.repo;
import com.college.events.model.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface RegistrationRepository extends JpaRepository<Registration,Long> {
 boolean existsByUserIdAndEventId(Long userId,Long eventId);
 long countByEventId(Long eventId);
 List<Registration> findByUserId(Long userId);
 void deleteByUserIdAndEventId(Long userId,Long eventId);
}
