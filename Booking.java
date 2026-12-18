
package booking;

public class Booking {

    private int bookingId;
    private String customerName;
    private String seatNumber;
    private double amount;

    public Booking(int bookingId, String customerName,
                   String seatNumber, double amount) {
        this.bookingId = bookingId;
        this.customerName = customerName;
        this.seatNumber = seatNumber;
        this.amount = amount;
    }

    public int getBookingId() {
        return bookingId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public double getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return bookingId + " " + customerName + " "
                + seatNumber + " " + amount;
    }
}