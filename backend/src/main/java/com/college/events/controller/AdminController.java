package com.college.events.controller;
import com.college.events.dto.EventRequest;
import com.college.events.model.Event;
import com.college.events.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/admin/events")
public class AdminController {
 private final EventService service; public AdminController(EventService s){service=s;}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Event create(@Valid @RequestBody EventRequest r){return service.create(r);}
 @PutMapping("/{id}") public Event update(@PathVariable Long id,@Valid @RequestBody EventRequest r){return service.update(id,r);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){service.delete(id);}
}
