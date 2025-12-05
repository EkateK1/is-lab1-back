package db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.service.ServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.ejb.Singleton;
import javax.ejb.Startup;
import javax.sql.DataSource;
import java.io.InputStream;
import java.util.Properties;

@Singleton
@Startup
public class HibernateUtil {

    private SessionFactory sessionFactory;

    @PostConstruct
    public void init() {

        Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            props.load(is);
        } catch (Exception e) {
            System.out.println("Error loading config.properties" + e.getMessage());
        }

        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(props.getProperty("db.url"));
        cfg.setUsername(props.getProperty("db.user"));
        cfg.setPassword(props.getProperty("db.password"));
        cfg.setMaximumPoolSize(10);
        cfg.setMinimumIdle(2);
        cfg.setPoolName("MyHikariPool");
        cfg.setConnectionTimeout(2000);

        DataSource ds = new HikariDataSource(cfg);

        Configuration configuration = new Configuration();
        configuration.configure("hibernate.cfg.xml");

        configuration.getProperties().put("hibernate.connection.datasource", ds);

        configuration.addAnnotatedClass(model.BookCreature.class);
        configuration.addAnnotatedClass(model.MagicCity.class);
        configuration.addAnnotatedClass(model.Ring.class);
        configuration.addAnnotatedClass(model.ImportHistory.class);

        ServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
                .applySettings(configuration.getProperties())
                .build();

        sessionFactory = configuration.buildSessionFactory(serviceRegistry);
    }


    public SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    @PreDestroy
    public void close() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }
}

