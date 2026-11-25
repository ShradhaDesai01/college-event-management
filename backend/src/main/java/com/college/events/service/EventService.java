package com.college.events.service;
import com.college.events.dto.EventRequest;
import com.college.events.model.Event;
import com.college.events.repo.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@Service
public class EventService {
 private final EventRepository events; private final RegistrationRepository registrations;
 public EventService(EventRepository e,RegistrationRepository r){events=e;registrations=r;}
 public List<Event> all(String q){return q==null||q.isBlank()?events.findAll():events.findByTitleContainingIgnoreCaseOrVenueContainingIgnoreCase(q,q);}
 public Event get(Long id){return events.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Event not found"));}
 public Event create(EventRequest r){Event e=new Event();copy(e,r);return events.save(e);}
 public Event update(Long id,EventRequest r){Event e=get(id);copy(e,r);return events.save(e);}
 public void delete(Long id){events.delete(get(id));}
 private void copy(Event e,EventRequest r){e.setTitle(r.title());e.setDescription(r.description());e.setEventDate(r.eventDate());e.setVenue(r.venue());e.setImageUrl(r.imageUrl());e.setCapacity(r.capacity());}
 public long count(Long id){return registrations.countByEventId(id);}
}
