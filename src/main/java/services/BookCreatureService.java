package services;

import db.BookCreatureDB;
import model.BookCreature;
import model.BookCreatureType;
import model.MagicCity;
import model.Ring;

import javax.annotation.ManagedBean;
import javax.ejb.Stateless;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


@Stateless
public class BookCreatureService {

    @Inject
    BookCreatureDB bookCreatureDB;

    public BookCreature creation(BookCreature bookCreature) {
        if (bookCreature.getCreatureLocation() != null) {
            MagicCity city;
            if (bookCreature.getCreatureLocation().getId() == null || findCityByBook(bookCreature) == null) {
                city = bookCreature.getCreatureLocation();
                if (city.getId() == null){
                    bookCreatureDB.addNewCity(city);
                } else {
                    if (findCityById(city.getId()) == null) {
                        bookCreatureDB.addNewCity(city);
                    }
                }
            } else {
                city = findCityById(bookCreature.getCreatureLocation().getId());
            }
            bookCreature.setCreatureLocation(city);
        }
        if (bookCreature.getRing() != null) {
            Ring ring;
            if (bookCreature.getRing().getId() == null || findRingByBook(bookCreature) == null) {
                ring = bookCreature.getRing();
                if (ring.getId() == null){
                    bookCreatureDB.addNewRing(ring);
                } else {
                    if (findRingById(ring.getId()) == null) {
                        bookCreatureDB.addNewRing(ring);
                    }
                }
            } else {
                ring = findRingById(bookCreature.getRing().getId());
            }
            bookCreature.setRing(ring);
        }
        var res = bookCreatureDB.addNewBook(bookCreature);
        if (res) {
            return bookCreature;
        }
        return null;
    }

    public List<BookCreature> getAllBooks() {
        var list = bookCreatureDB.getAllBooks();
        return list;
    }

    public boolean modify(BookCreature bookCreatureNew) {
        BookCreature bookCreatureOld = findById(bookCreatureNew.getId());
        if (bookCreatureOld != null) {
            if (bookCreatureOld.equals(bookCreatureNew)) {return false;}
            MagicCity cityOld = bookCreatureOld.getCreatureLocation();
            MagicCity cityNew = bookCreatureNew.getCreatureLocation();
            if (Objects.nonNull(cityOld) && Objects.nonNull(cityNew) &&!Objects.equals(cityOld, cityNew)) {
                if (cityOld.getId() == cityNew.getId()) {
                    bookCreatureDB.modifyCity(cityNew);
                } else {
                    if (cityNew != null && findCityByBook(bookCreatureNew) == null) {bookCreatureNew.setCreatureLocation(null); cityNew = null;}
                    if (Objects.nonNull(cityNew) && findCityByBook(bookCreatureNew) == null) {return false;}
                }
            }
            Ring ringOld = bookCreatureOld.getRing();
            Ring ringNew = bookCreatureNew.getRing();
            if (Objects.nonNull(ringOld) && Objects.nonNull(ringNew) && !Objects.equals(ringOld, ringNew)) {
                if (ringOld.getId() == ringNew.getId()) {
                    bookCreatureDB.modifyRing(ringNew);
                } else {
                    if (ringNew != null && findRingByBook(bookCreatureNew) == null) {bookCreatureNew.setRing(null); ringNew = null;}
                    if (Objects.nonNull(ringNew) && findRingByBook(bookCreatureNew) == null) {return false;}
                }
            }

            bookCreatureDB.modifyBook(bookCreatureNew);
            return true;

        }
        return false;
    }

    public boolean deleteBook(BookCreature bookCreature) throws Exception{
        if (bookCreature.getRing() != null &&
                bookCreature.getRing().getId() != null &&
                findRingByBook(bookCreature) == null) {
            bookCreature.setRing(null);
        }
        if (bookCreature.getCreatureLocation() != null &&
                bookCreature.getCreatureLocation().getId() == null
                && findCityByBook(bookCreature) == null) {
            bookCreature.setCreatureLocation(null);
        }
        var res = false;
        if (findById(bookCreature.getId()) != null) {
             res = bookCreatureDB.deleteBook(bookCreature);
        }
        return res;
    }

    public List<BookCreature> getBooksByRingsRule(Ring ring) {
        List<BookCreature> allBooks = bookCreatureDB.getAllBooks();
        List<BookCreature> res = new ArrayList<>();
        for (BookCreature book : allBooks) {
            if (book.getRing() != null && ring.compareTo(book.getRing()) > 0) {
                res.add(book);
            }
        }
        return res;
    }

    public List<BookCreature> getBooksByNameRule(String substr) {
        List<BookCreature> allBooks = bookCreatureDB.getAllBooks();
        List<BookCreature> res = new ArrayList<>();
        for (BookCreature book : allBooks) {
            if (book.getName().startsWith(substr)) {
                res.add(book);
            }
        }
        return res;
    }

    public List<BookCreature> getBooksByAttackLevelRule(float value) {
        List<BookCreature> allBooks = bookCreatureDB.getAllBooks();
        List<BookCreature> res = new ArrayList<>();
        for (BookCreature book : allBooks) {
            if (book.getAttackLevel() > value) {
                res.add(book);
            }
        }
        return res;
    }

    public List<BookCreature> exchangeRings(long id1, long id2) {
        BookCreature book1 = findById(id1);
        BookCreature book2 = findById(id2);
        if (book1 != null && book2 != null) {
            var temp = book1.getRing();
            book1.setRing(book2.getRing());
            book2.setRing(temp);
            bookCreatureDB.modifyBook(book1);
            bookCreatureDB.modifyBook(book2);
            List<BookCreature> res = new ArrayList<>();
            res.add(book1);
            res.add(book2);
            return res;
        } else {
            return null;
        }
    }

    public boolean elfCitiesDestroy(long city_id) {
        if (city_id != 0L){
            var res = changeCities(city_id);
            if (!res){return false;}
        } else {removeCitiesFromBooks();}

        List<MagicCity> cities = bookCreatureDB.getAllCities();
        if (cities != null) {
            for (MagicCity city : cities) {
                if (city != null && city.getGovernor() == BookCreatureType.ELF) {
                    bookCreatureDB.deleteCity(city);
                }
            }
            return true;
        }
        return false;
    }

    private boolean changeCities(long city_id) {
        MagicCity newCity = bookCreatureDB.getCityById(city_id);
        if (newCity != null && newCity.getGovernor() != BookCreatureType.ELF) {
            List<BookCreature> allBooks = bookCreatureDB.getAllBooks();
            for (BookCreature book : allBooks) {
                if (book.getCreatureLocation() != null && book.getCreatureLocation().getGovernor() == BookCreatureType.ELF) {
                    book.setCreatureLocation(newCity);
                    bookCreatureDB.modifyBook(book);
                }
            }
            return true;
        }
        return false;
    }

    private void removeCitiesFromBooks() {
        List<BookCreature> allBooks = bookCreatureDB.getAllBooks();
        for (BookCreature book : allBooks) {
            if (book.getCreatureLocation().getGovernor() == BookCreatureType.ELF) {
                book.setCreatureLocation(null);
                bookCreatureDB.modifyBook(book);
            }
        }
    }

    private BookCreature findById(long id) {
        return bookCreatureDB.getBookById(id);
    }
    
    private MagicCity findCityByBook(BookCreature bookCreature) {
        if (bookCreature.getCreatureLocation().getId() == null){return null;}
        return bookCreatureDB.getCityById(bookCreature.getCreatureLocation().getId());
    }
    
    private Ring findRingByBook(BookCreature bookCreature) {
        if (bookCreature.getRing().getId() == null){return null;}
        return bookCreatureDB.getRingById(bookCreature.getRing().getId());
    }

    private MagicCity findCityById(long id) {
        return bookCreatureDB.getCityById(id);
    }

    private Ring findRingById(long id) {
        return bookCreatureDB.getRingById(id);
    }
}
