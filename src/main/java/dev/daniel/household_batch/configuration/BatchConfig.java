package dev.daniel.household_batch.configuration;

import dev.daniel.household_batch.entity.Hlpi;
import dev.daniel.household_batch.processor.HlpiProcessor;
import dev.daniel.household_batch.listener.JobCompletionNotificationListener;
import dev.daniel.household_batch.tasklet.MoveFileTasklet;
import dev.daniel.household_batch.utility.TableClearer;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
public class BatchConfig {

    @Value("${spring.application.file-location}")
    private String csvResource;

    @Value("${spring.application.file-destination}")
    private String destination;

    private final ResourceLoader resourceLoader;

    public BatchConfig(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @Bean
    public FlatFileItemReader<Hlpi> reader() {

        Resource resource = resourceLoader.getResource(csvResource);

        return new FlatFileItemReaderBuilder<Hlpi>()
                .name("personItemReader")
                .resource(resource)
                .linesToSkip(1)
                .delimited()
                .names(
                        "name",
                        "seriesRef",
                        "quarter",
                        "type",
                        "nzhec",
                        "nzhecName",
                        "nzhecShort",
                        "level",
                        "index",
                        "changeQ",
                        "changeA"
                )
                .targetType(Hlpi.class)
                .build();
    }

    @Bean
    public HlpiProcessor processor() {
        return new HlpiProcessor();
    }

    @Bean
    public JdbcBatchItemWriter<Hlpi> writer(DataSource dataSource) {
        TableClearer.clear(dataSource);

        return new JdbcBatchItemWriterBuilder<Hlpi>()
                .sql("""
                    INSERT INTO hlpis 
                    (hlpi_name, series_ref, quarter, hlpi, nzhec, nzhec_name, nzhec_short, level, `index`, change_q, change_a)
                    VALUES 
                    (:name, :seriesRef, :quarter, :type, :nzhec, :nzhecName, :nzhecShort, :level, :index, :changeQ, :changeA)
                """)
                .dataSource(dataSource)
                .beanMapped()
                .build();
    }

    @Bean
    public Job importUserJob(JobRepository jobRepository,
                             Step step1,
                             Step moveFileStep,
                             JobCompletionNotificationListener listener) {
        return new JobBuilder("importUserJob", jobRepository)
                .listener(listener)
                .start(step1)
                .next(moveFileStep)
                .build();
    }

    @Bean
    public Step step1(JobRepository jobRepository, DataSourceTransactionManager transactionManager,
                      FlatFileItemReader<Hlpi> reader, HlpiProcessor processor, JdbcBatchItemWriter<Hlpi> writer) {
        System.out.println("step 1 executing");
        return new StepBuilder("step1", jobRepository)
                .<Hlpi, Hlpi>chunk(100, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .build();
    }

    @Bean
    public Step moveFileStep(JobRepository jobRepo, PlatformTransactionManager txManager) {
        return new StepBuilder("moveFileStep", jobRepo)
                .tasklet(new MoveFileTasklet(csvResource,
                                destination),
                        txManager)
                .build();
    }

}
