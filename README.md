# Programming in Java (351 CS 2204): Assignment 1 & 2
# Full name: Goodreach Chavula
# Registration number: 26313351002
# Department of Computer Science and Information Technology, DMI St. John the Baptist University, Mangochi

# Question 1: Exception Handling, Multithreading and Applets

# Introduction
Real programs must cope with bad input, do several jobs at once, and sometimes run inside a web page. Java supports all three through exception handling, multithreading and applets. This essay explains these topics through Program 1, a bank account shared by a depositor thread and a withdrawer thread, and a small applet that displays the account holder and bank name.
# Exception handling
An exception is an event that interrupts the normal flow of a program. Java handles exceptions with try, catch, finally, throw and throws. Code that may fail goes in a try block, a matching catch block handles the error, and a finally block always runs, so it is a good place for clean-up or a closing message.
In the program, the opening balance is read with a Scanner. If the user types text instead of a number, nextDouble() throws an InputMismatchException, which is caught so the user can try again:

    '''try {
        opening = sc.nextDouble();
    } catch (InputMismatchException e) {
        System.out.println("Invalid input: please enter a number.");
        sc.nextLine(); // discard the bad token
    } finally {
        System.out.println("Thank you for using the Bank Account System.");
    }'''

    
Java also lets programmers create their own exceptions. InsufficientFundsException extends Exception, so it is a checked exception: the compiler forces callers to handle it or declare it. The withdraw() method declares it with throws and raises it with throw when the amount is above the MWK 500,000 limit:

    '''class InsufficientFundsException extends Exception {
        public InsufficientFundsException(String message) { super(message); }
    }
    
    public synchronized void withdraw(double amount)
            throws InsufficientFundsException, InterruptedException {
        if (amount > LIMIT) {
            throw new InsufficientFundsException("Amount exceeds the withdrawal limit");
        }
        // ...
    }'''
# Multithreading
A thread is a separate path of execution inside a program. Java creates threads in two ways: by extending the Thread class or by implementing the Runnable interface. The depositor extends Thread, and the withdrawer implements Runnable, which is then passed to a Thread object:

    '''class Depositor extends Thread {
        public void run() { /* five deposits with sleep(300) */ }
    }
    class Withdrawer implements Runnable {
        public void run() { /* withdrawals with sleep(200) */ }
    }

    Depositor depositor = new Depositor(account);
    Thread withdrawer = new Thread(new Withdrawer(account));
    depositor.setPriority(Thread.MAX_PRIORITY);
    withdrawer.setPriority(Thread.NORM_PRIORITY - 2);
    depositor.start();
    withdrawer.start();'''

Each thread pauses with sleep() between transactions. Priorities tell the scheduler which thread is more important, but they are only hints, so the exact output order can change between runs.
Both threads use the same BankAccount object, which can cause a race condition: two threads changing the balance at the same moment could corrupt it. The methods deposit() and withdraw() are therefore synchronized, so only one thread can run them on the account at a time.
# Inter-thread communication
Sometimes a thread cannot continue until another thread does something. When the balance is too low, the withdrawer calls wait(), which releases the lock and suspends the thread. When the depositor adds money, it calls notifyAll() to wake the waiting thread, which checks the balance again:

    '''while (balance < amount && !depositsFinished) {
        wait();
    }
    // in deposit():
    balance += amount;
    notifyAll();
    The condition is checked in a while loop, not an if, because a woken thread must re-test it. A depositsFinished flag makes sure the withdrawer does not wait forever once the depositor has finished.
    Finally, the main thread calls join() on both threads, so it prints the final balance only after both have finished:
    depositor.join();
    withdrawer.join();
    System.out.println("FINAL BALANCE: " + account.getBalance());'''

# Applets
An applet is a Java program embedded in an HTML page. It extends java.applet.Applet and has a life cycle: init() runs once when loaded, start() when it becomes active, stop() when it is paused, and destroy() when it is removed. The paint() method draws the output. Values are passed from the HTML page through <param> tags and read with getParameter():

    '''public class BankApplet extends Applet {
        private String holderName, bankName;
        public void init() {
            holderName = getParameter("holder");
            bankName = getParameter("bank");
        }
        public void paint(Graphics g) {
            g.drawString("Bank: " + bankName, 20, 40);
            g.drawString("Account holder: " + holderName, 20, 75);
        }
    }
    <applet code="BankApplet.class" width="400" height="120">
        <param name="holder" value="Your Name Here">
        <param name="bank" value="National Bank of Malawi">
    </applet>'''

Applets are no longer supported in current Java versions, so this part was run with JDK 8 and appletviewer.

# Conclusion
This Program shows how the three topics work together. Exception handling keeps the program from crashing on bad input and enforces the withdrawal rule through a user-defined checked exception. Synchronization and wait()/notifyAll() keep two threads safe and coordinated while they share one account, and join() guarantees a correct final balance. The applet shows how parameters can configure a Java program from a web page, even though applets are now obsolete.
