
    create table author_books (
        author_id bigint not null,
        book_isbn varchar(255) not null
    ) engine=InnoDB;

    create table authors (
        author_id bigint not null auto_increment,
        author_name varchar(100) not null,
        primary key (author_id)
    ) engine=InnoDB;

    create table books (
        year_of_publication integer,
        publisher_id bigint not null,
        book_title varchar(200) not null,
        image_url_l varchar(500),
        image_url_m varchar(500),
        image_url_s varchar(500),
        ISBN varchar(255) not null,
        primary key (ISBN)
    ) engine=InnoDB;

    create table locations (
        location_id bigint not null auto_increment,
        val varchar(255) not null,
        primary key (location_id)
    ) engine=InnoDB;

    create table publishers (
        publisher_id bigint not null auto_increment,
        publisher_name varchar(200) not null,
        primary key (publisher_id)
    ) engine=InnoDB;

    create table ratings (
        score integer not null,
        rating_id bigint not null auto_increment,
        user_id bigint not null,
        book_isbn varchar(255) not null,
        primary key (rating_id)
    ) engine=InnoDB;

    create table user_location_tags (
        location_id bigint not null,
        user_id bigint not null,
        primary key (location_id, user_id)
    ) engine=InnoDB;

    create table users (
        user_id bigint not null,
        primary key (user_id)
    ) engine=InnoDB;

    alter table locations 
       add constraint UK4c8ce5pyfgf8xgme42mdgxw47 unique (val);

    alter table ratings 
       add constraint UKivw3gevbj7hqspm7b908430ds unique (user_id, book_isbn);

    alter table author_books 
       add constraint FKp9b3x5ounqjtijcb1mq2uamx7 
       foreign key (book_isbn) 
       references books (ISBN);

    alter table author_books 
       add constraint FKkudd737sm6cxhjgn948yk599b 
       foreign key (author_id) 
       references authors (author_id);

    alter table books 
       add constraint FKayy5edfrqnegqj3882nce6qo8 
       foreign key (publisher_id) 
       references publishers (publisher_id);

    alter table ratings 
       add constraint FK92j7udo0196vcfod7mo4cbcac 
       foreign key (book_isbn) 
       references books (ISBN);

    alter table ratings 
       add constraint FKb3354ee2xxvdrbyq9f42jdayd 
       foreign key (user_id) 
       references users (user_id);

    alter table user_location_tags 
       add constraint FK3fs4q8bac2eyabekmhejopv0k 
       foreign key (location_id) 
       references locations (location_id);

    alter table user_location_tags 
       add constraint FKsug6dw7d3mbxe3ccbpgvww212 
       foreign key (user_id) 
       references users (user_id);

    create table author_books (
        author_id bigint not null,
        book_isbn varchar(255) not null
    ) engine=InnoDB;

    create table authors (
        author_id bigint not null auto_increment,
        author_name varchar(100) not null,
        primary key (author_id)
    ) engine=InnoDB;

    create table books (
        year_of_publication integer,
        publisher_id bigint not null,
        book_title varchar(200) not null,
        image_url_l varchar(500),
        image_url_m varchar(500),
        image_url_s varchar(500),
        ISBN varchar(255) not null,
        primary key (ISBN)
    ) engine=InnoDB;

    create table locations (
        location_id bigint not null auto_increment,
        val varchar(255) not null,
        primary key (location_id)
    ) engine=InnoDB;

    create table publishers (
        publisher_id bigint not null auto_increment,
        publisher_name varchar(200) not null,
        primary key (publisher_id)
    ) engine=InnoDB;

    create table ratings (
        score integer not null,
        rating_id bigint not null auto_increment,
        user_id bigint not null,
        book_isbn varchar(255) not null,
        primary key (rating_id)
    ) engine=InnoDB;

    create table user_location_tags (
        location_id bigint not null,
        user_id bigint not null,
        primary key (location_id, user_id)
    ) engine=InnoDB;

    create table users (
        user_id bigint not null,
        primary key (user_id)
    ) engine=InnoDB;

    alter table locations 
       add constraint UK4c8ce5pyfgf8xgme42mdgxw47 unique (val);

    alter table ratings 
       add constraint UKivw3gevbj7hqspm7b908430ds unique (user_id, book_isbn);

    alter table author_books 
       add constraint FKp9b3x5ounqjtijcb1mq2uamx7 
       foreign key (book_isbn) 
       references books (ISBN);

    alter table author_books 
       add constraint FKkudd737sm6cxhjgn948yk599b 
       foreign key (author_id) 
       references authors (author_id);

    alter table books 
       add constraint FKayy5edfrqnegqj3882nce6qo8 
       foreign key (publisher_id) 
       references publishers (publisher_id);

    alter table ratings 
       add constraint FK92j7udo0196vcfod7mo4cbcac 
       foreign key (book_isbn) 
       references books (ISBN);

    alter table ratings 
       add constraint FKb3354ee2xxvdrbyq9f42jdayd 
       foreign key (user_id) 
       references users (user_id);

    alter table user_location_tags 
       add constraint FK3fs4q8bac2eyabekmhejopv0k 
       foreign key (location_id) 
       references locations (location_id);

    alter table user_location_tags 
       add constraint FKsug6dw7d3mbxe3ccbpgvww212 
       foreign key (user_id) 
       references users (user_id);
