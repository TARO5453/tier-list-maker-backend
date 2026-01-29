package com.taro5453.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Spring boot
@Entity
@Table(name = "items")
// Lombok
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @ManyToOne
    @JoinColumn(name = "template_id", nullable = false)
    // Preventing infinite recursion
    @JsonBackReference
    private Template template;
    @Column(nullable = false)
    private String imageFileName;

    public String getImageUrl() {
        return "https://api.taro5453.com/api/images/" + imageFileName;
    }
    @JsonIgnore
    public String getImageFileName() {
        return imageFileName;
    }
}
