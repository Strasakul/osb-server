package com.osb.server;

import java.util.UUID;

import jakarta.persistence.*;

@Entity
public class Sound {

    @Id
    private UUID id;
    private String title;
    private String filePath;

    
    public UUID getId() {
        return id;
    }
    public void setId(UUID id) {
        this.id = id;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getFilePath() {
        return filePath;
    }
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    
}
