
package com.college.events.config;

import com.college.events.model.*;
import com.college.events.repo.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seed(
            UserRepository users,
            EventRepository events,
            PasswordEncoder encoder,
            @Value("${app.seed-demo:false}") boolean enabled,
            @Value("${app.admin-email}") String adminEmail,
            @Value("${app.admin-password}") String adminPassword,
            @Value("${app.student-email}") String studentEmail,
            @Value("${app.student-password}") String studentPassword) {

        return args -> {
            if (!enabled) return;

            if (!users.existsByEmail(adminEmail)) {
                AppUser u = new AppUser();
                u.setFullName("College Administrator");
                u.setEmail(adminEmail);
                u.setPasswordHash(encoder.encode(adminPassword));
                u.setRole(com.college.events.model.Role.ADMIN);
                users.save(u);
            }

            if (!users.existsByEmail(studentEmail)) {
                AppUser u = new AppUser();
                u.setFullName("Demo Student");
                u.setEmail(studentEmail);
                u.setPasswordHash(encoder.encode(studentPassword));
                u.setRole(com.college.events.model.Role.STUDENT);
                users.save(u);
            }

            if (events.count() == 0) {
                String[] titles = {
                    "Tech Fest 2026",
                    "Cultural Night",
                    "Project Expo"
                };

                String[] venues = {
                    "Main Auditorium",
                    "Open Air Theatre",
                    "Innovation Lab"
                };

                for (int i = 0; i < titles.length; i++) {
                    Event e = new Event();
                    e.setTitle(titles[i]);
                    e.setDescription(
                        "Join fellow students for " + titles[i]
                        + ". Activities, learning and collaboration for the whole college."
                    );
                    e.setEventDate(
                        LocalDateTime.now()
                            .plusDays(10 + i * 7)
                            .withHour(10)
                            .withMinute(0)
                            .withSecond(0)
                            .withNano(0)
                    );
                    e.setVenue(venues[i]);
                    e.setImageUrl(null);
                    e.setCapacity(150);
                    events.save(e);
                }
            }
        };
    }
}
