package db;

import interceptors.LogCache;
import model.BookCreature;
import model.MagicCity;
import model.Ring;
import org.hibernate.Session;

import javax.ejb.EJB;
import javax.enterprise.context.RequestScoped;
import java.util.List;

@RequestScoped
public class BookCreatureDB {

    @EJB
    private HibernateUtil hibernateUtil;

    @LogCache
    public boolean addNewBook(BookCreature e) {
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
            session.beginTransaction();
            session.save(e);
            session.getTransaction().commit();
            return true;
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
            return false;
        }
    }

    @LogCache
    public void addNewCity(MagicCity city) {
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
            session.beginTransaction();
            session.save(city);
            session.getTransaction().commit();
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
        }
    }

    @LogCache
    public void addNewRing(Ring ring) {
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
            session.beginTransaction();
            session.save(ring);
            session.getTransaction().commit();
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
        }
    }

    @LogCache
    public List<BookCreature> getAllBooks() {
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
            session.beginTransaction();
            List<BookCreature> books = session.createQuery("FROM BookCreature", BookCreature.class).getResultList();
            session.getTransaction().commit();
            return books;
        } catch (Exception ex) {
            System.out.println("Ошибка при создании сессии:" + ex);
            return null;
        }
    }

    @LogCache
    public List<MagicCity> getAllCities() {
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
            session.beginTransaction();
            List<MagicCity> cities = session.createQuery("FROM MagicCity ", MagicCity.class).getResultList();
            session.getTransaction().commit();
            return cities;
        } catch (Exception ex) {
            System.out.println("Ошибка при создании сессии:" + ex);
            return null;
        }
    }

    @LogCache
    public BookCreature getBookById(long id) {
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
            session.beginTransaction();
            BookCreature book = (BookCreature) session.get(BookCreature.class, id);
            session.getTransaction().commit();
            return book;
        } catch (Exception ex) {
            System.out.println("Ошибка при создании сессии:" + ex);
            return null;
        }
    }

    @LogCache
    public MagicCity getCityById(long id) {
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
            session.beginTransaction();
            MagicCity city = (MagicCity) session.get(MagicCity.class, id);
            session.getTransaction().commit();
            return city;
        } catch (Exception ex) {
            System.out.println("Ошибка при создании сессии:" + ex);
            return null;
        }
    }

    @LogCache
    public Ring getRingById(long id) {
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
            session.beginTransaction();
            Ring ring = (Ring) session.get(Ring.class, id);
            session.getTransaction().commit();
            return ring;
        } catch (Exception ex) {
            System.out.println("Ошибка при создании сессии:" + ex);
            return null;
        }
    }

    @LogCache
    public void modifyCity(MagicCity city) {
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
            session.beginTransaction();
            session.update(city);
            session.getTransaction().commit();
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
        }
    }

    @LogCache
    public void modifyRing(Ring ring) {
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
            session.beginTransaction();
            session.update(ring);
            session.getTransaction().commit();
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
        }
    }

    @LogCache
    public void modifyBook(BookCreature book) {
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
            session.beginTransaction();
            session.update(book);
            session.getTransaction().commit();
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
        }
    }

    @LogCache
    public boolean deleteBook(BookCreature book) throws Exception{
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
            session.beginTransaction();
            session.delete(book);
            session.getTransaction().commit();
            return true;
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
            throw new Exception(ex);
        }
    }

    @LogCache
    public boolean deleteCity(MagicCity city) {
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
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
