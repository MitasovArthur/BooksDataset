package com.example.books.config;

import com.example.books.batch.BookItemProcessor;
import com.example.books.batch.RatingItemProcessor;
import com.example.books.batch.UserItemProcessor;
import com.example.books.batch.dto.BookCsvDto;
import com.example.books.batch.dto.RatingCsvDto;
import com.example.books.batch.dto.UserCsvDto;
import com.example.books.model.entity.BookEntity;
import com.example.books.model.entity.RatingEntity;
import com.example.books.model.entity.UserEntity;
import com.example.books.repository.BookRepository;
import com.example.books.repository.RatingRepository;
import com.example.books.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.data.RepositoryItemWriter;
import org.springframework.batch.item.data.builder.RepositoryItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@RequiredArgsConstructor
public class BatchConfig {

    private final UserRepository userRepository;
    private final UserItemProcessor processor;

    private final BookRepository bookRepository;
    private final BookItemProcessor bookProcessor;

    private final RatingRepository ratingRepository;
    private final RatingItemProcessor ratingProcessor;

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;

    @Bean
    public FlatFileItemReader<UserCsvDto> userReader() {
        return new FlatFileItemReaderBuilder<UserCsvDto>()
                .name("userItemReader")
                .resource(new ClassPathResource("csv/BX-Users.csv"))
                .delimited()
                .delimiter(";")
                .names("userId", "location", "age")
                .linesToSkip(1)
                .fieldSetMapper(
                        new BeanWrapperFieldSetMapper<>() {
                            {
                                setTargetType(UserCsvDto.class);
                            }
                        })
                .build();
    }

    @Bean
    public RepositoryItemWriter<UserEntity> userWriter() {
        return new RepositoryItemWriterBuilder<UserEntity>()
                .repository(userRepository)
                .methodName("save")
                .build();
    }

    @Bean
    public Step importUserStep() {
        return new StepBuilder("importUserStep", jobRepository)
                .<UserCsvDto, UserEntity>chunk(500, transactionManager)
                .reader(userReader())
                .processor(processor)
                .writer(userWriter())
                .faultTolerant()
                .skip(org.springframework.batch.item.file.FlatFileParseException.class)
                .skipLimit(1000)
                .build();
    }

    @Bean
    public FlatFileItemReader<BookCsvDto> bookReader() {
        return new FlatFileItemReaderBuilder<BookCsvDto>()
                .name("bookItemReader")
                .resource(new ClassPathResource("csv/BX-Books.csv"))
                .delimited()
                .delimiter(";")
                .names("isbn", "title", "author", "year", "publisher", "urlS", "urlM", "urlL")
                .linesToSkip(1)
                .fieldSetMapper(
                        new BeanWrapperFieldSetMapper<>() {
                            {
                                setTargetType(BookCsvDto.class);
                            }
                        })
                .build();
    }

    @Bean
    public RepositoryItemWriter<BookEntity> bookWriter() {
        return new RepositoryItemWriterBuilder<BookEntity>()
                .repository(bookRepository)
                .methodName("save")
                .build();
    }

    @Bean
    public Step importBookStep() {
        return new StepBuilder("importBookStep", jobRepository)
                .<BookCsvDto, BookEntity>chunk(100, transactionManager)
                .reader(bookReader())
                .processor(bookProcessor)
                .writer(bookWriter())
                .faultTolerant()
                .noRetry(Exception.class)
                .skip(Exception.class)
                .skipLimit(5000)
                .listener(
                        new org.springframework.batch.core.SkipListener<BookCsvDto, BookEntity>() {
                            @Override
                            public void onSkipInRead(Throwable t) {
                                System.out.println("Skipped in Read: " + t.getMessage());
                            }

                            @Override
                            public void onSkipInWrite(BookEntity item, Throwable t) {
                                System.out.println(
                                        "Skipped Book ISBN "
                                                + item.getIsbn()
                                                + ": "
                                                + t.getMessage());
                            }

                            @Override
                            public void onSkipInProcess(BookCsvDto item, Throwable t) {
                                System.out.println("Skipped in Process: " + t.getMessage());
                            }
                        })
                .build();
    }

    @Bean
    public FlatFileItemReader<RatingCsvDto> ratingReader() {
        return new FlatFileItemReaderBuilder<RatingCsvDto>()
                .name("ratingItemReader")
                .resource(new ClassPathResource("csv/BX-ratings.csv"))
                .delimited()
                .delimiter(";")
                .names("userId", "isbn", "rating")
                .linesToSkip(1)
                .fieldSetMapper(
                        new BeanWrapperFieldSetMapper<>() {
                            {
                                setTargetType(RatingCsvDto.class);
                            }
                        })
                .build();
    }

    @Bean
    public RepositoryItemWriter<RatingEntity> ratingWriter() {
        return new RepositoryItemWriterBuilder<RatingEntity>()
                .repository(ratingRepository)
                .methodName("save")
                .build();
    }

    @Bean
    public Step importRatingStep() {
        return new StepBuilder("importRatingStep", jobRepository)
                .<RatingCsvDto, RatingEntity>chunk(1000, transactionManager)
                .reader(ratingReader())
                .processor(ratingProcessor)
                .writer(ratingWriter())
                .faultTolerant()
                .skip(org.springframework.dao.DataIntegrityViolationException.class)
                .skip(org.springframework.batch.item.file.FlatFileParseException.class)
                .skipLimit(2000)
                .build();
    }

    @Bean
    public Job mainImportJob() {
        return new JobBuilder("mainImportJob", jobRepository)
                .start(importUserStep())
                .next(importBookStep())
                .next(importRatingStep())
                .build();
    }
}
