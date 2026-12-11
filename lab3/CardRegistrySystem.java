import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class CardRegistrySystem {
    private final Map<String, TravelCard> issuedCards = new HashMap<>();
    private int idCounter = 1000;

    private String generateId() {
        return "TRAM-" + (++idCounter);
    }

    public TermTravelCard issueTermCard(CardCategory category, CardDuration duration, LocalDate issueDate) {
        String id = generateId();
        TermTravelCard card = new TermTravelCard(id, category, duration, issueDate);
        issuedCards.put(id, card);
        return card;
    }

    public TripsTravelCard issueTripsCard(CardCategory category, TripsPackage tripsPackage) {
        String id = generateId();
        TripsTravelCard card = new TripsTravelCard(id, category, tripsPackage);
        issuedCards.put(id, card);
        return card;
    }

    public AccumulativeTravelCard issueAccumulativeCard(CardCategory category, double initialBalance) {
        String id = generateId();
        AccumulativeTravelCard card = new AccumulativeTravelCard(id, category, initialBalance);
        issuedCards.put(id, card);
        return card;
    }

    public boolean isCardRegistered(String id) {
        return issuedCards.containsKey(id);
    }
}
