package com.ks.batch.app.ksbatchapp.domain.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SampleItem {
    private Long id;
    private String name;
    private LocalDateTime createdAt;
}
