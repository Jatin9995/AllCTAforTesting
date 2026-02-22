package CTA.AmityOnline;


import java.util.Iterator;
import java.util.Set;

import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.python.modules.thread.thread;
import org.testng.annotations.Test;
import com.aventstack.extentreports.Status;
import baseclass.base;

public class WhatsApp_Web extends base {


	@Test(priority = 1)
	public void Whatsapp_webTest() throws InterruptedException {
		test=reports.createTest("WhatsApp Web Testing");
        closescholarshippopup();
		Thread.sleep(2000);
		wait.until(ExpectedConditions.elementToBeClickable(amybot.Whatsappicon));
		amybot.Whatsappicon.click();
		try {
			String parentwindow = driver.getWindowHandle();
			Set<String> allwindowhandle = driver.getWindowHandles();
			Iterator<String> itr = allwindowhandle.iterator();
			while(itr.hasNext()) {
				String childwindow = itr.next();
				if(!parentwindow.equals(childwindow)) {
					driver.switchTo().window(childwindow);
					break;
				}
			}

			Thread.sleep(2000);
			 // Step 1: Continue to Chat
			try {
				js.executeScript("arguments[0].scrollIntoView();", amybot.continuetochat);
				js.executeScript("arguments[0].click()", amybot.continuetochat);
				test.log(Status.PASS, "'Continue to chat' option found and clicked");
	            softAssert.assertTrue(true);
			}catch (Exception e) {
				test.log(Status.FAIL, "Failed to find 'Continue to chat' option: " + e.getMessage());
	            softAssert.fail("Continue to chat option not found");
			}
			
			// Step 2: Use WhatsApp Web
			try {
				js.executeScript("arguments[0].scrollIntoView();", amybot.usewhatsappWeb);
				js.executeScript("arguments[0].click()", amybot.usewhatsappWeb);
				test.log(Status.PASS, "'Use WhatsApp web' option found and clicked");
	            softAssert.assertTrue(true);
			}catch (Exception e) {
				test.log(Status.FAIL, "Failed to find 'Use WhatsApp web' option: " + e.getMessage());
	            softAssert.fail("Use WhatsApp web option not found");
			}

			Thread.sleep(7000);
			
			   // Step 3: Click on WhatsApp Send Button
			
			try {
				wait.until(ExpectedConditions.visibilityOf(amybot.whatsappsendbutton));
				js.executeScript("arguments[0].click();", amybot.whatsappsendbutton);
				test.log(Status.PASS, "WhatsApp send button clicked");
	            softAssert.assertTrue(true);
			}catch (Exception e) {
				test.log(Status.FAIL, "WhatsApp send button not found: " + e.getMessage());
	            softAssert.fail("WhatsApp send button not found");
			}
			
		Thread.sleep(5000);
			
			  // Step 4: Check WhatsApp Options
			try {
				wait.until(ExpectedConditions.visibilityOf(amybot.whatsappOptions));
				js.executeScript("arguments[0].click();", amybot.whatsappOptions);
				 test.log(Status.PASS, "WhatsApp options visible and clicked");
		         softAssert.assertTrue(true);
			}catch (Exception e) {
				test.log(Status.FAIL, "WhatsApp options not found: " + e.getMessage());
	            softAssert.fail("WhatsApp options not found");
			}
			
			
			Thread.sleep(5000);
			//handle pop window to entertain new admission and exiting student bullet buttons
			 // Step 5: New Admission Radio

			String popwindow = driver.getWindowHandle();
			driver.switchTo().window(popwindow);
			try {
				wait.until(ExpectedConditions.visibilityOf(amybot.newadmissionraiobutton));
				js.executeScript("arguments[0].click();", amybot.newadmissionraiobutton);
				test.log(Status.PASS, "New Admission radio button selected");
	            softAssert.assertTrue(true);
			}catch (Exception e) {
				 test.log(Status.FAIL, "New Admission radio button not found: " + e.getMessage());
		            softAssert.fail("New Admission radio button not found");
			}
			
			
			
			  // Step 6: Popup Send Button

			try {
				wait.until(ExpectedConditions.visibilityOf(amybot.popupsendbutton));
				js.executeScript("arguments[0].click();", amybot.popupsendbutton);
				test.log(Status.PASS, "Popup send button clicked");
	            softAssert.assertTrue(true);
			}catch (Exception e) {
				test.log(Status.FAIL, "Popup send button not found: " + e.getMessage());
	            softAssert.fail("Popup send button not found");
			}

		}catch (Exception e) {
			test.log(Status.FAIL, "Exception occured while verifying the Whatsapp journey" + e.getMessage());
			softAssert.fail("Exception occured while verifying the Whatsapp journey" + e.getMessage());
		}
		
		
		Thread.sleep(10000);
		
		
		closechat();

		checkVisualErrorsOnScreen();
		softAssert.assertAll();

	}




	public void closechat() throws InterruptedException {
		js.executeScript("arguments[0].click();", amybot.threedots);
		
		Actions act=new Actions(driver);
		Thread.sleep(1000);
		act.moveToElement(amybot.deletechat).click().perform();
		
		String handle2 = driver.getWindowHandle();
		driver.switchTo().window(handle2);
		Thread.sleep(2000);
		js.executeScript("arguments[0].scrollIntoView();", amybot.deletconfirmtion);
		Thread.sleep(2000);
		js.executeScript("arguments[0].click();", amybot.deletconfirmtion);
		
		Thread.sleep(5000);
		
		
	}
	
	



}
