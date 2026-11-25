package com.college.events.service;
import com.college.events.model.Registration;
import com.college.events.repo.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@Service
public class RegistrationService {
 private final UserRepository users; private final EventRepository events; private final RegistrationRepository regs; private final EventService eventService;
 public RegistrationService(UserRepository u,EventRepository e,RegistrationRepository r,EventService es){users=u;events=e;regs=r;eventService=es;}
 public List<Registration> mine(String email){var u=users.findByEmail(email).orElseThrow();return regs.findByUserId(u.getId());}
 @Transactional public Registration book(String email,Long eventId){
  var u=users.findByEmail(email).orElseThrow();var e=eventService.get(eventId);
  if(regs.existsByUserIdAndEventId(u.getId(),eventId))throw new ResponseStatusException(HttpStatus.CONFLICT,"You are already registered");
  if(eventService.count(eventId)>=e.getCapacity())throw new ResponseStatusException(HttpStatus.CONFLICT,"Event is full");
  Registration r=new Registration();r.setUser(u);r.setEvent(e);return regs.save(r);
 }
 @Transactional public void cancel(String email,Long eventId){var u=users.findByEmail(email).orElseThrow();if(!regs.existsByUserIdAndEventId(u.getId(),eventId))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Registration not found");regs.deleteByUserIdAndEventId(u.getId(),eventId);}
}
