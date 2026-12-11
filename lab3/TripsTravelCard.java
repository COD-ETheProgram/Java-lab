import java.time.LocalDate;

public class TripsTravelCard extends TravelCard {
    private final TripsPackage tripsPackage;
    private int remainingTrips;

    public TripsTravelCard(String id, CardCategory category, TripsPackage tripsPackage) {
        super(id, category);
        this.tripsPackage = tripsPackage;
        this.remainingTrips = tripsPackage.getTrips();
    }

    public int getRemainingTrips() {
        return remainingTrips;
    }

    @Override
    public String getCardTypeDescription() {
        return getCategory().getTitle() + " (" + tripsPackage.getTitle() + ")";
    }

    @Override
    public boolean validateAndUse(LocalDate currentDate, double fareCost) {
        if (remainingTrips > 0) {
            remainingTrips--;
            return true;
        }
        return false;
    }
}
