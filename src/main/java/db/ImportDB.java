package db;

import model.BookCreature;
import model.ImportHistory;
import model.MagicCity;
import model.Ring;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import javax.ejb.EJB;
import javax.ejb.Stateful;
import javax.ejb.Stateless;
import java.util.List;

@Stateless
public class ImportDB {

    @EJB
    private HibernateUtil hibernateUtil;

    private Session session() {
        return hibernateUtil.getSessionFactory().getCurrentSession();
    }

    public void saveImportHistory(ImportHistory importHistory) {
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
            session.beginTransaction();
            session.save(importHistory);
            session.getTransaction().commit();
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
        }
    }

    public void addNewBook(BookCreature e) {
        session().save(e);
    }

    public void addNewCity(MagicCity e) {
        session().save(e);
    }

    public void addNewRing(Ring e) {
        session().save(e);
    }

    public MagicCity getCityById(Long id) {
        return session().get(MagicCity.class, id);
    }

    public Ring getRingById(Long id) {
        return session().get(Ring.class, id);
    }

    public List<ImportHistory> getAllImportHistory() {
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
            session.beginTransaction();
            List<ImportHistory> imports = session.createQuery("FROM ImportHistory", ImportHistory.class).getResultList();
            session.getTransaction().commit();
            return imports;
        } catch (Exception ex) {
            System.out.println("Ошибка при создании сессии:" + ex);
            return null;
        }
    }

    public ImportHistory getImportHistoryById(Long id) {
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
            session.beginTransaction();
            ImportHistory importHistory = session.get(ImportHistory.class, id);
            session.getTransaction().commit();
            return importHistory;
        } catch (Exception ex) {
            System.out.println("Ошибка при создании сессии:" + ex);
            return null;
        }
    }
}