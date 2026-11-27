# Programming in Java (351 CS 2204): Assignment 1 & 2
# Full name: Goodreach Chavula
# Registration number: 26313351002
# Department of Computer Science and Information Technology, DMI St. John the Baptist University, Mangochi

# Question 1: Exception Handling, Multithreading and Applets

#Introduction
Real programs must cope with bad input, do several jobs at once, and sometimes run inside a web page. Java supports all three through exception handling, multithreading and applets. This essay explains these topics through Program 1, a bank account shared by a depositor thread and a withdrawer thread, and a small applet that displays the account holder and bank name.
Exception handling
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
