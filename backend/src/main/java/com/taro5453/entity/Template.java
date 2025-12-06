package com.taro5453.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

// Spring boot
@Entity
@Table(name = "templates")
// Lombok
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Template {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(nullable = false, length = 100)
    private String name;
    private String description;
    private boolean personal;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;
    @ManyToOne
    @JoinColumn(name = "creator_id")
    private User creator;
    @OneToMany(mappedBy = "template", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true) // orphanRemoval = When template is deleted, its items will also get deleted
    // Preventing infinite recursion
    @JsonManagedReference
    private List<Item> items;

    public String getThumbnail() {
        return (items == null || items.isEmpty()) ? null : items.get(0).getImageUrl();
    }
}
