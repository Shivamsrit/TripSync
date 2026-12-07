package com.tripsync.document.dto;

import java.time.LocalDateTime;

public record DocumentResponse (
        Long id,
        Long trip_id,
        Long uploadedBy,
        String originalFileName,
        String currentType,
        Long fileSize,
        LocalDateTime createdAt
){
}
