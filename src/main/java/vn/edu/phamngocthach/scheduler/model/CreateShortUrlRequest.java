package vn.edu.phamngocthach.scheduler.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateShortUrlRequest {
    private String originalUrl;
    private String alias;                   // optional
    private LocalDateTime expiresAt;        // optional
    private Integer maxClicks;
    private String domain;                  // optional
}
