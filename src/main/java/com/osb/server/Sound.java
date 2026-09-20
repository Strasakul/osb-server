package com.osb.server;

import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "sounds")
public class Sound {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String title;

    @Column (nullable = false)
    private String filePath;

    @Column (nullable = false)
    private String originalFileName;

    // REQUIRED by JPA/Hibernate to instantiate query results
    public Sound() {}

    public Sound(String title, String originalFileName, String filePath){
        this.title = title;
        this.originalFileName = originalFileName;
        this.filePath = filePath;
    }

    
    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getOriginalFileName() { return originalFileName; }
    public void setOriginalFileName(String originalFileName) { this.originalFileName = originalFileName; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    
}
