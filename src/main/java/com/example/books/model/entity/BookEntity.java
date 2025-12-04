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
@Table(name = "books")
public class BookEntity {
    @Id
    @Column(name = "ISBN", nullable = false, unique = true)
    private String isbn;

    @Column(name = "book_title", nullable = false)
    private String bookTitle;

    @Column(name = "year_of_publication")
    private Integer yearOfPublication;

    @ManyToOne
    @JoinColumn(name = "publisher_id", nullable = false)
    private PublisherEntity publisher;

    @ManyToMany
    @JoinTable(
            name = "author_books",
            joinColumns = @JoinColumn(name = "book_isbn"),
            inverseJoinColumns = @JoinColumn(name = "author_id"))
    @ToString.Exclude
    private List<AuthorEntity> authors = new ArrayList<>();

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<RatingEntity> ratings = new ArrayList<>();

    @Column(name = "image_url_s", length = 500)
    private String imageUrlS;

    @Column(name = "image_url_m", length = 500)
    private String imageUrlM;

    @Column(name = "image_url_l", length = 500)
    private String imageUrlL;
}
