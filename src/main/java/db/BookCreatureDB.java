package db;

import model.BookCreature;
import model.MagicCity;
import model.Ring;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import javax.enterprise.context.RequestScoped;
import java.util.List;

@RequestScoped
public class BookCreatureDB {

    private SessionFactory sessionFactory;

    public BookCreatureDB() {
        try {
            sessionFactory = new Configuration().configure("hibernate.cfg.xml").addAnnotatedClass(BookCreature.class)
                    .addAnnotatedClass(MagicCity.class).addAnnotatedClass(Ring.class).buildSessionFactory();

        } catch (Throwable e) {
            System.err.println("Ошибка инициализации SessionFactory: " + e);
            throw new RuntimeException(e);
        }
    }

    public boolean addNewBook(BookCreature e) {
        try(Session session = sessionFactory.openSession()){
            session.beginTransaction();
            session.save(e);
            session.getTransaction().commit();
            return true;
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
            return false;
        }
    }

    public void addNewCity(MagicCity city) {
        try(Session session = sessionFactory.openSession()){
            session.beginTransaction();
            session.save(city);
            session.getTransaction().commit();
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
        }
    }

    public void addNewRing(Ring ring) {
        try(Session session = sessionFactory.openSession()){
            session.beginTransaction();
            session.save(ring);
            session.getTransaction().commit();
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
        }
    }

    public List<BookCreature> getAllBooks() {
        try(Session session = sessionFactory.openSession()){
            session.beginTransaction();
            List<BookCreature> books = session.createQuery("FROM BookCreature", BookCreature.class).getResultList();
            session.getTransaction().commit();
            return books;
        } catch (Exception ex) {
            System.out.println("Ошибка при создании сессии:" + ex);
            return null;
        }
    }

    public List<MagicCity> getAllCities() {
        try(Session session = sessionFactory.openSession()){
            session.beginTransaction();
            List<MagicCity> cities = session.createQuery("FROM MagicCity ", MagicCity.class).getResultList();
            session.getTransaction().commit();
            return cities;
        } catch (Exception ex) {
            System.out.println("Ошибка при создании сессии:" + ex);
            return null;
        }
    }

    public BookCreature getBookById(long id) {
        try(Session session = sessionFactory.openSession()){
            session.beginTransaction();
            BookCreature book = (BookCreature) session.get(BookCreature.class, id);
            session.getTransaction().commit();
            return book;
        } catch (Exception ex) {
            System.out.println("Ошибка при создании сессии:" + ex);
            return null;
        }
    }

    public MagicCity getCityById(long id) {
        try(Session session = sessionFactory.openSession()){
            session.beginTransaction();
            MagicCity city = (MagicCity) session.get(MagicCity.class, id);
            session.getTransaction().commit();
            return city;
        } catch (Exception ex) {
            System.out.println("Ошибка при создании сессии:" + ex);
            return null;
        }
    }

    public Ring getRingById(long id) {
        try(Session session = sessionFactory.openSession()){
            session.beginTransaction();
            Ring ring = (Ring) session.get(Ring.class, id);
            session.getTransaction().commit();
            return ring;
        } catch (Exception ex) {
            System.out.println("Ошибка при создании сессии:" + ex);
            return null;
        }
    }

    public void modifyCity(MagicCity city) {
        try(Session session = sessionFactory.openSession()){
            session.beginTransaction();
            session.update(city);
            session.getTransaction().commit();
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
        }
    }

    public void modifyRing(Ring ring) {
        try(Session session = sessionFactory.openSession()){
            session.beginTransaction();
            session.update(ring);
            session.getTransaction().commit();
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
        }
    }

    public void modifyBook(BookCreature book) {
        try(Session session = sessionFactory.openSession()){
            session.beginTransaction();
            session.update(book);
            session.getTransaction().commit();
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
        }
    }

    public boolean deleteBook(BookCreature book) {
        try(Session session = sessionFactory.openSession()){
            session.beginTransaction();
            session.delete(book);
            session.getTransaction().commit();
            return true;
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
            return false;
        }
    }

    public boolean deleteCity(MagicCity city) {
        try(Session session = sessionFactory.openSession()){
            session.beginTransaction();
            session.delete(city);
            session.getTransaction().commit();
            return true;
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
            return false;
        }
    }


}
