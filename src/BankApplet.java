import java.applet.Applet;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;

/* Run with JDK 8:  javac BankApplet.java   then   appletviewer BankApplet.html */
public class BankApplet extends Applet {
    private String holderName;
    private String bankName;

    @Override
    public void init() {
        // Read values passed from the <param> tags in the HTML file
        holderName = getParameter("holder");
        bankName = getParameter("bank");
        if (holderName == null) holderName = "Unknown holder";
        if (bankName == null) bankName = "Unknown bank";
        setBackground(Color.WHITE);
        System.out.println("init(): applet loaded");
    }

    @Override
    public void start() {
        System.out.println("start(): applet is running");
    }

    @Override
    public void stop() {
        System.out.println("stop(): applet is paused");
    }

    @Override
    public void destroy() {
        System.out.println("destroy(): resources released");
    }

    @Override
    public void paint(Graphics g) {
        g.setColor(Color.BLUE);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.drawString("Bank: " + bankName, 20, 40);
        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g.drawString("Account holder: " + holderName, 20, 75);
    }
}