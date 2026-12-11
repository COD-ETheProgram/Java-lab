import java.time.LocalDate;

public class TurnstileSimulation {
    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 11, 28);
        double singleRidePrice = 8.0;

        CardRegistrySystem registry = new CardRegistrySystem();
        Turnstile turnstile = new Turnstile(registry, singleRidePrice, today);

        System.out.println("--- 1. Випуск карток у системі ---");
        TermTravelCard pupilMonthCard = registry.issueTermCard(CardCategory.PUPIL, CardDuration.ONE_MONTH, today);
        TripsTravelCard student5TripsCard = registry.issueTripsCard(CardCategory.STUDENT, TripsPackage.FIVE);
        AccumulativeTravelCard regularAccumCard = registry.issueAccumulativeCard(CardCategory.REGULAR, 15.0);

        try {
            registry.issueAccumulativeCard(CardCategory.STUDENT, 50.0);
        } catch (IllegalArgumentException e) {
            System.out.println("[Система] Очікувана заборона: " + e.getMessage());
        }

        System.out.println("\n--- 2. Тестування проходів через турнікет ---");
        turnstile.processCard(pupilMonthCard);

        turnstile.processCard(regularAccumCard);
        turnstile.processCard(regularAccumCard);

        regularAccumCard.topUp(20.0);
        System.out.println("[Поповнення] Баланс картки " + regularAccumCard.getId() + " тепер: " + regularAccumCard.getBalance() + " грн.");
        turnstile.processCard(regularAccumCard);

        for (int i = 1; i <= 6; i++) {
            turnstile.processCard(student5TripsCard);
        }

        turnstile.setCurrentDate(today.plusMonths(2));
        turnstile.processCard(pupilMonthCard);

        pupilMonthCard.setCorrupted(true);
        turnstile.processCard(pupilMonthCard);

        turnstile.printSummaryStatistics();
        turnstile.printStatisticsByCardType();
    }
}
