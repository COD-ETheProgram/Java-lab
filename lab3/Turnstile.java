import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class Turnstile {
    private final CardRegistrySystem registry;
    private final double fareCost;
    private LocalDate currentDate;

    private int totalAllowed = 0;
    private int totalDenied = 0;
    private final Map<String, Integer> allowedByType = new LinkedHashMap<>();
    private final Map<String, Integer> deniedByType = new LinkedHashMap<>();

    public Turnstile(CardRegistrySystem registry, double fareCost, LocalDate currentDate) {
        this.registry = registry;
        this.fareCost = fareCost;
        this.currentDate = currentDate;
    }

    public void setCurrentDate(LocalDate currentDate) {
        this.currentDate = currentDate;
    }

    public boolean processCard(TravelCard card) {
        if (card == null || card.isCorrupted()) {
            recordDenied("Нечитабельна / пошкоджена картка", "Помилка зчитування даних з картки");
            return false;
        }

        String cardType = card.getCardTypeDescription();

        if (!registry.isCardRegistered(card.getId())) {
            recordDenied(cardType, "Картка [" + card.getId() + "] не знайдена в реєстрі системи");
            return false;
        }

        boolean success = card.validateAndUse(currentDate, fareCost);
        if (success) {
            totalAllowed++;
            allowedByType.put(cardType, allowedByType.getOrDefault(cardType, 0) + 1);
            System.out.println("[ДОЗВОЛЕНО] Картка " + card.getId() + " (" + cardType + "). Прохід відкрито.");
            return true;
        } else {
            recordDenied(cardType, "Картка [" + card.getId() + "] прострочена або недостатньо коштів/поїздок");
            return false;
        }
    }

    private void recordDenied(String cardType, String reason) {
        totalDenied++;
        deniedByType.put(cardType, deniedByType.getOrDefault(cardType, 0) + 1);
        System.out.println("[ВІДМОВА] " + reason + " (" + cardType + ").");
    }

    public void printSummaryStatistics() {
        System.out.println("\n=== СУМАРНА СТАТИСТИКА ТУРНІКЕТУ ===");
        System.out.println("Усього проходів дозволено: " + totalAllowed);
        System.out.println("Усього відмов у проході:  " + totalDenied);
        System.out.println("Загальна кількість спроб: " + (totalAllowed + totalDenied));
    }

    public void printStatisticsByCardType() {
        System.out.println("\n=== СТАТИСТИКА ЗА ТИПАМИ ПРОЇЗНИХ КАРТОК ===");
        Set<String> allTypes = new LinkedHashSet<>();
        allTypes.addAll(allowedByType.keySet());
        allTypes.addAll(deniedByType.keySet());

        if (allTypes.isEmpty()) {
            System.out.println("Дані про проходи відсутні.");
            return;
        }

        for (String type : allTypes) {
            int allowed = allowedByType.getOrDefault(type, 0);
            int denied = deniedByType.getOrDefault(type, 0);
            System.out.printf("%-40s | Дозволено: %-3d | Відмов: %-3d%n", type, allowed, denied);
        }
    }
}
