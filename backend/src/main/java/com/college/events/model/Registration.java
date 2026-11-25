package com.college.events.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="registrations",uniqueConstraints=@UniqueConstraint(columnNames={"user_id","event_id"}))
public class Registration {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="user_id") private AppUser user;
 @ManyToOne(optional=false) @JoinColumn(name="event_id") private Event event;
 @Column(name="registered_at",insertable=false,updatable=false) private Instant registeredAt;
 public Long getId(){return id;} public AppUser getUser(){return user;} public void setUser(AppUser v){user=v;}
 public Event getEvent(){return event;} public void setEvent(Event v){event=v;}
}
