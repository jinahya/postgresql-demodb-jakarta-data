package com.github.jinahya.postgresql.demodb.persistence;

/**
 * Sets, for the tests of the repositories, the associations which the entities keep package-private: upstream's
 * entities set them through their factories ({@link Route#of(RouteId, AirportData, AirportData, AirplaneData)},
 * {@link Ticket#of(Booking, String)}), which a test that starts from a randomized instance cannot use.
 */
public final class __Entity_TestUtils {

    /**
     * Sets the airports and the airplane of the specified route.
     *
     * @param route     the route.
     * @param departure the airport of departure.
     * @param arrival   the airport of arrival.
     * @param airplane  the airplane.
     */
    public static void setAssociations(final Route route, final AirportData departure,
                                       final AirportData arrival, final AirplaneData airplane) {
        route.setDepartureAirportData(departure);
        route.setArrivalAirportData(arrival);
        route.setAirplaneData(airplane);
    }

    /**
     * Sets the booking of the specified ticket.
     *
     * @param ticket  the ticket.
     * @param booking the booking.
     */
    public static void setBooking(final Ticket ticket, final Booking booking) {
        ticket.setBooking(booking);
    }

    private __Entity_TestUtils() {
        throw new AssertionError("instantiation is not allowed");
    }
}
