package db;

import model.BookCreature;
import model.MagicCity;
import model.Ring;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.service.ServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.ejb.Singleton;
import javax.ejb.Startup;

@Singleton
@Startup
public class HibernateUtil {

    private SessionFactory sessionFactory;

    @PostConstruct
    public void init() {
        Configuration cfg = new Configuration().configure("hibernate.cfg.xml");
        cfg.addAnnotatedClass(model.BookCreature.class);
        cfg.addAnnotatedClass(model.MagicCity.class);
        cfg.addAnnotatedClass(model.Ring.class);
        cfg.addAnnotatedClass(model.ImportHistory.class);
        sessionFactory = cfg.buildSessionFactory();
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

