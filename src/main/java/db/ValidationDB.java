package db;

import model.BookCreature;
import model.Coordinates;
import model.MagicCity;
import model.Ring;
import org.hibernate.Session;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import java.util.ArrayList;
import java.util.List;

@Stateless
public class ValidationDB {

    @EJB
    private HibernateUtil hibernateUtil;

//    private Session session() {
//        return hibernateUtil.getSessionFactory().getCurrentSession();
//    }

    public BookCreature validateName(BookCreature bookCreature) {
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
            session.beginTransaction();
            BookCreature existing = session.createQuery(
                            "SELECT bc FROM BookCreature bc " +
                                    "WHERE bc.name = :name " +
                                    "AND bc.creatureLocation.id = :cityId " +
                                    "AND bc.id <> :id",
                            BookCreature.class)
                    .setParameter("name", bookCreature.getName())
                    .setParameter("cityId", bookCreature.getCreatureLocation().getId())
                    .setParameter("id", bookCreature.getId() == null ? -1L : bookCreature.getId())
                    .setMaxResults(1)
                    .uniqueResult();
            session.getTransaction().commit();
            return existing;
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
            return null;
        }
    }

    public List<BookCreature> validateRing(Ring ring) {
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
            session.beginTransaction();
            List<BookCreature> creatures = session.createQuery(
                            "SELECT bc FROM BookCreature bc WHERE bc.ring.id = :ringId",
                            BookCreature.class
                    )
                    .setParameter("ringId", ring.getId())
                    .setMaxResults(10)
                    .getResultList();
            session.getTransaction().commit();
            return creatures;
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
            return new ArrayList<>();
        }
    }

    public BookCreature validateCoordinates(BookCreature bookCreature) {
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
            session.beginTransaction();
            Coordinates coords = bookCreature.getCoordinates();
            BookCreature sameCoordinates = session.createQuery(
                            "SELECT bc FROM BookCreature bc " +
                                    "WHERE bc.coordinates.x = :x " +
                                    "AND bc.coordinates.y = :y "+
                                    "AND bc.id <> :id",
                            BookCreature.class
                    )
                    .setParameter("x", coords.getX())
                    .setParameter("y", coords.getY())
                    .setParameter("id", bookCreature.getId() == null ? -1L : bookCreature.getId())
                    .setMaxResults(1)
                    .uniqueResult();
            session.getTransaction().commit();
            return sameCoordinates;
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
            return null;
        }
    }

    public MagicCity validateCity(MagicCity city) {
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
            session.beginTransaction();
            return session.createQuery(
                            "FROM MagicCity c WHERE c.name = :name " +
                            "AND c.id <> :id",
                            MagicCity.class
                    )
                    .setParameter("name", city.getName())
                    .setParameter("id", city.getId() == null ? -1L : city.getId())
                    .setMaxResults(1)
                    .uniqueResult();
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
            return null;
        }
    }

    public Ring validateRingName(Ring ring) {
        try(Session session = hibernateUtil.getSessionFactory().openSession()){
            session.beginTransaction();
            return session.createQuery(
                            "FROM Ring r WHERE r.name = :name " +
                                    "AND r.id <> :id",
                            Ring.class
                    )
                    .setParameter("name", ring.getName())
                    .setParameter("id", ring.getId() == null ? -1L : ring.getId())
                    .setMaxResults(1)
                    .uniqueResult();
        } catch (Exception ex){
            System.out.println("Ошибка при создании сессии:" + ex);
            return null;
        }
    }


}
