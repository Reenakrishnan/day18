
package booking;

import java.util.List;
import java.util.Optional;

public interface BookingDao {

    void save(Booking booking);

    Optional<Booking> findById(int bookingId);

    List<Booking> findAll();
}