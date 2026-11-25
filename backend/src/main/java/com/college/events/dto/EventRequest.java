package com.college.events.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
public record EventRequest(@NotBlank @Size(max=160) String title,@NotBlank String description,@NotNull LocalDateTime eventDate,@NotBlank @Size(max=180) String venue,@Size(max=500) String imageUrl,@Min(1) int capacity) {}
