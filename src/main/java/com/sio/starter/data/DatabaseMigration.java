package com.sio.starter.data;

import javax.sql.DataSource;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Event;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.servlet.ServletContext;

import org.flywaydb.core.Flyway;

/** Brings the database up to date when the application starts, then fires {@link DatabaseReady}. */
@ApplicationScoped
public class DatabaseMigration {

    /** The tables exist and are current. */
    public record DatabaseReady() {
    }

    @Resource(lookup = "jdbc/starter")
    private DataSource dataSource;

    @Inject
    private Event<DatabaseReady> ready;

    void migrate(@Observes @Initialized(ApplicationScoped.class) ServletContext context) {
        boolean sampleData = Boolean.parseBoolean(context.getInitParameter("starter.sampleData"));
        Flyway.configure(DatabaseMigration.class.getClassLoader())
                .dataSource(dataSource)
                .locations(sampleData
                        ? new String[] {"classpath:db/migration", "classpath:db/sample"}
                        : new String[] {"classpath:db/migration"})
                .outOfOrder(sampleData) // sample data is V1000, later migrations have lower numbers
                .load()
                .migrate();
        ready.fire(new DatabaseReady());
    }
}
