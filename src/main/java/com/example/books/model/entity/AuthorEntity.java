package com.example.books.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.List;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name = "authors", uniqueConstraints = @UniqueConstraint(columnNames = "author_name"))
public class AuthorEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "author_id", nullable = false, unique = true)
    private Long authorId;

    @Column(name = "author_name", nullable = false, unique = true)
    private String authorName;

    @ManyToMany(mappedBy = "authors")
    @ToString.Exclude
    @JsonIgnore
    private List<BookEntity> books;
}
