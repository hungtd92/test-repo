package vn.edu.phamngocthach.scheduler.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShortUrlResponse {
    private String shortCode;
    private String shortUrl;
    private String originalUrl;
    private LocalDateTime expiresAt;
}
