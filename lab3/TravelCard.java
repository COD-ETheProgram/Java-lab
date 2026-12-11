import java.time.LocalDate;

public abstract class TravelCard {
    private final String id;
    private final CardCategory category;
    private boolean corrupted;

    protected TravelCard(String id, CardCategory category) {
        this.id = id;
        this.category = category;
        this.corrupted = false;
    }

    public String getId() {
        return id;
    }

    public CardCategory getCategory() {
        return category;
    }

    public boolean isCorrupted() {
        return corrupted;
    }

    public void setCorrupted(boolean corrupted) {
        this.corrupted = corrupted;
    }

    public abstract String getCardTypeDescription();

    public abstract boolean validateAndUse(LocalDate currentDate, double fareCost);
}
