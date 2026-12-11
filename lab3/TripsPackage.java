public enum TripsPackage {
    FIVE(5, "На 5 поїздок"),
    TEN(10, "На 10 поїздок");

    private final int trips;
    private final String title;

    TripsPackage(int trips, String title) {
        this.trips = trips;
        this.title = title;
    }

    public int getTrips() {
        return trips;
    }

    public String getTitle() {
        return title;
    }
}
