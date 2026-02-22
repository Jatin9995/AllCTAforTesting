package CTA.AmityOnline;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;

import org.sikuli.script.FindFailed;
import org.sikuli.script.ImagePath;
import org.sikuli.script.Key;
import org.sikuli.script.Pattern;
import org.sikuli.script.Screen;
import org.testng.Assert;
import org.testng.annotations.Test;

public class whatsAppTest {
	
	@Test
	public void WhatsaApp() throws AWTException, InterruptedException, FindFailed {

	    Robot robot = new Robot();

	    // Open Start/Search menu
	    robot.keyPress(KeyEvent.VK_WINDOWS);
	    robot.keyRelease(KeyEvent.VK_WINDOWS);
	    Thread.sleep(1000);

	    // Paste "whatsapp"
	    StringSelection ss = new StringSelection("whatsapp");
	    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(ss, null);
	    robot.keyPress(KeyEvent.VK_CONTROL);
	    robot.keyPress(KeyEvent.VK_V);
	    robot.keyRelease(KeyEvent.VK_V);
	    robot.keyRelease(KeyEvent.VK_CONTROL);
	    Thread.sleep(1000);

	    // Launch WhatsApp
	    robot.keyPress(KeyEvent.VK_ENTER);
	    robot.keyRelease(KeyEvent.VK_ENTER);
	    System.out.println("WhatsApp Desktop should now be launching...");
	    Thread.sleep(8000);

	    // SikuliX logic
	    Screen screen = new Screen();
	    Thread.sleep(2000); // allow app to fully load

	    Pattern contact = new Pattern("C:\\Users\\admin\\Desktop\\Sikuli\\gossips.sikuli\\mahima.png");

	    if (screen.exists(contact, 20) != null) {
	        screen.click(contact);
	        System.out.println("Clicked on Contact");
	        screen.type("This is for testing. Please ignore");
	        screen.type(Key.ENTER);
	        System.out.println("Message sent!");
	    } else {
	        System.out.println("Contact image not found!");
	        Assert.fail("Contact not found using Sikuli.");
	    }
	}
}