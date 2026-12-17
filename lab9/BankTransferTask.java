import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BankTransferTask {

    static class Account {
        private final int id;
        private int balance;

        public Account(int id, int initialBalance) {
            this.id = id;
            this.balance = initialBalance;
        }

        public int getId() {
            return id;
        }

        public int getBalance() {
            return balance;
        }

        public void withdraw(int amount) {
            if (amount < 0 || balance < amount) {
                throw new IllegalArgumentException("Недостатньо коштів на рахунку #" + id);
            }
            balance -= amount;
        }

        public void deposit(int amount) {
            if (amount < 0) {
                throw new IllegalArgumentException("Сума поповнення не може бути від'ємною");
            }
            balance += amount;
        }
    }

    static class Bank {
        public void transfer(Account from, Account to, int amount) {
            if (from == null || to == null || amount <= 0 || from.getId() == to.getId()) {
                return;
            }

            Account firstLock = (from.getId() < to.getId()) ? from : to;
            Account secondLock = (from.getId() < to.getId()) ? to : from;

            synchronized (firstLock) {
                synchronized (secondLock) {
                    if (from.getBalance() >= amount) {
                        from.withdraw(amount);
                        to.deposit(amount);
                    }
                }
            }
        }
    }

    private static long calculateTotalBalance(List<Account> accounts) {
        long total = 0L;
        for (Account account : accounts) {
            synchronized (account) {
                total += account.getBalance();
            }
        }
        return total;
    }

    public static void main(String[] args) throws InterruptedException {
        final int accountCount = 200;
        final int maxInitialBalance = 10_000;
        final int transferThreads = 3_000;
        final int maxTransferAmount = 500;

        Random random = new Random();
        List<Account> accounts = new ArrayList<>(accountCount);
        for (int i = 0; i < accountCount; i++) {
            accounts.add(new Account(i, random.nextInt(maxInitialBalance + 1)));
        }

        long initialTotal = calculateTotalBalance(accounts);
        Bank bank = new Bank();

        ExecutorService executor = Executors.newFixedThreadPool(
                Math.min(64, Runtime.getRuntime().availableProcessors() * 8)
        );
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(transferThreads);

        for (int i = 0; i < transferThreads; i++) {
            final int fromIdx = random.nextInt(accountCount);
            final int toIdx = random.nextInt(accountCount);
            final int amount = 1 + random.nextInt(maxTransferAmount);

            executor.submit(() -> {
                try {
                    startGate.await();
                    bank.transfer(accounts.get(fromIdx), accounts.get(toIdx), amount);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneGate.countDown();
                }
            });
        }

        startGate.countDown();
        doneGate.await();
        executor.shutdown();

        long finalTotal = calculateTotalBalance(accounts);

        System.out.println("Кількість рахунків: " + accountCount);
        System.out.println("Кількість паралельних переказів: " + transferThreads);
        System.out.println("Сума в банку ДО переказів:    " + initialTotal);
        System.out.println("Сума в банку ПІСЛЯ переказів: " + finalTotal);
        System.out.println("Суми збігаються: " + (initialTotal == finalTotal));
    }
}
