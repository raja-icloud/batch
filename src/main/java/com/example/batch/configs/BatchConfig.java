package com.example.batch.configs;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.util.ResourceUtils;

import com.example.batch.entity.User;

import org.springframework.batch.core.listener.JobExecutionListenerSupport;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
public class BatchConfig {

  // Reader bound to job parameter "file"
  @Bean
  @StepScope
  public FlatFileItemReader<User> userReader(
  ) {
    return new FlatFileItemReaderBuilder<User>()
        .name("userReader")
        .resource(new FileSystemResource(
            "/src/main/resources/static/users.csv"
        ))
        .delimited()
        .names("id","name","email")
        .linesToSkip(1) // header
        .fieldSetMapper(fs -> new User(
            fs.readLong("id"),
            fs.readString("name"),
            fs.readString("email")
        ))
        .build();
  }

  @Bean
  public ItemProcessor<User, User> userProcessor() {
    return u -> {
      // simple validation
      if (u.getEmail() == null || !u.getEmail().contains("@")) return null;
      u.setName(u.getName().trim());
      return u;
    };
  }

  @Bean
  public JdbcBatchItemWriter<User> userWriter(DataSource ds) {
    return new JdbcBatchItemWriterBuilder<User>()
        .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
        .sql("""
             INSERT INTO users (id, name, email)
             VALUES (:id, :name, :email)
             """)
        .dataSource(ds)
        .build();
  }

  @Bean
  public Step importUsersStep(JobRepository repo,
                              PlatformTransactionManager tx,
                              FlatFileItemReader<User> userReader,
                              ItemProcessor<User, User> userProcessor,
                              org.springframework.batch.item.database.JdbcBatchItemWriter<User> userWriter) {
    return new StepBuilder("importUsersStep", repo)
        .<User, User>chunk(5, tx)
        .reader(userReader)
        .processor(userProcessor)
        .writer(userWriter)
        .build();
  }

  @Bean
  public Job importUsersJob(JobRepository repo, Step importUsersStep) {
    return new JobBuilder("importUsersJob", repo)
        .start(importUsersStep)
        .build();
  }
}

