import java.util.InputMismatchException;
import java.util.Scanner;

/* ---------- User-defined checked exception ---------- */
class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String message) {
        super(message);
    }
}

/* ---------- Shared resource: synchronized methods ---------- */
class BankAccount {
    public static final double LIMIT = 500000; // maximum single withdrawal (MWK)

    private final String holder;
    private double balance;
    private boolean depositsFinished = false;

    public BankAccount(String holder, double openingBalance) {
        this.holder = holder;
        this.balance = openingBalance;
    }

    public synchronized void deposit(double amount) {
        balance += amount;
        System.out.printf("[DEPOSIT ] MWK %,.2f added.     Balance: MWK %,.2f%n", amount, balance);
        notifyAll(); // wake the withdrawer if it is waiting
    }

    public synchronized void withdraw(double amount)
            throws InsufficientFundsException, InterruptedException {
        if (amount > LIMIT) {
            throw new InsufficientFundsException(
                    String.format("MWK %,.2f exceeds the withdrawal limit of MWK %,.2f", amount, LIMIT));
        }
        // Inter-thread communication: wait until the depositor adds enough money
        while (balance < amount && !depositsFinished) {
            System.out.printf("[WAITING ] Need MWK %,.2f but balance is MWK %,.2f. Withdrawer waits...%n",
                    amount, balance);
            wait();
        }
        if (balance < amount) { // depositor has finished, so no more money is coming
            throw new InsufficientFundsException(
                    String.format("Balance MWK %,.2f is too low for MWK %,.2f and no more deposits are coming",
                            balance, amount));
        }
        balance -= amount;
        System.out.printf("[WITHDRAW] MWK %,.2f taken.     Balance: MWK %,.2f%n", amount, balance);
    }

    public synchronized void closeDeposits() {
        depositsFinished = true;
        notifyAll(); // make sure the withdrawer is never stuck waiting forever
    }

    public synchronized double getBalance() {
        return balance;
    }

    public String getHolder() {
        return holder;
    }
}

/* ---------- Depositor: extends Thread ---------- */
class Depositor extends Thread {
    private final BankAccount account;
    private final double[] amounts = {30000, 40000, 50000, 60000, 70000};

    public Depositor(BankAccount account) {
        super("Depositor");
        this.account = account;
    }

    @Override
    public void run() {
        try {
            for (double amount : amounts) {
                account.deposit(amount);
                Thread.sleep(300); // short delay between transactions
            }
        } catch (InterruptedException e) {
            System.out.println("Depositor interrupted.");
        } finally {
            account.closeDeposits();
        }
    }
}

/* ---------- Withdrawer: implements Runnable ---------- */
class Withdrawer implements Runnable {
    private final BankAccount account;
    private final double[] amounts = {20000, 50000, 80000, 600000, 100000, 30000};

    public Withdrawer(BankAccount account) {
        this.account = account;
    }

    @Override
    public void run() {
        for (double amount : amounts) {
            try {
                account.withdraw(amount);
                Thread.sleep(200);
            } catch (InsufficientFundsException e) {
                System.out.println("[REFUSED ] " + e.getMessage());
            } catch (InterruptedException e) {
                System.out.println("Withdrawer interrupted.");
                return;
            }
        }
    }
}

/* ---------- Main class ---------- */
public class BankSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        try {
            System.out.print("Enter account holder's name: ");
            String name = sc.nextLine().trim();

            double opening;
            while (true) {
                try {
                    System.out.print("Enter opening balance (MWK): ");
                    opening = sc.nextDouble();
                    if (opening < 0) {
                        System.out.println("Balance cannot be negative. Try again.");
                        continue;
                    }
                    break;
                } catch (InputMismatchException e) {
                    System.out.println("Invalid input: please enter a number like 25000.");
                    sc.nextLine(); // discard the bad token
                }
            }

            BankAccount account = new BankAccount(name, opening);
            System.out.printf("%nAccount holder: %s | Opening balance: MWK %,.2f%n%n", name, opening);

            Depositor depositor = new Depositor(account);
            Thread withdrawer = new Thread(new Withdrawer(account), "Withdrawer");

            depositor.setPriority(Thread.MAX_PRIORITY); // 10
            withdrawer.setPriority(Thread.NORM_PRIORITY - 2); // 3

            depositor.start();
            withdrawer.start();

            try {
                depositor.join();   // main waits for both threads
                withdrawer.join();
            } catch (InterruptedException e) {
                System.out.println("Main thread interrupted.");
            }

            System.out.printf("%nFINAL BALANCE for %s: MWK %,.2f%n", name, account.getBalance());
        } finally {
            System.out.println("Thank you for using the Bank Account System. Goodbye!");
            sc.close();
        }
    }
}