import java.time.LocalDate;

public class TermTravelCard extends TravelCard {
    private final CardDuration duration;
    private final LocalDate expirationDate;

    public TermTravelCard(String id, CardCategory category, CardDuration duration, LocalDate issueDate) {
        super(id, category);
        this.duration = duration;
        this.expirationDate = issueDate.plusDays(duration.getDays());
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    @Override
    public String getCardTypeDescription() {
        return getCategory().getTitle() + " (" + duration.getTitle() + ")";
    }

    @Override
    public boolean validateAndUse(LocalDate currentDate, double fareCost) {
        return !currentDate.isAfter(expirationDate);
    }
}
