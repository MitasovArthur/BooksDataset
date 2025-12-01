package com.example.books.model.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name = "publishers")
public class PublisherEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "publisher_id", nullable = false, unique = true)
    private Long publisherId;

    @Column(name = "publisher_name", nullable = false, length = 200)
    private String publisherName;

    @OneToMany(mappedBy = "publisher", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<BookEntity> books = new ArrayList<>();
}
