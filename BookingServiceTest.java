
package booking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookingServiceTest {

    @Mock
    BookingDao bookingDao;

    @Mock
    PaymentGateway paymentGateway;

    @InjectMocks
    BookingService bookingService;

    Booking booking;

    @BeforeEach
    void setUp() {
        booking = new Booking(
                101, "Asha", "A1", 2500
        );
    }

    // Task 2 - Successful booking

    @Test
    void testSuccessfulBooking() {

        when(paymentGateway.processPayment(2500))
                .thenReturn(true);

        boolean result = bookingService.bookTicket(booking);

        assertTrue(result);

        verify(paymentGateway).processPayment(2500);
        verify(bookingDao).save(booking);
    }

    // Task 2 - Payment failure

    @Test
    void testPaymentFailure() {

        when(paymentGateway.processPayment(2500))
                .thenReturn(false);

        boolean result = bookingService.bookTicket(booking);

        assertFalse(result);

        verify(bookingDao, never()).save(booking);
    }

    // Task 2 - Database failure

    @Test
    void testDatabaseFailure() {

        when(paymentGateway.processPayment(2500))
                .thenReturn(true);

        doThrow(new RuntimeException("Database error"))
                .when(bookingDao).save(booking);

        assertThrows(RuntimeException.class,
                () -> bookingService.bookTicket(booking));
    }

    // Task 3 - Verify interactions

    @Test
    void testPaymentCalledOnce() {

        when(paymentGateway.processPayment(2500))
                .thenReturn(true);

        bookingService.bookTicket(booking);

        verify(paymentGateway, times(1))
                .processPayment(2500);
    }

    // Task 3 - ArgumentCaptor

    @Test
    void testArgumentCaptor() {

        when(paymentGateway.processPayment(2500))
                .thenReturn(true);

        bookingService.bookTicket(booking);

        ArgumentCaptor<Booking> captor =
                ArgumentCaptor.forClass(Booking.class);

        verify(bookingDao).save(captor.capture());

        assertEquals("Asha",
                captor.getValue().getCustomerName());
    }

    // Task 4 - Optional method

    @Test
    void testGetBooking() {

        when(bookingDao.findById(101))
                .thenReturn(Optional.of(booking));

        Optional<Booking> result =
                bookingService.getBooking(101);

        assertTrue(result.isPresent());

        assertEquals("Asha",
                result.get().getCustomerName());
    }

    // Task 4 - Stream method

    @Test
    void testBookingsByCustomer() {

        Booking b1 = new Booking(
                101, "Asha", "A1", 2500);

        Booking b2 = new Booking(
                102, "Rahul", "A2", 3000);

        Booking b3 = new Booking(
                103, "Asha", "A3", 2000);

        when(bookingDao.findAll())
                .thenReturn(List.of(b1, b2, b3));

        List<Booking> result =
                bookingService.getBookingsByCustomer("Asha");

        assertEquals(2, result.size());

        assertTrue(result.stream()
                .allMatch(b -> b.getCustomerName().equals("Asha")));
    }

    // Task 5 - Normal seat availability test

    @Test
    void testSeatAvailability() {

        assertTrue(bookingService.isSeatAvailable(5));
        assertFalse(bookingService.isSeatAvailable(0));
        assertFalse(bookingService.isSeatAvailable(-1));
    }

    // Task 5 - Parameterized test

    @ParameterizedTest
    @CsvSource({
            "5, true",
            "3, true",
            "1, true",
            "0, false",
            "-1, false"
    })
    void testSeatAvailabilityParameterized(
            int seats, boolean expected) {

        boolean result =
                bookingService.isSeatAvailable(seats);

        assertEquals(expected, result);
    }
}
