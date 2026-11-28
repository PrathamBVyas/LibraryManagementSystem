public class ReservationNotAllowedException extends LibraryException {
    private ReservationNotAllowedException(String message) {
        super(message);
    }

    public static ReservationNotAllowedException available(String id) {
        return new ReservationNotAllowedException(id + " is available");
    }

    public static ReservationNotAllowedException alreadyHolds(String memberId, String id) {
        return new ReservationNotAllowedException(memberId + " already has " + id);
    }

    public static ReservationNotAllowedException alreadyReserved(String memberId, String id) {
        return new ReservationNotAllowedException(memberId + " already reserved " + id);
    }
}
