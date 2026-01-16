package com.sparrowlogic.springdatajdbcmultipledatasources.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jdbc.core.JdbcAggregateOperations;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.jdbc.core.convert.DataAccessStrategy;
import org.springframework.data.jdbc.core.convert.JdbcConverter;
import org.springframework.data.relational.core.mapping.RelationalMappingContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import javax.sql.DataSource;

/**
 * Configuration class for setting up the secondary (db2) datasource in a multi-datasource Spring application.
 *
 * <p>This configuration creates all necessary beans for Spring Data JDBC to work with a second database,
 * including datasource, transaction manager, JDBC operations, mapping context, converters, and repository support.
 * All beans are marked as {@code @Primary} to serve as the default datasource when no qualifier is specified.</p>
 *
 * <p>The configuration supports:</p>
 * <ul>
 *   <li>HikariCP connection pooling</li>
 *   <li>Transaction management via {@link DataSourceTransactionManager}</li>
 *   <li>Spring Data JDBC repository pattern</li>
 *   <li>Custom SQL dialect configuration (MySQL in this case)</li>
 * </ul>
 *
 * @see Db1DataSourceConfiguration
 * @see Db2RepositoryConfiguration
 */
@Configuration(proxyBeanMethods = false)
public class Db2DataSourceConfiguration {

    /**
     * Creates DataSourceProperties bean for the db2 datasource by binding properties from application configuration.
     *
     * <p>Binds all properties under the {@code spring.datasource.db2} prefix, including:</p>
     * <ul>
     *   <li>url - JDBC connection URL</li>
     *   <li>username - database username</li>
     *   <li>password - database password</li>
     *   <li>driver-class-name - JDBC driver class</li>
     * </ul>
     *
     * @return a new DataSourceProperties instance configured from application properties
     */
    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource.db2")
    public DataSourceProperties db2DataSourceProperties() {
        return new DataSourceProperties();
    }

    /**
     * Creates the HikariCP datasource for db2 using the configured properties.
     *
     * <p>HikariCP is a high-performance JDBC connection pool that provides:</p>
     * <ul>
     *   <li>Fast connection acquisition</li>
     *   <li>Reliable connection leak detection</li>
     *   <li>Optimal connection pool management</li>
     * </ul>
     *
     * @param properties the datasource properties containing connection details
     * @return a fully configured HikariDataSource instance
     */
    @Bean
    @Primary
    public HikariDataSource db2DataSource(@Qualifier("db2DataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }

    /**
     * Creates the transaction manager for db2 datasource to handle declarative transaction management.
     *
     * <p>The {@link DataSourceTransactionManager} enables @Transactional annotation support for this datasource,
     * providing ACID properties for database operations. It manages:</p>
     * <ul>
     *   <li>Transaction begin/commit/rollback</li>
     *   <li>Connection management within transaction boundaries</li>
     *   <li>Transaction propagation and isolation levels</li>
     * </ul>
     *
     * @param dataSource the datasource to manage transactions for
     * @return a configured PlatformTransactionManager
     */
    @Bean
    @Primary
    public PlatformTransactionManager db2TxManager(@Qualifier("db2DataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    /**
     * Creates NamedParameterJdbcOperations for db2 to enable named parameter SQL queries.
     *
     * <p>{@link NamedParameterJdbcTemplate} provides an enhanced JDBC template that supports
     * named parameters (e.g., :paramName) instead of positional placeholders (?), making SQL
     * queries more readable and maintainable. This is used internally by Spring Data JDBC.</p>
     *
     * @param dataSource the datasource to create the template with
     * @return a NamedParameterJdbcOperations instance for named parameter queries
     */
    @Bean("db2JdbcOps")
    @Primary
    public NamedParameterJdbcOperations db2JdbcOps(@Qualifier("db2DataSource") DataSource dataSource) {
        return new NamedParameterJdbcTemplate(dataSource);
    }

    /**
     * Creates a standard JdbcTemplate for db2 to support basic JDBC operations.
     *
     * <p>{@link JdbcTemplate} is the core class for simplified JDBC access, handling:</p>
     * <ul>
     *   <li>Resource management (connections, statements, result sets)</li>
     *   <li>Exception translation from SQLException to Spring's DataAccessException hierarchy</li>
     *   <li>Query execution and result extraction</li>
     * </ul>
     *
     * <p>Use this when you need direct JDBC access without named parameters.</p>
     *
     * @param dataSource the datasource to create the template with
     * @return a configured JdbcTemplate instance
     */
    @Bean("db2SimpleJdbcTemplate")
    @Primary
    public JdbcTemplate db2SimpleJdbcTemplate(@Qualifier("db2DataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    /**
     * Creates the RelationalMappingContext for db2 to manage entity metadata and mappings.
     *
     * <p>{@link RelationalMappingContext} is the central component that holds mapping information between
     * Java entities and database tables. It:</p>
     * <ul>
     *   <li>Scans and processes entity classes</li>
     *   <li>Maintains metadata about tables, columns, and relationships</li>
     *   <li>Provides entity information to converters and data access strategies</li>
     * </ul>
     *
     * @return a new JdbcMappingContext for entity mapping
     */
    @Bean("db2MappingContext")
    @Primary
    public RelationalMappingContext db2MappingContext() {
        return new org.springframework.data.jdbc.core.mapping.JdbcMappingContext();
    }

    /**
     * Creates the JdbcConverter for db2 to handle conversion between Java entities and database rows.
     *
     * <p>{@link JdbcConverter} is responsible for:</p>
     * <ul>
     *   <li>Converting entity objects to database rows for inserts/updates</li>
     *   <li>Converting database result sets to entity objects for queries</li>
     *   <li>Handling property type conversions and custom converters</li>
     *   <li>Managing aggregate root and referenced entity mappings</li>
     * </ul>
     *
     * <p>The empty collection lambda indicates no custom relation resolvers are configured.</p>
     *
     * @param context the mapping context containing entity metadata
     * @return a configured MappingJdbcConverter
     */
    @Bean("db2Converter")
    @Primary
    public JdbcConverter db2Converter(@Qualifier("db2MappingContext") RelationalMappingContext context) {
        return new org.springframework.data.jdbc.core.convert.MappingJdbcConverter(
                context, (identifier, path) -> java.util.Collections.emptyList());
    }

    /**
     * Creates the SQL dialect for db2 to handle database-specific SQL generation.
     *
     * <p>The {@link org.springframework.data.relational.core.dialect.Dialect} provides database-specific
     * SQL generation logic including:</p>
     * <ul>
     *   <li>Identifier quoting rules (backticks for MySQL, quotes for PostgreSQL, etc.)</li>
     *   <li>LIMIT/OFFSET clause syntax</li>
     *   <li>Data type mappings</li>
     *   <li>SQL function names and syntax</li>
     * </ul>
     *
     * <p><strong>IMPORTANT:</strong> This configuration uses {@link org.springframework.data.relational.core.dialect.MySqlDialect}.
     * If connecting to a different database (PostgreSQL, Oracle, SQL Server, etc.), change this to the appropriate
     * dialect class (e.g., {@code PostgresDialect}, {@code SqlServerDialect}).</p>
     *
     * <p>The {@link org.springframework.data.relational.core.sql.IdentifierProcessing#NONE} setting means identifiers
     * (table/column names) will not be quoted, which works for standard lowercase names without special characters.</p>
     *
     * @return a configured Dialect for MySQL database
     */
    @Bean("db2Dialect")
    @Primary
    public org.springframework.data.relational.core.dialect.Dialect db2Dialect() {
        return new org.springframework.data.relational.core.dialect.MySqlDialect(
                org.springframework.data.relational.core.sql.IdentifierProcessing.NONE);
    }

    /**
     * Creates the DataAccessStrategy for db2 which orchestrates all database access operations.
     *
     * <p>{@link DataAccessStrategy} is the core abstraction that coordinates between entity mapping,
     * SQL generation, and JDBC operations. It handles:</p>
     * <ul>
     *   <li>INSERT, UPDATE, DELETE operations for entities</li>
     *   <li>Query execution and result mapping</li>
     *   <li>Aggregate root and referenced entity persistence</li>
     *   <li>SQL generation using the configured dialect</li>
     * </ul>
     *
     * <p>Components used:</p>
     * <ul>
     *   <li>{@link org.springframework.data.jdbc.core.convert.SqlGeneratorSource} - generates SQL statements</li>
     *   <li>{@link org.springframework.data.jdbc.core.convert.SqlParametersFactory} - creates SQL parameters from entities</li>
     *   <li>{@link org.springframework.data.jdbc.core.convert.InsertStrategyFactory} - determines insert behavior (batch, single, etc.)</li>
     * </ul>
     *
     * @param context        the mapping context with entity metadata
     * @param converter      the converter for entity-to-row mapping
     * @param jdbcOperations the JDBC operations template
     * @param dialect        the SQL dialect for the database
     * @return a fully configured DefaultDataAccessStrategy
     */
    @Bean
    @Primary
    public DataAccessStrategy db2DataAccessStrategy(
            @Qualifier("db2MappingContext") RelationalMappingContext context,
            @Qualifier("db2Converter") JdbcConverter converter,
            @Qualifier("db2JdbcOps") NamedParameterJdbcOperations jdbcOperations,
            @Qualifier("db2Dialect") org.springframework.data.relational.core.dialect.Dialect dialect
    ) {
        return new org.springframework.data.jdbc.core.convert.DefaultDataAccessStrategy(
                new org.springframework.data.jdbc.core.convert.SqlGeneratorSource(context, converter, dialect),
                context,
                converter,
                jdbcOperations,
                new org.springframework.data.jdbc.core.convert.SqlParametersFactory(context, converter),
                new org.springframework.data.jdbc.core.convert.InsertStrategyFactory(jdbcOperations, dialect),
                org.springframework.data.jdbc.core.convert.QueryMappingConfiguration.EMPTY
        );
    }

    /**
     * Creates JdbcAggregateOperations for db2 which provides high-level repository operations.
     *
     * <p>{@link JdbcAggregateTemplate} is the template class that implements repository operations and:</p>
     * <ul>
     *   <li>Provides save, update, delete, and findById operations</li>
     *   <li>Publishes Spring application events for entity lifecycle (before/after save, delete, etc.)</li>
     *   <li>Manages aggregate roots and their referenced entities as a unit</li>
     *   <li>Delegates actual database access to the DataAccessStrategy</li>
     * </ul>
     *
     * <p>This bean is referenced by {@link Db2RepositoryConfiguration} via the
     * {@code jdbcAggregateOperationsRef} attribute to wire repositories to this datasource.</p>
     *
     * @param publisher          the event publisher for entity lifecycle events
     * @param context            the mapping context with entity metadata
     * @param converter          the converter for entity-to-row mapping
     * @param dataAccessStrategy the strategy for database access operations
     * @return a configured JdbcAggregateTemplate for repository operations
     */
    @Bean("db2NamedParameterJdbcOps")
    @Primary
    public JdbcAggregateOperations db2NamedParameterJdbcOps(
            ApplicationEventPublisher publisher,
            @Qualifier("db2MappingContext") RelationalMappingContext context,
            @Qualifier("db2Converter") JdbcConverter converter,
            @Qualifier("db2DataAccessStrategy") DataAccessStrategy dataAccessStrategy
    ) {
        return new JdbcAggregateTemplate(
                publisher, context,
                converter, dataAccessStrategy
        );
    }
}
