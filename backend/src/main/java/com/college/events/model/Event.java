package com.college.events.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="events")
public class Event {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=160) private String title;
 @Column(nullable=false,columnDefinition="TEXT") private String description;
 @Column(name="event_date",nullable=false) private LocalDateTime eventDate;
 @Column(nullable=false,length=180) private String venue;
 @Column(name="image_url",length=500) private String imageUrl;
 @Column(nullable=false) private int capacity;
 public Long getId(){return id;} public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public LocalDateTime getEventDate(){return eventDate;} public void setEventDate(LocalDateTime v){eventDate=v;}
 public String getVenue(){return venue;} public void setVenue(String v){venue=v;}
 public String getImageUrl(){return imageUrl;} public void setImageUrl(String v){imageUrl=v;}
 public int getCapacity(){return capacity;} public void setCapacity(int v){capacity=v;}
}
