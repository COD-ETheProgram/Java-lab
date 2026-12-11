import java.time.LocalDate;

public class AccumulativeTravelCard extends TravelCard {
    private double balance;

    public AccumulativeTravelCard(String id, CardCategory category, double initialBalance) {
        super(id, category);
        if (category != CardCategory.REGULAR) {
            throw new IllegalArgumentException("Помилка: Накопичувальна картка може бути тільки звичайного типу!");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Помилка: Початковий баланс не може бути від'ємним!");
        }
        this.balance = initialBalance;
    }

    public void topUp(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сума поповнення має бути більшою за 0.");
        }
        this.balance += amount;
    }

    public double getBalance() {
        return balance;
    }

    @Override
    public String getCardTypeDescription() {
        return getCategory().getTitle() + " (Накопичувальна)";
    }

    @Override
    public boolean validateAndUse(LocalDate currentDate, double fareCost) {
        if (balance >= fareCost) {
            balance -= fareCost;
            return true;
        }
        return false;
    }
}
