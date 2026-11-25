package com.college.events.controller;
import com.college.events.model.Event;
import com.college.events.service.EventService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/events")
public class EventController {
 private final EventService service; public EventController(EventService s){service=s;}
 @GetMapping public List<Event> all(@RequestParam(required=false) String q){return service.all(q);}
 @GetMapping("/{id}") public Event one(@PathVariable Long id){return service.get(id);}
}
