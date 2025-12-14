package com.example.books.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
@Table(name = "publishers", uniqueConstraints = @UniqueConstraint(columnNames = "publisher_name"))
public class PublisherEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "publisher_id", nullable = false, unique = true)
    private Long publisherId;

    @Column(name = "publisher_name", nullable = false, unique = true)
    private String publisherName;

    @OneToMany(mappedBy = "publisher", cascade = CascadeType.ALL)
    @ToString.Exclude
    @JsonIgnore
    private List<BookEntity> books = new ArrayList<>();
}
