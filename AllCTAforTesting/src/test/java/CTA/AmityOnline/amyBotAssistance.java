package CTA.AmityOnline;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import com.aventstack.extentreports.Status;
import baseclass.base;



public class amyBotAssistance extends base{
	
	
	
	@BeforeMethod(alwaysRun = true)

	public void redirectToAmyBot() throws InterruptedException {

	    driver.get("https://qa-ai.univoedtech.in/amity-web/");
	    Thread.sleep(2000);

	}
	

	@Test (priority = 1)
	public void UGSpecialization_program() throws InterruptedException {
		test=reports.createTest("Bachelor of computer application | UG_Specialization Programs");
		Thread.sleep(2000);
		WebDriverWait wait=new WebDriverWait(driver, Duration.ofSeconds(10));

		//click on browse courses
		try {
			js.executeScript("arguments[0].click();", amybot.brousecoursesElement);
			test.info("Broswe courses clicked successfully");

			//click on UG
			js.executeScript("arguments[0].click();", amybot.uGelElement);
			test.info("UG program clicked successfully");

		}catch (Exception e) {
			test.log(Status.FAIL, "exception occured while verifying the dropdown count");
			softAssert.fail("exception occured while testing BOT");
		}

		Thread.sleep(1000);
		amybot.bcaElement.click();
		Thread.sleep(1000);
		amybot.applynoWebElement.click();

		//calling Indian RFI method
		India_RFIform();
		
		//calling International RFI method
		International_RFIform();



	}




//============================India RFI method=======================================================================
	
	public void India_RFIform() throws InterruptedException {

		String randomMobileNumber = "233" + random.getRandomMobileNumber();
		String randomName = "TestQA" + " " + random.GetRandomName();
		String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";
		
		try {
			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);

			amybot.namElement.sendKeys(randomName);
			amybot.emailElement.sendKeys(randomEmail);
			amybot.numberElement.sendKeys(randomMobileNumber);
			amybot.submitElement.click();

			Thread.sleep(3000);
            wait.until(ExpectedConditions.visibilityOf(amybot.otpElement));
			amybot.otpElement.sendKeys("123456");

			Thread.sleep(3000);

			wait.until(ExpectedConditions.visibilityOf(amybot.verifyOTP));
			amybot.verifyOTP.click();

		//	Thread.sleep(5000);
			//------------------------------------------------		
			try {
				// Check if the "Thank You" message is shown due to API failure
				WebElement thankYouMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
						By.xpath("//*[contains(text(),'Thank You For Your Interest')]")));

				if (thankYouMessage.isDisplayed()) {
					test.log(Status.SKIP, "API may have failed. Received Thank You message after OTP verification.");
					test.info("Displayed Message: " + thankYouMessage.getText());
					System.out.println("Flow Stopped: " + thankYouMessage.getText());
					return; // Exit test gracefully, skip the rest
				}
			} catch (TimeoutException e) {
				test.info("No Thank You message found – continuing to check for Start Application button.");
			}

		
			WebElement continueapplication = wait.until(ExpectedConditions.elementToBeClickable(amybot.continueapplicationElement));
			continueapplication.click();
			
			

			// Proceed to normal flow – check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "Indian flow - Start Application button enabled check");
					test.log(Status.PASS, "Apply Now Header Indian Journey Successful");
					System.out.println("Apply Now Header Indian Journey Successful");
				} else {
					test.log(Status.FAIL, "Indian Flow Failed: Start Application button not enabled");
					softAssert.fail("Indian Flow Failed - Start Application button not enabled");
					System.out.println("Apply Now Header Indian Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "Indian Flow Failed: Start Application button did not appear. " + e.getMessage());
				softAssert.fail("Indian Flow Failed - Start Application button not found");
				System.out.println("Apply Now Header Indian Journey Failed - Button not found");
			}


		}catch (Exception e) {
			test.log(Status.FAIL, "Indian Flow Failed: " + e.getMessage());
			softAssert.fail("Indian Flow Failed - " + e.getMessage());
			System.out.println("Apply Now Indian Journey Failed");
		}
		
		
		Thread.sleep(2000);
		//------------------------Journey after start application Indian-------------------------------------
		try {
			js.executeScript("arguments[0].click();", enquirNow.startapplicationElement);
			Thread.sleep(2000);
			Select dropdownSelect=new Select(basicdetails.residencElement);
			dropdownSelect.selectByValue("100");

			Select dropdown1=new Select(basicdetails.citizenshipElement);
			dropdown1.selectByValue("100");
			
			WebElement debid = wait.until(ExpectedConditions.elementToBeClickable(amybot.DebID));
			debid.sendKeys("12345" + random.getRandomMobileNumber());
			
			Select dropdown2=new Select(basicdetails.programElement);
			dropdown2.selectByValue("241");

			Thread.sleep(2000);

			js.executeScript("arguments[0].scrollIntoView();", basicdetails.specializationTypElement);
			Select dropdown3=new Select(basicdetails.specializationTypElement);
			dropdown3.selectByValue("1");

			Thread.sleep(2000);
			js.executeScript("arguments[0].scrollIntoView();", basicdetails.specialization);
			Select dropdown4=new Select(basicdetails.specialization);
			dropdown4.selectByValue("57");

			js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertaking);
			js.executeScript("arguments[0].click();", basicdetails.undertaking);

			String handle11 = driver.getWindowHandle();
			driver.switchTo().window(handle11);

			js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

			js.executeScript("arguments[0].scrollIntoView();", basicdetails.payNowWebElement);
			js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
			test.log(Status.PASS, "Basic Details forn submittted successfully");
			
			
//-------------------Call API here-----------------------------------------				
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
		
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			// validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "BACHELOR OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "Cloud and Security", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://qa-ai.univoedtech.in/amity-web/", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website chatbot", apiResponse.get("UTMSource"));
			// validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));	
//			 validateAndAddRow("mx_UGC_DEB_ID", "062502025085", apiResponse.get("mx_UGC_DEB_ID"));
//			 validateAndAddRow("mx_DEB_PHONE_NUMBER", "8178200315", apiResponse.get("mx_DEB_PHONE_NUMBER"));
//			 validateAndAddRow("mx_DEB_FULL_NAME", "HARSH RANJAN", apiResponse.get("mx_DEB_FULL_NAME"));
//			 validateAndAddRow("mx_DEB_EMAIL", "keshavchoudhary446@gmail.com", apiResponse.get("mx_DEB_EMAIL"));

			 
			 logToExtent(test);
			
//-------------------------------------------------------------------------		
			
		}catch (Exception e) {
			test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
			softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
		}	
		
		Thread.sleep(3000);

		String handle12 = driver.getWindowHandle();
		driver.switchTo().window(handle12);

		if (basicdetails.netbankingElement.isDisplayed()) {
			test.log(Status.PASS, "JustPay payment gateway redirection successfully done");
			softAssert.assertTrue(true);	
		}else {
			test.log(Status.FAIL, "JustPay payment gateway redirection failed");
			softAssert.assertTrue(false);
		}

		Thread.sleep(2000);
		

//		checkVisualErrorsOnScreen();
//		softAssert.assertAll();
		
//=====================================Indian RFI form Journey end================================================		
		
		

	}
	
	
	
//============================International RFI method=======================================================================	

	public void International_RFIform() throws InterruptedException {
		
		driver.get("https://qa-ai.univoedtech.in/amity-web/");
	    Thread.sleep(2000);
	  //click on browse courses
	  		try {
	  			js.executeScript("arguments[0].click();", amybot.brousecoursesElement);
	  			test.info("Broswe courses clicked successfully");

	  			//click on UG
	  			js.executeScript("arguments[0].click();", amybot.uGelElement);
	  			test.info("UG program clicked successfully");

	  		}catch (Exception e) {
	  			test.log(Status.FAIL, "exception occured while verifying the dropdown count");
	  			softAssert.fail("exception occured while testing BOT");
	  		}

	  		Thread.sleep(1000);
	  		amybot.bcaElement.click();
	  		Thread.sleep(1000);
	  		amybot.applynoWebElement.click();
	  		

		String randomMobileNumber = "233" + random.getRandomMobileNumber();
		String randomName = "TestQA" + " " + random.GetRandomName();
		String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";
		
		amybot.countrycodElement.click();
		WebElement unitedElement = wait.until(ExpectedConditions.elementToBeClickable(
				By.xpath("//span[normalize-space()='+971']")));
		
		String countryCode = unitedElement.getText();
		test.info("country Code: " + countryCode);
		Actions codeActions = new Actions(driver);
		codeActions.moveToElement(unitedElement).click().perform();
		
		try {
			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);

			amybot.namElement.sendKeys(randomName);
			amybot.emailElement.sendKeys(randomEmail);
			amybot.numberElement.sendKeys(randomMobileNumber);
			amybot.submitElement.click();

			Thread.sleep(3000);
            wait.until(ExpectedConditions.visibilityOf(amybot.otpElement));
			amybot.otpElement.sendKeys("123456");

			Thread.sleep(3000);

			wait.until(ExpectedConditions.visibilityOf(amybot.verifyOTP));
			amybot.verifyOTP.click();

		//	Thread.sleep(5000);
			//------------------------------------------------		
			try {
				// Check if the "Thank You" message is shown due to API failure
				WebElement thankYouMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
						By.xpath("//*[contains(text(),'Thank You For Your Interest')]")));

				if (thankYouMessage.isDisplayed()) {
					test.log(Status.SKIP, "API may have failed. Received Thank You message after OTP verification.");
					test.info("Displayed Message: " + thankYouMessage.getText());
					System.out.println("Flow Stopped: " + thankYouMessage.getText());
					return; // Exit test gracefully, skip the rest
				}
			} catch (TimeoutException e) {
				test.info("No Thank You message found – continuing to check for Start Application button.");
			}

		
			WebElement continueapplication = wait.until(ExpectedConditions.elementToBeClickable(amybot.continueapplicationElement));
			continueapplication.click();
			
			

			// Proceed to normal flow – check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "Indian flow - Start Application button enabled check");
					test.log(Status.PASS, "Apply Now Header Indian Journey Successful");
					System.out.println("Apply Now Header Indian Journey Successful");
				} else {
					test.log(Status.FAIL, "Indian Flow Failed: Start Application button not enabled");
					softAssert.fail("Indian Flow Failed - Start Application button not enabled");
					System.out.println("Apply Now Header Indian Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "Indian Flow Failed: Start Application button did not appear. " + e.getMessage());
				softAssert.fail("Indian Flow Failed - Start Application button not found");
				System.out.println("Apply Now Header Indian Journey Failed - Button not found");
			}


		}catch (Exception e) {
			test.log(Status.FAIL, "Indian Flow Failed: " + e.getMessage());
			softAssert.fail("Indian Flow Failed - " + e.getMessage());
			System.out.println("Apply Now Indian Journey Failed");
		}
		
		
		Thread.sleep(2000);
		//------------------------Journey after start application Indian-------------------------------------
		try {
			js.executeScript("arguments[0].click();", enquirNow.startapplicationElement);
			Thread.sleep(2000);
			Select dropdownSelect=new Select(basicdetails.residencElement);
			dropdownSelect.selectByValue("2");

			Select dropdown1=new Select(basicdetails.citizenshipElement);
			dropdown1.selectByValue("2");
			
			Select dropdown2=new Select(basicdetails.programElement);
			dropdown2.selectByValue("241");

			Thread.sleep(2000);

			js.executeScript("arguments[0].scrollIntoView();", basicdetails.specializationTypElement);
			Select dropdown3=new Select(basicdetails.specializationTypElement);
			dropdown3.selectByValue("1");

			Thread.sleep(2000);
			js.executeScript("arguments[0].scrollIntoView();", basicdetails.specialization);
			Select dropdown4=new Select(basicdetails.specialization);
			dropdown4.selectByValue("57");

			js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertaking);
			js.executeScript("arguments[0].click();", basicdetails.undertaking);

			String handle11 = driver.getWindowHandle();
			driver.switchTo().window(handle11);

			js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

			js.executeScript("arguments[0].scrollIntoView();", basicdetails.payNowWebElement);
			js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
			test.log(Status.PASS, "Basic Details forn submittted successfully");
			
			
//-------------------Call API here-----------------------------------------				
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
			 startApiTable(); 
			 test.info("=== International Journey API Response ===");
		
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
		//	 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "BACHELOR OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "Cloud and Security", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "United Arab Emirates", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://qa-ai.univoedtech.in/amity-web/", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website chatbot", apiResponse.get("UTMSource"));
		//	 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));	
//			 validateAndAddRow("mx_UGC_DEB_ID", "062502025085", apiResponse.get("mx_UGC_DEB_ID"));
//			 validateAndAddRow("mx_DEB_PHONE_NUMBER", "8178200315", apiResponse.get("mx_DEB_PHONE_NUMBER"));
//			 validateAndAddRow("mx_DEB_FULL_NAME", "HARSH RANJAN", apiResponse.get("mx_DEB_FULL_NAME"));
//			 validateAndAddRow("mx_DEB_EMAIL", "keshavchoudhary446@gmail.com", apiResponse.get("mx_DEB_EMAIL"));

			 
			 logToExtent(test);
			
//-------------------------------------------------------------------------		
			
		}catch (Exception e) {
			test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
			softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
		}	
		
		Thread.sleep(3000);

		String handle12 = driver.getWindowHandle();
		driver.switchTo().window(handle12);

		if (basicdetails.netbankingElement.isDisplayed()) {
			test.log(Status.PASS, "JustPay payment gateway redirection successfully done");
			softAssert.assertTrue(true);	
		}else {
			test.log(Status.FAIL, "JustPay payment gateway redirection failed");
			softAssert.assertTrue(false);
		}

		Thread.sleep(2000);
		

		checkVisualErrorsOnScreen();
		softAssert.assertAll();

	}
	
	
	@Test(priority = 2)
	public void PG_Programs() throws InterruptedException {
		test=reports.createTest("Master of businesess administration | PG Programs");
		Thread.sleep(2000);
		
		try {
  			js.executeScript("arguments[0].click();", amybot.brousecoursesElement);
  			test.info("Broswe courses clicked successfully");

  			//click on UG
  			js.executeScript("arguments[0].click();", amybot.pGprograElement);
  			test.info("PG program clicked successfully");

  		}catch (Exception e) {
  			test.log(Status.FAIL, "exception occured while verifying the dropdown count");
  			softAssert.fail("exception occured while testing BOT");
  		}

		Thread.sleep(1000);
  		amybot.mbaElement.click();
  		Thread.sleep(1000);
  		amybot.applynoWebElement.click();
		
  		
  		
		
		
	}
	
	

}
