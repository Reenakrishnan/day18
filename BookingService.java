
package booking;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class BookingService {

    private BookingDao bookingDao;
    private PaymentGateway paymentGateway;

    public boolean bookTicket(Booking booking) {

        boolean paymentStatus =
                paymentGateway.processPayment(booking.getAmount());

        if (!paymentStatus) {
            return false;
        }

        bookingDao.save(booking);

        return true;
    }

    public Optional<Booking> getBooking(int bookingId) {
        return bookingDao.findById(bookingId);
    }

    public List<Booking> getBookingsByCustomer(String name) {

        return bookingDao.findAll()
                .stream()
                .filter(b -> b.getCustomerName().equals(name))
                .collect(Collectors.toList());
    }

    public boolean isSeatAvailable(int availableSeats) {
        return availableSeats > 0;
    }
}