package pk1;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import pk1.DomainLayer.*;
import pk1.ServiceLayer.*;
import pk1.PersistenceLayer.OrderRepository;
import java.util.*;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static pk1.DomainLayer.Order.OrderStatus.*;

class OrderRepositoryTest {
    Order order() { return new Order(901, new Customer(1,"Test","test@example.com","Nablus"), new Restaurant(1,"Test",true,new ArrayList<>()), "Nablus"); }

    OrderRepository repo=new OrderRepository();
    @BeforeEach void reset(){repo.clear();}
    @AfterEach void cleanup(){repo.clear();}
    @Test void saveAndFind(){Order o=order(); repo.save(o); assertSame(o,repo.findById(901)); assertNull(repo.findById(999)); assertTrue(repo.findAll().contains(o));}
    @Test void deleteAndClear(){Order o=order(); repo.save(o); assertTrue(repo.delete(o)); assertFalse(repo.delete(o)); repo.save(o); repo.clear(); assertTrue(repo.findAll().isEmpty());}
    @Test void rejectsNull(){assertThrows(IllegalArgumentException.class,()->repo.save(null));}
    @Test void sharedStorage(){Order o=order(); repo.save(o); assertSame(o,new OrderRepository().findById(901));}

}
