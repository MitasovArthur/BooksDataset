package com.example.books.batch.config;

import com.example.books.batch.dto.BookCsvDto;
import com.example.books.batch.dto.RatingCsvDto;
import com.example.books.batch.dto.UserCsvDto;
import com.example.books.batch.processor.*;
import com.example.books.batch.service.CacheService;
import com.example.books.batch.tasklet.CacheLoadingTasklet;
import com.example.books.model.entity.*;
import com.example.books.repository.BookRepository;
import com.example.books.repository.UserRepository;
import javax.sql.DataSource;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.FlowBuilder;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.flow.Flow;
import org.springframework.batch.core.job.flow.support.SimpleFlow;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.data.RepositoryItemWriter;
import org.springframework.batch.item.data.builder.RepositoryItemWriterBuilder;
import org.springframework.batch.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@RequiredArgsConstructor
public class BatchConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    private final AuthorStepProcessor authorProcessor;
    private final PublisherStepProcessor publisherProcessor;
    private final BookReferenceProcessor bookReferenceProcessor;
    private final UserWithLocationProcessor userWithLocationProcessor;
    private final RatingItemProcessor ratingProcessor;
    private final LocationStepProcessor locationProcessor;
    private final CacheService cacheService;

    @Bean
    public FlatFileItemReader<BookCsvDto> bookReaderForAuthors() {
        return createBookReader("bookReaderForAuthors");
    }

    @Bean
    public FlatFileItemReader<BookCsvDto> bookReaderForPublishers() {
        return createBookReader("bookReaderForPublishers");
    }

    @Bean
    public FlatFileItemReader<BookCsvDto> bookReaderForBooks() {
        return createBookReader("bookReaderForBooks");
    }

    private FlatFileItemReader<BookCsvDto> createBookReader(String name) {
        return new FlatFileItemReaderBuilder<BookCsvDto>()
                .name(name)
                .resource(new ClassPathResource("csv/BX-books.csv"))
                .lineMapper(
                        (line, lineNumber) -> {
                            DelimitedLineTokenizer t = new DelimitedLineTokenizer(";");
                            t.setQuoteCharacter('\0');
                            t.setStrict(false);
                            t.setNames(
                                    "isbn",
                                    "title",
                                    "author",
                                    "year",
                                    "publisher",
                                    "urlS",
                                    "urlM",
                                    "urlL");
                            BeanWrapperFieldSetMapper<BookCsvDto> m =
                                    new BeanWrapperFieldSetMapper<>();
                            m.setTargetType(BookCsvDto.class);
                            return m.mapFieldSet(t.tokenize(line));
                        })
                .linesToSkip(1)
                .build();
    }

    @Bean
    public FlatFileItemReader<UserCsvDto> userReaderForUsers() {
        return createSimpleUserReader("userReaderForUsers");
    }

    @Bean
    public FlatFileItemReader<UserCsvDto> userReaderForLocations() {
        return createSimpleUserReader("userReaderForLocations");
    }

    private FlatFileItemReader<UserCsvDto> createSimpleUserReader(String name) {
        return new FlatFileItemReaderBuilder<UserCsvDto>()
                .name(name)
                .resource(new ClassPathResource("csv/BX-users.csv"))
                .lineMapper(
                        (line, lineNumber) -> {
                            DelimitedLineTokenizer t = new DelimitedLineTokenizer(";");
                            t.setQuoteCharacter('\0');
                            t.setStrict(false);
                            t.setNames("userId", "location", "age");
                            BeanWrapperFieldSetMapper<UserCsvDto> m =
                                    new BeanWrapperFieldSetMapper<>();
                            m.setTargetType(UserCsvDto.class);
                            return m.mapFieldSet(t.tokenize(line));
                        })
                .linesToSkip(1)
                .build();
    }

    public FlatFileItemReader<RatingCsvDto> ratingReader() {
        return new FlatFileItemReaderBuilder<RatingCsvDto>()
                .name("ratingItemReader")
                .resource(new ClassPathResource("csv/BX-ratings.csv"))
                .lineMapper(
                        (line, lineNumber) -> {
                            DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer(";");
                            tokenizer.setQuoteCharacter('\0');
                            tokenizer.setNames("userId", "isbn", "rating");
                            tokenizer.setStrict(false);

                            BeanWrapperFieldSetMapper<RatingCsvDto> fieldSetMapper =
                                    new BeanWrapperFieldSetMapper<>();
                            fieldSetMapper.setTargetType(RatingCsvDto.class);

                            return fieldSetMapper.mapFieldSet(tokenizer.tokenize(line));
                        })
                .linesToSkip(1)
                .build();
    }

    @Bean
    public JdbcBatchItemWriter<AuthorEntity> authorWriter() {
        return new JdbcBatchItemWriterBuilder<AuthorEntity>()
                .dataSource(dataSource)
                .sql("INSERT IGNORE INTO authors (author_name) VALUES (:authorName)")
                .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
                .build();
    }

    @Bean
    public JdbcBatchItemWriter<PublisherEntity> publisherWriter() {
        return new JdbcBatchItemWriterBuilder<PublisherEntity>()
                .dataSource(dataSource)
                .sql("INSERT IGNORE INTO publishers (publisher_name) VALUES (:publisherName)")
                .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
                .build();
    }

    @Bean
    public JdbcBatchItemWriter<LocationEntity> locationWriter() {
        return new JdbcBatchItemWriterBuilder<LocationEntity>()
                .dataSource(dataSource)
                .sql("INSERT IGNORE INTO locations (val) VALUES (:value)")
                .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
                .build();
    }

    @Bean
    public JdbcBatchItemWriter<RatingEntity> ratingJdbcWriter() {
        return new JdbcBatchItemWriterBuilder<RatingEntity>()
                .dataSource(dataSource)
                .sql(
                        "INSERT INTO ratings (user_id, book_isbn, score) VALUES (:user.userId,"
                                + " :book.isbn, :score)")
                .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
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
    public RepositoryItemWriter<UserEntity> userWriter() {
        return new RepositoryItemWriterBuilder<UserEntity>()
                .repository(userRepository)
                .methodName("save")
                .build();
    }

    @Bean
    public Step loadDictionariesCacheStep() {
        return new StepBuilder("loadDictionariesCacheStep", jobRepository)
                .tasklet(
                        (contribution, chunkContext) -> {
                            new CacheLoadingTasklet(jdbcTemplate, cacheService, "AUTHORS")
                                    .execute(contribution, chunkContext);
                            new CacheLoadingTasklet(jdbcTemplate, cacheService, "PUBLISHERS")
                                    .execute(contribution, chunkContext);
                            new CacheLoadingTasklet(jdbcTemplate, cacheService, "LOCATIONS")
                                    .execute(contribution, chunkContext);
                            return null;
                        },
                        transactionManager)
                .build();
    }

    @Bean
    public Step loadIsbnCacheStep() {
        return new StepBuilder("loadIsbnCacheStep", jobRepository)
                .tasklet(
                        new CacheLoadingTasklet(jdbcTemplate, cacheService, "ISBNS"),
                        transactionManager)
                .build();
    }

    @Bean
    public Step loadUserCacheStep() {
        return new StepBuilder("loadUserCacheStep", jobRepository)
                .tasklet(
                        new CacheLoadingTasklet(jdbcTemplate, cacheService, "USERS"),
                        transactionManager)
                .build();
    }

    @Bean
    public Step clearCacheStep() {
        return new StepBuilder("clearCacheStep", jobRepository)
                .tasklet(
                        (contribution, chunkContext) -> {
                            cacheService.clearAll();
                            return RepeatStatus.FINISHED;
                        },
                        transactionManager)
                .build();
    }

    @Bean
    public Step stepAuthor() {
        return new StepBuilder("stepAuthor", jobRepository)
                .<BookCsvDto, AuthorEntity>chunk(5000, transactionManager)
                .reader(bookReaderForAuthors())
                .processor(authorProcessor)
                .writer(authorWriter())
                .build();
    }

    @Bean
    public Step stepPublisher() {
        return new StepBuilder("stepPublisher", jobRepository)
                .<BookCsvDto, PublisherEntity>chunk(5000, transactionManager)
                .reader(bookReaderForPublishers())
                .processor(publisherProcessor)
                .writer(publisherWriter())
                .build();
    }

    @Bean
    public Step stepLocation() {
        return new StepBuilder("stepLocation", jobRepository)
                .<UserCsvDto, LocationEntity>chunk(5000, transactionManager)
                .reader(userReaderForLocations())
                .processor(locationProcessor)
                .writer(locationWriter())
                .build();
    }

    @Bean
    public Step stepBook() {
        return new StepBuilder("stepBook", jobRepository)
                .<BookCsvDto, BookEntity>chunk(2000, transactionManager)
                .reader(bookReaderForBooks())
                .processor(bookReferenceProcessor)
                .writer(bookWriter())
                .faultTolerant()
                .noRetry(DataIntegrityViolationException.class)
                .skip(DataIntegrityViolationException.class)
                .skipLimit(100000)
                .build();
    }

    @Bean
    public Step stepUser() {
        return new StepBuilder("stepUser", jobRepository)
                .<UserCsvDto, UserEntity>chunk(2000, transactionManager)
                .reader(userReaderForUsers())
                .processor(userWithLocationProcessor)
                .writer(userWriter())
                .faultTolerant()
                .noRetry(DataIntegrityViolationException.class)
                .skip(DataIntegrityViolationException.class)
                .skipLimit(100000)
                .build();
    }

    @Bean
    public Step stepRating() {
        return new StepBuilder("stepRating", jobRepository)
                .<RatingCsvDto, RatingEntity>chunk(5000, transactionManager)
                .reader(ratingReader())
                .processor(ratingProcessor)
                .writer(ratingJdbcWriter())
                .build();
    }

    @Bean
    public TaskExecutor taskExecutor() {
        return new SimpleAsyncTaskExecutor("spring_batch");
    }

    @Bean
    public Job parallelImportJob() {
        Flow flowDictionaries =
                new FlowBuilder<SimpleFlow>("flowDictionaries")
                        .start(stepAuthor())
                        .next(stepPublisher())
                        .next(stepLocation())
                        .build();

        Flow flowBooks = new FlowBuilder<SimpleFlow>("flowBooks").start(stepBook()).build();
        Flow flowUsers = new FlowBuilder<SimpleFlow>("flowUsers").start(stepUser()).build();
        Flow splitFlow2 =
                new FlowBuilder<SimpleFlow>("splitFlow2")
                        .split(taskExecutor())
                        .add(flowBooks, flowUsers)
                        .build();

        return new JobBuilder("parallelImportJob", jobRepository)
                .start(flowDictionaries)
                .next(loadDictionariesCacheStep())
                .next(splitFlow2)
                .next(loadIsbnCacheStep())
                .next(loadUserCacheStep())
                .next(stepRating())
                .next(clearCacheStep())
                .build()
                .build();
    }
}
