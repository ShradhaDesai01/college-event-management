package com.college.events.controller;
import com.college.events.model.Registration;
import com.college.events.service.RegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/registrations")
public class RegistrationController {
 private final RegistrationService service; public RegistrationController(RegistrationService s){service=s;}
 @GetMapping("/mine") public List<Registration> mine(Authentication a){return service.mine(a.getName());}
 @PostMapping("/{eventId}") @ResponseStatus(HttpStatus.CREATED) public Registration book(@PathVariable Long eventId,Authentication a){return service.book(a.getName(),eventId);}
 @DeleteMapping("/{eventId}") @ResponseStatus(HttpStatus.NO_CONTENT) public void cancel(@PathVariable Long eventId,Authentication a){service.cancel(a.getName(),eventId);}
}
