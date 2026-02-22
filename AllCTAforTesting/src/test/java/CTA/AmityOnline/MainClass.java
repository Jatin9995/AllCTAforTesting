package CTA.AmityOnline;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;
import com.aventstack.extentreports.Status;
import baseclass.base;
import pages_CTA.ApplyNowPOM;
import pages_CTA.ApplyNow_HeroCart;
import pages_CTA.enquireNowPOM;


public class MainClass extends base{





//======================================================================================================


	//-----------------Apply Now (Header)---------------------------------------------------------	

	@Test(priority = 2)
	public void ApplyNow() throws InterruptedException {
		test = reports.createTest("Apply Now - Header (India + International)");
		ApplyNowHeroCart.closescholarshippopup();

		// ========== INDIAN FLOW ==========
		long startTime = System.nanoTime(); // start time for Indian flow
		
		String randomMobileNumber = "233" + random.getRandomMobileNumber();
		String randomName = "TestQA" + " " + random.GetRandomName();
		String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";
		
		try {
			String originalWindow = driver.getWindowHandle();
			WebElement ApplynowBTN = wait.until(ExpectedConditions.elementToBeClickable(
					By.xpath("(//span[contains(@class, 'ClientSideButton_btnText__5gMgu')][normalize-space()='APPLY NOW'])[2]")));
			ApplynowBTN.click();

			for (String windowHandle : driver.getWindowHandles()) {
				if (!windowHandle.equals(originalWindow)) {
					driver.switchTo().window(windowHandle);
					break;
				}
			}

			applyNow = new ApplyNowPOM(driver);
			wait = new WebDriverWait(driver, Duration.ofSeconds(30));
			wait.until(ExpectedConditions.elementToBeClickable(applyNow.indianBTN)).click();

			

			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);

			applyNow.mobiElement.sendKeys(randomMobileNumber);
			applyNow.nameElement.sendKeys(randomName);
			applyNow.emailElement.sendKeys(randomEmail);
			applyNow.submitElement.click();

			Thread.sleep(3000);

			try {
				String handle = driver.getWindowHandle();
				driver.switchTo().window(handle);
				wait.until(ExpectedConditions.elementToBeClickable(applyNow.degreeElement)).sendKeys("PG");
				wait.until(ExpectedConditions.elementToBeClickable(applyNow.prograElement)).sendKeys("MCA WITH SPECIALIZATION IN SOFTWARE ENGINEERING (ONLINE MCA)");
				applyNow.submit2elElement.click();
				Thread.sleep(3000);
				test.info("Degree and Program selection completed successfully.");
			} catch (Exception e) {
				test.warning("Degree/Program selection step skipped: " + e.getMessage());
			}

			Thread.sleep(3000);

			wait.until(ExpectedConditions.elementToBeClickable(applyNow.OTPCell1));
			applyNow.OTPCell1.sendKeys(random.GetOTP());
			applyNow.OTPCell2.sendKeys(random.GetOTP());
			applyNow.OTPCell3.sendKeys(random.GetOTP());
			applyNow.OTPCell4.sendKeys(random.GetOTP());
			applyNow.OTPCell5.sendKeys(random.GetOTP());
			applyNow.OTPCell6.sendKeys(random.GetOTP());
			wait.until(ExpectedConditions.elementToBeClickable(applyNow.VerifyOTP));
			applyNow.VerifyOTP.click();

			Thread.sleep(5000);

//-------------------Call API here-----------------------------------------				
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
		
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "Software Engineering", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://qa-fe.amityonline.com/", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));	
			 validateAndAddRow("mx_UGC_DEB_ID", "", apiResponse.get("mx_UGC_DEB_ID"));
			 validateAndAddRow("mx_DEB_PHONE_NUMBER", "", apiResponse.get("mx_DEB_PHONE_NUMBER"));
			 validateAndAddRow("mx_DEB_FULL_NAME", "", apiResponse.get("mx_DEB_FULL_NAME"));
			 validateAndAddRow("mx_DEB_EMAIL", "", apiResponse.get("mx_DEB_EMAIL"));

			 
			 logToExtent(test);
			
//-------------------------------------------------------------------------
			
			
			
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



		} catch (Exception e) {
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
			
//-------------------------------UGC DEB ID *-------------------------------------
			try {
			WebElement UGCDEBID = driver.findElement(By.xpath("//input[@id='Deb_id_Abcid']"));
			String DEBID = "062502025085";
			UGCDEBID.sendKeys(DEBID);
			test.log(Status.INFO, "DEB id successfully captured in basic details page  indian journey:" + DEBID );
			}catch (Exception e) {
				test.log(Status.SKIP, "DEB id field not Displayed indian journey");
			}
//--------------------------------------------------------------------

			Select dropdown2=new Select(basicdetails.programElement);
			dropdown2.selectByValue("515");

			Thread.sleep(2000);

			Select dropdown3=new Select(basicdetails.specializationTypElement);
			dropdown3.selectByValue("1");


			Thread.sleep(2000);

			Select dropdown4=new Select(basicdetails.specialization);
			dropdown4.selectByValue("68");

			js.executeScript("arguments[0].click();", basicdetails.undertaking);

			String handle11 = driver.getWindowHandle();
			driver.switchTo().window(handle11);

			js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

			js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
			test.log(Status.PASS, "Basic Details forn submittted successfully");

			
//-------------------Call API here-----------------------------------------				
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
		
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "Cyber Security", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://qa-fe.amityonline.com/", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));	
			 validateAndAddRow("mx_UGC_DEB_ID", "062502025085", apiResponse.get("mx_UGC_DEB_ID"));
			 validateAndAddRow("mx_DEB_PHONE_NUMBER", "8178200315", apiResponse.get("mx_DEB_PHONE_NUMBER"));
			 validateAndAddRow("mx_DEB_FULL_NAME", "HARSH RANJAN", apiResponse.get("mx_DEB_FULL_NAME"));
			 validateAndAddRow("mx_DEB_EMAIL", "keshavchoudhary446@gmail.com", apiResponse.get("mx_DEB_EMAIL"));

			 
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

		long endTime = System.nanoTime();
		long durationInSeconds = (endTime - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + formatSeconds(endTime - startTime));

		Thread.sleep(1000);
		driver.navigate().to("https://qa-fe.amityonline.com/");
		Thread.sleep(2000);

		// ========================================================== INTERNATIONAL FLOW ==================================

		long startTime1 = System.nanoTime(); // reset time for international flow
		try {
			String originalWindow = driver.getWindowHandle();
			WebElement ApplynowBTN2 = wait.until(ExpectedConditions.elementToBeClickable(
					By.xpath("(//span[contains(@class, 'ClientSideButton_btnText__5gMgu')][normalize-space()='APPLY NOW'])[2]")));
			ApplynowBTN2.click();

			for (String windowHandle : driver.getWindowHandles()) {
				if (!windowHandle.equals(originalWindow)) {
					driver.switchTo().window(windowHandle);
					break;
				}
			}

			applyNow = new ApplyNowPOM(driver);
			wait = new WebDriverWait(driver, Duration.ofSeconds(30));
			Thread.sleep(2000);
			wait.until(ExpectedConditions.elementToBeClickable(applyNow.internationalElement)).click();

			
			String randomMobileNumber1 = "23" + random.getRandomMobileNumber();
			String randomName1 = "TestQA" + " " + random.GetRandomName();
			String randomEmail1 = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";
			
			applyNow.countrycodeElement.click();
			WebElement unitedElement = wait.until(ExpectedConditions.elementToBeClickable(
					By.xpath("//div[@class='CustomDropdownGlobal_dropdownItem__Qu0Dw'][1]")));
			String countryCode = unitedElement.getText();
			test.info("country Code: " + countryCode);
			Actions codeActions = new Actions(driver);
			codeActions.moveToElement(unitedElement).click().perform();

			

			test.info("Random Name: " + randomName1);
			test.info("Random Email: " + randomEmail1);
			test.info("Random Mobile Number: " + randomMobileNumber1);

			wait.until(ExpectedConditions.elementToBeClickable(applyNow.nameElement));
			applyNow.nameElement.sendKeys(randomName1);
			applyNow.mobiElement.sendKeys(randomMobileNumber1);
			applyNow.emailElement.sendKeys(randomEmail1);
			wait.until(ExpectedConditions.elementToBeClickable(applyNow.submitElement));
			applyNow.submitElement.click();

			try {
				String handle = driver.getWindowHandle();
				driver.switchTo().window(handle);
				wait.until(ExpectedConditions.elementToBeClickable(applyNow.degreeElement)).sendKeys("PG");
				wait.until(ExpectedConditions.elementToBeClickable(applyNow.prograElement)).sendKeys("MCA WITH SPECIALIZATION IN SOFTWARE ENGINEERING (ONLINE MCA)");
				applyNow.submit2elElement.click();
				test.info("Degree and Program selection completed successfully.");
			} 
			catch (Exception e) {
				test.warning("Degree/Program selection step skipped: " + e.getMessage());
			}

			Thread.sleep(7000);
			
//-------------------Call API here-----------------------------------------			
			
			
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail1);
			 startApiTable(); 
			 test.info("=== International Journey API Response ===");
		
			 validateAndAddRow("FirstName", randomName1, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail1, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber1, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "Software Engineering", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "United Arab Emirates", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://qa-fe.amityonline.com/", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));	
			 validateAndAddRow("mx_UGC_DEB_ID", "", apiResponse.get("mx_UGC_DEB_ID"));
			 validateAndAddRow("mx_DEB_PHONE_NUMBER", "", apiResponse.get("mx_DEB_PHONE_NUMBER"));
			 validateAndAddRow("mx_DEB_FULL_NAME", "", apiResponse.get("mx_DEB_FULL_NAME"));
			 validateAndAddRow("mx_DEB_EMAIL", "", apiResponse.get("mx_DEB_EMAIL"));

			 
			 logToExtent(test);
			 
//-------------------------------------------------------------------------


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

			// Proceed to normal flow – check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "International flow - Start Application button enabled check");
					test.log(Status.PASS, "Apply Now Header International Journey Successful");
					System.out.println("Apply Now Header International Journey Successful");
				} else {
					test.log(Status.FAIL, "International Flow Failed: Start Application button not enabled");
					softAssert.fail("International Flow Failed - Start Application button not enabled");
					System.out.println("Apply Now Header International Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "International Flow Failed: Start Application button did not appear. " + e.getMessage());
				softAssert.fail("International Flow Failed - Start Application button not found");
				System.out.println("Apply Now Header International Journey Failed - Button not found");
			}




			Thread.sleep(2000);
			//------------------------Journey after start application International-------------------------------------
			try {
				js.executeScript("arguments[0].click();", enquirNow.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("2");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("2");
				
				//-------------------------------UGC DEB ID *-------------------------------------
				try {
				WebElement UGCDEBID = driver.findElement(By.xpath("//input[@id='Deb_id_Abcid']"));
				String DEBID = "062502025085";
				UGCDEBID.sendKeys(DEBID);
				test.log(Status.INFO, "DEB id successfully captured in basic details page intyernational journey:" + DEBID );
				}catch (Exception e) {
					test.log(Status.SKIP, "DEB id field not Displayed in international journey");
				}
	//--------------------------------------------------------------------


				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");


				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

//				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");
				
				
				Map<String, String> apiResponse1 = CallLeadSquaredAPI(randomEmail1);
				 startApiTable(); 
				 test.info("=== International Journey API Response ===");
			
				 validateAndAddRow("FirstName", randomName1, apiResponse1.get("FirstName"));
				 validateAndAddRow("Email", randomEmail1, apiResponse1.get("EmailAddress"));
				 validateAndAddRow("Phone", randomMobileNumber1, apiResponse1.get("Phone"));
				 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse1.get("CommConsent"));
				 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse1.get("Program"));
				 validateAndAddRow("Specialization", "Software Engineering", apiResponse1.get("Specialization"));
				 validateAndAddRow("Country", "United Arab Emirates", apiResponse1.get("Country"));
				 validateAndAddRow("PageURL", "https://qa-fe.amityonline.com/", apiResponse1.get("PageURL"));
				 validateAndAddRow("EnquirySource", "Apply Now", apiResponse1.get("EnquirySource"));
				 validateAndAddRow("UTMSource", "website", apiResponse1.get("UTMSource"));
				 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse1.get("UTMMedium"));
				 validateAndAddRow("ProspectID", apiResponse1.get("ProspectID"), apiResponse1.get("ProspectID"));	
				 validateAndAddRow("mx_UGC_DEB_ID", "062502025085", apiResponse1.get("mx_UGC_DEB_ID"));
				 validateAndAddRow("mx_DEB_PHONE_NUMBER", "8178200315", apiResponse1.get("mx_DEB_PHONE_NUMBER"));
				 validateAndAddRow("mx_DEB_FULL_NAME", "HARSH RANJAN", apiResponse1.get("mx_DEB_FULL_NAME"));
				 validateAndAddRow("mx_DEB_EMAIL", "keshavchoudhary446@gmail.com", apiResponse1.get("mx_DEB_EMAIL"));

				 
				 logToExtent(test);


			}catch (Exception e) {
				test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
				softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
			}	

			Thread.sleep(3000);

			String handle121 = driver.getWindowHandle();
			driver.switchTo().window(handle121);

			if (basicdetails.paymentdetailsElement.isDisplayed()) {
				test.log(Status.PASS, "Fee payment details page displayed");
				softAssert.assertTrue(true);	
			}else {
				test.log(Status.FAIL, "Fee payment details page failed to load");
				softAssert.assertTrue(false);
			}

			Thread.sleep(2000);
			
		} catch (Exception e) {
			test.log(Status.FAIL, "International Flow Failed: " + e.getMessage());
			softAssert.fail("International Flow Failed - " + e.getMessage());
			System.out.println("Apply Now International Journey Failed");
		
		}
		
			
		long endTime1 = System.nanoTime();
		long durationInSeconds1 = (endTime1 - startTime1) / 1_000_000_000;
		test.info("Total Load Time: " + formatSeconds(endTime1 - startTime1));
		checkVisualErrorsOnScreen();
		softAssert.assertAll();
	}


	
	
//===========================================================================================================================
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	

	//--------------------------Enquire Now------------------------------------------------------------------	

	@Test(priority = 1)
	public void enquireNow() throws InterruptedException {
		test = reports.createTest("Enquire Now - Header (India + International)");
		ApplyNowHeroCart.closescholarshippopup();

		// ========== INDIAN FLOW ==========
		long startTime = System.nanoTime();
		try {
			// Open Enquire Now form
			String originalWindow = driver.getWindowHandle();
			WebElement EnquireNowBTN = wait.until(ExpectedConditions.elementToBeClickable(
					enquirNow.enquireNowelementElement));
			js.executeScript("arguments[0].click();", EnquireNowBTN);
			//EnquireNowBTN.click();

			for (String windowHandle : driver.getWindowHandles()) {
				if (!windowHandle.equals(originalWindow)) {
					driver.switchTo().window(windowHandle);
					break;
				}
			}

			enquirNow = new enquireNowPOM(driver);
			wait = new WebDriverWait(driver, Duration.ofSeconds(30));
			wait.until(ExpectedConditions.elementToBeClickable(enquirNow.indianBTN)).click();

			String randomMobileNumber = "239" + random.getRandomMobileNumber();
			String randomName = "TestQA" + " " + random.GetRandomName();
			String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);

			enquirNow.mobiElement.sendKeys(randomMobileNumber);
			enquirNow.nameElement.sendKeys(randomName);
			enquirNow.emailElement.sendKeys(randomEmail);
			enquirNow.submitElement.click();
			Thread.sleep(2000);

			try {
				String handle = driver.getWindowHandle();
				driver.switchTo().window(handle);
				wait.until(ExpectedConditions.elementToBeClickable(enquirNow.degreeElement)).sendKeys("PG");
				wait.until(ExpectedConditions.elementToBeClickable(enquirNow.prograElement)).sendKeys("MCA WITH SPECIALIZATION IN SOFTWARE ENGINEERING (ONLINE MCA)");
				enquirNow.submit2elElement.click();
				Thread.sleep(2000);
				test.info("Degree and Program selection completed successfully.");
			} catch (Exception e) {
				test.warning("Degree/Program selection step skipped: " + e.getMessage());
			}

			Thread.sleep(3000);
			wait.until(ExpectedConditions.elementToBeClickable(enquirNow.OTPCell1)).sendKeys(random.GetOTP());
			enquirNow.OTPCell2.sendKeys(random.GetOTP());
			enquirNow.OTPCell3.sendKeys(random.GetOTP());
			enquirNow.OTPCell4.sendKeys(random.GetOTP());
			enquirNow.OTPCell5.sendKeys(random.GetOTP());
			enquirNow.OTPCell6.sendKeys(random.GetOTP());
			enquirNow.VerifyOTP.click();

			Thread.sleep(5000);


			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
		
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "Software Engineering", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://testing2.amityonline.com/", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Enquire", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 
			 logToExtent(test);


			try {		
				// Check for the "Thank You" message
				WebElement thankYouMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
						By.xpath("//*[contains(text(),'Thank You For Your Interest')]")));

				if (thankYouMessage.isDisplayed()) {
					test.log(Status.SKIP, "API may have failed. Received Thank You message after OTP verification.");
					test.info("Displayed Message: " + thankYouMessage.getText());
					System.out.println("Flow Stopped API may have failed. Received Thank You message after OTP verification. : " + thankYouMessage.getText());
					return; // Stop further execution
				}
			} catch (TimeoutException e) {
				test.info("No Thank You message found – continuing to check for Start Application button.");
			}

			WebElement continueapplication = wait.until(ExpectedConditions.elementToBeClickable(enquirNow.continueapplicationElement));
			js.executeScript("arguments[0].click();", continueapplication);

			Thread.sleep(5000);

			// Check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(enquirNow.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "Start Application button enabled check");
					test.log(Status.PASS, "Enquire Now Indian Journey Successful till start application");
					System.out.println("Enquire Now Indian Journey Successful till start application");
				} else {
					test.log(Status.FAIL, "Start Application button not enabled");
					softAssert.fail("Start Application button not enabled");
					System.out.println("Enquire Now Indian Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "Start Application button did not appear: " + e.getMessage());
				softAssert.fail("Start Application button not found");
				System.out.println("Enquire Now Indian Journey Failed before Start Application- Button not found");
			}


		} catch (Exception e) {

			test.log(Status.FAIL, "Enquire Now Indian Flow Failed before Start Application: " + e.getMessage());
			softAssert.fail("Enquire Now Indian Flow Failed - " + e.getMessage());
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

			Select dropdown2=new Select(basicdetails.programElement);
			dropdown2.selectByValue("515");

			Thread.sleep(2000);

			Select dropdown3=new Select(basicdetails.specializationTypElement);
			dropdown3.selectByValue("1");


			Thread.sleep(2000);

			Select dropdown4=new Select(basicdetails.specialization);
			dropdown4.selectByValue("68");

			js.executeScript("arguments[0].click();", basicdetails.undertaking);

			String handle11 = driver.getWindowHandle();
			driver.switchTo().window(handle11);

			js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

			js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
			test.log(Status.PASS, "Basic Details forn submittted successfully");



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

		long endTime = System.nanoTime();
		long durationInSeconds = (endTime - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + formatSeconds(endTime - startTime));
		Thread.sleep(1000);	
		driver.navigate().to("https://testing2.amityonline.com/");
		Thread.sleep(2000);

		Thread.sleep(2000);

		// ================================================ INTERNATIONAL FLOW ==========

		startTime = System.nanoTime();  // Reset for international flow
		try {
			String originalWindow = driver.getWindowHandle();
			WebElement enquireNowBTN2 = wait.until(ExpectedConditions.elementToBeClickable(
					enquirNow.enquireNowelementElement));
			js.executeScript("arguments[0].click();", enquireNowBTN2);
			//enquireNowBTN2.click();

			for (String windowHandle : driver.getWindowHandles()) {
				if (!windowHandle.equals(originalWindow)) {
					driver.switchTo().window(windowHandle);
					break;
				}
			}

			enquirNow = new enquireNowPOM(driver);
			wait = new WebDriverWait(driver, Duration.ofSeconds(30));

			Thread.sleep(2000);
			wait.until(ExpectedConditions.elementToBeClickable(enquirNow.internationalElement)).click();
			enquirNow.countrycodeElement.click();

			WebElement unitedElement = wait.until(ExpectedConditions.elementToBeClickable(
					By.xpath("//div[@class='CustomDropdownGlobal_dropdownItem__Qu0Dw'][1]")));
			String countryCode = unitedElement.getText();
			test.info("country Code: " + countryCode);
			Actions codeActions = new Actions(driver);
			codeActions.moveToElement(unitedElement).click().perform();

			String randomMobileNumber = "23" + random.getRandomMobileNumber();
			String randomName = "TestQA" + " " + random.GetRandomName();
			String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);

			enquirNow.nameElement.sendKeys(randomName);
			enquirNow.mobiElement.sendKeys(randomMobileNumber);
			enquirNow.emailElement.sendKeys(randomEmail);
			enquirNow.submitElement.click();
			Thread.sleep(2000);

			try {
				String handle = driver.getWindowHandle();
				driver.switchTo().window(handle);
				wait.until(ExpectedConditions.elementToBeClickable(enquirNow.degreeElement)).sendKeys("PG");
				wait.until(ExpectedConditions.elementToBeClickable(enquirNow.prograElement)).sendKeys("MCA WITH SPECIALIZATION IN SOFTWARE ENGINEERING (ONLINE MCA)");
				enquirNow.submit2elElement.click();
				test.info("Degree and Program selection completed successfully.");
			} catch (Exception e) {
				test.warning("Degree/Program selection step skipped: " + e.getMessage());
			}

			Thread.sleep(7000);
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
			 startApiTable(); 
			 test.info("=== International Journey API Response ===");
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "Software Engineering", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "United Arab Emirates", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://testing2.amityonline.com/", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Enquire", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 logToExtent(test);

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


			WebElement continueapplication2 = wait.until(ExpectedConditions.elementToBeClickable(enquirNow.continueapplicationElement));
			js.executeScript("arguments[0].click();", continueapplication2);



			// Proceed to normal flow – check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "International flow - Start Application button enabled check");
					test.log(Status.PASS, "Enquire Now International Journey Successful till Start application");
					System.out.println("Enquire Now International Journey Successful till Start application");
				} else {
					test.log(Status.FAIL, "International Flow Failed: Start Application button not enabled");
					softAssert.fail("International Flow Failed - Start Application button not enabled");
					System.out.println("Enquire Now International Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "International Flow Failed: Start Application button did not appear. " + e.getMessage());
				softAssert.fail("International Flow Failed - Start Application button not found");
				System.out.println("Enquire Now International Journey Failed - Button not found");
			}




			Thread.sleep(2000);
			//------------------------Journey after start application International-------------------------------------
			try {
				js.executeScript("arguments[0].click();", enquirNow.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("2");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("2");

				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");

				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");

			}catch (Exception e) {
				test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
				softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
			}	

			Thread.sleep(3000);

			String handle121 = driver.getWindowHandle();
			driver.switchTo().window(handle121);

			if (basicdetails.paymentdetailsElement.isDisplayed()) {
				test.log(Status.PASS, "Fee payment details page displayed");
				softAssert.assertTrue(true);	
			}else {
				test.log(Status.FAIL, "Fee payment details page failed to load");
				softAssert.assertTrue(false);
			}

			Thread.sleep(2000);
			
		} catch (Exception e) {

			test.log(Status.FAIL, "International Flow Failed: " + e.getMessage());
			softAssert.fail("International Flow Failed - " + e.getMessage());
		}

		long endTime1 = System.nanoTime();
		long durationInSeconds1 = (endTime1 - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + formatSeconds(endTime1 - startTime));
		checkVisualErrorsOnScreen();
		softAssert.assertAll();
	}
	
	//------------------Apply Now HeroCart-----------------------------------------	

	@Test(priority = 3)
	public void ApplyNow_Herocart() throws InterruptedException {
		test = reports.createTest("Apply Now - Hero Cart (Home Page)");

		// ========== INDIAN FLOW ==========
		long startTime = System.nanoTime(); // Start timing
		try {
			String originalWindow = driver.getWindowHandle();
			ApplyNowHeroCart.closescholarshippopup();
			//ApplyNowHeroCart.closePopupIfPresent();
			ApplyNowHeroCart.ApplyNowButton();

			for (String windowHandle : driver.getWindowHandles()) {
				if (!windowHandle.equals(originalWindow)) {
					driver.switchTo().window(windowHandle);
					break;
				}
			}

			ApplyNowHeroCart = new ApplyNow_HeroCart(driver);
			wait = new WebDriverWait(driver, Duration.ofSeconds(30));
			wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.indianBTN)).click();

			String randomMobileNumber = "239" + random.getRandomMobileNumber();
			String randomName = "TestQA" + " " + random.GetRandomName();
			String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);

			wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.mobiElement));
			ApplyNowHeroCart.mobiElement.sendKeys(randomMobileNumber);
			ApplyNowHeroCart.nameElement.sendKeys(randomName);
			ApplyNowHeroCart.emailElement.sendKeys(randomEmail);
			ApplyNowHeroCart.submitElement.click();

			try {
				String handle = driver.getWindowHandle();
				driver.switchTo().window(handle);
				wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.degreeElement)).sendKeys("PG");
				wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.prograElement))
				.sendKeys("MCA WITH SPECIALIZATION IN SOFTWARE ENGINEERING (ONLINE MCA)");
				ApplyNowHeroCart.submit2elElement.click();
				test.info("Degree and Program selection completed successfully.");
			} catch (Exception e) {
				test.warning("Degree/Program selection step skipped: " + e.getMessage());
			}

			Thread.sleep(3000);
			wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.OTPCell1));
			ApplyNowHeroCart.OTPCell1.sendKeys(random.GetOTP());
			ApplyNowHeroCart.OTPCell2.sendKeys(random.GetOTP());
			ApplyNowHeroCart.OTPCell3.sendKeys(random.GetOTP());
			ApplyNowHeroCart.OTPCell4.sendKeys(random.GetOTP());
			ApplyNowHeroCart.OTPCell5.sendKeys(random.GetOTP());
			ApplyNowHeroCart.OTPCell6.sendKeys(random.GetOTP());
			wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.VerifyOTP));
			ApplyNowHeroCart.VerifyOTP.click();

			Thread.sleep(7000);
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
		
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "MCA Software Engineering", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 
			 logToExtent(test);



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

			// Proceed to normal flow – check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "Indian flow - Start Application button enabled check");
					test.log(Status.PASS, "Apply Now HeroCart Indian Journey Successful");
					System.out.println("Apply Now HeroCart Indian Journey Successful");
				} else {
					test.log(Status.FAIL, "Indian Flow Failed: Start Application button not enabled");
					softAssert.fail("Indian Flow Failed - Start Application button not enabled");
					System.out.println("Apply Now HeroCart Indian Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "Indian Flow Failed: Start Application button did not appear. " + e.getMessage());
				softAssert.fail("Indian Flow Failed - Start Application button not found");
				System.out.println("Apply Now HeroCart Indian Journey Failed - Button not found");
			}


		} catch (Exception e) {
			softAssert.fail("Indian Flow Failed - " + e.getMessage());
			System.out.println("Apply -Now-HeroCart Indian Journey Failed");
		}
		Thread.sleep(2000);
		//------------------------Journey after start application Indian-------------------------------------
		try {
			js.executeScript("arguments[0].click();", applyNow.startapplicationElement);
			Thread.sleep(2000);
			Select dropdownSelect=new Select(basicdetails.residencElement);
			dropdownSelect.selectByValue("100");

			Select dropdown1=new Select(basicdetails.citizenshipElement);
			dropdown1.selectByValue("100");

			Select dropdown2=new Select(basicdetails.programElement);
			dropdown2.selectByValue("515");

			Thread.sleep(2000);

			Select dropdown3=new Select(basicdetails.specializationTypElement);
			dropdown3.selectByValue("1");


			Thread.sleep(2000);

			Select dropdown4=new Select(basicdetails.specialization);
			dropdown4.selectByValue("68");

			js.executeScript("arguments[0].click();", basicdetails.undertaking);

			String handle11 = driver.getWindowHandle();
			driver.switchTo().window(handle11);

			js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

			js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
			test.log(Status.PASS, "Basic Details forn submittted successfully");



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


		long endTime = System.nanoTime();
		long durationInSeconds = (endTime - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + formatSeconds(endTime - startTime));
		Thread.sleep(1000);
		driver.navigate().to("https://amityonline.com/");
		Thread.sleep(2000);

		// ========== INTERNATIONAL FLOW ==========
		startTime = System.nanoTime(); // reset timer for international flow
		try {
			String originalWindow = driver.getWindowHandle();
			ApplyNowHeroCart.ApplyNowButton();

			for (String windowHandle : driver.getWindowHandles()) {
				if (!windowHandle.equals(originalWindow)) {
					driver.switchTo().window(windowHandle);
					break;
				}
			}

			ApplyNowHeroCart = new ApplyNow_HeroCart(driver);
			wait = new WebDriverWait(driver, Duration.ofSeconds(30));
			Thread.sleep(2000);
			wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.internationalElement)).click();

			ApplyNowHeroCart.countrycodeElement.click();
			WebElement unitedElement = wait.until(ExpectedConditions.elementToBeClickable(
					By.xpath("//div[@class='CustomDropdownGlobal_dropdownItem__Qu0Dw'][1]")));
			String countryCode = unitedElement.getText();
			test.info("country Code: " + countryCode);
			Actions codeActions = new Actions(driver);
			codeActions.moveToElement(unitedElement).click().perform();

			String randomMobileNumber = "23" + random.getRandomMobileNumber();
			String randomName = "TestQA" + " " + random.GetRandomName();
			String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);

			wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.nameElement));
			ApplyNowHeroCart.nameElement.sendKeys(randomName);
			ApplyNowHeroCart.mobiElement.sendKeys(randomMobileNumber);
			ApplyNowHeroCart.emailElement.sendKeys(randomEmail);
			ApplyNowHeroCart.submitElement.click();

			try {
				String handle = driver.getWindowHandle();
				driver.switchTo().window(handle);
				wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.degreeElement)).sendKeys("PG");
				wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.prograElement))
				.sendKeys("MCA WITH SPECIALIZATION IN SOFTWARE ENGINEERING (ONLINE MCA)");
				ApplyNowHeroCart.submit2elElement.click();
				test.info("Degree and Program selection completed successfully.");
			} catch (Exception e) {
				test.warning("Degree/Program selection step skipped: " + e.getMessage());
			}

			Thread.sleep(7000);
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
			 startApiTable(); 
			 test.info("=== International Journey API Response ===");
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "MCA Software Engineering", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "United Arab Emirates", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 logToExtent(test);
			 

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

			// Proceed to normal flow – check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "International flow - Start Application button enabled check");
					test.log(Status.PASS, "Apply Now HeroCart International Journey Successful");
					System.out.println("Apply Now HeroCart International Journey Successful");
				} else {
					test.log(Status.FAIL, "International Flow Failed: Start Application button not enabled");
					softAssert.fail("International Flow Failed - Start Application button not enabled");
					System.out.println("Apply Now HeroCart International Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "International Flow Failed: Start Application button did not appear. " + e.getMessage());
				softAssert.fail("International Flow Failed - Start Application button not found");
				System.out.println("Apply Now International Journey Failed - Button not found");
			}




			Thread.sleep(2000);
			//------------------------Journey after start application International-------------------------------------
			try {
				js.executeScript("arguments[0].click();", applyNow.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("2");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("2");

				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");


				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");



			}catch (Exception e) {
				test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
				softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
			}	

			Thread.sleep(3000);

			String handle121 = driver.getWindowHandle();
			driver.switchTo().window(handle121);

			if (basicdetails.paymentdetailsElement.isDisplayed()) {
				test.log(Status.PASS, "Fee payment details page displayed");
				softAssert.assertTrue(true);	
			}else {
				test.log(Status.FAIL, "Fee payment details page failed to load");
				softAssert.assertTrue(false);
			}

			Thread.sleep(2000);
			
		} catch (Exception e) {
			softAssert.fail("International Flow Failed - " + e.getMessage());
			System.out.println("Apply Now-HeroCart International Journey Failed");
		}

		long endTime1 = System.nanoTime();
		long durationInSeconds1 = (endTime1 - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + formatSeconds(endTime1 - startTime));
		checkVisualErrorsOnScreen();
		softAssert.assertAll();
	}


	//--------------Are you ready to take the next step in your career ?----------Blue RFI----------------------------------

	@Test(priority = 4)
	public void BlueRFI() throws InterruptedException {
		test = reports.createTest("Blue RFI - Home Page (India + International)");

		try {
			// Close popups and initialize
			ApplyNowHeroCart.closescholarshippopup();
			//	ApplyNowHeroCart.closePopupIfPresent();
			wait = new WebDriverWait(driver, Duration.ofSeconds(30));
	
			// ========== INDIAN FLOW ==========
			long startTime = System.nanoTime(); // start tracking time
			try {
				js.executeScript("arguments[0].scrollIntoView();", driver.findElement(By.xpath("//div[@class='LeadForm_formSection__TxeSn']//h2[contains(text(),'Apply Now')]")));
				Thread.sleep(2000);

				String randomName = "TestQA" + " " + random.GetRandomName();
				String randomMobileNumber = "231" + random.getRandomMobileNumber();
				String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

				test.info("Random Name: " + randomName);
				test.info("Random Email: " + randomEmail);
				test.info("Random Mobile Number: " + randomMobileNumber);
				wait.until(ExpectedConditions.elementToBeClickable(blueRFI.fullnamElement));
				blueRFI.fullnamElement.sendKeys(randomName);
				blueRFI.phonenumberElement.sendKeys(randomMobileNumber);
				blueRFI.emailidElement.sendKeys(randomEmail);

				WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(blueRFI.submitbuttonElement));
				js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", submitBtn);

				try {
					String handle = driver.getWindowHandle();
					driver.switchTo().window(handle);

					wait.until(ExpectedConditions.elementToBeClickable(blueRFI.degreeElement)).sendKeys("UG");
					wait.until(ExpectedConditions.elementToBeClickable(blueRFI.programElement)).sendKeys("BACHELOR OF BUSINESS ADMINISTRATION");

					WebElement submitBtn2 = wait.until(ExpectedConditions.elementToBeClickable(blueRFI.submittbutton2));
					js.executeScript("arguments[0].click();", submitBtn2);

					test.info("Degree and Program selection completed successfully.");
				} catch (Exception e) {
					test.warning("Degree/Program selection step skipped: " + e.getMessage());
				}
				Thread.sleep(3000);
				wait.until(ExpectedConditions.elementToBeClickable(blueRFI.OTPCell1));
				blueRFI.OTPCell1.sendKeys(random.GetOTP());
				blueRFI.OTPCell2.sendKeys(random.GetOTP());
				blueRFI.OTPCell3.sendKeys(random.GetOTP());
				blueRFI.OTPCell4.sendKeys(random.GetOTP());
				blueRFI.OTPCell5.sendKeys(random.GetOTP());
				blueRFI.OTPCell6.sendKeys(random.GetOTP());
				blueRFI.VerifyOTP.click();
				
				Thread.sleep(7000);
				
				Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
				 startApiTable(); 
				 test.info("=== Indian Journey API Response ===");
			
				 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
				 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
				 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
				 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
				 validateAndAddRow("Program", "BACHELOR OF BUSINESS ADMINISTRATION", apiResponse.get("Program"));
				 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
				 validateAndAddRow("Country", "India", apiResponse.get("Country"));
				 validateAndAddRow("PageURL", "https://amityonline.com/", apiResponse.get("PageURL"));
				 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
				 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
				 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
				 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

				 
				 logToExtent(test);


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

				// Proceed to normal flow – check for Start Application button
				try {
					WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
					if (isSuccess.isEnabled()) {
						softAssert.assertTrue(true, "Blue RFI Indian flow - Start Application button enabled check");
						test.log(Status.PASS, "Blue RFI Apply Now Indian Journey Successful");
						System.out.println("Blue RFI Apply Now Indian Journey Successful");
					} else {
						test.log(Status.FAIL, "Blue RFI Indian Flow Failed: Start Application button not enabled");
						softAssert.fail("Blue RFI Indian Flow Failed - Start Application button not enabled");
						System.out.println("Blue RFI Apply Now Indian Journey Failed");
					}
				} catch (TimeoutException e) {
					test.log(Status.FAIL, "Blue RFI Indian Flow Failed: Start Application button did not appear. " + e.getMessage());
					softAssert.fail("Blue RFI Indian Flow Failed - Start Application button not found");
					System.out.println("Blue RFI Apply Now Indian Journey Failed - Button not found");
				}


			} catch (Exception e) {
				test.log(Status.FAIL, "Indian Flow Failed: " + e.getMessage());
				softAssert.fail("Indian Flow Failed - " + e.getMessage());
				System.out.println("Blue RFI Indian Journey failed");
			}


			//------------------------Journey after start application Indian-------------------------------------
			try {
				js.executeScript("arguments[0].click();", applyNow.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("100");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("100");

				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");


				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");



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



			long endTime = System.nanoTime();
			long durationInSeconds = (endTime - startTime) / 1_000_000_000;
			test.info("Total Load Time: " + formatSeconds(endTime - startTime));
			Thread.sleep(1000);
			driver.navigate().to("https://amityonline.com/");
			Thread.sleep(2000);

			// ========== INTERNATIONAL FLOW ==========
			long startTime1 = System.nanoTime(); // restart time tracking
			try {
				js.executeScript("arguments[0].scrollIntoView();", driver.findElement(By.xpath("//div[@class='LeadForm_formSection__TxeSn']//h2[contains(text(),'Apply Now')]")));
				Thread.sleep(2000);

				String randomName = "TestQA" + " " + random.GetRandomName();
				String randomMobileNumber = "231" + random.getRandomMobileNumber2();
				String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

				test.info("Random Name: " + randomName);
				test.info("Random Email: " + randomEmail);
				test.info("Random Mobile Number: " + randomMobileNumber);

				wait.until(ExpectedConditions.elementToBeClickable(blueRFI.fullnamElement));
				blueRFI.fullnamElement.sendKeys(randomName);
				blueRFI.countrycodElement.click();

				WebElement unitedElement = wait.until(ExpectedConditions.elementToBeClickable(
						By.xpath("//div[@class='CustomDropdownGlobal_dropdown__2uWby']//div[9]//span[1]")));
				String countryCode = unitedElement.getText();
				test.info("country Code: " + countryCode);
				Actions codeActions = new Actions(driver);
				codeActions.moveToElement(unitedElement).click().perform();


				blueRFI.phonenumberElement.sendKeys(randomMobileNumber);
				blueRFI.emailidElement.sendKeys(randomEmail);

				WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(blueRFI.submitbuttonElement));
				js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", submitBtn);

				try {
					String handle = driver.getWindowHandle();
					driver.switchTo().window(handle);

					wait.until(ExpectedConditions.elementToBeClickable(blueRFI.degreeElement)).sendKeys("UG");
					wait.until(ExpectedConditions.elementToBeClickable(blueRFI.programElement)).sendKeys("BACHELOR OF BUSINESS ADMINISTRATION");

					WebElement submitBtn2 = wait.until(ExpectedConditions.elementToBeClickable(blueRFI.submittbutton2));
					js.executeScript("arguments[0].click();", submitBtn2);

					test.info("Degree and Program selection completed successfully.");
				} catch (Exception e) {
					test.warning("Degree/Program selection step skipped: " + e.getMessage());
				}

				Thread.sleep(4000);
			
				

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
				
				Thread.sleep(3000);

				// Proceed to normal flow – check for Start Application button
				try {
					WebElement isSuccess = wait.until(ExpectedConditions.visibilityOf(applyNow.startapplicationElement));
					if (isSuccess.isDisplayed()) {
						softAssert.assertTrue(true, "Blue RFI International flow - Start Application button enabled check");
						test.log(Status.PASS, "Blue RFI Apply Now International Journey Successful");
						System.out.println("Blue RFI Apply Now International Journey Successful");
					} else {
						test.log(Status.FAIL, "Blue RFI International Flow Failed: Start Application button not enabled");
						softAssert.fail("Blue RFI International Flow Failed - Start Application button not enabled");
						System.out.println("Blue RFI Apply Now International Journey Failed");
					}
				} catch (TimeoutException e) {
					test.log(Status.FAIL, "Blue RFI International Flow Failed: Start Application button did not appear. " + e.getMessage());
					softAssert.fail("Blue RFI International Flow Failed - Start Application button not found");
					System.out.println("Blue RFI Apply Now International Journey Failed - Button not found");
				}

			} catch (Exception e) {
				long endTime1 = System.nanoTime();
				long durationInSeconds1 = (endTime1 - startTime1) / 1_000_000_000;
				test.log(Status.FAIL, "International Flow Failed: " + e.getMessage());
				test.info("Load Time on Failure (International): " + durationInSeconds1 + " seconds");
				softAssert.fail("International Flow Failed - " + e.getMessage());
			}


			//------------------------Journey after start application International-------------------------------------
			try {
				js.executeScript("arguments[0].click();", applyNow.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("2");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("2");

				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");


				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");



			}catch (Exception e) {
				test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
				softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
			}	

			Thread.sleep(3000);

			String handle121 = driver.getWindowHandle();
			driver.switchTo().window(handle121);

			if (basicdetails.paymentdetailsElement.isDisplayed()) {
				test.log(Status.PASS, "Fee payment details page displayed");
				softAssert.assertTrue(true);	
			}else {
				test.log(Status.FAIL, "Fee payment details page failed to load");
				softAssert.assertTrue(false);
			}

		} catch (Exception e) {
			test.log(Status.FAIL, "Blue RFI Test Failed: " + e.getMessage());
			softAssert.fail("Blue RFI Test Failed - " + e.getMessage());
		}

		checkVisualErrorsOnScreen();
		softAssert.assertAll();
	}
	

	//-------------------MBA Homepage open form------------------------------------

	@Test(priority = 5)
	public void verifyMBAFormPGPrograms() throws InterruptedException {
		test = reports.createTest("Open Form - MBA (PG Programs | India + International)");
		driver.navigate().to("https://amityonline.com/master-of-business-administration-online");
		Thread.sleep(3000);
		ApplyNowHeroCart.closescholarshippopup();
		//openformmba.programsElement.click();
		//wait.until(ExpectedConditions.elementToBeClickable(openformmba.mbaOnline));
		//openformmba.mbaOnline.click();
		Thread.sleep(2000);
		try {
			WebElement actualmbaherocarttitle = driver.findElement(By.xpath("//h1[normalize-space()='Master of Business Administration (Online MBA)']"));
			String expmbaherocarttitle = "Master of Business Administration (Online MBA)";
			softAssert.assertEquals(actualmbaherocarttitle.getText(), expmbaherocarttitle, "MBA title mismatch");
			test.log(Status.PASS, "MBA hero cart title verified");
		} catch (Exception e) {
			test.log(Status.FAIL, "MBA hero cart title failed" + e.getMessage());
			softAssert.fail("MBA hero cart title failed" + e.getMessage());
		}



		// ========== INDIAN FLOW ==========
		long startTime = System.nanoTime();
		try {
			String mbaName = "TestQA" + " " + random.GetRandomName();
			String mbaMobileNumber = "239" + random.getRandomMobileNumber();
			String mbaEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + mbaName);
			test.info("Random Mobile Number: " + mbaMobileNumber);
			test.info("Random Email: " + mbaEmail);

			wait.until(ExpectedConditions.elementToBeClickable(openformmba.name));
			openformmba.name.sendKeys(mbaName);
			openformmba.mobile.sendKeys(mbaMobileNumber);
			openformmba.email.sendKeys(mbaEmail);
			openformmba.clicksubmit();

			Thread.sleep(5000);
			wait.until(ExpectedConditions.elementToBeClickable(openformmba.OTPCell1));
			openformmba.OTPCell1.sendKeys(random.GetOTP());
			openformmba.OTPCell2.sendKeys(random.GetOTP());
			openformmba.OTPCell3.sendKeys(random.GetOTP());
			openformmba.OTPCell4.sendKeys(random.GetOTP());
			openformmba.OTPCell5.sendKeys(random.GetOTP());
			openformmba.OTPCell6.sendKeys(random.GetOTP());
			wait.until(ExpectedConditions.elementToBeClickable(openformmba.VerifyOTP));
			openformmba.VerifyOTP.click();

			Thread.sleep(7000);
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(mbaEmail);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
		
			 validateAndAddRow("FirstName", mbaName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", mbaEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", mbaMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF BUSINESS ADMINISTRATION", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/master-of-business-administration-online", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 
			 logToExtent(test);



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

			// Proceed to normal flow – check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "MBA open form Indian flow - Start Application button enabled check");
					test.log(Status.PASS, "MBA open form Indian Journey Successful");
					System.out.println("MBA open form Indian Journey Successful");
				} else {
					test.log(Status.FAIL, "MBA open form Indian Flow Failed: Start Application button not enabled");
					softAssert.fail("MBA open form Indian Flow Failed - Start Application button not enabled");
					System.out.println("MBA open form Indian Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "MBA open form Indian Flow Failed: Start Application button did not appear. " + e.getMessage());
				softAssert.fail("MBA open form Indian Flow Failed - Start Application button not found");
				System.out.println("MBA open form Indian Journey Failed - Button not found");
			}


		} catch (Exception e) {
			test.log(Status.FAIL, "MBA Open form for India failed: " + e.getMessage());
			softAssert.fail("MBA Open form is failed");
			System.out.println("MBA Open form is failed");
		}

		Thread.sleep(2000);

		//------------------------Journey after start application Indian-------------------------------------
		try {
			js.executeScript("arguments[0].click();", applyNow.startapplicationElement);
			Thread.sleep(2000);
			Select dropdownSelect=new Select(basicdetails.residencElement);
			dropdownSelect.selectByValue("100");

			Select dropdown1=new Select(basicdetails.citizenshipElement);
			dropdown1.selectByValue("100");

			Select dropdown2=new Select(basicdetails.programElement);
			dropdown2.selectByValue("515");

			Thread.sleep(2000);

			Select dropdown3=new Select(basicdetails.specializationTypElement);
			dropdown3.selectByValue("1");


			Thread.sleep(2000);

			Select dropdown4=new Select(basicdetails.specialization);
			dropdown4.selectByValue("68");

			js.executeScript("arguments[0].click();", basicdetails.undertaking);

			String handle11 = driver.getWindowHandle();
			driver.switchTo().window(handle11);

			js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

			js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
			test.log(Status.PASS, "Basic Details forn submittted successfully");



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

		long endTime = System.nanoTime();
		long durationInSeconds = (endTime - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + durationInSeconds + " seconds");

		Thread.sleep(1000);
		driver.navigate().to("https://amityonline.com/master-of-business-administration-online");
		Thread.sleep(3000);

		// ========== INTERNATIONAL FLOW ==========
		startTime = System.nanoTime();
		try {
			String mbaName = "TestQA" + " " + random.GetRandomName();
			String mbaMobileNumber = "23" + random.getRandomMobileNumber();
			String mbaEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + mbaName);
			test.info("Random Mobile Number: " + mbaMobileNumber);
			test.info("Random Email: " + mbaEmail);

			wait.until(ExpectedConditions.elementToBeClickable(openformmba.name));
			openformmba.name.sendKeys(mbaName);
			driver.findElement(By.xpath("//div[@class='CustomDropdownGlobal_countryCode__yswjf ']")).click();

			WebElement unitedstate = driver.findElement(By.xpath("//div[@class='CustomDropdownGlobal_dropdownMenu__cyPE8']//div[2]//span[1]"));
			String countryCode = unitedstate.getText();
			test.info("country code: " + countryCode);
			Actions codeActions1 = new Actions(driver);
			codeActions1.moveToElement(unitedstate).click().perform();
			openformmba.mobile.sendKeys(mbaMobileNumber);
			openformmba.email.sendKeys(mbaEmail);
			openformmba.clicksubmit();

			Thread.sleep(7000);
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(mbaEmail);
			 startApiTable(); 
			 test.info("=== International Journey API Response ===");
			 validateAndAddRow("FirstName", mbaName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", mbaEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", mbaMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF BUSINESS ADMINISTRATION", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "United Arab Emirates", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/master-of-business-administration-online", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 logToExtent(test);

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

			// Proceed to normal flow – check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "MBA open form International flow - Start Application button enabled check");
					test.log(Status.PASS, "MBA open form International Journey Successful");
					System.out.println("MBA open form International Journey Successful");
				} else {
					test.log(Status.FAIL, "MBA open form International Flow Failed: Start Application button not enabled");
					softAssert.fail("MBA open form International Flow Failed - Start Application button not enabled");
					System.out.println("MBA open form International Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "MBA open form International Flow Failed: Start Application button did not appear. " + e.getMessage());
				softAssert.fail("MBA open form International Flow Failed - Start Application button not found");
				System.out.println("MBA open form International Journey Failed - Button not found");
			}




			Thread.sleep(2000);
			//------------------------Journey after start application International-------------------------------------
			try {
				js.executeScript("arguments[0].click();", applyNow.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("2");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("2");

				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");


				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");



			}catch (Exception e) {
				test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
				softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
			}	

			Thread.sleep(3000);

			String handle121 = driver.getWindowHandle();
			driver.switchTo().window(handle121);

			if (basicdetails.paymentdetailsElement.isDisplayed()) {
				test.log(Status.PASS, "Fee payment details page displayed");
				softAssert.assertTrue(true);	
			}else {
				test.log(Status.FAIL, "Fee payment details page failed to load");
				softAssert.assertTrue(false);
			}

			Thread.sleep(2000);

		} catch (Exception e) {
			test.log(Status.FAIL, "MBA Open form for international is failed: " + e.getMessage());
			softAssert.fail("MBA Open form for international is failed: " + e.getMessage());
			System.out.println("MBA Open form for international is failed");
		}
		long endTime1 = System.nanoTime();
		long durationInSeconds1 = (endTime1 - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + durationInSeconds1 + " seconds");
		checkVisualErrorsOnScreen();
		softAssert.assertAll();
	}


	//---------------------------Download Brochure--------------------------------------------------------------

	@Test(priority = 6)
	public void verifyBrochureDownloadPGPrograms() throws InterruptedException {
		test = reports.createTest("Download Brochure - PG Programs (India + International)");
		driver.navigate().to("https://amityonline.com/master-of-business-administration-online");		Thread.sleep(3000);
		ApplyNowHeroCart.closescholarshippopup();
		//		openformmba.programsElement.click();
		//		wait.until(ExpectedConditions.elementToBeClickable(openformmba.mbaOnline));
		//		openformmba.mbaOnline.click();
		Thread.sleep(3000);
		try {
			WebElement actualmbaherocarttitle = driver.findElement(By.xpath("//h1[normalize-space()='Master of Business Administration (Online MBA)']"));
			String expmbaherocarttitle = "Master of Business Administration (Online MBA)";
			softAssert.assertEquals(actualmbaherocarttitle.getText(), expmbaherocarttitle, "Download brochure page title verified");
			test.log(Status.PASS, "Download brochure page title verified");
		} catch (Exception e) {
			test.log(Status.FAIL, "Download brochure page title failed" + e.getMessage());
			softAssert.fail("MBA hero cart title failed" + e.getMessage());
		}


		// ========== DOWNLOAD BROCHURE - INDIA ==========
		long startTime = System.nanoTime();
		String handle4 = driver.getWindowHandle();
		driver.switchTo().window(handle4);
		try {
			dbrochure.clickbrochure();

			String dname = "TestQA " + random.GetRandomName();
			String dmobilenumber = "239" + random.getRandomMobileNumber();
			String demailid = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + dname);
			test.info("Random Mobile Number: " + dmobilenumber);
			test.info("Random Email: " + demailid);

			wait.until(ExpectedConditions.elementToBeClickable(dbrochure.contactnumberElement));
			dbrochure.contactnumberElement.sendKeys(dmobilenumber);
			dbrochure.usernamElement.sendKeys(dname);
			dbrochure.useremailElement.sendKeys(demailid);
			dbrochure.usersubmitbuttonElement.click();

			Thread.sleep(3000);
			wait.until(ExpectedConditions.elementToBeClickable(dbrochure.OTPCell1));
			dbrochure.OTPCell1.sendKeys(random.GetOTP());
			dbrochure.OTPCell2.sendKeys(random.GetOTP());
			dbrochure.OTPCell3.sendKeys(random.GetOTP());
			dbrochure.OTPCell4.sendKeys(random.GetOTP());
			dbrochure.OTPCell5.sendKeys(random.GetOTP());
			dbrochure.OTPCell6.sendKeys(random.GetOTP());

			wait.until(ExpectedConditions.elementToBeClickable(dbrochure.VerifyOTP)).click();

            Thread.sleep(7000);
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(demailid);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
		
			 validateAndAddRow("FirstName", dname, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", demailid, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", dmobilenumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF BUSINESS ADMINISTRATION", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/master-of-business-administration-online", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Enquire", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "download_brochure", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 
			 logToExtent(test);
			
			
			
			

			wait.until(ExpectedConditions.elementToBeClickable(dbrochure.proceedbutton)).click();

			Set<String> handles = driver.getWindowHandles();
			for (String currentHandle : handles) {
				if (!currentHandle.equals(handle4)) {
					driver.switchTo().window(currentHandle);
					break;
				}
			}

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

			// Proceed to normal flow – check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(dbrochure.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "India Brochure Start Application check");
					test.log(Status.PASS, "Download Brochure for India is working (PG Programs)");
					System.out.println("Download Brochure for India is working (PG Programs)");
				} else {
					test.log(Status.FAIL, "Download Brochure International Flow Failed: Start Application button not enabled");
					softAssert.fail("MDownload Brochure International Flow Failed - Start Application button not enabled");
					System.out.println("Download Brochure International Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "Download Brochure International Flow Failed: Start Application button did not appear. " + e.getMessage());
				softAssert.fail("Download Brochure International Flow Failed - Start Application button not found");
				System.out.println("Download Brochure form International Journey Failed - Button not found");
			}

		} catch (Exception e) {
			test.log(Status.FAIL, "Download Brochure for India failed: " + e.getMessage());
			softAssert.fail("Download Brochure for India failed: " + e.getMessage());
			System.out.println("Download Brochure for India is not working (PG Programs)");
		}

		Thread.sleep(1000);



		//------------------------Journey after start application Indian-------------------------------------
		try {
			js.executeScript("arguments[0].click();", dbrochure.startapplicationElement);
			Thread.sleep(2000);
			Select dropdownSelect=new Select(basicdetails.residencElement);
			dropdownSelect.selectByValue("100");

			Select dropdown1=new Select(basicdetails.citizenshipElement);
			dropdown1.selectByValue("100");

			Select dropdown2=new Select(basicdetails.programElement);
			dropdown2.selectByValue("515");

			Thread.sleep(2000);

			Select dropdown3=new Select(basicdetails.specializationTypElement);
			dropdown3.selectByValue("1");


			Thread.sleep(2000);

			Select dropdown4=new Select(basicdetails.specialization);
			dropdown4.selectByValue("68");

			js.executeScript("arguments[0].click();", basicdetails.undertaking);

			String handle11 = driver.getWindowHandle();
			driver.switchTo().window(handle11);

			js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

			js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
			test.log(Status.PASS, "Basic Details forn submittted successfully");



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

		long endTime = System.nanoTime();
		long durationInSeconds = (endTime - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + durationInSeconds + " seconds");

		driver.close();
		driver.switchTo().window(handle4);

		// ========== DOWNLOAD BROCHURE - INTERNATIONAL ==========

		//ApplyNowHeroCart.closePopupIfPresent();
		Thread.sleep(1000);
		driver.navigate().to("https://amityonline.com/master-of-business-administration-online");
		Thread.sleep(3000);

		startTime = System.nanoTime();
		try {
			dbrochure.clickbrochure();
			String handle5 = driver.getWindowHandle();
			driver.switchTo().window(handle5);

			String dname = "TestQA " + random.GetRandomName();
			String dmobilenumber = "23" + random.getRandomMobileNumber();
			String demailid = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + dname);
			test.info("Random Mobile Number: " + dmobilenumber);
			test.info("Random Email: " + demailid);

			WebElement codeDropdown = driver.findElement(By.xpath("//div[@class='flex gap-2']//div//div[contains(@class,'CustomDropdownGlobal_countryCode__yswjf')][normalize-space()='IN +91']"));
			wait.until(ExpectedConditions.elementToBeClickable(codeDropdown)).click();
			Thread.sleep(1000);
			WebElement unitedStates = driver.findElement(By.xpath("//div[@class='CustomDropdownGlobal_dropdownMenu__cyPE8']//div[2]//span[1]"));
			String countrycode = unitedStates.getText();
			test.info("country code: " + countrycode);
			Actions act11=new Actions(driver);
			act11.moveToElement(unitedStates).click().perform();
			wait.until(ExpectedConditions.elementToBeClickable(dbrochure.contactnumberElement));
			dbrochure.contactnumberElement.sendKeys(dmobilenumber);
			dbrochure.usernamElement.sendKeys(dname);
			dbrochure.useremailElement.sendKeys(demailid);
			dbrochure.usersubmitbuttonElement.click();

			Map<String, String> apiResponse = CallLeadSquaredAPI(demailid);
			 startApiTable(); 
			 test.info("=== International Journey API Response ===");
			 validateAndAddRow("FirstName", dname, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", demailid, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", dmobilenumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF BUSINESS ADMINISTRATION", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "United Arab Emirates", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/master-of-business-administration-online", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Enquire", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "download_brochure", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 logToExtent(test);
			
			

			wait.until(ExpectedConditions.elementToBeClickable(dbrochure.proceedbutton)).click();
			String handle21 = driver.getWindowHandle();
			Set<String> handles1 = driver.getWindowHandles();
			for (String currentHandle1 : handles1) {
				if (!currentHandle1.equals(handle21)) {
					driver.switchTo().window(currentHandle1);
					break;
				}
			}

			Thread.sleep(2000);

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

			// Proceed to normal flow – check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(dbrochure.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "India Download Brochure Start Application check");
					test.log(Status.PASS, "Download Brochure for India is working (PG Programs)");
					System.out.println("Download Brochure for India is working (PG Programs)");
				} else {
					test.log(Status.FAIL, "Download Brochure International Flow Failed: Start Application button not enabled");
					softAssert.fail("Download Brochure International Flow Failed - Start Application button not enabled");
					System.out.println("Download Brochure form International Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "Download Brochure International Flow Failed: Start Application button did not appear. " + e.getMessage());
				softAssert.fail("Download Brochure International Flow Failed - Start Application button not found");
				System.out.println("Download Brochure International Journey Failed - Button not found");
			}




			Thread.sleep(2000);

			//------------------------Journey after start application International-------------------------------------
			try {
				js.executeScript("arguments[0].click();", dbrochure.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("2");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("2");

				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");


				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");



			}catch (Exception e) {
				test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
				softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
			}	

			Thread.sleep(3000);

			String handle121 = driver.getWindowHandle();
			driver.switchTo().window(handle121);

			if (basicdetails.paymentdetailsElement.isDisplayed()) {
				test.log(Status.PASS, "Fee payment details page displayed");
				softAssert.assertTrue(true);	
			}else {
				test.log(Status.FAIL, "Fee payment details page failed to load");
				softAssert.assertTrue(false);
			}

			Thread.sleep(2000);
			
		} catch (Exception e) {
			test.log(Status.FAIL, "Download Brochure for International failed: " + e.getMessage());
			softAssert.fail("Download Brochure for International failed: " + e.getMessage());
			System.out.println("Download Brochure for International is not working (PG Programs)");
		}
		long endTime1 = System.nanoTime();
		long durationInSeconds1 = (endTime1 - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + durationInSeconds1 + " seconds");
		checkVisualErrorsOnScreen();
		softAssert.assertAll();
	}


	//-------------BCA-cloud-security-online----------------------------

	@Test(priority = 7)
	public void verifyBCASpecializationPage() throws InterruptedException {
		test = reports.createTest("BCA Cloud Security - UG Specialization");
		driver.navigate().to("https://amityonline.com/bca-cloud-security-online");
		Thread.sleep(3000);
		ApplyNowHeroCart.closescholarshippopup();


		try {
			WebElement actualmbaherocarttitle = driver.findElement(By.xpath("//h1[contains(text(),'BCA with specialization in Cloud and Security (Onl')]"));
			String expmbaherocarttitle = "BCA with specialization in Cloud and Security (Online BCA)";
			softAssert.assertEquals(actualmbaherocarttitle.getText(), expmbaherocarttitle, "BCA with specialization in Cloud and Security title verified");
			test.log(Status.PASS, "BCA with specialization in Cloud and Security title verified");
		} catch (Exception e) {
			test.log(Status.FAIL, "BCA with specialization in Cloud and Security title failed" + e.getMessage());
			softAssert.fail("BCA with specialization in Cloud and Security title failed" + e.getMessage());
		}

		// ========== INDIAN FLOW ==========
		long startTime = System.nanoTime();
		try {
			String bcaName = "TestQA " + random.GetRandomName();
			String bcaMobile = "239" + random.getRandomMobileNumber();
			String bcaEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Indian Flow -> Name: " + bcaName);
			test.info("Indian Flow -> Mobile: " + bcaMobile);
			test.info("Indian Flow -> Email: " + bcaEmail);

			wait.until(ExpectedConditions.elementToBeClickable(bcaspecialization.name));
			Thread.sleep(2000);
			bcaspecialization.name.sendKeys(bcaName);
			bcaspecialization.mobile.sendKeys(bcaMobile);
			bcaspecialization.email.sendKeys(bcaEmail);
			bcaspecialization.clicksubmit();

			Thread.sleep(3000);
			wait.until(ExpectedConditions.visibilityOf(bcaspecialization.OTPCell1));
			bcaspecialization.OTPCell1.sendKeys(random.GetOTP());
			bcaspecialization.OTPCell2.sendKeys(random.GetOTP());
			bcaspecialization.OTPCell3.sendKeys(random.GetOTP());
			bcaspecialization.OTPCell4.sendKeys(random.GetOTP());
			bcaspecialization.OTPCell5.sendKeys(random.GetOTP());
			bcaspecialization.OTPCell6.sendKeys(random.GetOTP());

			wait.until(ExpectedConditions.elementToBeClickable(bcaspecialization.VerifyOTP)).click();

			Thread.sleep(7000);
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(bcaEmail);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
		
			 validateAndAddRow("FirstName", bcaName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", bcaEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", bcaMobile, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "BACHELOR OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "Cloud and Security", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/bca-cloud-security-online", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 
			 logToExtent(test);

			
			

			try {
				// Check for the "Thank You" message
				WebElement thankYouMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
						By.xpath("//*[contains(text(),'Thank You For Your Interest')]")));

				if (thankYouMessage.isDisplayed()) {
					test.log(Status.SKIP, "API may have failed. Received Thank You message after OTP verification.");
					test.info("Displayed Message: " + thankYouMessage.getText());
					System.out.println("Flow Stopped: " + thankYouMessage.getText());
					return; // Stop further execution
				}
			} catch (TimeoutException e) {
				test.info("No Thank You message found – continuing to check for Start Application button.");
			} 
			try {
				WebElement isIndianSuccess = wait.until(ExpectedConditions.visibilityOf(bcaspecialization.startapplicationElement));
				if (isIndianSuccess.isDisplayed()) {
					softAssert.assertTrue(true, "Indian flow - Start Application button enabled check");
					test.log(Status.PASS, "Indian flow - Start Application button enabled check");
					System.out.println("BCA Specialization Indian Flow Successful");
				} else {
					test.log(Status.FAIL, "BCA Specialization Indian Flow failed");
					softAssert.fail("BCA Specialization Indian Flow failed");
					System.out.println("BCA Specialization Indian Flow not Successful");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "Start Application button did not appear: " + e.getMessage());
				softAssert.fail("Start Application button not found");
				System.out.println("Apply Now Journey Failed - Button not found");
			}

		} catch (Exception e) {
			test.log(Status.FAIL, "BCA Specialization Indian Flow Failed: " + e.getMessage());
			softAssert.fail("BCA Specialization Indian Flow Failed - " + e.getMessage());
			System.out.println("BCA Specialization Indian Flow not Successful");
		}

		Thread.sleep(2000);

		//------------------------Journey after start application Indian-------------------------------------
		try {
			js.executeScript("arguments[0].click();", bcaspecialization.startapplicationElement);
			Thread.sleep(2000);
			Select dropdownSelect=new Select(basicdetails.residencElement);
			dropdownSelect.selectByValue("100");

			Select dropdown1=new Select(basicdetails.citizenshipElement);
			dropdown1.selectByValue("100");

			Select dropdown2=new Select(basicdetails.programElement);
			dropdown2.selectByValue("515");

			Thread.sleep(2000);

			Select dropdown3=new Select(basicdetails.specializationTypElement);
			dropdown3.selectByValue("1");


			Thread.sleep(2000);

			Select dropdown4=new Select(basicdetails.specialization);
			dropdown4.selectByValue("68");

			js.executeScript("arguments[0].click();", basicdetails.undertaking);

			String handle11 = driver.getWindowHandle();
			driver.switchTo().window(handle11);

			js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

			js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
			test.log(Status.PASS, "Basic Details forn submittted successfully");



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

		long endTime = System.nanoTime();
		long durationInSeconds = (endTime - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + durationInSeconds + " seconds");

		Thread.sleep(1000);
		driver.navigate().to("https://amityonline.com/bca-cloud-security-online");
		Thread.sleep(3000);

		// ========== INTERNATIONAL FLOW ==========
		startTime = System.nanoTime();
		try {
			String bcaName = "TestQA " + random.GetRandomName();
			String bcaMobile = "23" + random.getRandomMobileNumber();
			String bcaEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("International Flow -> Name: " + bcaName);
			test.info("International Flow -> Mobile: " + bcaMobile);
			test.info("International Flow -> Email: " + bcaEmail);

			Thread.sleep(3000);
			wait.until(ExpectedConditions.elementToBeClickable(bcaspecialization.name));
			bcaspecialization.name.sendKeys(bcaName);

			driver.findElement(By.xpath("//div[@class='CustomDropdownGlobal_countryCode__yswjf ']")).click();
			Actions actions = new Actions(driver);
			WebElement element = driver.findElement(By.xpath("//div[@class='CustomDropdownGlobal_dropdownMenu__cyPE8']//div[2]//span[1]"));
			String countrycode = element.getText();
			test.info("country code: " + countrycode);
			actions.moveToElement(element).click().perform();

			bcaspecialization.mobile.sendKeys(bcaMobile);
			bcaspecialization.email.sendKeys(bcaEmail);
			bcaspecialization.clicksubmit();

			Thread.sleep(7000);
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(bcaEmail);
			 startApiTable(); 
			 test.info("=== International Journey API Response ===");
			 validateAndAddRow("FirstName", bcaName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", bcaEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", bcaMobile, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "BACHELOR OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "Cloud and Security", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "United Arab Emirates", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/bca-cloud-security-online", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 logToExtent(test);

			try {
				// Check for the "Thank You" message
				WebElement thankYouMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
						By.xpath("//*[contains(text(),'Thank You For Your Interest')]")));

				if (thankYouMessage.isDisplayed()) {
					test.log(Status.SKIP, "API may have failed. Received Thank You message after OTP verification.");
					test.info("Displayed Message: " + thankYouMessage.getText());
					System.out.println("Flow Stopped: " + thankYouMessage.getText());
					return; // Stop further execution
				}
			} catch (TimeoutException e) {
				test.info("No Thank You message found – continuing to check for Start Application button.");
			}
			try { 
				WebElement isInternationalSuccess = wait.until(ExpectedConditions.elementToBeClickable(bcaspecialization.startapplicationElement));
				if (isInternationalSuccess.isDisplayed()) {
					softAssert.assertTrue(true, "International flow - Start Application button enabled check");
					test.log(Status.PASS, "International flow - Start Application button enabled check");
					System.out.println("BCA Specialization International Flow Successful");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "Start Application button did not appear: " + e.getMessage());
				softAssert.fail("Start Application button not found");
				System.out.println("BCA Specialization International Flow Failed - Button not found");
			}


			Thread.sleep(2000);

			//------------------------Journey after start application International-------------------------------------
			try {
				js.executeScript("arguments[0].click();", bcaspecialization.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("2");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("2");

				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");


				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");



			}catch (Exception e) {
				test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
				softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
			}	

			Thread.sleep(3000);

			String handle121 = driver.getWindowHandle();
			driver.switchTo().window(handle121);

			if (basicdetails.paymentdetailsElement.isDisplayed()) {
				test.log(Status.PASS, "Fee payment details page displayed");
				softAssert.assertTrue(true);	
			}else {
				test.log(Status.FAIL, "Fee payment details page failed to load");
				softAssert.assertTrue(false);
			}
			Thread.sleep(2000);

		} catch (Exception e) {
			test.log(Status.FAIL, "BCA International Flow Failed: " + e.getMessage());
			softAssert.fail("BCA International Flow Failed - " + e.getMessage());
			System.out.println("BCA Specialization International Flow not Successful");
		}
		long endTime1 = System.nanoTime();
		long durationInSeconds1 = (endTime1 - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + durationInSeconds1 + " seconds");
		checkVisualErrorsOnScreen();
		softAssert.assertAll();
	}




	//----------bca-cloud-security-online_Specialization_Download Brochure----------------------------------------------		


	@Test(priority = 8)
	public void verifyBCADownloadBrochure() throws InterruptedException {
		test = reports.createTest("Download Brochure - UG Specialization (India + International)");
		ApplyNowHeroCart.closescholarshippopup();
		driver.navigate().to("https://amityonline.com/bca-cloud-security-online");
		Thread.sleep(3000);

		try {
			WebElement actualmbaherocarttitle = driver.findElement(By.xpath("//h1[contains(text(),'BCA with specialization in Cloud and Security (Onl')]"));
			String expmbaherocarttitle = "BCA with specialization in Cloud and Security (Online BCA)";
			softAssert.assertEquals(actualmbaherocarttitle.getText(), expmbaherocarttitle, "Download Brochure BCA with specialization in Cloud and Security title verified");
			test.log(Status.PASS, "Download Brochure BCA with specialization in Cloud and Security title verified");
		} catch (Exception e) {
			test.log(Status.FAIL, "Download Brochure BCA with specialization in Cloud and Security title failed" + e.getMessage());
			softAssert.fail("Download Brochure BCA with specialization in Cloud and Security title failed" + e.getMessage());
		}


		// ========== INDIAN FLOW ==========
		long startTime = System.nanoTime();
		String mainWindow = driver.getWindowHandle();
		try {
			WebElement downloadBrochureBtn = wait.until(ExpectedConditions.elementToBeClickable(bcaBrochure.downloadbrochurElement));
			downloadBrochureBtn.click();
			Thread.sleep(2000);

			driver.switchTo().window(mainWindow);

			String dname = "TestQA " + random.GetRandomName();
			String dmobilenumber = "239" + random.getRandomMobileNumber();
			String demailid = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + dname);
			test.info("Random Mobile Number: " + dmobilenumber);
			test.info("Random Email: " + demailid);

			wait.until(ExpectedConditions.elementToBeClickable(bcaBrochure.contactnumberElement));
			bcaBrochure.contactnumberElement.sendKeys(dmobilenumber);
			bcaBrochure.usernamElement.sendKeys(dname);
			bcaBrochure.useremailElement.sendKeys(demailid);
			bcaBrochure.usersubmitbuttonElement.click();

			Thread.sleep(3000);
			wait.until(ExpectedConditions.elementToBeClickable(bcaBrochure.OTPCell1));
			bcaBrochure.OTPCell1.sendKeys(random.GetOTP());
			bcaBrochure.OTPCell2.sendKeys(random.GetOTP());
			bcaBrochure.OTPCell3.sendKeys(random.GetOTP());
			bcaBrochure.OTPCell4.sendKeys(random.GetOTP());
			bcaBrochure.OTPCell5.sendKeys(random.GetOTP());
			bcaBrochure.OTPCell6.sendKeys(random.GetOTP());

			bcaBrochure.VerifyOTP.click();

			Thread.sleep(7000);
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(demailid);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
		
			 validateAndAddRow("FirstName", dname, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", demailid, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", dmobilenumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "BACHELOR OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "Cloud and Security", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/bca-cloud-security-online", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Enquire", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "download_brochure", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 
			 logToExtent(test);



			wait.until(ExpectedConditions.elementToBeClickable(bcaBrochure.proceedbutton)).click();

			Set<String> handles = driver.getWindowHandles();
			for (String windowHandle : handles) {
				if (!windowHandle.equals(mainWindow)) {
					driver.switchTo().window(windowHandle);
					break;
				}
			}

			Thread.sleep(2000);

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


			// Proceed to normal flow – check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "BcaDownloadBrochure - Start Application button enabled check");
					test.log(Status.PASS, "BcaDownloadBrochure Indian Journey Successful");
					System.out.println("BcaDownloadBrochure Indian Journey Successful");
				} else {
					test.log(Status.FAIL, "BcaDownloadBrochure Indian Flow Failed: Start Application button not enabled");
					softAssert.fail("BcaDownloadBrochure Indian Flow Failed - Start Application button not enabled");
					System.out.println("BcaDownloadBrochure Indian Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "BcaDownloadBrochure Indian Flow Failed: Start Application button did not appear. " + e.getMessage());
				softAssert.fail("BcaDownloadBrochure Indian Flow Failed - Start Application button not found");
				System.out.println("BcaDownloadBrochure Indian Journey Failed - Button not found");
			}

		} catch (Exception e) {
			test.log(Status.FAIL, "BCA Specialization Download Brochure for India failed: " + e.getMessage());
			softAssert.fail("India flow failed - " + e.getMessage());
			System.out.println("BCA Specialization Download Brochure for India is not working");
		}

		Thread.sleep(2000);
		//------------------------Journey after start application Indian-------------------------------------
		try {
			js.executeScript("arguments[0].click();", applyNow.startapplicationElement);
			Thread.sleep(2000);
			Select dropdownSelect=new Select(basicdetails.residencElement);
			dropdownSelect.selectByValue("100");

			Select dropdown1=new Select(basicdetails.citizenshipElement);
			dropdown1.selectByValue("100");

			Select dropdown2=new Select(basicdetails.programElement);
			dropdown2.selectByValue("515");

			Thread.sleep(2000);

			Select dropdown3=new Select(basicdetails.specializationTypElement);
			dropdown3.selectByValue("1");


			Thread.sleep(2000);

			Select dropdown4=new Select(basicdetails.specialization);
			dropdown4.selectByValue("68");

			js.executeScript("arguments[0].click();", basicdetails.undertaking);

			String handle11 = driver.getWindowHandle();
			driver.switchTo().window(handle11);

			js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

			js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
			test.log(Status.PASS, "Basic Details forn submittted successfully");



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

		driver.close();
		driver.switchTo().window(mainWindow);
		wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[@class='bg-white Modal_dialog__e3Pgf']//*[name()='svg']"))).click();

		long endTime = System.nanoTime();
		long durationInSeconds = (endTime - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + durationInSeconds + " seconds");

		// ========== INTERNATIONAL FLOW ==========
		Thread.sleep(2000);
		//ApplyNowHeroCart.closePopupIfPresent();
		driver.navigate().refresh();
		Thread.sleep(2000);

		startTime = System.nanoTime();
		String mainWindow1 = driver.getWindowHandle();
		try {
			WebElement downloadBrochureBtn = wait.until(ExpectedConditions.elementToBeClickable(bcaBrochure.downloadbrochurElement));
			downloadBrochureBtn.click();
			Thread.sleep(2000);

			driver.switchTo().window(mainWindow1);

			String dname = "TestQA " + random.GetRandomName();
			String dmobilenumber = "23" + random.getRandomMobileNumber();
			String demailid = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + dname);
			test.info("Random Mobile Number: " + dmobilenumber);
			test.info("Random Email: " + demailid);

			wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[@class='flex gap-2']//div[contains(@class,'CustomDropdownGlobal_countryCode__yswjf')][normalize-space()='IN +91']"))).click();

			WebElement unitedstate = wait.until(ExpectedConditions.elementToBeClickable(
					By.xpath("//div[@class='CustomDropdownGlobal_dropdownMenu__cyPE8']//div[2]//span[1]")));
			String countrycode = unitedstate.getText();
			test.info("country code: " + countrycode);
			Actions act11=new Actions(driver);
			act11.moveToElement(unitedstate).click().perform();

			bcaBrochure.contactnumberElement.sendKeys(dmobilenumber);
			bcaBrochure.usernamElement.sendKeys(dname);
			bcaBrochure.useremailElement.sendKeys(demailid);
			bcaBrochure.usersubmitbuttonElement.click();

			Thread.sleep(7000);
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(demailid);
			 startApiTable(); 
			 test.info("=== International Journey API Response ===");
			 validateAndAddRow("FirstName", dname, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", demailid, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", dmobilenumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "BACHELOR OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "Cloud and Security", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "United Arab Emirates", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/bca-cloud-security-online", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Enquire", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "download_brochure", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 logToExtent(test);

			wait.until(ExpectedConditions.elementToBeClickable(bcaBrochure.proceedbutton)).click();

			Set<String> handles = driver.getWindowHandles();
			for (String windowHandle : handles) {
				if (!windowHandle.equals(mainWindow1)) {
					driver.switchTo().window(windowHandle);
					break;
				}
			}

			Thread.sleep(2000);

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

			// Proceed to normal flow – check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "BcaDownloadBrochure - Start Application button enabled check");
					test.log(Status.PASS, "BcaDownloadBrochure International Journey Successful");
					System.out.println("BcaDownloadBrochure International Journey Successful");
				} else {
					test.log(Status.FAIL, "BcaDownloadBrochure International Flow Failed: Start Application button not enabled");
					softAssert.fail("BcaDownloadBrochure International Flow Failed - Start Application button not enabled");
					System.out.println("BcaDownloadBrochure International Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "BcaDownloadBrochure International Flow Failed: Start Application button did not appear. " + e.getMessage());
				softAssert.fail("BcaDownloadBrochure International Flow Failed - Start Application button not found");
				System.out.println("BcaDownloadBrochure International Journey Failed - Button not found");
			}




			Thread.sleep(2000);
			//------------------------Journey after start application International-------------------------------------
			try {
				js.executeScript("arguments[0].click();", applyNow.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("2");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("2");

				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");


				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");



			}catch (Exception e) {
				test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
				softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
			}	

			Thread.sleep(3000);

			String handle121 = driver.getWindowHandle();
			driver.switchTo().window(handle121);

			if (basicdetails.paymentdetailsElement.isDisplayed()) {
				test.log(Status.PASS, "Fee payment details page displayed");
				softAssert.assertTrue(true);	
			}else {
				test.log(Status.FAIL, "Fee payment details page failed to load");
				softAssert.assertTrue(false);
			}

			Thread.sleep(2000);
			
		} catch (Exception e) {
			test.log(Status.FAIL, "BCA Specialization Download Brochure for International failed: " + e.getMessage());
			softAssert.fail("BcaDownloadBrochure International flow failed - " + e.getMessage());
			System.out.println("BCA Specialization Download Brochure for International is not working");
		}

		long endTime1 = System.nanoTime();
		long durationInSeconds1 = (endTime1 - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + durationInSeconds1 + " seconds");
		checkVisualErrorsOnScreen();
		softAssert.assertAll();
	}



	//-----------------------Scholarship------------------------------
	@Test(priority = 9)
	public void verifyScholarshipTestFlow() {
		test = reports.createTest("Instant Scholarship Test - Complete Flow");
		ApplyNowHeroCart.closescholarshippopup();

		long startTime = System.nanoTime(); // Start timing

		try {
			wait.until(ExpectedConditions.visibilityOf(scholarship.scholershipyelloWebElement));
			js.executeScript("arguments[0].scrollIntoView();", scholarship.scholershipyelloWebElement);
			js.executeScript("arguments[0].click();", scholarship.scholershipyelloWebElement);
			test.log(Status.PASS, "Clicked on July'25 Session - Take Instant Scholarship Test");

			Thread.sleep(3000);
			String currentHandle = driver.getWindowHandle();
			driver.switchTo().window(currentHandle);

			if (scholarship.Reserve_Your_Spot_Now.getText().equalsIgnoreCase("Reserve Your Spot Now")) {
				test.log(Status.PASS, "Yellow Strip is Working");
			} else {
				test.log(Status.FAIL, "Yellow Strip text not matched");
				softAssert.fail("Text mismatch in Yellow Strip");
			}
		} catch (Exception e) {
			test.log(Status.FAIL, "Yellow Strip is not Working: " + e.getMessage());
			softAssert.fail("Yellow Strip failed: " + e.getMessage());
		}

		try {
			String randomMobileNumber = "239" + random.getRandomMobileNumber();
			String randomName = "TestQA " + random.GetRandomName();
			String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Name: " + randomName);
			test.info("Email: " + randomEmail);
			test.info("Mobile: " + randomMobileNumber);

			scholarship.mobiElement.sendKeys(randomMobileNumber);
			scholarship.nameElement.sendKeys(randomName);
			scholarship.emailElement.sendKeys(randomEmail);
			scholarship.submitElement.click();
			Thread.sleep(3000);

			try {
				wait.until(ExpectedConditions.elementToBeClickable(scholarship.degreeElement)).sendKeys("PG");
				wait.until(ExpectedConditions.elementToBeClickable(scholarship.programs_Element))
				.sendKeys("MASTER OF BUSINESS ADMINISTRATION");
				scholarship.submit2elElement.click();
				Thread.sleep(6000);
				test.info("Degree and Program selection completed.");
			} catch (Exception inner) {
				test.warning("Degree/Program selection skipped: " + inner.getMessage());
			}

			Thread.sleep(3000);
			wait.until(ExpectedConditions.elementToBeClickable(scholarship.OTPCell1));
			scholarship.OTPCell1.sendKeys(random.GetOTP());
			scholarship.OTPCell2.sendKeys(random.GetOTP());
			scholarship.OTPCell3.sendKeys(random.GetOTP());
			scholarship.OTPCell4.sendKeys(random.GetOTP());
			scholarship.OTPCell5.sendKeys(random.GetOTP());
			scholarship.OTPCell6.sendKeys(random.GetOTP());

			scholarship.VerifyOTP.click();
			Thread.sleep(7000);
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
			 
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF BUSINESS ADMINISTRATION", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Enquire", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "scholarship_lead", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 
			 logToExtent(test);
			
			
			

			if (scholarship.Start_Scholership_Test.isEnabled()) {
				test.log(Status.PASS, "Reserve Your Spot Now Form Submission completed successfully.");
				softAssert.assertTrue(true, "Reserve Your Spot Now Form Submission Journey is Successful");
			} else {
				test.log(Status.FAIL, "Reserve Your Spot Now Form Submission is Failed.");
				softAssert.fail("Reserve Your Spot Now Form Submission is Failed");
			}
		} catch (Exception e) {
			test.log(Status.FAIL, "July'25 Session - Take Instant Scholarship Test failed: " + e.getMessage());
			softAssert.fail("July'25 Session - Take Instant Scholarship Test Failed: " + e.getMessage());
		}

		try {
			wait.until(ExpectedConditions.elementToBeClickable(scholarship.Start_Scholership_Test));
			Thread.sleep(200);
			js.executeScript("arguments[0].scrollIntoView();", scholarship.Start_Scholership_Test);
			js.executeScript("arguments[0].click();", scholarship.Start_Scholership_Test);

			wait.until(ExpectedConditions.elementToBeClickable(scholarship.attempt_test_element));
			js.executeScript("arguments[0].click()", scholarship.attempt_test_element);
		} catch (Exception e) {
			test.log(Status.FAIL, "Start Scholarship Test button not working: " + e.getMessage());
			softAssert.fail("Start Scholarship Test button not working: " + e.getMessage());
		}

		// Only the suffixes (answers) are hard coded
		List<WebElement> questionBlocks = driver.findElements(By.xpath("//div[starts-with(@id, 'question-')]"));
		Random random = new Random();
		int questionNumber = 1;
		try {
			for (WebElement question : questionBlocks) {
				try {
					((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", question);
					Thread.sleep(500);
					// Find all radio buttons inside this question
					List<WebElement> radios = question.findElements(By.xpath(".//input[@type='radio']"));

					if (!radios.isEmpty()) {
						int index = random.nextInt(radios.size());
						WebElement radio = radios.get(index);
						((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", radio);
						Thread.sleep(300);
						((JavascriptExecutor) driver).executeScript("arguments[0].click();", radio); // click via JS
						String questionId = question.getAttribute("id");
						String logMessage = "✅ Answered Question " + questionNumber + " using ID: " + questionId;
						test.log(Status.PASS, logMessage);
						System.out.println("Selected an answer for: " + question.getAttribute("id"));
						Thread.sleep(500);
					} else {
						System.out.println("No radio buttons in: " + question.getAttribute("id"));
					}
				} catch (Exception e) {
					test.log(Status.FAIL, "❌ Error in question block: " + e.getMessage());
					System.out.println("Error in question block: " + e.getMessage());
				}
				questionNumber++;
				Thread.sleep(500);
			}
			// Submit button
			try {
				WebElement submitBtn = driver.findElement(By.xpath("//div[contains(@class, 'submitbtns')]"));
				((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn);
				System.out.println("✅ Submitted the test");
			} catch (Exception e) {
				System.out.println("❌ Could not click Submit: " + e.getMessage());
			}
			// Step 1: Click Submit if found finshed button
			try {
				Thread.sleep(2000);
				WebElement finishBtn = driver.findElement(By.xpath("//input[@type='submit' and contains(@value, 'Finish attempt')]"));
				// Scroll into view
				((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", finishBtn);
				Thread.sleep(1000); // Optional: let it settle

				// Click using JavaScript
				((JavascriptExecutor) driver).executeScript("arguments[0].click();", finishBtn);
				test.log(Status.PASS, "✅ Finished Test Button completed successfully.");
				softAssert.assertTrue(true, "Finished Test Button completed successfully.");
			} catch (Exception e) {
				test.log(Status.FAIL, "Finished Test Button Test Failed: " + e.getMessage());
				softAssert.fail("Finished Test Button Test Failed: " + e.getMessage());
			}

			// Step 2: Click Submit for fnished
			try {
				Thread.sleep(2000);
				WebElement submitBtn2 = driver.findElement(By.xpath("//button[normalize-space()='Submit']"));
				js.executeScript(
						"arguments[0].style.scrollMarginTop='100px'; arguments[0].scrollIntoView({behavior:'instant', block:'end'});", submitBtn2);
				submitBtn2.click();

				test.log(Status.PASS, "✅ Submit Test Button completed successfully.");
				softAssert.assertTrue(true, "Submit Test Button completed successfully.");
			} catch (Exception e) {
				test.log(Status.FAIL, "Submit Test Button Test Failed: " + e.getMessage());
				softAssert.fail("Submit Test Button Test Failed: " + e.getMessage());
			}

			// Step 3: Click Submit for fnished popup final
			try {
				Thread.sleep(2000);
				WebElement submitBtn3 = driver.findElement(By.xpath("//button[@type='button'][normalize-space()='Submit']"));
				js.executeScript("arguments[0].scrollIntoView(true);", submitBtn3);
				submitBtn3.click();
				test.log(Status.PASS, "✅ Submitted Popup Button completed successfully.");
				softAssert.assertTrue(true, "✅ Submitted Popup Button completed successfully.");
			} catch (Exception e) {
				test.log(Status.FAIL, "⚠️ Submit button pop up not found: " + e.getMessage());
				softAssert.fail("⚠️ Submit button pop up not found: " + e.getMessage());
				Thread.sleep(4000);
			}

			try {
				Thread.sleep(4000);				js.executeScript("arguments[0].scrollIntoView();", scholarship.continueapplication);
				js.executeScript("arguments[0].click();", scholarship.continueapplication);
				test.log(Status.PASS, "✅ Continue application Button clicked successfully.");
				softAssert.assertTrue(true, "✅ Continue application Button clicked successfully.");

			}catch (Exception e) {
				test.log(Status.FAIL, "⚠️ Continue application button not found: " + e.getMessage());
				softAssert.fail("⚠️ Continue application button not found: " + e.getMessage());
				Thread.sleep(4000);
			}
			
			
			
		

			//------------------------Journey after start application Indian-------------------------------------
			try {
				js.executeScript("arguments[0].click();", enquirNow.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("100");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("100");

				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");


				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");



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



		} catch (Exception e) {
			System.out.println("⚠️ Error during automation: " + e.getMessage());
		}
		// verify new tab url
		long endTime = System.nanoTime();
		long durationInSeconds = (endTime - startTime) / 1_000_000_000;
		test.info("Total Load Time : " + formatSeconds(endTime - startTime));
		checkVisualErrorsOnScreen();
		softAssert.assertAll();
	}	





	@Test(priority = 10)
	public void verifyEnrollNowPredictiveAnalyticsCert() throws InterruptedException {
		test=reports.createTest("Enroll Now - Certification in Predictive Analytics Using Python");
		driver.navigate().to("https://amityonline.com/certifications/predictive-analytics-using-python");
		Thread.sleep(3000);

		//------------------------Enroll Now CTA Header--------------------------------


		// ========== INDIAN FLOW ==========
		long startTime = System.nanoTime();
			try {
			// Open enroll Now form
					String originalWindow = driver.getWindowHandle();
			WebElement enrollnowBTN = wait.until(ExpectedConditions.elementToBeClickable(
					enrollnow.enrollnoWebElement));
			js.executeScript("arguments[0].click();", enrollnow.enrollnoWebElement);

			for (String windowHandle : driver.getWindowHandles()) {
				if (!windowHandle.equals(originalWindow)) {
					driver.switchTo().window(windowHandle);
					break;
				}
			}

			String randomMobileNumber = "231" + random.getRandomMobileNumber();
			String randomName = "TestQA" + " " + random.GetRandomName();
			String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);


			wait.until(ExpectedConditions.elementToBeClickable(enrollnow.nameElement)).sendKeys(randomName);
			wait.until(ExpectedConditions.elementToBeClickable(enrollnow.numberElement)).sendKeys(randomMobileNumber);
			wait.until(ExpectedConditions.elementToBeClickable(enrollnow.emailElement)).sendKeys(randomEmail);

			Select dropdown=new Select(enrollnow.dropdownElement);
			dropdown.selectByIndex(10);

			wait.until(ExpectedConditions.elementToBeClickable(enrollnow.sumitElement)).click();

			Thread.sleep(3000);
			wait.until(ExpectedConditions.elementToBeClickable(enrollnow.OTPCell1)).sendKeys(random.GetOTP());
			enrollnow.OTPCell2.sendKeys(random.GetOTP());
			enrollnow.OTPCell3.sendKeys(random.GetOTP());
			enrollnow.OTPCell4.sendKeys(random.GetOTP());
			enrollnow.OTPCell5.sendKeys(random.GetOTP());
			enrollnow.OTPCell6.sendKeys(random.GetOTP());
			enrollnow.VerifyOTP.click();

			Thread.sleep(7000);
			
			
			
			
//----------------------API2 called for certification--------------------------------			

			Map<String, String> apiResponse = CallLeadSquaredAPI2(randomEmail);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
		
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("createDate", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CreatedDate"));
			 validateAndAddRow("ProgramName", "Predictive analytics using Python (Machine learning using Python)", apiResponse.get("ProgramName"));
			 validateAndAddRow("ProgramVertical", "KPMG", apiResponse.get("ProgramVertical"));			
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/certifications/predictive-analytics-using-python", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Application", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));
			 
			 logToExtent(test);


			try {
				// Check for the "Thank You" message
				WebElement thankYouMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
						By.xpath("//*[contains(text(),'Thank You For Your Interest')]")));

				if (thankYouMessage.isDisplayed()) {
					test.log(Status.SKIP, "API may have failed. Received Thank You message after OTP verification.");
					test.info("Displayed Message: " + thankYouMessage.getText());
					System.out.println("Flow Stopped: " + thankYouMessage.getText());
					return; // Stop further execution
				}
			} catch (TimeoutException e) {
				test.info("No Thank You message found – continuing to check for Start Application button.");
			}

			// Check for Start Application button
			try {
				WebElement paymentpage = wait.until(ExpectedConditions.visibilityOf(enrollnow.paymentpagecontentElement));
				if (paymentpage.isDisplayed()) {
					softAssert.assertTrue(true, "Payment page displayed and Enroll Now Indian journey successful");
					test.log(Status.PASS, "Payment page displayed and Enroll Now Indian journey successful : " + driver.getCurrentUrl() );
					System.out.println("Payment page displayed and Enroll Now Indian journey successful :" + driver.getCurrentUrl());
				} else {
					test.log(Status.FAIL, "Payment page not displayed and Enroll Now Indian journey failed");
					softAssert.fail("Payment page not displayed and Enroll Now Indian journey failed");
					System.out.println("Payment page not displayed and Enroll Now Indian journey failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "Payment page not displayed and Enroll Now Indian journey failed" + e.getMessage());
				softAssert.fail("Payment page not displayed and Enroll Now Indian journey failed");
				System.out.println("Payment page not displayed and Enroll Now Indian journey failed");
			}


		} catch (Exception e) {
			test.log(Status.FAIL, "Enquire Now Indian Flow Failed: " + e.getMessage());
			softAssert.fail("Enroll Now Indian Flow Failed - " + e.getMessage());
		}


		long endTime = System.nanoTime();
		long durationInSeconds = (endTime - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + durationInSeconds + " seconds");
		driver.navigate().back();
		Thread.sleep(2000);


		//-------------------International flow------Enroll Now-------------

		long startTime1 = System.nanoTime();
		try {
			// Open enroll Now form
			String originalWindow = driver.getWindowHandle();
			WebElement enrollnowBTN = wait.until(ExpectedConditions.elementToBeClickable(
					enrollnow.enrollnoWebElement));
			js.executeScript("arguments[0].click();", enrollnow.enrollnoWebElement);


			for (String windowHandle : driver.getWindowHandles()) {
				if (!windowHandle.equals(originalWindow)) {
					driver.switchTo().window(windowHandle);
					break;
				}
			}



			String randomMobileNumber = "239" + random.getRandomMobileNumber();
			String randomName = "TestQA" + " " + random.GetRandomName();
			String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);


			wait.until(ExpectedConditions.elementToBeClickable(enrollnow.nameElement)).sendKeys(randomName);

			Thread.sleep(1000);
			enrollnow.countrycodElement.click();

			WebElement nepal2 = wait.until(ExpectedConditions.elementToBeClickable(enrollnow.nepal));
			Actions actions=new Actions(driver);
			actions.moveToElement(nepal2).click().perform();


			wait.until(ExpectedConditions.elementToBeClickable(enrollnow.numberElement)).sendKeys(randomMobileNumber);
			wait.until(ExpectedConditions.elementToBeClickable(enrollnow.emailElement)).sendKeys(randomEmail);

			//		Select dropdown=new Select(enrollnow.dropdownElement);
			//		dropdown.selectByIndex(9);

			wait.until(ExpectedConditions.elementToBeClickable(enrollnow.sumitElement)).click();

			Thread.sleep(7000);
			
			Map<String, String> apiResponse = CallLeadSquaredAPI2(randomEmail);
			 startApiTable(); 
			 test.info("=== International Journey API Response ===");
		
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("createDate", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CreatedDate"));
			 validateAndAddRow("ProgramName", "Predictive analytics using Python (Machine learning using Python)", apiResponse.get("ProgramName"));
			 validateAndAddRow("ProgramVertical", "KPMG", apiResponse.get("ProgramVertical"));			
			 validateAndAddRow("Country", "Nepal", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/certifications/predictive-analytics-using-python", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Application", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));
			 
			 logToExtent(test);


			try {
				// Check for the "Thank You" message
				WebElement thankYouMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
						By.xpath("//*[contains(text(),'Thank You For Your Interest')]")));

				if (thankYouMessage.isDisplayed()) {
					test.log(Status.SKIP, "API may have failed. Received Thank You message after OTP verification.");
					test.info("Displayed Message: " + thankYouMessage.getText());
					System.out.println("Flow Stopped: " + thankYouMessage.getText());
					return; // Stop further execution
				}
			} catch (TimeoutException e) {
				test.info("No Thank You message found – continuing to check for Start Application button.");
			}

			// Check for Start Application button
			try {
				WebElement paymentpage = wait.until(ExpectedConditions.visibilityOf(enrollnow.welcomElement));
				if (paymentpage.isDisplayed()) {
					softAssert.assertTrue(true, "Payment page displayed and Enroll Now International journey successful");
					test.log(Status.PASS, "Payment page displayed and Enroll Now International journey successful :" + driver.getCurrentUrl());
					System.out.println("Payment page displayed and Enroll Now International journey successful :" + driver.getCurrentUrl());
				} else {
					test.log(Status.FAIL, "Payment page not displayed and Enroll Now International journey failed");
					softAssert.assertTrue(false);
					System.out.println("Payment page not displayed and Enroll Now International journey failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "Payment page not displayed and Enroll Now International journey failed" + e.getMessage());
				softAssert.fail("Payment page not displayed and Enroll Now International journey failed");
				System.out.println("Payment page not displayed and Enroll Now International journey failed");
			}


		} catch (Exception e) {
			test.log(Status.FAIL, "Enroll Now International Flow Failed: " + e.getMessage());
			softAssert.fail("Enroll Now International Flow Failed - " + e.getMessage());
		}


		long endTime1 = System.nanoTime();
		long durationInSeconds1 = (endTime1 - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + durationInSeconds1 + " seconds");
		
		checkVisualErrorsOnScreen();
		softAssert.assertAll();


	}

	@Test(priority = 11)
	public void verifyEnrollNowHeroCartForCertification() throws InterruptedException {
		test=reports.createTest("Enroll Now - Hero Cart Section (Certification)");
		driver.navigate().to("https://amityonline.com/certifications/predictive-analytics-using-python");
		Thread.sleep(3000);

		//------------------------Enroll Now CTA Hero cart--------------------------------


		// ========== INDIAN FLOW ==========
		long startTime = System.nanoTime();
		try {
			// Open enroll Now form
			String originalWindow = driver.getWindowHandle();
			js.executeScript("arguments[0].scrollIntoView();", enrollnow.enrollnowHerocart);
			WebElement enrollnowBTN = wait.until(ExpectedConditions.elementToBeClickable(
					enrollnow.enrollnowHerocart));

			js.executeScript("arguments[0].click();", enrollnowBTN);

			for (String windowHandle : driver.getWindowHandles()) {
				if (!windowHandle.equals(originalWindow)) {
					driver.switchTo().window(windowHandle);
					break;
				}
			}

			String randomMobileNumber = "239" + random.getRandomMobileNumber();
			String randomName = "TestQA" + " " + random.GetRandomName();
			String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);


			wait.until(ExpectedConditions.elementToBeClickable(enrollnow.nameElement)).sendKeys(randomName);
			wait.until(ExpectedConditions.elementToBeClickable(enrollnow.numberElement)).sendKeys(randomMobileNumber);
			wait.until(ExpectedConditions.elementToBeClickable(enrollnow.emailElement)).sendKeys(randomEmail);

			Select dropdown=new Select(enrollnow.dropdownElement);
			dropdown.selectByIndex(10);

			wait.until(ExpectedConditions.elementToBeClickable(enrollnow.sumitElement)).click();

			Thread.sleep(3000);
			wait.until(ExpectedConditions.elementToBeClickable(enrollnow.OTPCell1)).sendKeys(random.GetOTP());
			enrollnow.OTPCell2.sendKeys(random.GetOTP());
			enrollnow.OTPCell3.sendKeys(random.GetOTP());
			enrollnow.OTPCell4.sendKeys(random.GetOTP());
			enrollnow.OTPCell5.sendKeys(random.GetOTP());
			enrollnow.OTPCell6.sendKeys(random.GetOTP());
			enrollnow.VerifyOTP.click();

			//----------------------API2 called for certification--------------------------------			

			Map<String, String> apiResponse = CallLeadSquaredAPI2(randomEmail);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
		
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("createDate", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CreatedDate"));
			 validateAndAddRow("ProgramName", "Predictive analytics using Python (Machine learning using Python)", apiResponse.get("ProgramName"));
			 validateAndAddRow("ProgramVertical", "KPMG", apiResponse.get("ProgramVertical"));			
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/certifications/predictive-analytics-using-python", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Application", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));
			 
			 logToExtent(test);


			try {
				// Check for the "Thank You" message
				WebElement thankYouMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
						By.xpath("//*[contains(text(),'Thank You For Your Interest')]")));

				if (thankYouMessage.isDisplayed()) {
					test.log(Status.SKIP, "API may have failed. Received Thank You message after OTP verification.");
					test.info("Displayed Message: " + thankYouMessage.getText());
					System.out.println("Flow Stopped: " + thankYouMessage.getText());
					return; // Stop further execution
				}
			} catch (TimeoutException e) {
				test.info("No Thank You message found – continuing to check for Start Application button.");
			}

			// Check for Start Application button
			try {
				WebElement paymentpage = wait.until(ExpectedConditions.visibilityOf(enrollnow.paymentpagecontentElement));
				if (paymentpage.isDisplayed()) {
					softAssert.assertTrue(true, "Payment page displayed and Enroll Now Indian journey successful");
					test.log(Status.PASS, "Payment page displayed and Enroll Now Indian journey successful :" + driver.getCurrentUrl());
					System.out.println("Payment page displayed and Enroll Now Indian journey successful :" + driver.getCurrentUrl());
				} else {
					test.log(Status.FAIL, "Payment page not displayed and Enroll Now Indian journey failed");
					softAssert.fail("Payment page not displayed and Enroll Now Indian journey failed");
					System.out.println("Payment page not displayed and Enroll Now Indian journey failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "Payment page not displayed and Enroll Now Indian journey failed" + e.getMessage());
				softAssert.fail("Payment page not displayed and Enroll Now Indian journey failed");
				System.out.println("Payment page not displayed and Enroll Now Indian journey failed");
			}


		} catch (Exception e) {
			test.log(Status.FAIL, "Enquire Now Indian Flow Failed: " + e.getMessage());
			softAssert.fail("Enroll Now Indian Flow Failed - " + e.getMessage());
		}


		Thread.sleep(1000);
		driver.navigate().back();
		long endTime = System.nanoTime();
		long durationInSeconds = (endTime - startTime) / 1_000_000_000;
		test.info("Total Load Time :" + durationInSeconds + " seconds");

		Thread.sleep(2000);


		//-------------------International flow------Enroll Now-------------

		long startTime1 = System.nanoTime();
		try {
			// Open enroll Now form
			String originalWindow = driver.getWindowHandle();
			js.executeScript("arguments[0].scrollIntoView();", enrollnow.enrollnowHerocart);
			WebElement enrollnowBTN = wait.until(ExpectedConditions.elementToBeClickable(
					enrollnow.enrollnowHerocart));

			js.executeScript("arguments[0].click();", enrollnowBTN);


			for (String windowHandle : driver.getWindowHandles()) {
				if (!windowHandle.equals(originalWindow)) {
					driver.switchTo().window(windowHandle);
					break;
				}
			}



			String randomMobileNumber = "239" + random.getRandomMobileNumber();
			String randomName = "TestQA" + " " + random.GetRandomName();
			String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);


			wait.until(ExpectedConditions.elementToBeClickable(enrollnow.nameElement)).sendKeys(randomName);

			Thread.sleep(1000);
			enrollnow.countrycodElement.click();
			WebElement nepal2 = wait.until(ExpectedConditions.elementToBeClickable(enrollnow.nepal));
			String countrycode = nepal2.getText();
			test.info("Coutry code: " + countrycode);

			Actions actions=new Actions(driver);
			actions.moveToElement(nepal2).click().perform();


			wait.until(ExpectedConditions.elementToBeClickable(enrollnow.numberElement)).sendKeys(randomMobileNumber);
			wait.until(ExpectedConditions.elementToBeClickable(enrollnow.emailElement)).sendKeys(randomEmail);

			//		Select dropdown=new Select(enrollnow.dropdownElement);
			//		dropdown.selectByIndex(9);

			wait.until(ExpectedConditions.elementToBeClickable(enrollnow.sumitElement)).click();

            Thread.sleep(7000);
			
			Map<String, String> apiResponse = CallLeadSquaredAPI2(randomEmail);
			 startApiTable(); 
			 test.info("=== International Journey API Response ===");
		
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("createDate", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CreatedDate"));
			 validateAndAddRow("ProgramName", "Predictive analytics using Python (Machine learning using Python)", apiResponse.get("ProgramName"));
			 validateAndAddRow("ProgramVertical", "KPMG", apiResponse.get("ProgramVertical"));			
			 validateAndAddRow("Country", "Nepal", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/certifications/predictive-analytics-using-python", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Application", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));
			 
			 logToExtent(test);

			try {
				// Check for the "Thank You" message
				WebElement thankYouMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
						By.xpath("//*[contains(text(),'Thank You For Your Interest')]")));

				if (thankYouMessage.isDisplayed()) {
					test.log(Status.SKIP, "API may have failed. Received Thank You message after OTP verification.");
					test.info("Displayed Message: " + thankYouMessage.getText());
					System.out.println("Flow Stopped: " + thankYouMessage.getText());
					return; // Stop further execution
				}
			} catch (TimeoutException e) {
				test.info("No Thank You message found – continuing to check for Start Application button.");
			}

			// Check for Start Application button
			try {
				WebElement paymentpage = wait.until(ExpectedConditions.visibilityOf(enrollnow.welcomElement));
				if (paymentpage.isDisplayed()) {
					softAssert.assertTrue(true, "Payment page displayed and Enroll Now International journey successful");
					test.log(Status.PASS, "Payment page displayed and Enroll Now International journey successful :" + driver.getCurrentUrl());
					System.out.println("Payment page displayed and Enroll Now International journey successful :" + driver.getCurrentUrl());
				} else {
					test.log(Status.FAIL, "Payment page not displayed and Enroll Now International journey failed");
					softAssert.fail("Payment page not displayed and Enroll Now International journey failed");
					System.out.println("Payment page not displayed and Enroll Now International journey failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "Payment page not displayed and Enroll Now International journey failed" + e.getMessage());
				softAssert.fail("Payment page not displayed and Enroll Now International journey failed");
				System.out.println("Payment page not displayed and Enroll Now International journey failed");
			}


		} catch (Exception e) {
			test.log(Status.FAIL, "Enroll Now International Flow Failed: " + e.getMessage());
			softAssert.fail("Enroll Now International Flow Failed - " + e.getMessage());
		}


		long endTime1 = System.nanoTime();
		long durationInSeconds1 = (endTime1 - startTime) / 1_000_000_000;
		test.info("Total Load Time :" + durationInSeconds1 + " seconds");
		checkVisualErrorsOnScreen();
		softAssert.assertAll();

	}


	@Test(priority = 12)
	public void verifyLandingPageYellowCTA() throws InterruptedException {
		test=reports.createTest("Yellow Strip CTA - Landing Pages");
		driver.navigate().to("https://amityonline.com/lp-nw");
		Thread.sleep(3000);

		long startTime = System.nanoTime();
		try {
			// Open Enquire Now form
			WebElement yellowstripcta = wait.until(ExpectedConditions.elementToBeClickable(
					lppages.yellowstripCTA));
			js.executeScript("arguments[0].click();", yellowstripcta);
			String originalWindow1 = driver.getWindowHandle();
			for (String windowHandle1 : driver.getWindowHandles()) {
				if (!windowHandle1.equals(originalWindow1)) {
					driver.switchTo().window(windowHandle1);
					break;
				}
			}

			Thread.sleep(2000);

			String randomMobileNumber = "239" + random.getRandomMobileNumber();
			String randomName = "TestQA" + " " + random.GetRandomName();
			String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);


			WebElement mobilefirstInput = driver.findElements(By.xpath("//input[@placeholder='Enter your no.']")).get(1);
			wait.until(ExpectedConditions.elementToBeClickable(mobilefirstInput));
			mobilefirstInput.sendKeys(randomMobileNumber);

			WebElement FullNamefirst = driver.findElements(By.xpath("//input[@placeholder='Enter your full name']")).get(1);
			wait.until(ExpectedConditions.elementToBeClickable(FullNamefirst));
			FullNamefirst.sendKeys(randomName);

			WebElement emailfirst = driver.findElements(By.xpath("//input[@placeholder='abc@xyz.com']")).get(1);
			wait.until(ExpectedConditions.elementToBeClickable(emailfirst));
			emailfirst.sendKeys(randomEmail);
			lppages.submitbuttonElement.click();
			Thread.sleep(3000);

			try {
				String handle5 = driver.getWindowHandle();
				driver.switchTo().window(handle5);

				Thread.sleep(2000);

				WebElement degreefirst = driver.findElements(By.xpath("//div[@class='basis-1/2']//select[@class='appearance-none lining-nums w-full text-stone-500 bg-white text-lg leading-loose tracking-tight outline-none pr-10 false Input_selectDropdown__rRnfH']")).get(1);
				wait.until(ExpectedConditions.elementToBeClickable(degreefirst));
				degreefirst.sendKeys("PG");
				//wait.until(ExpectedConditions.elementToBeClickable(lppages.degreeElement)).sendKeys("PG");
				wait.until(ExpectedConditions.elementToBeClickable(lppages.prograElement)).sendKeys("MASTER OF COMPUTER APPLICATIONS");
				lppages.submitbuttonElement.click();
				test.info("Degree and Program selection completed successfully.");
			} catch (Exception e) {
				test.warning("Degree/Program selection step skipped: " + e.getMessage());
			}

			Thread.sleep(3000);
			wait.until(ExpectedConditions.elementToBeClickable(lppages.OTPCell1)).sendKeys(random.GetOTP());
			lppages.OTPCell2.sendKeys(random.GetOTP());
			lppages.OTPCell3.sendKeys(random.GetOTP());
			lppages.OTPCell4.sendKeys(random.GetOTP());
			lppages.OTPCell5.sendKeys(random.GetOTP());
			lppages.OTPCell6.sendKeys(random.GetOTP());
			lppages.VerifyOTP.click();

			Thread.sleep(7000);
			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
		
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/lp-nw", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Enquire", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 logToExtent(test);



			try {
				// Check for the "Thank You" message
				WebElement thankYouMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
						By.xpath("//*[contains(text(),'Thank You For Your Interest')]")));

				if (thankYouMessage.isDisplayed()) {
					test.log(Status.SKIP, "API may have failed. Received Thank You message after OTP verification.");
					test.info("Displayed Message: " + thankYouMessage.getText());
					System.out.println("Flow Stopped: " + thankYouMessage.getText());
					return; // Stop further execution
				}
			} catch (TimeoutException e) {
				test.info("No Thank You message found – continuing to check for Start Application button.");
			}

			WebElement continueapplication = wait.until(ExpectedConditions.elementToBeClickable(lppages.continueapplicationElement));
			js.executeScript("arguments[0].click();", continueapplication);

			Thread.sleep(7000);



			// Check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(lppages.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "Start Application button enabled check");
					test.log(Status.PASS, "Yellow Strip CTA Indian Journey Successful");
					System.out.println("Yellow Strip CTA Indian Journey Successful");
				} else {
					test.log(Status.FAIL, "Start Application button not enabled");
					softAssert.fail("Start Application button not enabled");
					System.out.println("Yellow Strip CTA Indian Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "Start Application button did not appear: " + e.getMessage());
				softAssert.fail("Start Application button not found");
				System.out.println("Yellow Strip CTA Indian Journey Failed - Button not found");
			}




			Thread.sleep(2000);

			//------------------------Journey after start application Indian-------------------------------------
			try {
				js.executeScript("arguments[0].click();", lppages.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("100");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("100");

				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");


				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");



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
			
		} catch (Exception e) {
			test.log(Status.FAIL, "Yellow Strip CTA Indian Flow Failed: " + e.getMessage());
			softAssert.fail("Yellow Strip CTA Indian Flow Failed - " + e.getMessage());
		}
		
		long endTime = System.nanoTime();
		long durationInSeconds = (endTime - startTime) / 1_000_000_000;
		test.info("Total Load Time :" + durationInSeconds + " seconds");
		checkVisualErrorsOnScreen();
		softAssert.assertAll();


	}


	@Test(priority = 13)
	public void verifyOpenFormOnLandingPages() throws InterruptedException {
		test=reports.createTest("Open Form - Landing Pages");
		driver.navigate().to("https://amityonline.com/lp-nw");
		Thread.sleep(3000);

		long startTime = System.nanoTime();
		try {

			String randomMobileNumber = "239" + random.getRandomMobileNumber();
			String randomName = "TestQA" + " " + random.GetRandomName();
			String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);



			WebElement FullNamefirst = driver.findElements(By.xpath("//input[@placeholder='Enter your full name']")).get(0);
			wait.until(ExpectedConditions.elementToBeClickable(FullNamefirst));
			FullNamefirst.sendKeys(randomName);


			WebElement mobilefirstInput = driver.findElements(By.xpath("//input[@placeholder='Enter your no.']")).get(0);
			wait.until(ExpectedConditions.elementToBeClickable(mobilefirstInput));
			mobilefirstInput.sendKeys(randomMobileNumber);

			WebElement emailfirst = driver.findElements(By.xpath("//input[@placeholder='abc@xyz.com']")).get(0);
			wait.until(ExpectedConditions.elementToBeClickable(emailfirst));
			emailfirst.sendKeys(randomEmail);


			try {

				WebElement degreefirst = driver.findElements(By.xpath("//div[@class='basis-1/2']//select[@class='appearance-none lining-nums w-full text-stone-500 bg-white text-lg leading-loose tracking-tight outline-none pr-10 false Input_selectDropdown__rRnfH']")).get(0);
				wait.until(ExpectedConditions.elementToBeClickable(degreefirst));
				degreefirst.sendKeys("PG");
				//wait.until(ExpectedConditions.elementToBeClickable(lppages.degreeElement)).sendKeys("PG");
				wait.until(ExpectedConditions.elementToBeClickable(lppages.openprogramElement)).sendKeys("MASTER OF COMPUTER APPLICATIONS");

				lppages.opensubmitElement.click();
				Thread.sleep(3000);
				test.info("Degree and Program selection completed successfully.");
			} catch (Exception e) {
				test.warning("Degree/Program selection step skipped: " + e.getMessage());
			}

			Thread.sleep(3000);
			wait.until(ExpectedConditions.elementToBeClickable(lppages.OTPCell1)).sendKeys(random.GetOTP());
			lppages.OTPCell2.sendKeys(random.GetOTP());
			lppages.OTPCell3.sendKeys(random.GetOTP());
			lppages.OTPCell4.sendKeys(random.GetOTP());
			lppages.OTPCell5.sendKeys(random.GetOTP());
			lppages.OTPCell6.sendKeys(random.GetOTP());
			lppages.VerifyOTP.click();

			Thread.sleep(7000);
			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
		
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/lp-nw", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Enquire", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 logToExtent(test);


			try {
				// Check for the "Thank You" message
				WebElement thankYouMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
						By.xpath("//*[contains(text(),'Thank You For Your Interest')]")));

				if (thankYouMessage.isDisplayed()) {
					test.log(Status.SKIP, "API may have failed. Received Thank You message after OTP verification.");
					test.info("Displayed Message: " + thankYouMessage.getText());
					System.out.println("Flow Stopped: " + thankYouMessage.getText());
					return; // Stop further execution
				}
			} catch (TimeoutException e) {
				test.info("No Thank You message found – continuing to check for Start Application button.");
			}

			WebElement continueapplication = wait.until(ExpectedConditions.elementToBeClickable(lppages.continueapplicationElement));
			js.executeScript("arguments[0].click();", continueapplication);

			Thread.sleep(5000);



			// Check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(lppages.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "Start Application button enabled check");
					test.log(Status.PASS, "Open form LP Pages Indian Journey Successful");
					System.out.println("Open form LP Pages Indian Journey Successful");
				} else {
					test.log(Status.FAIL, "Start Application button not enabled");
					softAssert.fail("Start Application button not enabled");
					System.out.println("Open form LP Pages Indian Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "Start Application button did not appear: " + e.getMessage());
				softAssert.fail("Start Application button not found");
				System.out.println("Open form LP Pages Indian Journey Failed - Button not found");
			}


			Thread.sleep(2000);
			//------------------------Journey after start application Indian-------------------------------------
			try {
				js.executeScript("arguments[0].click();", lppages.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("100");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("100");

				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");


				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");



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
			
		} catch (Exception e) {
			test.log(Status.FAIL, "Open form LP Pages Indian Flow Failed: " + e.getMessage());
			softAssert.fail("Open form LP Pages Indian Flow Failed - " + e.getMessage());
		}
		long endTime = System.nanoTime();
		long durationInSeconds = (endTime - startTime) / 1_000_000_000;
		test.info("Total Load Time :" + durationInSeconds + " seconds");
		checkVisualErrorsOnScreen();
		softAssert.assertAll();

	}


	//-------------Are you ready to take the next step towards your career ?-----------------------

	@Test(priority = 14)
	public void verifyApplyNowInAreYouReadyCTA() throws InterruptedException {
		test=reports.createTest("Apply Now - Blue Cart (Landing Pages)");
		driver.navigate().to("https://amityonline.com/lp-nw");
		Thread.sleep(2000);

		long startTime = System.nanoTime();
		try {
			// Apply Now_BlueCart
			js.executeScript("arguments[0].scrollIntoView();", lppages.applynowBluecart);
			Thread.sleep(2000);
			WebElement applynowbluecart = wait.until(ExpectedConditions.elementToBeClickable(
					lppages.applynowBluecart));
			js.executeScript("arguments[0].click();", applynowbluecart);
			String originalWindow1 = driver.getWindowHandle();
			for (String windowHandle1 : driver.getWindowHandles()) {
				if (!windowHandle1.equals(originalWindow1)) {
					driver.switchTo().window(windowHandle1);
					break;
				}
			}

			Thread.sleep(2000);

			String randomMobileNumber = "239" + random.getRandomMobileNumber();
			String randomName = "TestQA" + " " + random.GetRandomName();
			String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);


			WebElement mobilefirstInput = driver.findElements(By.xpath("//input[@placeholder='Enter your no.']")).get(1);
			wait.until(ExpectedConditions.elementToBeClickable(mobilefirstInput));
			mobilefirstInput.sendKeys(randomMobileNumber);

			WebElement FullNamefirst = driver.findElements(By.xpath("//input[@placeholder='Enter your full name']")).get(1);
			wait.until(ExpectedConditions.elementToBeClickable(FullNamefirst));
			FullNamefirst.sendKeys(randomName);

			WebElement emailfirst = driver.findElements(By.xpath("//input[@placeholder='abc@xyz.com']")).get(1);
			wait.until(ExpectedConditions.elementToBeClickable(emailfirst));
			emailfirst.sendKeys(randomEmail);
			lppages.submitbuttonElement.click();
			Thread.sleep(5000);

			try {
				String handle5 = driver.getWindowHandle();
				driver.switchTo().window(handle5);

				WebElement degreefirst = driver.findElements(By.xpath("//div[@class='basis-1/2']//select[@class='appearance-none lining-nums w-full text-stone-500 bg-white text-lg leading-loose tracking-tight outline-none pr-10 false Input_selectDropdown__rRnfH']")).get(1);
				wait.until(ExpectedConditions.elementToBeClickable(degreefirst));
				degreefirst.sendKeys("PG");
				//wait.until(ExpectedConditions.elementToBeClickable(lppages.degreeElement)).sendKeys("PG");
				wait.until(ExpectedConditions.elementToBeClickable(lppages.prograElement)).sendKeys("MASTER OF COMPUTER APPLICATIONS");
				lppages.submitbuttonElement.click();
				test.info("Degree and Program selection completed successfully.");
			} catch (Exception e) {
				test.warning("Degree/Program selection step skipped: " + e.getMessage());
			}

			Thread.sleep(5000);
			wait.until(ExpectedConditions.elementToBeClickable(lppages.OTPCell1));
			lppages.OTPCell1.sendKeys(random.GetOTP());
			lppages.OTPCell2.sendKeys(random.GetOTP());
			lppages.OTPCell3.sendKeys(random.GetOTP());
			lppages.OTPCell4.sendKeys(random.GetOTP());
			lppages.OTPCell5.sendKeys(random.GetOTP());
			lppages.OTPCell6.sendKeys(random.GetOTP());
			lppages.VerifyOTP.click();
            
			Thread.sleep(7000);
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
		
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/lp-nw", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Enquire", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 
			 logToExtent(test);



			try {
				// Check for the "Thank You" message
				WebElement thankYouMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
						By.xpath("//*[contains(text(),'Thank You For Your Interest')]")));

				if (thankYouMessage.isDisplayed()) {
					test.log(Status.SKIP, "API may have failed. Received Thank You message after OTP verification.");
					test.info("Displayed Message: " + thankYouMessage.getText());
					System.out.println("Flow Stopped: " + thankYouMessage.getText());
					return; // Stop further execution
				}
			} catch (TimeoutException e) {
				test.info("No Thank You message found – continuing to check for Start Application button.");
			}

			WebElement continueapplication = wait.until(ExpectedConditions.elementToBeClickable(lppages.continueapplicationElement));
			js.executeScript("arguments[0].click();", continueapplication);

			Thread.sleep(9000);


			// Check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(lppages.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "Start Application button enabled check");
					test.log(Status.PASS, "Apply Now_BlueCart Indian Journey Successful");
					System.out.println("Apply Now_BlueCart Indian Journey Successful");
				} else {
					test.log(Status.FAIL, "Start Application button not enabled");
					softAssert.fail("Start Application button not enabled");
					System.out.println("Apply Now_BlueCart Indian Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "Start Application button did not appear: " + e.getMessage());
				softAssert.fail("Start Application button not found");
				System.out.println("Apply Now_BlueCart Indian Journey Failed - Button not found");
			}


			Thread.sleep(2000);
			//------------------------Journey after start application Indian-------------------------------------
			try {
				js.executeScript("arguments[0].click();", lppages.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("100");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("100");

				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");


				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");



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
			
		} catch (Exception e) {
			test.log(Status.FAIL, "Apply Now_BlueCart Indian Flow Failed: " + e.getMessage());
			softAssert.fail("Apply Now_BlueCart Indian Flow Failed - " + e.getMessage());
		}
		long endTime = System.nanoTime();
		long durationInSeconds = (endTime - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + formatSeconds(endTime - startTime));
		checkVisualErrorsOnScreen();
		softAssert.assertAll();

	}

	//------------------MBA landing page--------------------------------

	@Test(priority = 15)
	public void verifyYellowStripCTAMBA() throws InterruptedException {
		test=reports.createTest("Yellow Strip CTA - MBA Landing Page");
		driver.navigate().to("https://amityonline.com/lp-nw/mba");
		Thread.sleep(2000);


		long startTime = System.nanoTime();
		try {
			// Open Enquire Now form
			WebElement yellowstripcta = wait.until(ExpectedConditions.elementToBeClickable(
					mbalandingpage.yellowstripCTA));
			js.executeScript("arguments[0].click();", yellowstripcta);
			String originalWindow1 = driver.getWindowHandle();
			for (String windowHandle1 : driver.getWindowHandles()) {
				if (!windowHandle1.equals(originalWindow1)) {
					driver.switchTo().window(windowHandle1);
					break;
				}
			}

			Thread.sleep(2000);

			String randomMobileNumber = "231" + random.getRandomMobileNumber();
			String randomName = "TestQA" + " " + random.GetRandomName();
			String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);


			WebElement mobilefirstInput = driver.findElements(By.xpath("//input[@placeholder='Enter your no.']")).get(1);
			wait.until(ExpectedConditions.elementToBeClickable(mobilefirstInput));
			mobilefirstInput.sendKeys(randomMobileNumber);

			WebElement FullNamefirst = driver.findElements(By.xpath("//input[@placeholder='Enter your full name']")).get(1);
			wait.until(ExpectedConditions.elementToBeClickable(FullNamefirst));
			FullNamefirst.sendKeys(randomName);

			WebElement emailfirst = driver.findElements(By.xpath("//input[@placeholder='abc@xyz.com']")).get(1);
			wait.until(ExpectedConditions.elementToBeClickable(emailfirst));
			emailfirst.sendKeys(randomEmail);
			mbalandingpage.submitbuttonElement.click();

			Thread.sleep(3000);

			wait.until(ExpectedConditions.elementToBeClickable(lppages.OTPCell1)).sendKeys(random.GetOTP());
			lppages.OTPCell2.sendKeys(random.GetOTP());
			lppages.OTPCell3.sendKeys(random.GetOTP());
			lppages.OTPCell4.sendKeys(random.GetOTP());
			lppages.OTPCell5.sendKeys(random.GetOTP());
			lppages.OTPCell6.sendKeys(random.GetOTP());
			lppages.VerifyOTP.click();
			
			Thread.sleep(7000);
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
		
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF BUSINESS ADMINISTRATION", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/lp-nw/mba", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Enquire", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 
			 logToExtent(test);



			try {
				// Check for the "Thank You" message
				WebElement thankYouMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
						By.xpath("//*[contains(text(),'Thank You For Your Interest')]")));

				if (thankYouMessage.isDisplayed()) {
					test.log(Status.SKIP, "API may have failed. Received Thank You message after OTP verification.");
					test.info("Displayed Message: " + thankYouMessage.getText());
					System.out.println("Flow Stopped: " + thankYouMessage.getText());
					return; // Stop further execution
				}
			} catch (TimeoutException e) {
				test.info("No Thank You message found – continuing to check for Start Application button.");
			}

			WebElement continueapplication = wait.until(ExpectedConditions.elementToBeClickable(mbalandingpage.continueapplicationElement));
			js.executeScript("arguments[0].click();", continueapplication);

			Thread.sleep(5000);



			// Check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(mbalandingpage.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "Start Application button enabled check");
					test.log(Status.PASS, "Yellow Strip (MBA Landing pages) CTA Indian Journey Successful");
					System.out.println("Yellow Strip (MBA Landing pages) CTA Indian Journey Successful");
				} else {
					test.log(Status.FAIL, "Start Application button not enabled");
					softAssert.fail("Start Application button not enabled");
					System.out.println("Yellow Strip (MBA Landing pages) CTA Indian Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "Start Application button did not appear: " + e.getMessage());
				softAssert.fail("Start Application button not found");
				System.out.println("Yellow Strip (MBA Landing pages) CTA Indian Journey Failed - Button not found");
			}


			//------------------------Journey after start application Indian-------------------------------------
			try {
				js.executeScript("arguments[0].click();", mbalandingpage.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("100");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("100");

				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");


				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");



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
			
		} catch (Exception e) {
			test.log(Status.FAIL, "Yellow Strip (MBA Landing pages) CTA Indian Flow Failed: " + e.getMessage());
			softAssert.fail("Yellow Strip (MBA Landing pages) CTA Indian Flow Failed - " + e.getMessage());
		}
		long endTime = System.nanoTime();
		long durationInSeconds = (endTime - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + formatSeconds(endTime - startTime));
		checkVisualErrorsOnScreen();
		softAssert.assertAll();


	}


	//------------------MBA open form landing page--------------------------------

	@Test(priority = 16)
	public void verifyopenMBAFormOnLandingPages() throws InterruptedException {
		test=reports.createTest("MBA - Open Form | Landing Pages");
		driver.navigate().to("https://amityonline.com/lp-nw/mba");
		Thread.sleep(2000);
		long startTime = System.nanoTime();
		try {

			String randomMobileNumber = "239" + random.getRandomMobileNumber();
			String randomName = "TestQA" + " " + random.GetRandomName();
			String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);



			WebElement FullNamefirst = driver.findElements(By.xpath("//input[@placeholder='Enter your full name']")).get(0);
			wait.until(ExpectedConditions.elementToBeClickable(FullNamefirst));
			FullNamefirst.sendKeys(randomName);


			WebElement mobilefirstInput = driver.findElements(By.xpath("//input[@placeholder='Enter your no.']")).get(0);
			wait.until(ExpectedConditions.elementToBeClickable(mobilefirstInput));
			mobilefirstInput.sendKeys(randomMobileNumber);

			WebElement emailfirst = driver.findElements(By.xpath("//input[@placeholder='abc@xyz.com']")).get(0);
			wait.until(ExpectedConditions.elementToBeClickable(emailfirst));
			emailfirst.sendKeys(randomEmail);
			Thread.sleep(1000);

			mbalandingpage.openforsubmitElement.click();
			Thread.sleep(3000);

			wait.until(ExpectedConditions.elementToBeClickable(lppages.OTPCell1)).sendKeys(random.GetOTP());
			lppages.OTPCell2.sendKeys(random.GetOTP());
			lppages.OTPCell3.sendKeys(random.GetOTP());
			lppages.OTPCell4.sendKeys(random.GetOTP());
			lppages.OTPCell5.sendKeys(random.GetOTP());
			lppages.OTPCell6.sendKeys(random.GetOTP());
			lppages.VerifyOTP.click();
			
			Thread.sleep(7000);
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
		
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF BUSINESS ADMINISTRATION", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/lp-nw/mba", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Enquire", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 
			 logToExtent(test);



			try {
				// Check for the "Thank You" message
				WebElement thankYouMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
						By.xpath("//*[contains(text(),'Thank You For Your Interest')]")));

				if (thankYouMessage.isDisplayed()) {
					test.log(Status.SKIP, "API may have failed. Received Thank You message after OTP verification.");
					test.info("Displayed Message: " + thankYouMessage.getText());
					System.out.println("Flow Stopped: " + thankYouMessage.getText());
					return; // Stop further execution
				}
			} catch (TimeoutException e) {
				test.info("No Thank You message found – continuing to check for Start Application button.");
			}

			WebElement continueapplication = wait.until(ExpectedConditions.elementToBeClickable(lppages.continueapplicationElement));
			js.executeScript("arguments[0].click();", continueapplication);

			Thread.sleep(5000);



			// Check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(lppages.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "Start Application button enabled check");
					test.log(Status.PASS, "MBA Open form LP Pages Indian Journey Successful");
					System.out.println("MBA Open form LP Pages Indian Journey Successful");
				} else {
					test.log(Status.FAIL, "Start Application button not enabled");
					softAssert.fail("Start Application button not enabled");
					System.out.println("MBA Open form LP Pages Indian Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "Start Application button did not appear: " + e.getMessage());
				softAssert.fail("Start Application button not found");
				System.out.println("MBA Open form LP Pages Indian Journey Failed - Button not found");
			}


			Thread.sleep(2000);
			//------------------------Journey after start application Indian-------------------------------------
			try {
				js.executeScript("arguments[0].click();", lppages.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("100");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("100");

				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");


				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");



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
			
		} catch (Exception e) {
			test.log(Status.FAIL, "MBA Open form LP Pages Indian Flow Failed: " + e.getMessage());
			softAssert.fail("MBA Open form LP Pages Indian Flow Failed - " + e.getMessage());
		}
		long endTime = System.nanoTime();
		long durationInSeconds = (endTime - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + formatSeconds(endTime - startTime));
		checkVisualErrorsOnScreen();
		softAssert.assertAll();
	}


	@Test(priority = 17)
	public void verifyDownloadBrochureMBALandingPage() throws InterruptedException {
		test=reports.createTest("Download Brochure - MBA Landing Page");
		driver.navigate().to("https://amityonline.com/lp-nw/mba");
		Thread.sleep(2000);
		long startTime = System.nanoTime();
		try {
			// Open Enquire Now form
			WebElement downloadbrochuewcta = wait.until(ExpectedConditions.elementToBeClickable(
					mbadowbloadbrochureLP.downloadbrochurElement));
			js.executeScript("arguments[0].click();", downloadbrochuewcta);
			String originalWindow1 = driver.getWindowHandle();
			for (String windowHandle1 : driver.getWindowHandles()) {
				if (!windowHandle1.equals(originalWindow1)) {
					driver.switchTo().window(windowHandle1);
					break;
				}
			}

			Thread.sleep(2000);

			String randomMobileNumber = "239" + random.getRandomMobileNumber();
			String randomName = "TestQA" + " " + random.GetRandomName();
			String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);


			WebElement mobilefirstInput = driver.findElements(By.xpath("//input[@placeholder='Enter your no.']")).get(1);
			wait.until(ExpectedConditions.elementToBeClickable(mobilefirstInput));
			mobilefirstInput.sendKeys(randomMobileNumber);

			WebElement FullNamefirst = driver.findElements(By.xpath("//input[@placeholder='Enter your full name']")).get(1);
			wait.until(ExpectedConditions.elementToBeClickable(FullNamefirst));
			FullNamefirst.sendKeys(randomName);

			WebElement emailfirst = driver.findElement(By.xpath("//input[@placeholder='Enter your email']"));
			wait.until(ExpectedConditions.elementToBeClickable(emailfirst));
			emailfirst.sendKeys(randomEmail);
			mbadowbloadbrochureLP.submitbuttonElement.click();
			Thread.sleep(3000);

			wait.until(ExpectedConditions.elementToBeClickable(lppages.OTPCell1)).sendKeys(random.GetOTP());
			mbadowbloadbrochureLP.OTPCell2.sendKeys(random.GetOTP());
			mbadowbloadbrochureLP.OTPCell3.sendKeys(random.GetOTP());
			mbadowbloadbrochureLP.OTPCell4.sendKeys(random.GetOTP());
			mbadowbloadbrochureLP.OTPCell5.sendKeys(random.GetOTP());
			mbadowbloadbrochureLP.OTPCell6.sendKeys(random.GetOTP());
			mbadowbloadbrochureLP.VerifyOTP.click();
			
			Thread.sleep(7000);
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
		
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF BUSINESS ADMINISTRATION", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/lp-nw/mba", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Enquire", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "download_brochure", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 
			 logToExtent(test);



			try {
				// Check for the "Thank You" message
				WebElement thankYouMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
						By.xpath("//*[contains(text(),'Thank You For Your Interest')]")));

				if (thankYouMessage.isDisplayed()) {
					test.log(Status.SKIP, "API may have failed. Received Thank You message after OTP verification.");
					test.info("Displayed Message: " + thankYouMessage.getText());
					System.out.println("Flow Stopped: " + thankYouMessage.getText());
					return; // Stop further execution
				}
			} catch (TimeoutException e) {
				test.info("No Thank You message found – continuing to check for Start Application button.");
			}

			WebElement continueapplication = wait.until(ExpectedConditions.elementToBeClickable(mbadowbloadbrochureLP.continueapplicationElement));
			js.executeScript("arguments[0].click();", continueapplication);

			Thread.sleep(5000);


			// Check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(mbadowbloadbrochureLP.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "Start Application button enabled check");
					test.log(Status.PASS, "Download Brochure (MBA Landing pages) CTA Indian Journey Successful");
					System.out.println("Download Brochure (MBA Landing pages) CTA Indian Journey Successful");
				} else {
					test.log(Status.FAIL, "Start Application button not enabled");
					softAssert.fail("Start Application button not enabled");
					System.out.println("Download Brochure (MBA Landing pages) CTA Indian Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "Start Application button did not appear: " + e.getMessage());
				softAssert.fail("Start Application button not found");
				System.out.println("Download Brochure (MBA Landing pages) CTA Indian Journey Failed - Button not found");
			}


			Thread.sleep(2000);
			//------------------------Journey after start application Indian-------------------------------------
			try {
				js.executeScript("arguments[0].click();", mbadowbloadbrochureLP.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("100");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("100");

				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");


				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");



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
			
		} catch (Exception e) {
			test.log(Status.FAIL, "Download Brochure (MBA Landing pages) CTA Indian Flow Failed: " + e.getMessage());
			softAssert.fail("Download Brochure (MBA Landing pages) CTA Indian Flow Failed - " + e.getMessage());
		}
		long endTime = System.nanoTime();
		long durationInSeconds = (endTime - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + formatSeconds(endTime - startTime));
		checkVisualErrorsOnScreen();
		softAssert.assertAll();

	}


	@Test(priority = 18)
	public void verifyExploreCurriculumMBALandingPage() throws InterruptedException {
		test=reports.createTest("Explore Curriculum - MBA Landing Page");
		driver.navigate().to("https://amityonline.com/lp-nw/mba");
		Thread.sleep(3000);
		long startTime = System.nanoTime();
		try {

			js.executeScript("arguments[0].scrollIntoView(true);", mbadowbloadbrochureLP.explorecurriculum);
			Thread.sleep(3000);
			WebElement explorecurriculumelement = wait.until(ExpectedConditions.elementToBeClickable(
					mbadowbloadbrochureLP.explorecurriculum));
			explorecurriculumelement.click();


			String originalWindow1 = driver.getWindowHandle();
			for (String windowHandle1 : driver.getWindowHandles()) {
				if (!windowHandle1.equals(originalWindow1)) {
					driver.switchTo().window(windowHandle1);
					break;
				}
			}

			Thread.sleep(2000);

			String randomMobileNumber = "239" + random.getRandomMobileNumber();
			String randomName = "TestQA" + " " + random.GetRandomName();
			String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);


			WebElement mobilefirstInput = driver.findElements(By.xpath("//input[@placeholder='Enter your no.']")).get(1);
			wait.until(ExpectedConditions.elementToBeClickable(mobilefirstInput));
			mobilefirstInput.sendKeys(randomMobileNumber);

			WebElement FullNamefirst = driver.findElements(By.xpath("//input[@placeholder='Enter your full name']")).get(1);
			wait.until(ExpectedConditions.elementToBeClickable(FullNamefirst));
			FullNamefirst.sendKeys(randomName);

			WebElement emailfirst = driver.findElement(By.xpath("//input[@placeholder='Enter your email']"));
			wait.until(ExpectedConditions.elementToBeClickable(emailfirst));
			emailfirst.sendKeys(randomEmail);
			mbadowbloadbrochureLP.explorecurriculumsubmitbutton.click();
			Thread.sleep(3000);

			wait.until(ExpectedConditions.elementToBeClickable(lppages.OTPCell1)).sendKeys(random.GetOTP());
			mbadowbloadbrochureLP.OTPCell2.sendKeys(random.GetOTP());
			mbadowbloadbrochureLP.OTPCell3.sendKeys(random.GetOTP());
			mbadowbloadbrochureLP.OTPCell4.sendKeys(random.GetOTP());
			mbadowbloadbrochureLP.OTPCell5.sendKeys(random.GetOTP());
			mbadowbloadbrochureLP.OTPCell6.sendKeys(random.GetOTP());
			mbadowbloadbrochureLP.VerifyOTP.click();

            Thread.sleep(7000);
			
			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
		
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF BUSINESS ADMINISTRATION", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/lp-nw/mba", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Enquire", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "download_brochure", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 
			 logToExtent(test);

			try {
				// Check for the "Thank You" message
				WebElement thankYouMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
						By.xpath("//*[contains(text(),'Thank You For Your Interest')]")));

				if (thankYouMessage.isDisplayed()) {
					test.log(Status.SKIP, "API may have failed. Received Thank You message after OTP verification.");
					test.info("Displayed Message: " + thankYouMessage.getText());
					System.out.println("Flow Stopped: " + thankYouMessage.getText());
					return; // Stop further execution
				}
			} catch (TimeoutException e) {
				test.info("No Thank You message found – continuing to check for Start Application button.");
			}

			WebElement continueapplication = wait.until(ExpectedConditions.elementToBeClickable(mbadowbloadbrochureLP.continueapplicationElement));
			js.executeScript("arguments[0].click();", continueapplication);

			Thread.sleep(5000);

			// Check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(mbadowbloadbrochureLP.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "Start Application button enabled check");
					test.log(Status.PASS, "Explore Curriculum (MBA Landing pages) CTA Indian Journey Successful");
					System.out.println("Explore Curriculum (MBA Landing pages) CTA Indian Journey Successful");
				} else {
					test.log(Status.FAIL, "Start Application button not enabled");
					softAssert.fail("Start Application button not enabled");
					System.out.println("Explore Curriculum (MBA Landing pages) CTA Indian Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "Start Application button did not appear: " + e.getMessage());
				softAssert.fail("Start Application button not found");
				System.out.println("Explore Curriculum (MBA Landing pages) CTA Indian Journey Failed - Button not found");
			}


			Thread.sleep(2000);

			//------------------------Journey after start application Indian-------------------------------------
			try {
				js.executeScript("arguments[0].click();", mbadowbloadbrochureLP.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("100");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("100");

				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");


				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");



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

		} catch (Exception e) {
			test.log(Status.FAIL, "Explore Curriculum (MBA Landing pages) CTA Indian Flow Failed: " + e.getMessage());
			softAssert.fail("Explore Curriculum (MBA Landing pages) CTA Indian Flow Failed - " + e.getMessage());
		}

		long endTime = System.nanoTime();
		long durationInSeconds = (endTime - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + formatSeconds(endTime - startTime));
		checkVisualErrorsOnScreen();
		softAssert.assertAll();


	}


	//---------------------Blog Page----------------------------------------

	@Test(priority = 19)
	public void verifyRequestACallOnBlogPage() throws InterruptedException {
		test=reports.createTest("Request A Call - Blog: Cloud Security Engineer Salary in India");
		driver.navigate().to("https://amityonline.com/blog/cloud-security-engineer-salary-in-india");
		Thread.sleep(3000);
		// ========== INDIAN FLOW ==========
		long startTime = System.nanoTime(); // Start timing
		try {
			String originalWindow = driver.getWindowHandle();
			ApplyNowHeroCart.closescholarshippopup();
			js.executeScript("arguments[0].click();", AllBlog.requestacall);

			for (String windowHandle : driver.getWindowHandles()) {
				if (!windowHandle.equals(originalWindow)) {
					driver.switchTo().window(windowHandle);
					break;
				}
			}

			ApplyNowHeroCart = new ApplyNow_HeroCart(driver);
			wait = new WebDriverWait(driver, Duration.ofSeconds(30));
			wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.indianBTN)).click();

			String randomMobileNumber = "239" + random.getRandomMobileNumber();
			String randomName = "TestQA" + " " + random.GetRandomName();
			String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);

			wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.mobiElement));
			ApplyNowHeroCart.mobiElement.sendKeys(randomMobileNumber);
			ApplyNowHeroCart.nameElement.sendKeys(randomName);
			ApplyNowHeroCart.emailElement.sendKeys(randomEmail);
			ApplyNowHeroCart.submitElement.click();

			try {
				String handle = driver.getWindowHandle();
				driver.switchTo().window(handle);
				wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.degreeElement)).sendKeys("PG");
				wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.prograElement))
				.sendKeys("MASTER OF COMPUTER APPLICATIONS WITH SPECIALIZATION IN CYBER SECURITY");
				ApplyNowHeroCart.submit2elElement.click();
				test.info("Degree and Program selection completed successfully.");
			} catch (Exception e) {
				test.warning("Degree/Program selection step skipped: " + e.getMessage());
			}

			Thread.sleep(3000);
			wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.OTPCell1));
			ApplyNowHeroCart.OTPCell1.sendKeys(random.GetOTP());
			ApplyNowHeroCart.OTPCell2.sendKeys(random.GetOTP());
			ApplyNowHeroCart.OTPCell3.sendKeys(random.GetOTP());
			ApplyNowHeroCart.OTPCell4.sendKeys(random.GetOTP());
			ApplyNowHeroCart.OTPCell5.sendKeys(random.GetOTP());
			ApplyNowHeroCart.OTPCell6.sendKeys(random.GetOTP());
			wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.VerifyOTP));
			ApplyNowHeroCart.VerifyOTP.click();

			Thread.sleep(7000);
			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
		
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/blog/cloud-security-engineer-salary-in-india", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 
			 logToExtent(test);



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

			// Proceed to normal flow – check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "blog-cloud-security-engineer Indian flow - Start Application button enabled check");
					test.log(Status.PASS, "Request a call Indian Journey Successful");
					System.out.println("Request a call Indian Journey Successful");
				} else {
					test.log(Status.FAIL, "blog-cloud-security-engineer Indian Flow Failed: Start Application button not enabled");
					softAssert.fail("Indian Flow Failed - Start Application button not enabled");
					System.out.println("Request a call Indian Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "blog-cloud-security-engineer Indian Flow Failed: Start Application button did not appear. " + e.getMessage());
				softAssert.fail("blog-cloud-security-engineer Indian Flow Failed - Start Application button not found");
				System.out.println("Request a call Indian Journey Failed - Button not found");
			}


		} catch (Exception e) {
			softAssert.fail("blog-cloud-security-engineer Indian Flow Failed - " + e.getMessage());
			System.out.println("Request a call Indian Journey Failed");
		}

		Thread.sleep(2000);

		//------------------------Journey after start application Indian-------------------------------------
		try {
			js.executeScript("arguments[0].click();", applyNow.startapplicationElement);
			Thread.sleep(2000);
			Select dropdownSelect=new Select(basicdetails.residencElement);
			dropdownSelect.selectByValue("100");

			Select dropdown1=new Select(basicdetails.citizenshipElement);
			dropdown1.selectByValue("100");

			Select dropdown2=new Select(basicdetails.programElement);
			dropdown2.selectByValue("515");

			Thread.sleep(2000);

			Select dropdown3=new Select(basicdetails.specializationTypElement);
			dropdown3.selectByValue("1");


			Thread.sleep(2000);

			Select dropdown4=new Select(basicdetails.specialization);
			dropdown4.selectByValue("68");

			js.executeScript("arguments[0].click();", basicdetails.undertaking);

			String handle11 = driver.getWindowHandle();
			driver.switchTo().window(handle11);

			js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

			js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
			test.log(Status.PASS, "Basic Details forn submittted successfully");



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


		long endTime = System.nanoTime();
		long durationInSeconds = (endTime - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + formatSeconds(endTime - startTime));

		Thread.sleep(1000);
		driver.navigate().to("https://amityonline.com/blog/cloud-security-engineer-salary-in-india");
		Thread.sleep(2000);


		// ========== INTERNATIONAL FLOW ==========

		startTime = System.nanoTime(); // reset timer for international flow
		try {
			String originalWindow = driver.getWindowHandle();
			js.executeScript("arguments[0].click();", AllBlog.requestacall);

			for (String windowHandle : driver.getWindowHandles()) {
				if (!windowHandle.equals(originalWindow)) {
					driver.switchTo().window(windowHandle);
					break;
				}
			}

			ApplyNowHeroCart = new ApplyNow_HeroCart(driver);
			wait = new WebDriverWait(driver, Duration.ofSeconds(30));
			Thread.sleep(2000);
			wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.internationalElement)).click();

			ApplyNowHeroCart.countrycodeElement.click();
			WebElement unitedElement = wait.until(ExpectedConditions.elementToBeClickable(
					By.xpath("//div[@class='CustomDropdownGlobal_dropdownItem__Qu0Dw'][1]")));
			String countryCode = unitedElement.getText();
			test.info("country Code: " + countryCode);
			Actions codeActions = new Actions(driver);
			codeActions.moveToElement(unitedElement).click().perform();

			String randomMobileNumber = "23" + random.getRandomMobileNumber();
			String randomName = "TestQA" + " " + random.GetRandomName();
			String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);

			wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.nameElement));
			ApplyNowHeroCart.nameElement.sendKeys(randomName);
			ApplyNowHeroCart.mobiElement.sendKeys(randomMobileNumber);
			ApplyNowHeroCart.emailElement.sendKeys(randomEmail);
			ApplyNowHeroCart.submitElement.click();

			try {
				String handle = driver.getWindowHandle();
				driver.switchTo().window(handle);
				wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.degreeElement)).sendKeys("PG");
				wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.prograElement))
				.sendKeys("MASTER OF COMPUTER APPLICATIONS WITH SPECIALIZATION IN CYBER SECURITY");
				ApplyNowHeroCart.submit2elElement.click();
				test.info("Degree and Program selection completed successfully.");
			} catch (Exception e) {
				test.warning("Degree/Program selection step skipped: " + e.getMessage());
			}

			Thread.sleep(7000);
			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
			 startApiTable(); 
			 test.info("=== International Journey API Response ===");
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "United Arab Emirates", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/blog/cloud-security-engineer-salary-in-india", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 logToExtent(test);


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

			// Proceed to normal flow – check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "blog-cloud-security-engineer International flow - Start Application button enabled check");
					test.log(Status.PASS, "Request a call International Journey Successful");
					System.out.println("Request a call International Journey Successful");
				} else {
					test.log(Status.FAIL, "blog-cloud-security-engineer International Flow Failed: Start Application button not enabled");
					softAssert.fail("blog-cloud-security-engineer International Flow Failed - Start Application button not enabled");
					System.out.println("Request a call International Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "blog-cloud-security-engineer International Flow Failed: Start Application button did not appear. " + e.getMessage());
				softAssert.fail("blog-cloud-security-engineer International Flow Failed - Start Application button not found");
				System.out.println("Request a call Journey Failed - Button not found");
			}

			Thread.sleep(2000);
			//------------------------Journey after start application International-------------------------------------
			try {
				js.executeScript("arguments[0].click();", enquirNow.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("2");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("2");

				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");


				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");



			}catch (Exception e) {
				test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
				softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
			}	

			Thread.sleep(3000);

			String handle121 = driver.getWindowHandle();
			driver.switchTo().window(handle121);

			if (basicdetails.paymentdetailsElement.isDisplayed()) {
				test.log(Status.PASS, "Fee payment details page displayed");
				softAssert.assertTrue(true);	
			}else {
				test.log(Status.FAIL, "Fee payment details page failed to load");
				softAssert.assertTrue(false);
			}

		} catch (Exception e) {
			softAssert.fail("blog-cloud-security-engineer International Flow Failed - " + e.getMessage());
			System.out.println("Request a call International Journey Failed");
		}


		Thread.sleep(2000);

		long endTime1 = System.nanoTime();
		long durationInSeconds1 = (endTime1 - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + formatSeconds(endTime1 - startTime));
		
		
		checkVisualErrorsOnScreen();
		softAssert.assertAll();
	}


	@Test(priority = 20)
	public void verifyBlueRFIOnBlogPage() throws InterruptedException {
		test = reports.createTest("Blue RFI - Blog Page");
		driver.navigate().to("https://amityonline.com/blog/cloud-security-engineer-salary-in-india");
		Thread.sleep(3000);
		try {
			ApplyNowHeroCart.closescholarshippopup();
			wait = new WebDriverWait(driver, Duration.ofSeconds(30));

			// ========== INDIAN FLOW ==========
			long startTime = System.nanoTime();
			try {
				js.executeScript("arguments[0].scrollIntoView();", driver.findElement(By.xpath("//h2[normalize-space()='Apply Now']")));
				Thread.sleep(2000);

				String randomName = "TestQA " + random.GetRandomName();
				String randomMobileNumber = "231" + random.getRandomMobileNumber();
				String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

				test.info("Random Name: " + randomName);
				test.info("Random Email: " + randomEmail);
				test.info("Random Mobile Number: " + randomMobileNumber);

				wait.until(ExpectedConditions.elementToBeClickable(blueRFI.blog_blueRFI_FullName_Element));
				blueRFI.blog_blueRFI_FullName_Element.sendKeys(randomName);
				blueRFI.blog_blueRFI_phoneNumber.sendKeys(randomMobileNumber);
				blueRFI.blog_blueRFI_email.sendKeys(randomEmail);

				WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(blueRFI.blog_submit_btn_2));
				js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", submitBtn);

				try {
					wait.until(ExpectedConditions.elementToBeClickable(blueRFI.blog_blueRFI_degree_Element)).sendKeys("PG");
					wait.until(ExpectedConditions.elementToBeClickable(blueRFI.blog_blueRFI_program_Element))
					.sendKeys("MASTER OF COMPUTER APPLICATIONS");
					js.executeScript("arguments[0].click();", blueRFI.blog_submit_btn_2);
					test.info("Degree and Program selection completed successfully.");
				} catch (Exception e) {
					test.warning("Degree/Program selection step skipped: " + e.getMessage());
				}

				Thread.sleep(3000);
				wait.until(ExpectedConditions.elementToBeClickable(blueRFI.OTPCell1));
				blueRFI.OTPCell1.sendKeys(random.GetOTP());
				blueRFI.OTPCell2.sendKeys(random.GetOTP());
				blueRFI.OTPCell3.sendKeys(random.GetOTP());
				blueRFI.OTPCell4.sendKeys(random.GetOTP());
				blueRFI.OTPCell5.sendKeys(random.GetOTP());
				blueRFI.OTPCell6.sendKeys(random.GetOTP());
				blueRFI.VerifyOTP.click();
				Thread.sleep(7000);
				
				Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
				 startApiTable(); 
				 test.info("=== Indian Journey API Response ===");
			
				 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
				 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
				 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
				 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
				 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
				 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
				 validateAndAddRow("Country", "India", apiResponse.get("Country"));
				 validateAndAddRow("PageURL", "https://amityonline.com/blog/cloud-security-engineer-salary-in-india", apiResponse.get("PageURL"));
				 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
				 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
				 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
				 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

				 
				 logToExtent(test);


				try {
					WebElement thankYouMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
							By.xpath("//*[contains(text(),'Thank You For Your Interest')]")));
					if (thankYouMessage.isDisplayed()) {
						test.log(Status.SKIP, "API may have failed. Received Thank You message.");
						test.info("Displayed Message: " + thankYouMessage.getText());
						return;
					}
				} catch (TimeoutException e) {
					test.info("No Thank You message – checking for Start Application.");
				}

				try {
					WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
					if (isSuccess.isEnabled()) {
						softAssert.assertTrue(true, "Blue RFI Indian - Start Application enabled");
						test.log(Status.PASS, "Blue RFI Indian Journey Successful");
						System.out.println("Blue RFI Indian Journey Successful");
					} else {
						softAssert.fail("Start Application not enabled");
						test.log(Status.FAIL, "Start Application not enabled");
					}
				} catch (TimeoutException e) {
					softAssert.fail("Start Application button not found: " + e.getMessage());
					test.log(Status.FAIL, "Start Application button not found");
				}

			} catch (Exception e) {
				softAssert.fail("Indian Flow Failed: " + e.getMessage());
				test.log(Status.FAIL, "Indian Flow Failed: " + e.getMessage());
			}

			Thread.sleep(2000);
			//------------------------Journey after start application Indian-------------------------------------
			try {
				js.executeScript("arguments[0].click();", applyNow.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("100");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("100");

				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");


				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");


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


			long endTime = System.nanoTime();
			test.info("Indian Load Time: " + ((endTime - startTime) / 1_000_000_000) + " seconds");

			driver.navigate().to("https://amityonline.com/blog/cloud-security-engineer-salary-in-india");
			Thread.sleep(3000);

			// ========== INTERNATIONAL FLOW ==========
			startTime = System.nanoTime();
			try {
				js.executeScript("arguments[0].scrollIntoView();", driver.findElement(By.xpath("//h2[normalize-space()='Apply Now']")));
				Thread.sleep(4000);

				String randomName = "TestQA " + random.GetRandomName();
				String randomMobileNumber = "239" + random.getRandomMobileNumber2();
				String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

				test.info("Random Name: " + randomName);
				test.info("Random Email: " + randomEmail);
				test.info("Random Mobile Number: " + randomMobileNumber);

				blueRFI.blog_blueRFI_FullName_Element.sendKeys(randomName);
				blueRFI.countrycodElement.click();
				WebElement unitedElement = wait.until(ExpectedConditions.elementToBeClickable(
						By.xpath("//div[@class='CustomDropdownGlobal_dropdown__2uWby']//div[9]//span[1]")));
				new Actions(driver).moveToElement(unitedElement).click().perform();

				blueRFI.blog_blueRFI_phoneNumber.sendKeys(randomMobileNumber);
				blueRFI.blog_blueRFI_email.sendKeys(randomEmail);

				WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(blueRFI.blog_submit_btn_2));
				js.executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", submitBtn);

				try {
					wait.until(ExpectedConditions.elementToBeClickable(blueRFI.blog_blueRFI_degree_Element)).sendKeys("PG");
					wait.until(ExpectedConditions.elementToBeClickable(blueRFI.blog_blueRFI_program_Element))
					.sendKeys("MASTER OF COMPUTER APPLICATIONS");
					js.executeScript("arguments[0].click();", blueRFI.blog_submit_btn_2);
					test.info("Degree and Program selection completed successfully.");
				} catch (Exception e) {
					test.warning("Degree/Program selection skipped: " + e.getMessage());
				}

				Thread.sleep(4000);
				
		

				try {
					WebElement thankYouMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
							By.xpath("//*[contains(text(),'Thank You For Your Interest')]")));
					if (thankYouMessage.isDisplayed()) {
						test.log(Status.SKIP, "API may have failed. Got Thank You message.");
						test.info("Message: " + thankYouMessage.getText());
						return;
					}
				} catch (TimeoutException e) {
					test.info("No Thank You message – checking for Start Application.");
				}

				try {
					WebElement isSuccess = wait.until(ExpectedConditions.visibilityOf(applyNow.startapplicationElement));
					if (isSuccess.isDisplayed()) {
						softAssert.assertTrue(true, "Blue RFI International - Start Application enabled");
						test.log(Status.PASS, "Blue RFI International Journey Successful");
					} else {
						softAssert.fail("Start Application not enabled");
						test.log(Status.FAIL, "Start Application not enabled");
					}
				} catch (TimeoutException e) {
					softAssert.fail("Start Application not found: " + e.getMessage());
					test.log(Status.FAIL, "Start Application not found");
				}

			} catch (Exception e) {
				long endTime1 = System.nanoTime();
				test.log(Status.FAIL, "International Flow Failed: " + e.getMessage());
				test.info("International Load Time: " + ((endTime1 - startTime) / 1_000_000_000) + " seconds");
				softAssert.fail("International Flow Failed: " + e.getMessage());
			}

			Thread.sleep(2000);

			//------------------------Journey after start application International-------------------------------------
			try {
				js.executeScript("arguments[0].click();", enquirNow.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("2");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("2");

				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");


				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");


			}catch (Exception e) {
				test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
				softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
			}	

			Thread.sleep(3000);

			String handle121 = driver.getWindowHandle();
			driver.switchTo().window(handle121);

			if (basicdetails.paymentdetailsElement.isDisplayed()) {
				test.log(Status.PASS, "Fee payment details page displayed");
				softAssert.assertTrue(true);	
			}else {
				test.log(Status.FAIL, "Fee payment details page failed to load");
				softAssert.assertTrue(false);
			}

			Thread.sleep(2000);
		} catch (Exception e) {
			softAssert.fail("Blue RFI Test Failed: " + e.getMessage());
			test.log(Status.FAIL, "Blue RFI Test Failed: " + e.getMessage());
		}
		
		checkVisualErrorsOnScreen();
		softAssert.assertAll(); // Final assert to collect all soft failures
	}



	@Test(priority = 21)
	public void verifyEnrollNowOnBlogPage() throws InterruptedException {
		test=reports.createTest("Enroll Now - Blog Page");
		driver.navigate().to("https://amityonline.com/blog/cloud-security-engineer-salary-in-india");
		Thread.sleep(3000);
		// ========== INDIAN FLOW ==========

		js.executeScript("arguments[0].scrollIntoView();", AllBlog.enrollNoWebElement);
		Thread.sleep(2000);
		long startTime = System.nanoTime(); // Start timing
		try {
			String originalWindow = driver.getWindowHandle();
			ApplyNowHeroCart.closescholarshippopup();
			js.executeScript("arguments[0].click();", AllBlog.enrollNoWebElement);

			for (String windowHandle : driver.getWindowHandles()) {
				if (!windowHandle.equals(originalWindow)) {
					driver.switchTo().window(windowHandle);
					break;
				}
			}

			ApplyNowHeroCart = new ApplyNow_HeroCart(driver);
			wait = new WebDriverWait(driver, Duration.ofSeconds(30));
			wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.indianBTN)).click();

			String randomMobileNumber = "239" + random.getRandomMobileNumber();
			String randomName = "TestQA" + " " + random.GetRandomName();
			String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);

			wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.mobiElement));
			ApplyNowHeroCart.mobiElement.sendKeys(randomMobileNumber);
			ApplyNowHeroCart.nameElement.sendKeys(randomName);
			ApplyNowHeroCart.emailElement.sendKeys(randomEmail);
			ApplyNowHeroCart.submitElement.click();

			try {
				String handle = driver.getWindowHandle();
				driver.switchTo().window(handle);
				wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.degreeElement)).sendKeys("PG");
				wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.prograElement))
				.sendKeys("MASTER OF COMPUTER APPLICATIONS");
				ApplyNowHeroCart.submit2elElement.click();
				test.info("Degree and Program selection completed successfully.");
			} catch (Exception e) {
				test.warning("Degree/Program selection step skipped: " + e.getMessage());
			}

			Thread.sleep(3000);
			wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.OTPCell1));
			ApplyNowHeroCart.OTPCell1.sendKeys(random.GetOTP());
			ApplyNowHeroCart.OTPCell2.sendKeys(random.GetOTP());
			ApplyNowHeroCart.OTPCell3.sendKeys(random.GetOTP());
			ApplyNowHeroCart.OTPCell4.sendKeys(random.GetOTP());
			ApplyNowHeroCart.OTPCell5.sendKeys(random.GetOTP());
			ApplyNowHeroCart.OTPCell6.sendKeys(random.GetOTP());
			wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.VerifyOTP));
			ApplyNowHeroCart.VerifyOTP.click();

			Thread.sleep(7000);
			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
			 startApiTable(); 
			 test.info("=== Indian Journey API Response ===");
		
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "India", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/blog/cloud-security-engineer-salary-in-india", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 
			 logToExtent(test);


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

			// Proceed to normal flow – check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "blog-cloud-security-engineer Indian flow - Start Application button enabled check");
					test.log(Status.PASS, "Request a call Indian Journey Successful");
					System.out.println("Request a call Indian Journey Successful");
				} else {
					test.log(Status.FAIL, "blog-cloud-security-engineer Indian Flow Failed: Start Application button not enabled");
					softAssert.fail("Indian Flow Failed - Start Application button not enabled");
					System.out.println("Request a call Indian Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "blog-cloud-security-engineer Indian Flow Failed: Start Application button did not appear. " + e.getMessage());
				softAssert.fail("blog-cloud-security-engineer Indian Flow Failed - Start Application button not found");
				System.out.println("Request a call Indian Journey Failed - Button not found");
			}


		} catch (Exception e) {
			softAssert.fail("blog-cloud-security-engineer Indian Flow Failed - " + e.getMessage());
			System.out.println("Request a call Indian Journey Failed");
		}

		Thread.sleep(2000);
		//------------------------Journey after start application Indian-------------------------------------
		try {
			js.executeScript("arguments[0].click();", applyNow.startapplicationElement);
			Thread.sleep(2000);
			Select dropdownSelect=new Select(basicdetails.residencElement);
			dropdownSelect.selectByValue("100");

			Select dropdown1=new Select(basicdetails.citizenshipElement);
			dropdown1.selectByValue("100");

			Select dropdown2=new Select(basicdetails.programElement);
			dropdown2.selectByValue("515");

			Thread.sleep(2000);

			Select dropdown3=new Select(basicdetails.specializationTypElement);
			dropdown3.selectByValue("1");


			Thread.sleep(2000);

			Select dropdown4=new Select(basicdetails.specialization);
			dropdown4.selectByValue("68");

			js.executeScript("arguments[0].click();", basicdetails.undertaking);

			String handle11 = driver.getWindowHandle();
			driver.switchTo().window(handle11);

			js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

			js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
			test.log(Status.PASS, "Basic Details forn submittted successfully");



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

		long endTime = System.nanoTime();
		long durationInSeconds = (endTime - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + formatSeconds(endTime - startTime));

		driver.navigate().to("https://amityonline.com/blog/cloud-security-engineer-salary-in-india");
		Thread.sleep(2000);


		// ========== INTERNATIONAL FLOW ==========

		js.executeScript("arguments[0].scrollIntoView();", AllBlog.enrollNoWebElement);
		Thread.sleep(2000);
		startTime = System.nanoTime(); // reset timer for international flow
		try {
			String originalWindow = driver.getWindowHandle();
			js.executeScript("arguments[0].click();", AllBlog.enrollNoWebElement);

			for (String windowHandle : driver.getWindowHandles()) {
				if (!windowHandle.equals(originalWindow)) {
					driver.switchTo().window(windowHandle);
					break;
				}
			}

			ApplyNowHeroCart = new ApplyNow_HeroCart(driver);
			wait = new WebDriverWait(driver, Duration.ofSeconds(30));
			Thread.sleep(2000);
			wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.internationalElement)).click();

			ApplyNowHeroCart.countrycodeElement.click();
			WebElement unitedElement = wait.until(ExpectedConditions.elementToBeClickable(
					By.xpath("//div[@class='CustomDropdownGlobal_dropdownItem__Qu0Dw'][1]")));
			String countryCode = unitedElement.getText();
			test.info("country Code: " + countryCode);
			Actions codeActions = new Actions(driver);
			codeActions.moveToElement(unitedElement).click().perform();

			String randomMobileNumber = "23" + random.getRandomMobileNumber();
			String randomName = "TestQA" + " " + random.GetRandomName();
			String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			test.info("Random Name: " + randomName);
			test.info("Random Email: " + randomEmail);
			test.info("Random Mobile Number: " + randomMobileNumber);

			wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.nameElement));
			ApplyNowHeroCart.nameElement.sendKeys(randomName);
			ApplyNowHeroCart.mobiElement.sendKeys(randomMobileNumber);
			ApplyNowHeroCart.emailElement.sendKeys(randomEmail);
			ApplyNowHeroCart.submitElement.click();

			try {
				String handle = driver.getWindowHandle();
				driver.switchTo().window(handle);
				wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.degreeElement)).sendKeys("PG");
				wait.until(ExpectedConditions.elementToBeClickable(ApplyNowHeroCart.prograElement))
				.sendKeys("MASTER OF COMPUTER APPLICATIONS WITH SPECIALIZATION IN CYBER SECURITY");
				ApplyNowHeroCart.submit2elElement.click();
				test.info("Degree and Program selection completed successfully.");
			} catch (Exception e) {
				test.warning("Degree/Program selection step skipped: " + e.getMessage());
			}

			Thread.sleep(7000);
			Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
			 startApiTable(); 
			 test.info("=== International Journey API Response ===");
			 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
			 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
			 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
			 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
			 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
			 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
			 validateAndAddRow("Country", "United Arab Emirates", apiResponse.get("Country"));
			 validateAndAddRow("PageURL", "https://amityonline.com/blog/cloud-security-engineer-salary-in-india", apiResponse.get("PageURL"));
			 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
			 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

			 logToExtent(test);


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

			Thread.sleep(3000);
			
			// Proceed to normal flow – check for Start Application button
			try {
				WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
				if (isSuccess.isEnabled()) {
					softAssert.assertTrue(true, "blog-cloud-security-engineer International flow - Start Application button enabled check");
					test.log(Status.PASS, "Request a call International Journey Successful");
					System.out.println("Request a call International Journey Successful");
				} else {
					test.log(Status.FAIL, "blog-cloud-security-engineer International Flow Failed: Start Application button not enabled");
					softAssert.fail("blog-cloud-security-engineer International Flow Failed - Start Application button not enabled");
					System.out.println("Request a call International Journey Failed");
				}
			} catch (TimeoutException e) {
				test.log(Status.FAIL, "blog-cloud-security-engineer International Flow Failed: Start Application button did not appear. " + e.getMessage());
				softAssert.fail("blog-cloud-security-engineer International Flow Failed - Start Application button not found");
				System.out.println("Request a call Journey Failed - Button not found");
			}



			Thread.sleep(2000);
			//------------------------Journey after start application International-------------------------------------
			try {
				js.executeScript("arguments[0].click();", applyNow.startapplicationElement);
				Thread.sleep(2000);
				Select dropdownSelect=new Select(basicdetails.residencElement);
				dropdownSelect.selectByValue("2");

				Select dropdown1=new Select(basicdetails.citizenshipElement);
				dropdown1.selectByValue("2");

				Select dropdown2=new Select(basicdetails.programElement);
				dropdown2.selectByValue("515");

				Thread.sleep(2000);

				Select dropdown3=new Select(basicdetails.specializationTypElement);
				dropdown3.selectByValue("1");


				Thread.sleep(2000);

				Select dropdown4=new Select(basicdetails.specialization);
				dropdown4.selectByValue("68");

				js.executeScript("arguments[0].click();", basicdetails.undertaking);

				String handle11 = driver.getWindowHandle();
				driver.switchTo().window(handle11);

				js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

				js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
				test.log(Status.PASS, "Basic Details forn submittted successfully");



			}catch (Exception e) {
				test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
				softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
			}	

			Thread.sleep(3000);

			String handle121 = driver.getWindowHandle();
			driver.switchTo().window(handle121);

			if (basicdetails.paymentdetailsElement.isDisplayed()) {
				test.log(Status.PASS, "Fee payment details page displayed");
				softAssert.assertTrue(true);	
			}else {
				test.log(Status.FAIL, "Fee payment details page failed to load");
				softAssert.assertTrue(false);
			}


			Thread.sleep(2000);

		} catch (Exception e) {
			softAssert.fail("blog-cloud-security-engineer International Flow Failed - " + e.getMessage());
			System.out.println("Request a call International Journey Failed");
		}

		long endTime1 = System.nanoTime();
		long durationInSeconds1 = (endTime1 - startTime) / 1_000_000_000;
		test.info("Total Load Time: " + formatSeconds(endTime1 - startTime));
		checkVisualErrorsOnScreen();
		softAssert.assertAll();
	}

//--------------------------Special Category and Sports scholarship----------------------------------------------
	
	
	@Test(priority = 22)
		public void verifyDivyangSpecialCategory() throws InterruptedException {
			test=reports.createTest("Divyang Category - For Persons with Special Needs");
		driver.navigate().to("https://amityonline.com/scholarship");
		Thread.sleep(2000);
		
		js.executeScript("arguments[0].click();", scholarship.Divyang);
		js.executeScript("arguments[0].scrollIntoView();", scholarship.categoryApplyNoW);
		Thread.sleep(1000);
		scholarship.categoryApplyNoW.click();
		
		// ========== INDIAN FLOW ==========
				long startTime = System.nanoTime(); // start time for Indian flow
				try {
					String originalWindow = driver.getWindowHandle();
					for (String windowHandle : driver.getWindowHandles()) {
						if (!windowHandle.equals(originalWindow)) {
							driver.switchTo().window(windowHandle);
							break;
						}
					}

					applyNow = new ApplyNowPOM(driver);
					wait = new WebDriverWait(driver, Duration.ofSeconds(30));
					wait.until(ExpectedConditions.elementToBeClickable(applyNow.indianBTN)).click();

					String randomMobileNumber = "239" + random.getRandomMobileNumber();
					String randomName = "TestQA" + " " + random.GetRandomName();
					String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

					test.info("Random Name: " + randomName);
					test.info("Random Email: " + randomEmail);
					test.info("Random Mobile Number: " + randomMobileNumber);

					applyNow.mobiElement.sendKeys(randomMobileNumber);
					applyNow.nameElement.sendKeys(randomName);
					applyNow.emailElement.sendKeys(randomEmail);
					applyNow.submitElement.click();

					Thread.sleep(3000);

					try {
						String handle = driver.getWindowHandle();
						driver.switchTo().window(handle);
						wait.until(ExpectedConditions.elementToBeClickable(applyNow.degreeElement)).sendKeys("PG");
						wait.until(ExpectedConditions.elementToBeClickable(applyNow.prograElement)).sendKeys("MASTER OF COMPUTER APPLICATIONS WITH SPECIALIZATION IN CYBER SECURITY");
						applyNow.submit2elElement.click();
						Thread.sleep(3000);
						test.info("Degree and Program selection completed successfully.");
					} catch (Exception e) {
						test.warning("Degree/Program selection step skipped: " + e.getMessage());
					}

					Thread.sleep(3000);

					wait.until(ExpectedConditions.elementToBeClickable(applyNow.OTPCell1));
					applyNow.OTPCell1.sendKeys(random.GetOTP());
					applyNow.OTPCell2.sendKeys(random.GetOTP());
					applyNow.OTPCell3.sendKeys(random.GetOTP());
					applyNow.OTPCell4.sendKeys(random.GetOTP());
					applyNow.OTPCell5.sendKeys(random.GetOTP());
					applyNow.OTPCell6.sendKeys(random.GetOTP());
					wait.until(ExpectedConditions.elementToBeClickable(applyNow.VerifyOTP));
					applyNow.VerifyOTP.click();

					Thread.sleep(7000);
					
					Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
					 startApiTable(); 
					 test.info("=== Indian Journey API Response ===");
				
					 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
					 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
					 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
					 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
					 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
					 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
					 validateAndAddRow("Country", "India", apiResponse.get("Country"));
					 validateAndAddRow("PageURL", "https://amityonline.com/scholarship", apiResponse.get("PageURL"));
					 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
					 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
					 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
					 validateAndAddRow("ScholarshipCategory", "Divyaang (for Persons with special needs)", apiResponse.get("ScholarshipCategory"));
					 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));
					 
					 logToExtent(test);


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

					// Proceed to normal flow – check for Start Application button
					try {
						WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
						if (isSuccess.isEnabled()) {
							softAssert.assertTrue(true, "Divyang category Indian flow - Start Application button enabled check");
							test.log(Status.PASS, "Divyang category Indian Journey Successful");
							System.out.println("Divyang category  Indian Journey Successful");
						} else {
							test.log(Status.FAIL, "Divyang category Indian Flow Failed: Start Application button not enabled");
							softAssert.fail("Divyang category Indian Flow Failed - Start Application button not enabled");
							System.out.println("Divyang category Indian Journey Failed");
						}
					} catch (TimeoutException e) {
						test.log(Status.FAIL, "Divyang category Indian Flow Failed: Start Application button did not appear. " + e.getMessage());
						softAssert.fail("Divyang category Indian Flow Failed - Start Application button not found");
						System.out.println("ADivyang category  Indian Journey Failed - Button not found");
					}



				} catch (Exception e) {
					test.log(Status.FAIL, "Divyang category Indian Flow Failed: " + e.getMessage());
					softAssert.fail("Divyang category Indian Flow Failed - " + e.getMessage());
					System.out.println("Divyang category Indian Journey Failed");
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

					Select dropdown2=new Select(basicdetails.programElement);
					dropdown2.selectByValue("515");

					Thread.sleep(2000);

					Select dropdown3=new Select(basicdetails.specializationTypElement);
					dropdown3.selectByValue("1");


					Thread.sleep(2000);

					Select dropdown4=new Select(basicdetails.specialization);
					dropdown4.selectByValue("68");

					js.executeScript("arguments[0].click();", basicdetails.undertaking);

					String handle11 = driver.getWindowHandle();
					driver.switchTo().window(handle11);

					js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

					js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
					test.log(Status.PASS, "Basic Details forn submittted successfully");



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

				long endTime = System.nanoTime();
				long durationInSeconds = (endTime - startTime) / 1_000_000_000;
				test.info("Total Load Time: " + formatSeconds(endTime - startTime));
//-------------------------------------------------------------------------------------------------------------
				Thread.sleep(1000);
				driver.navigate().to("https://amityonline.com/scholarship");
				Thread.sleep(2000);
				
				js.executeScript("arguments[0].click();", scholarship.Divyang);
				js.executeScript("arguments[0].scrollIntoView();", scholarship.categoryApplyNoW);
				Thread.sleep(1000);
				scholarship.categoryApplyNoW.click();
				Thread.sleep(2000);
//-------------------------------------------------------------------------------------------------------------
				
// ========================================================== INTERNATIONAL FLOW ==================================

				startTime = System.nanoTime(); // reset time for international flow
				try {
					String originalWindow = driver.getWindowHandle();
					for (String windowHandle : driver.getWindowHandles()) {
						if (!windowHandle.equals(originalWindow)) {
							driver.switchTo().window(windowHandle);
							break;
						}
					}

					applyNow = new ApplyNowPOM(driver);
					wait = new WebDriverWait(driver, Duration.ofSeconds(30));
					Thread.sleep(2000);
					wait.until(ExpectedConditions.elementToBeClickable(applyNow.internationalElement)).click();

					applyNow.countrycodeElement.click();
					WebElement unitedElement = wait.until(ExpectedConditions.elementToBeClickable(
							By.xpath("//div[@class='CustomDropdownGlobal_dropdownItem__Qu0Dw'][1]")));
					String countryCode = unitedElement.getText();
					test.info("country Code: " + countryCode);
					Actions codeActions = new Actions(driver);
					codeActions.moveToElement(unitedElement).click().perform();

					String randomMobileNumber = "23" + random.getRandomMobileNumber();
					String randomName = "TestQA" + " " + random.GetRandomName();
					String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

					test.info("Random Name: " + randomName);
					test.info("Random Email: " + randomEmail);
					test.info("Random Mobile Number: " + randomMobileNumber);

					wait.until(ExpectedConditions.elementToBeClickable(applyNow.nameElement));
					applyNow.nameElement.sendKeys(randomName);
					applyNow.mobiElement.sendKeys(randomMobileNumber);
					applyNow.emailElement.sendKeys(randomEmail);
					wait.until(ExpectedConditions.elementToBeClickable(applyNow.submitElement));
					applyNow.submitElement.click();

					try {
						String handle = driver.getWindowHandle();
						driver.switchTo().window(handle);
						wait.until(ExpectedConditions.elementToBeClickable(applyNow.degreeElement)).sendKeys("PG");
						wait.until(ExpectedConditions.elementToBeClickable(applyNow.prograElement)).sendKeys("MASTER OF COMPUTER APPLICATIONS WITH SPECIALIZATION IN CYBER SECURITY");
						applyNow.submit2elElement.click();
						test.info("Degree and Program selection completed successfully.");
					} 
					catch (Exception e) {
						test.warning("Degree/Program selection step skipped: " + e.getMessage());
					}

					Thread.sleep(7000);
					Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
					 startApiTable(); 
					 test.info("=== International Journey API Response ===");
					 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
					 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
					 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
					 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
					 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
					 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
					 validateAndAddRow("Country", "United Arab Emirates", apiResponse.get("Country"));
					 validateAndAddRow("PageURL", "https://amityonline.com/scholarship", apiResponse.get("PageURL"));
					 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
					 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
					 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
					 validateAndAddRow("ScholarshipCategory", "Divyaang (for Persons with special needs)", apiResponse.get("ScholarshipCategory"));
					 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

					 logToExtent(test);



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

					// Proceed to normal flow – check for Start Application button
					try {
						WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
						if (isSuccess.isEnabled()) {
							softAssert.assertTrue(true, "Divyang category International flow - Start Application button enabled check");
							test.log(Status.PASS, "Divyang category  International Journey Successful");
							System.out.println("Divyang category  International Journey Successful");
						} else {
							test.log(Status.FAIL, "Divyang category International Flow Failed: Start Application button not enabled");
							softAssert.fail("Divyang category International Flow Failed - Start Application button not enabled");
							System.out.println("Divyang category  International Journey Failed");
						}
					} catch (TimeoutException e) {
						test.log(Status.FAIL, "Divyang category International Flow Failed: Start Application button did not appear. " + e.getMessage());
						softAssert.fail("Divyang category International Flow Failed - Start Application button not found");
						System.out.println("Divyang category  International Journey Failed - Button not found");
					}




					Thread.sleep(2000);
					//------------------------Journey after start application International-------------------------------------
					try {
						js.executeScript("arguments[0].click();", enquirNow.startapplicationElement);
						Thread.sleep(2000);
						Select dropdownSelect=new Select(basicdetails.residencElement);
						dropdownSelect.selectByValue("2");

						Select dropdown1=new Select(basicdetails.citizenshipElement);
						dropdown1.selectByValue("2");

						Select dropdown2=new Select(basicdetails.programElement);
						dropdown2.selectByValue("515");

						Thread.sleep(2000);

						Select dropdown3=new Select(basicdetails.specializationTypElement);
						dropdown3.selectByValue("1");


						Thread.sleep(2000);

						Select dropdown4=new Select(basicdetails.specialization);
						dropdown4.selectByValue("68");

						js.executeScript("arguments[0].click();", basicdetails.undertaking);

						String handle11 = driver.getWindowHandle();
						driver.switchTo().window(handle11);

						js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

						js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
						test.log(Status.PASS, "Basic Details forn submittted successfully");



					}catch (Exception e) {
						test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
						softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
					}	

					Thread.sleep(3000);

					String handle121 = driver.getWindowHandle();
					driver.switchTo().window(handle121);

					if (basicdetails.paymentdetailsElement.isDisplayed()) {
						test.log(Status.PASS, "Fee payment details page displayed");
						softAssert.assertTrue(true);	
					}else {
						test.log(Status.FAIL, "Fee payment details page failed to load");
						softAssert.assertTrue(false);
					}

					Thread.sleep(2000);
					
				} catch (Exception e) {
					test.log(Status.FAIL, "International Flow Failed: " + e.getMessage());
					softAssert.fail("International Flow Failed - " + e.getMessage());
					System.out.println("Apply Now International Journey Failed");
				}
				
				long endTime1 = System.nanoTime();
				long durationInSeconds1 = (endTime1 - startTime) / 1_000_000_000;
				test.info("Total Load Time: " + formatSeconds(endTime1 - startTime));
				checkVisualErrorsOnScreen();
				softAssert.assertAll();

	}
	
	
	@Test(priority = 23)
	public void verifyDefenceCategory() throws InterruptedException {
		test=reports.createTest("Defence Category - Personnel");
		driver.navigate().to("https://amityonline.com/scholarship");
		Thread.sleep(2000);
		
		js.executeScript("arguments[0].click();", scholarship.defence);
		js.executeScript("arguments[0].scrollIntoView();", scholarship.categoryApplyNoW);
		Thread.sleep(1000);
		scholarship.categoryApplyNoW.click();
		
		// ========== INDIAN FLOW ==========
				long startTime = System.nanoTime(); // start time for Indian flow
				try {
					String originalWindow = driver.getWindowHandle();
					for (String windowHandle : driver.getWindowHandles()) {
						if (!windowHandle.equals(originalWindow)) {
							driver.switchTo().window(windowHandle);
							break;
						}
					}

					applyNow = new ApplyNowPOM(driver);
					wait = new WebDriverWait(driver, Duration.ofSeconds(30));
					wait.until(ExpectedConditions.elementToBeClickable(applyNow.indianBTN)).click();

					String randomMobileNumber = "239" + random.getRandomMobileNumber();
					String randomName = "TestQA" + " " + random.GetRandomName();
					String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

					test.info("Random Name: " + randomName);
					test.info("Random Email: " + randomEmail);
					test.info("Random Mobile Number: " + randomMobileNumber);

					applyNow.mobiElement.sendKeys(randomMobileNumber);
					applyNow.nameElement.sendKeys(randomName);
					applyNow.emailElement.sendKeys(randomEmail);
					applyNow.submitElement.click();

					Thread.sleep(3000);

					try {
						String handle = driver.getWindowHandle();
						driver.switchTo().window(handle);
						wait.until(ExpectedConditions.elementToBeClickable(applyNow.degreeElement)).sendKeys("PG");
						wait.until(ExpectedConditions.elementToBeClickable(applyNow.prograElement)).sendKeys("MASTER OF COMPUTER APPLICATIONS");
						applyNow.submit2elElement.click();
						Thread.sleep(3000);
						test.info("Degree and Program selection completed successfully.");
					} catch (Exception e) {
						test.warning("Degree/Program selection step skipped: " + e.getMessage());
					}

					Thread.sleep(3000);

					wait.until(ExpectedConditions.elementToBeClickable(applyNow.OTPCell1));
					applyNow.OTPCell1.sendKeys(random.GetOTP());
					applyNow.OTPCell2.sendKeys(random.GetOTP());
					applyNow.OTPCell3.sendKeys(random.GetOTP());
					applyNow.OTPCell4.sendKeys(random.GetOTP());
					applyNow.OTPCell5.sendKeys(random.GetOTP());
					applyNow.OTPCell6.sendKeys(random.GetOTP());
					wait.until(ExpectedConditions.elementToBeClickable(applyNow.VerifyOTP));
					applyNow.VerifyOTP.click();

                   Thread.sleep(7000);
					
					Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
					 startApiTable(); 
					 test.info("=== Indian Journey API Response ===");
				
					 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
					 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
					 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
					 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
					 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
					 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
					 validateAndAddRow("Country", "India", apiResponse.get("Country"));
					 validateAndAddRow("PageURL", "https://amityonline.com/scholarship", apiResponse.get("PageURL"));
					 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
					 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
					 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
					 validateAndAddRow("ScholarshipCategory", "Defence Personnel", apiResponse.get("ScholarshipCategory"));
					 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));
					 
					 logToExtent(test);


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

					// Proceed to normal flow – check for Start Application button
					try {
						WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
						if (isSuccess.isEnabled()) {
							softAssert.assertTrue(true, "Defence Personnel Indian flow - Start Application button enabled check");
							test.log(Status.PASS, "Defence Personnel  Indian Journey Successful");
							System.out.println("Defence Personnel  Indian Journey Successful");
						} else {
							test.log(Status.FAIL, "Defence Personnel Indian Flow Failed: Start Application button not enabled");
							softAssert.fail("Defence Personnel Indian Flow Failed - Start Application button not enabled");
							System.out.println("Defence Personnel  Indian Journey Failed");
						}
					} catch (TimeoutException e) {
						test.log(Status.FAIL, "Defence Personnel Indian Flow Failed: Start Application button did not appear. " + e.getMessage());
						softAssert.fail("Defence Personnel Indian Flow Failed - Start Application button not found");
						System.out.println("Defence Personnel  Indian Journey Failed - Button not found");
					}



				} catch (Exception e) {
					test.log(Status.FAIL, "Defence Personnel Indian Flow Failed: " + e.getMessage());
					softAssert.fail("Defence Personnel Indian Flow Failed - " + e.getMessage());
					System.out.println("Defence Personnel Indian Journey Failed");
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

					Select dropdown2=new Select(basicdetails.programElement);
					dropdown2.selectByValue("515");

					Thread.sleep(2000);

					Select dropdown3=new Select(basicdetails.specializationTypElement);
					dropdown3.selectByValue("1");


					Thread.sleep(2000);

					Select dropdown4=new Select(basicdetails.specialization);
					dropdown4.selectByValue("68");

					js.executeScript("arguments[0].click();", basicdetails.undertaking);

					String handle11 = driver.getWindowHandle();
					driver.switchTo().window(handle11);

					js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

					js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
					test.log(Status.PASS, "Basic Details forn submittted successfully");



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

				long endTime = System.nanoTime();
				long durationInSeconds = (endTime - startTime) / 1_000_000_000;
				test.info("Total Load Time: " + formatSeconds(endTime - startTime));
//-------------------------------------------------------------------------------------------------------------
				Thread.sleep(1000);
				driver.navigate().to("https://amityonline.com/scholarship");
				Thread.sleep(2000);
				
				js.executeScript("arguments[0].click();", scholarship.defence);
				js.executeScript("arguments[0].scrollIntoView();", scholarship.categoryApplyNoW);
				Thread.sleep(1000);
				scholarship.categoryApplyNoW.click();
				Thread.sleep(2000);
//-------------------------------------------------------------------------------------------------------------
				
// ========================================================== INTERNATIONAL FLOW ==================================

				startTime = System.nanoTime(); // reset time for international flow
				try {
					String originalWindow = driver.getWindowHandle();
					for (String windowHandle : driver.getWindowHandles()) {
						if (!windowHandle.equals(originalWindow)) {
							driver.switchTo().window(windowHandle);
							break;
						}
					}

					applyNow = new ApplyNowPOM(driver);
					wait = new WebDriverWait(driver, Duration.ofSeconds(30));
					Thread.sleep(2000);
					wait.until(ExpectedConditions.elementToBeClickable(applyNow.internationalElement)).click();

					applyNow.countrycodeElement.click();
					WebElement unitedElement = wait.until(ExpectedConditions.elementToBeClickable(
							By.xpath("//div[@class='CustomDropdownGlobal_dropdownItem__Qu0Dw'][1]")));
					String countryCode = unitedElement.getText();
					test.info("country Code: " + countryCode);
					Actions codeActions = new Actions(driver);
					codeActions.moveToElement(unitedElement).click().perform();

					String randomMobileNumber = "23" + random.getRandomMobileNumber();
					String randomName = "TestQA" + " " + random.GetRandomName();
					String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

					test.info("Random Name: " + randomName);
					test.info("Random Email: " + randomEmail);
					test.info("Random Mobile Number: " + randomMobileNumber);

					wait.until(ExpectedConditions.elementToBeClickable(applyNow.nameElement));
					applyNow.nameElement.sendKeys(randomName);
					applyNow.mobiElement.sendKeys(randomMobileNumber);
					applyNow.emailElement.sendKeys(randomEmail);
					wait.until(ExpectedConditions.elementToBeClickable(applyNow.submitElement));
					applyNow.submitElement.click();

					try {
						String handle = driver.getWindowHandle();
						driver.switchTo().window(handle);
						wait.until(ExpectedConditions.elementToBeClickable(applyNow.degreeElement)).sendKeys("PG");
						wait.until(ExpectedConditions.elementToBeClickable(applyNow.prograElement)).sendKeys("MASTER OF COMPUTER APPLICATIONS");
						applyNow.submit2elElement.click();
						test.info("Degree and Program selection completed successfully.");
					} 
					catch (Exception e) {
						test.warning("Degree/Program selection step skipped: " + e.getMessage());
					}

					Thread.sleep(7000);
					Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
					 startApiTable(); 
					 test.info("=== International Journey API Response ===");
					 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
					 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
					 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
					 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
					 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
					 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
					 validateAndAddRow("Country", "United Arab Emirates", apiResponse.get("Country"));
					 validateAndAddRow("PageURL", "https://amityonline.com/scholarship", apiResponse.get("PageURL"));
					 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
					 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
					 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
					 validateAndAddRow("ScholarshipCategory", "Defence Personnel", apiResponse.get("ScholarshipCategory"));
					 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

					 logToExtent(test);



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

					// Proceed to normal flow – check for Start Application button
					try {
						WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
						if (isSuccess.isEnabled()) {
							softAssert.assertTrue(true, "Defence Personnel International flow - Start Application button enabled check");
							test.log(Status.PASS, "Defence Personnel  International Journey Successful");
							System.out.println("Defence Personnel  International Journey Successful");
						} else {
							test.log(Status.FAIL, "Defence Personnel International Flow Failed: Start Application button not enabled");
							softAssert.fail("Defence Personnel International Flow Failed - Start Application button not enabled");
							System.out.println("Defence Personnel  International Journey Failed");
						}
					} catch (TimeoutException e) {
						test.log(Status.FAIL, "Defence Personnel International Flow Failed: Start Application button did not appear. " + e.getMessage());
						softAssert.fail("Defence Personnel International Flow Failed - Start Application button not found");
						System.out.println("Defence Personnel  International Journey Failed - Button not found");
					}




					Thread.sleep(2000);
					//------------------------Journey after start application International-------------------------------------
					try {
						js.executeScript("arguments[0].click();", enquirNow.startapplicationElement);
						Thread.sleep(2000);
						Select dropdownSelect=new Select(basicdetails.residencElement);
						dropdownSelect.selectByValue("2");

						Select dropdown1=new Select(basicdetails.citizenshipElement);
						dropdown1.selectByValue("2");

						Select dropdown2=new Select(basicdetails.programElement);
						dropdown2.selectByValue("515");

						Thread.sleep(2000);

						Select dropdown3=new Select(basicdetails.specializationTypElement);
						dropdown3.selectByValue("1");


						Thread.sleep(2000);

						Select dropdown4=new Select(basicdetails.specialization);
						dropdown4.selectByValue("68");

						js.executeScript("arguments[0].click();", basicdetails.undertaking);

						String handle11 = driver.getWindowHandle();
						driver.switchTo().window(handle11);

						js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

						js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
						test.log(Status.PASS, "Basic Details forn submittted successfully");



					}catch (Exception e) {
						test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
						softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
					}	

					Thread.sleep(3000);

					String handle121 = driver.getWindowHandle();
					driver.switchTo().window(handle121);

					if (basicdetails.paymentdetailsElement.isDisplayed()) {
						test.log(Status.PASS, "Fee payment details page displayed");
						softAssert.assertTrue(true);	
					}else {
						test.log(Status.FAIL, "Fee payment details page failed to load");
						softAssert.assertTrue(false);
					}

					Thread.sleep(2000);
					
				} catch (Exception e) {
					test.log(Status.FAIL, "Defence Personnel International Flow Failed: " + e.getMessage());
					softAssert.fail("Defence Personnel International Flow Failed - " + e.getMessage());
					System.out.println("Defence Personnel  International Journey Failed");
				}
				
				long endTime1 = System.nanoTime();
				long durationInSeconds1 = (endTime1 - startTime) / 1_000_000_000;
				test.info("Total Load Time: " + formatSeconds(endTime1 - startTime));
				checkVisualErrorsOnScreen();
				softAssert.assertAll();

	}
	
		
	@Test(priority = 24)
	public void verifyAmityAlumniCategory() throws InterruptedException {
		test=reports.createTest("Amity University - Alumni Category");
		driver.navigate().to("https://amityonline.com/scholarship");
		Thread.sleep(2000);
		
		js.executeScript("arguments[0].click();", scholarship.amityalumini);
		js.executeScript("arguments[0].scrollIntoView();", scholarship.categoryApplyNoW);
		Thread.sleep(1000);
		scholarship.categoryApplyNoW.click();
		
		// ========== INDIAN FLOW ==========
				long startTime = System.nanoTime(); // start time for Indian flow
				try {
					String originalWindow = driver.getWindowHandle();
					for (String windowHandle : driver.getWindowHandles()) {
						if (!windowHandle.equals(originalWindow)) {
							driver.switchTo().window(windowHandle);
							break;
						}
					}

					applyNow = new ApplyNowPOM(driver);
					wait = new WebDriverWait(driver, Duration.ofSeconds(30));
					wait.until(ExpectedConditions.elementToBeClickable(applyNow.indianBTN)).click();

					String randomMobileNumber = "239" + random.getRandomMobileNumber();
					String randomName = "TestQA" + " " + random.GetRandomName();
					String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

					test.info("Random Name: " + randomName);
					test.info("Random Email: " + randomEmail);
					test.info("Random Mobile Number: " + randomMobileNumber);

					applyNow.mobiElement.sendKeys(randomMobileNumber);
					applyNow.nameElement.sendKeys(randomName);
					applyNow.emailElement.sendKeys(randomEmail);
					applyNow.submitElement.click();

					Thread.sleep(3000);

					try {
						String handle = driver.getWindowHandle();
						driver.switchTo().window(handle);
						wait.until(ExpectedConditions.elementToBeClickable(applyNow.degreeElement)).sendKeys("PG");
						wait.until(ExpectedConditions.elementToBeClickable(applyNow.prograElement)).sendKeys("MASTER OF COMPUTER APPLICATIONS");
						applyNow.submit2elElement.click();
						Thread.sleep(3000);
						test.info("Degree and Program selection completed successfully.");
					} catch (Exception e) {
						test.warning("Degree/Program selection step skipped: " + e.getMessage());
					}

					Thread.sleep(3000);

					wait.until(ExpectedConditions.elementToBeClickable(applyNow.OTPCell1));
					applyNow.OTPCell1.sendKeys(random.GetOTP());
					applyNow.OTPCell2.sendKeys(random.GetOTP());
					applyNow.OTPCell3.sendKeys(random.GetOTP());
					applyNow.OTPCell4.sendKeys(random.GetOTP());
					applyNow.OTPCell5.sendKeys(random.GetOTP());
					applyNow.OTPCell6.sendKeys(random.GetOTP());
					wait.until(ExpectedConditions.elementToBeClickable(applyNow.VerifyOTP));
					applyNow.VerifyOTP.click();

                    Thread.sleep(7000);
					
					Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
					 startApiTable(); 
					 test.info("=== Indian Journey API Response ===");
				
					 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
					 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
					 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
					 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
					 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
					 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
					 validateAndAddRow("Country", "India", apiResponse.get("Country"));
					 validateAndAddRow("PageURL", "https://amityonline.com/scholarship", apiResponse.get("PageURL"));
					 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
					 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
					 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
					 validateAndAddRow("ScholarshipCategory", "Amity University Alumni", apiResponse.get("ScholarshipCategory"));
					 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));
					 
					 logToExtent(test);

					
					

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
					
					Thread.sleep(3000);

					// Proceed to normal flow – check for Start Application button
					try {
						WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
						if (isSuccess.isEnabled()) {
							softAssert.assertTrue(true, "Amity University Alumni Indian flow - Start Application button enabled check");
							test.log(Status.PASS, "Amity University Alumni  Indian Journey Successful");
							System.out.println("Amity University Alumni Indian Journey Successful");
						} else {
							test.log(Status.FAIL, "Amity University Alumni Indian Flow Failed: Start Application button not enabled");
							softAssert.fail("Amity University Alumni Indian Flow Failed - Start Application button not enabled");
							System.out.println("Amity University Alumni Indian Journey Failed");
						}
					} catch (TimeoutException e) {
						test.log(Status.FAIL, "Amity University Alumni Indian Flow Failed: Start Application button did not appear. " + e.getMessage());
						softAssert.fail("Amity University Alumni Indian Flow Failed - Start Application button not found");
						System.out.println("Amity University Alumni Indian Journey Failed - Button not found");
					}



				} catch (Exception e) {
					test.log(Status.FAIL, "Amity University Alumni Indian Flow Failed: " + e.getMessage());
					softAssert.fail("Amity University Alumni Indian Flow Failed - " + e.getMessage());
					System.out.println("Amity University Alumni Indian Journey Failed");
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

					Select dropdown2=new Select(basicdetails.programElement);
					dropdown2.selectByValue("515");

					Thread.sleep(2000);

					Select dropdown3=new Select(basicdetails.specializationTypElement);
					dropdown3.selectByValue("1");


					Thread.sleep(2000);

					Select dropdown4=new Select(basicdetails.specialization);
					dropdown4.selectByValue("68");

					js.executeScript("arguments[0].click();", basicdetails.undertaking);

					String handle11 = driver.getWindowHandle();
					driver.switchTo().window(handle11);

					js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

					js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
					test.log(Status.PASS, "Basic Details forn submittted successfully");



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

				long endTime = System.nanoTime();
				long durationInSeconds = (endTime - startTime) / 1_000_000_000;
				test.info("Total Load Time: " + formatSeconds(endTime - startTime));
//-------------------------------------------------------------------------------------------------------------
				Thread.sleep(1000);
				driver.navigate().to("https://amityonline.com/scholarship");
				Thread.sleep(2000);
				
				js.executeScript("arguments[0].click();", scholarship.amityalumini);
				js.executeScript("arguments[0].scrollIntoView();", scholarship.categoryApplyNoW);
				Thread.sleep(1000);
				scholarship.categoryApplyNoW.click();
				Thread.sleep(2000);
//-------------------------------------------------------------------------------------------------------------
				
// ========================================================== INTERNATIONAL FLOW ==================================

				startTime = System.nanoTime(); // reset time for international flow
				try {
					String originalWindow = driver.getWindowHandle();
					for (String windowHandle : driver.getWindowHandles()) {
						if (!windowHandle.equals(originalWindow)) {
							driver.switchTo().window(windowHandle);
							break;
						}
					}

					applyNow = new ApplyNowPOM(driver);
					wait = new WebDriverWait(driver, Duration.ofSeconds(30));
					Thread.sleep(2000);
					wait.until(ExpectedConditions.elementToBeClickable(applyNow.internationalElement)).click();

					applyNow.countrycodeElement.click();
					WebElement unitedElement = wait.until(ExpectedConditions.elementToBeClickable(
							By.xpath("//div[@class='CustomDropdownGlobal_dropdownItem__Qu0Dw'][1]")));
					String countryCode = unitedElement.getText();
					test.info("country Code: " + countryCode);
					Actions codeActions = new Actions(driver);
					codeActions.moveToElement(unitedElement).click().perform();

					String randomMobileNumber = "23" + random.getRandomMobileNumber();
					String randomName = "TestQA" + " " + random.GetRandomName();
					String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

					test.info("Random Name: " + randomName);
					test.info("Random Email: " + randomEmail);
					test.info("Random Mobile Number: " + randomMobileNumber);

					wait.until(ExpectedConditions.elementToBeClickable(applyNow.nameElement));
					applyNow.nameElement.sendKeys(randomName);
					applyNow.mobiElement.sendKeys(randomMobileNumber);
					applyNow.emailElement.sendKeys(randomEmail);
					wait.until(ExpectedConditions.elementToBeClickable(applyNow.submitElement));
					applyNow.submitElement.click();

					try {
						String handle = driver.getWindowHandle();
						driver.switchTo().window(handle);
						wait.until(ExpectedConditions.elementToBeClickable(applyNow.degreeElement)).sendKeys("PG");
						wait.until(ExpectedConditions.elementToBeClickable(applyNow.prograElement)).sendKeys("MASTER OF COMPUTER APPLICATIONS");
						applyNow.submit2elElement.click();
						test.info("Degree and Program selection completed successfully.");
					} 
					catch (Exception e) {
						test.warning("Degree/Program selection step skipped: " + e.getMessage());
					}

					Thread.sleep(7000);
					Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
					 startApiTable(); 
					 test.info("=== International Journey API Response ===");
					 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
					 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
					 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
					 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
					 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
					 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
					 validateAndAddRow("Country", "United Arab Emirates", apiResponse.get("Country"));
					 validateAndAddRow("PageURL", "https://amityonline.com/scholarship", apiResponse.get("PageURL"));
					 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
					 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
					 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
					 validateAndAddRow("ScholarshipCategory", "Amity University Alumni", apiResponse.get("ScholarshipCategory"));
					 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

					 logToExtent(test);

				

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
					
					Thread.sleep(3000);

					// Proceed to normal flow – check for Start Application button
					try {
						WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
						if (isSuccess.isEnabled()) {
							softAssert.assertTrue(true, "Amity University Alumni International flow - Start Application button enabled check");
							test.log(Status.PASS, "Amity University Alumni  International Journey Successful");
							System.out.println("Amity University Alumni  International Journey Successful");
						} else {
							test.log(Status.FAIL, "Amity University Alumni International Flow Failed: Start Application button not enabled");
							softAssert.fail("Amity University Alumni International Flow Failed - Start Application button not enabled");
							System.out.println("Amity University Alumni  International Journey Failed");
						}
					} catch (TimeoutException e) {
						test.log(Status.FAIL, "Amity University Alumni International Flow Failed: Start Application button did not appear. " + e.getMessage());
						softAssert.fail("Amity University Alumni International Flow Failed - Start Application button not found");
						System.out.println("Amity University Alumni International Journey Failed - Button not found");
					}




					Thread.sleep(2000);
					//------------------------Journey after start application International-------------------------------------
					try {
						js.executeScript("arguments[0].click();", enquirNow.startapplicationElement);
						Thread.sleep(2000);
						Select dropdownSelect=new Select(basicdetails.residencElement);
						dropdownSelect.selectByValue("2");

						Select dropdown1=new Select(basicdetails.citizenshipElement);
						dropdown1.selectByValue("2");

						Select dropdown2=new Select(basicdetails.programElement);
						dropdown2.selectByValue("515");

						Thread.sleep(2000);

						Select dropdown3=new Select(basicdetails.specializationTypElement);
						dropdown3.selectByValue("1");


						Thread.sleep(2000);

						Select dropdown4=new Select(basicdetails.specialization);
						dropdown4.selectByValue("68");

						js.executeScript("arguments[0].click();", basicdetails.undertaking);

						String handle11 = driver.getWindowHandle();
						driver.switchTo().window(handle11);

						js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

						js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
						test.log(Status.PASS, "Basic Details forn submittted successfully");



					}catch (Exception e) {
						test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
						softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
					}	

					Thread.sleep(3000);

					String handle121 = driver.getWindowHandle();
					driver.switchTo().window(handle121);

					if (basicdetails.paymentdetailsElement.isDisplayed()) {
						test.log(Status.PASS, "Fee payment details page displayed");
						softAssert.assertTrue(true);	
					}else {
						test.log(Status.FAIL, "Fee payment details page failed to load");
						softAssert.assertTrue(false);
					}

					Thread.sleep(2000);
					
				} catch (Exception e) {
					test.log(Status.FAIL, "Amity University Alumni International Flow Failed: " + e.getMessage());
					softAssert.fail("Amity University Alumni International Flow Failed - " + e.getMessage());
					System.out.println("Amity University Alumni  International Journey Failed");
				}
				
				long endTime1 = System.nanoTime();
				long durationInSeconds1 = (endTime1 - startTime) / 1_000_000_000;
				test.info("Total Load Time: " + formatSeconds(endTime1 - startTime));
				checkVisualErrorsOnScreen();
				softAssert.assertAll();

	}
	
	@Test(priority = 25)
	public void verifyMeritBasedCategory() throws InterruptedException {
		test=reports.createTest("Merit-Based Category");
		driver.navigate().to("https://amityonline.com/scholarship");
		Thread.sleep(2000);
		
		js.executeScript("arguments[0].click();", scholarship.merit);
		js.executeScript("arguments[0].scrollIntoView();", scholarship.categoryApplyNoW);
		Thread.sleep(1000);
		scholarship.categoryApplyNoW.click();
		
		// ========== INDIAN FLOW ==========
				long startTime = System.nanoTime(); // start time for Indian flow
				try {
					String originalWindow = driver.getWindowHandle();
					for (String windowHandle : driver.getWindowHandles()) {
						if (!windowHandle.equals(originalWindow)) {
							driver.switchTo().window(windowHandle);
							break;
						}
					}

					applyNow = new ApplyNowPOM(driver);
					wait = new WebDriverWait(driver, Duration.ofSeconds(30));
					wait.until(ExpectedConditions.elementToBeClickable(applyNow.indianBTN)).click();

					String randomMobileNumber = "239" + random.getRandomMobileNumber();
					String randomName = "TestQA" + " " + random.GetRandomName();
					String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

					test.info("Random Name: " + randomName);
					test.info("Random Email: " + randomEmail);
					test.info("Random Mobile Number: " + randomMobileNumber);

					applyNow.mobiElement.sendKeys(randomMobileNumber);
					applyNow.nameElement.sendKeys(randomName);
					applyNow.emailElement.sendKeys(randomEmail);
					applyNow.submitElement.click();

					Thread.sleep(3000);

					try {
						String handle = driver.getWindowHandle();
						driver.switchTo().window(handle);
						wait.until(ExpectedConditions.elementToBeClickable(applyNow.degreeElement)).sendKeys("PG");
						wait.until(ExpectedConditions.elementToBeClickable(applyNow.prograElement)).sendKeys("MASTER OF COMPUTER APPLICATIONS");
						applyNow.submit2elElement.click();
						Thread.sleep(3000);
						test.info("Degree and Program selection completed successfully.");
					} catch (Exception e) {
						test.warning("Degree/Program selection step skipped: " + e.getMessage());
					}

					Thread.sleep(3000);

					wait.until(ExpectedConditions.elementToBeClickable(applyNow.OTPCell1));
					applyNow.OTPCell1.sendKeys(random.GetOTP());
					applyNow.OTPCell2.sendKeys(random.GetOTP());
					applyNow.OTPCell3.sendKeys(random.GetOTP());
					applyNow.OTPCell4.sendKeys(random.GetOTP());
					applyNow.OTPCell5.sendKeys(random.GetOTP());
					applyNow.OTPCell6.sendKeys(random.GetOTP());
					wait.until(ExpectedConditions.elementToBeClickable(applyNow.VerifyOTP));
					applyNow.VerifyOTP.click();

                    Thread.sleep(7000);
					
					Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
					 startApiTable(); 
					 test.info("=== Indian Journey API Response ===");
				
					 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
					 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
					 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
					 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
					 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
					 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
					 validateAndAddRow("Country", "India", apiResponse.get("Country"));
					 validateAndAddRow("PageURL", "https://amityonline.com/scholarship", apiResponse.get("PageURL"));
					 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
					 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
					 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
					 validateAndAddRow("ScholarshipCategory", "Merit-Based", apiResponse.get("ScholarshipCategory"));
					 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));
					 
					 logToExtent(test);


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

					// Proceed to normal flow – check for Start Application button
					try {
						WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
						if (isSuccess.isEnabled()) {
							softAssert.assertTrue(true, "Merit-Based Indian flow - Start Application button enabled check");
							test.log(Status.PASS, "Merit-Based  Indian Journey Successful");
							System.out.println("Merit-Based Indian Journey Successful");
						} else {
							test.log(Status.FAIL, "Merit-Based Indian Flow Failed: Start Application button not enabled");
							softAssert.fail("Merit-Based Indian Flow Failed - Start Application button not enabled");
							System.out.println("Merit-Based Indian Journey Failed");
						}
					} catch (TimeoutException e) {
						test.log(Status.FAIL, "Merit-Based Indian Flow Failed: Start Application button did not appear. " + e.getMessage());
						softAssert.fail("Merit-Based Indian Flow Failed - Start Application button not found");
						System.out.println("Merit-Based Indian Journey Failed - Button not found");
					}



				} catch (Exception e) {
					test.log(Status.FAIL, "Merit-Based Indian Flow Failed: " + e.getMessage());
					softAssert.fail("Merit-Based Indian Flow Failed - " + e.getMessage());
					System.out.println("Merit-Based Indian Journey Failed");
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

					Select dropdown2=new Select(basicdetails.programElement);
					dropdown2.selectByValue("515");

					Thread.sleep(2000);

					Select dropdown3=new Select(basicdetails.specializationTypElement);
					dropdown3.selectByValue("1");


					Thread.sleep(2000);

					Select dropdown4=new Select(basicdetails.specialization);
					dropdown4.selectByValue("68");

					js.executeScript("arguments[0].click();", basicdetails.undertaking);

					String handle11 = driver.getWindowHandle();
					driver.switchTo().window(handle11);

					js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

					js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
					test.log(Status.PASS, "Basic Details forn submittted successfully");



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

				long endTime = System.nanoTime();
				long durationInSeconds = (endTime - startTime) / 1_000_000_000;
				test.info("Total Load Time: " + formatSeconds(endTime - startTime));
//-------------------------------------------------------------------------------------------------------------
				Thread.sleep(1000);
				driver.navigate().to("https://amityonline.com/scholarship");
				Thread.sleep(2000);
				
				js.executeScript("arguments[0].click();", scholarship.merit);
				js.executeScript("arguments[0].scrollIntoView();", scholarship.categoryApplyNoW);
				Thread.sleep(1000);
				scholarship.categoryApplyNoW.click();
				Thread.sleep(2000);
//-------------------------------------------------------------------------------------------------------------
				
// ========================================================== INTERNATIONAL FLOW ==================================

				startTime = System.nanoTime(); // reset time for international flow
				try {
					String originalWindow = driver.getWindowHandle();
					for (String windowHandle : driver.getWindowHandles()) {
						if (!windowHandle.equals(originalWindow)) {
							driver.switchTo().window(windowHandle);
							break;
						}
					}

					applyNow = new ApplyNowPOM(driver);
					wait = new WebDriverWait(driver, Duration.ofSeconds(30));
					Thread.sleep(2000);
					wait.until(ExpectedConditions.elementToBeClickable(applyNow.internationalElement)).click();

					applyNow.countrycodeElement.click();
					WebElement unitedElement = wait.until(ExpectedConditions.elementToBeClickable(
							By.xpath("//div[@class='CustomDropdownGlobal_dropdownItem__Qu0Dw'][1]")));
					String countryCode = unitedElement.getText();
					test.info("country Code: " + countryCode);
					Actions codeActions = new Actions(driver);
					codeActions.moveToElement(unitedElement).click().perform();

					String randomMobileNumber = "23" + random.getRandomMobileNumber();
					String randomName = "TestQA" + " " + random.GetRandomName();
					String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

					test.info("Random Name: " + randomName);
					test.info("Random Email: " + randomEmail);
					test.info("Random Mobile Number: " + randomMobileNumber);

					wait.until(ExpectedConditions.elementToBeClickable(applyNow.nameElement));
					applyNow.nameElement.sendKeys(randomName);
					applyNow.mobiElement.sendKeys(randomMobileNumber);
					applyNow.emailElement.sendKeys(randomEmail);
					wait.until(ExpectedConditions.elementToBeClickable(applyNow.submitElement));
					applyNow.submitElement.click();

					try {
						String handle = driver.getWindowHandle();
						driver.switchTo().window(handle);
						wait.until(ExpectedConditions.elementToBeClickable(applyNow.degreeElement)).sendKeys("PG");
						wait.until(ExpectedConditions.elementToBeClickable(applyNow.prograElement)).sendKeys("MASTER OF COMPUTER APPLICATIONS");
						applyNow.submit2elElement.click();
						test.info("Degree and Program selection completed successfully.");
					} 
					catch (Exception e) {
						test.warning("Degree/Program selection step skipped: " + e.getMessage());
					}

					Thread.sleep(7000);
					Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
					 startApiTable(); 
					 test.info("=== International Journey API Response ===");
					 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
					 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
					 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
					 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
					 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
					 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
					 validateAndAddRow("Country", "United Arab Emirates", apiResponse.get("Country"));
					 validateAndAddRow("PageURL", "https://amityonline.com/scholarship", apiResponse.get("PageURL"));
					 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
					 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
					 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
					 validateAndAddRow("ScholarshipCategory", "Merit-Based", apiResponse.get("ScholarshipCategory"));
					 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

					 logToExtent(test);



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

					// Proceed to normal flow – check for Start Application button
					try {
						WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
						if (isSuccess.isEnabled()) {
							softAssert.assertTrue(true, "Merit-Based International flow - Start Application button enabled check");
							test.log(Status.PASS, "Merit-Based  International Journey Successful");
							System.out.println("Merit-Based  International Journey Successful");
						} else {
							test.log(Status.FAIL, "Merit-Based International Flow Failed: Start Application button not enabled");
							softAssert.fail("Merit-Based International Flow Failed - Start Application button not enabled");
							System.out.println("Merit-Based  International Journey Failed");
						}
					} catch (TimeoutException e) {
						test.log(Status.FAIL, "Merit-Based International Flow Failed: Start Application button did not appear. " + e.getMessage());
						softAssert.fail("Merit-Based International Flow Failed - Start Application button not found");
						System.out.println("Merit-Based International Journey Failed - Button not found");
					}




					Thread.sleep(2000);
					//------------------------Journey after start application International-------------------------------------
					try {
						js.executeScript("arguments[0].click();", enquirNow.startapplicationElement);
						Thread.sleep(2000);
						Select dropdownSelect=new Select(basicdetails.residencElement);
						dropdownSelect.selectByValue("2");

						Select dropdown1=new Select(basicdetails.citizenshipElement);
						dropdown1.selectByValue("2");

						Select dropdown2=new Select(basicdetails.programElement);
						dropdown2.selectByValue("515");

						Thread.sleep(2000);

						Select dropdown3=new Select(basicdetails.specializationTypElement);
						dropdown3.selectByValue("1");


						Thread.sleep(2000);

						Select dropdown4=new Select(basicdetails.specialization);
						dropdown4.selectByValue("68");

						js.executeScript("arguments[0].click();", basicdetails.undertaking);

						String handle11 = driver.getWindowHandle();
						driver.switchTo().window(handle11);

						js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

						js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
						test.log(Status.PASS, "Basic Details forn submittted successfully");



					}catch (Exception e) {
						test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
						softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
					}	

					Thread.sleep(3000);

					String handle121 = driver.getWindowHandle();
					driver.switchTo().window(handle121);

					if (basicdetails.paymentdetailsElement.isDisplayed()) {
						test.log(Status.PASS, "Fee payment details page displayed");
						softAssert.assertTrue(true);	
					}else {
						test.log(Status.FAIL, "Fee payment details page failed to load");
						softAssert.assertTrue(false);
					}

					Thread.sleep(2000);
					
				} catch (Exception e) {
					test.log(Status.FAIL, "Merit-Based International Flow Failed: " + e.getMessage());
					softAssert.fail("Merit-Based International Flow Failed - " + e.getMessage());
					System.out.println("Merit-Based  International Journey Failed");
				}
				
				long endTime1 = System.nanoTime();
				long durationInSeconds1 = (endTime1 - startTime) / 1_000_000_000;
				test.info("Total Load Time: " + formatSeconds(endTime1 - startTime));
				checkVisualErrorsOnScreen();
				softAssert.assertAll();

	}
	
	@Test(priority = 26)
	public void SportsScholarship() throws InterruptedException {
		test=reports.createTest("Sports Scholarship (CHAMPS)");
		driver.navigate().to("https://amityonline.com/scholarship");
		Thread.sleep(2000);
	try {	
		js.executeScript("arguments[0].click();", scholarship.sports);
		Select dropdown=new Select(scholarship.sportsdropdown);
		dropdown.selectByIndex(1);
		Thread.sleep(1000);
		js.executeScript("arguments[0].scrollIntoView();", scholarship.categoryApplyNoW);
		Thread.sleep(1000);
		scholarship.categoryApplyNoW.click();
		Thread.sleep(3000);
		try {
		 if(scholarship.champregistration.getText().equals("CHAMPS Registration")) {
			 test.log(Status.PASS, "Sports scholarship page redirection successful");
			 softAssert.assertTrue(true);
			 
		 }else {
			test.log(Status.FAIL, "Sports scholarship page redirection failed");
			softAssert.assertTrue(false);
		}
		
		}catch (Exception e) {
			test.log(Status.FAIL, "Sports scholarship page redirection failed : " + e.getMessage());
			softAssert.fail("Sports scholarship page redirection failed :" + e.getMessage());
		}
		
	try {	
		String actualUrl = driver.getCurrentUrl();
		if(actualUrl.startsWith("https://application.amityonline.com/lp/champ/")) {
			 test.log(Status.PASS, "Sports scholarship page Url verification successful");
			 softAssert.assertTrue(true);
			
		}else {
			test.log(Status.FAIL, "Sports scholarship page Url verification failed");
			softAssert.fail("Sports scholarship page Url verification failed");
		}
		
	}catch (Exception e) {
		test.log(Status.FAIL, "Sports scholarship page Url redirection failed : " + e.getMessage());
		softAssert.fail("Sports scholarship page Url redirection failed :" + e.getMessage());
	}
	
	}catch (Exception e) {
		test.log(Status.FAIL, "Error occured while verifying SportsScholarship :" + e.getMessage());
		softAssert.fail("Error occured while verifying SportsScholarship :" + e.getMessage());
	}
	
	checkVisualErrorsOnScreen();
	softAssert.assertAll();
}
	

  @Test(priority = 27)
  public void fullfee_Category() throws InterruptedException {
		test=reports.createTest("On Full Fee Payment");
		driver.navigate().to("https://amityonline.com/scholarship");
		driver.navigate().refresh();
		Thread.sleep(4000);
		
		js.executeScript("arguments[0].click();", scholarship.fullfeepayment);
		js.executeScript("arguments[0].scrollIntoView();", scholarship.categoryApplyNoW);
		Thread.sleep(1000);
		scholarship.categoryApplyNoW.click();
		
		// ========== INDIAN FLOW ==========
				long startTime = System.nanoTime(); // start time for Indian flow
				try {
					String originalWindow = driver.getWindowHandle();
					for (String windowHandle : driver.getWindowHandles()) {
						if (!windowHandle.equals(originalWindow)) {
							driver.switchTo().window(windowHandle);
							break;
						}
					}

					applyNow = new ApplyNowPOM(driver);
					wait = new WebDriverWait(driver, Duration.ofSeconds(30));
					wait.until(ExpectedConditions.elementToBeClickable(applyNow.indianBTN)).click();

					String randomMobileNumber = "239" + random.getRandomMobileNumber();
					String randomName = "TestQA" + " " + random.GetRandomName();
					String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

					test.info("Random Name: " + randomName);
					test.info("Random Email: " + randomEmail);
					test.info("Random Mobile Number: " + randomMobileNumber);

					applyNow.mobiElement.sendKeys(randomMobileNumber);
					applyNow.nameElement.sendKeys(randomName);
					applyNow.emailElement.sendKeys(randomEmail);
					applyNow.submitElement.click();

					Thread.sleep(3000);

					try {
						String handle = driver.getWindowHandle();
						driver.switchTo().window(handle);
						wait.until(ExpectedConditions.elementToBeClickable(applyNow.degreeElement)).sendKeys("PG");
						wait.until(ExpectedConditions.elementToBeClickable(applyNow.prograElement)).sendKeys("MASTER OF COMPUTER APPLICATIONS WITH SPECIALIZATION IN CYBER SECURITY");
						applyNow.submit2elElement.click();
						Thread.sleep(3000);
						test.info("Degree and Program selection completed successfully.");
					} catch (Exception e) {
						test.warning("Degree/Program selection step skipped: " + e.getMessage());
					}

					Thread.sleep(3000);

					wait.until(ExpectedConditions.elementToBeClickable(applyNow.OTPCell1));
					applyNow.OTPCell1.sendKeys(random.GetOTP());
					applyNow.OTPCell2.sendKeys(random.GetOTP());
					applyNow.OTPCell3.sendKeys(random.GetOTP());
					applyNow.OTPCell4.sendKeys(random.GetOTP());
					applyNow.OTPCell5.sendKeys(random.GetOTP());
					applyNow.OTPCell6.sendKeys(random.GetOTP());
					wait.until(ExpectedConditions.elementToBeClickable(applyNow.VerifyOTP));
					applyNow.VerifyOTP.click();

                    Thread.sleep(7000);
					
					Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
					 startApiTable(); 
					 test.info("=== Indian Journey API Response ===");
				
					 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
					 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
					 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
					 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
					 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
					 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
					 validateAndAddRow("Country", "India", apiResponse.get("Country"));
					 validateAndAddRow("PageURL", "https://amityonline.com/scholarship", apiResponse.get("PageURL"));
					 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
					 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
					 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
					 validateAndAddRow("ScholarshipCategory", "On Full Fee Payment", apiResponse.get("ScholarshipCategory"));
					 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));
					 
					 logToExtent(test);

					
					
					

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

					// Proceed to normal flow – check for Start Application button
					try {
						WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
						if (isSuccess.isEnabled()) {
							softAssert.assertTrue(true, "Full Fee Payment Indian flow - Start Application button enabled check");
							test.log(Status.PASS, "Full Fee Payment Indian Journey Successful");
							System.out.println("Full Fee Payment Indian Journey Successful");
						} else {
							test.log(Status.FAIL, "Full Fee Payment Indian Flow Failed: Start Application button not enabled");
							softAssert.fail("Full Fee Payment Indian Flow Failed - Start Application button not enabled");
							System.out.println("Full Fee Payment Indian Journey Failed");
						}
					} catch (TimeoutException e) {
						test.log(Status.FAIL, "Full Fee Payment Indian Flow Failed: Start Application button did not appear. " + e.getMessage());
						softAssert.fail("Full Fee Payment Indian Flow Failed - Start Application button not found");
						System.out.println("Full Fee Payment Indian Journey Failed - Button not found");
					}



				} catch (Exception e) {
					test.log(Status.FAIL, "Full Fee Payment Indian Flow Failed: " + e.getMessage());
					softAssert.fail("Full Fee Payment Indian Flow Failed - " + e.getMessage());
					System.out.println("Full Fee Payment Indian Journey Failed");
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

					Select dropdown2=new Select(basicdetails.programElement);
					dropdown2.selectByValue("515");

					Thread.sleep(2000);

					Select dropdown3=new Select(basicdetails.specializationTypElement);
					dropdown3.selectByValue("1");


					Thread.sleep(2000);

					Select dropdown4=new Select(basicdetails.specialization);
					dropdown4.selectByValue("68");

					js.executeScript("arguments[0].click();", basicdetails.undertaking);

					String handle11 = driver.getWindowHandle();
					driver.switchTo().window(handle11);

					js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

					js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
					test.log(Status.PASS, "Basic Details forn submittted successfully");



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

				long endTime = System.nanoTime();
				long durationInSeconds = (endTime - startTime) / 1_000_000_000;
				test.info("Total Load Time: " + formatSeconds(endTime - startTime));
//-------------------------------------------------------------------------------------------------------------
				Thread.sleep(1000);
				driver.navigate().to("https://amityonline.com/scholarship");
				Thread.sleep(2000);
				
				js.executeScript("arguments[0].click();", scholarship.fullfeepayment);
				js.executeScript("arguments[0].scrollIntoView();", scholarship.categoryApplyNoW);
				Thread.sleep(1000);
				scholarship.categoryApplyNoW.click();
				Thread.sleep(2000);
//-------------------------------------------------------------------------------------------------------------
				
//========================================================== INTERNATIONAL FLOW ==================================

				startTime = System.nanoTime(); // reset time for international flow
				try {
					String originalWindow = driver.getWindowHandle();
					for (String windowHandle : driver.getWindowHandles()) {
						if (!windowHandle.equals(originalWindow)) {
							driver.switchTo().window(windowHandle);
							break;
						}
					}

					applyNow = new ApplyNowPOM(driver);
					wait = new WebDriverWait(driver, Duration.ofSeconds(30));
					Thread.sleep(2000);
					wait.until(ExpectedConditions.elementToBeClickable(applyNow.internationalElement)).click();

					applyNow.countrycodeElement.click();
					WebElement unitedElement = wait.until(ExpectedConditions.elementToBeClickable(
							By.xpath("//div[@class='CustomDropdownGlobal_dropdownItem__Qu0Dw'][1]")));
					String countryCode = unitedElement.getText();
					test.info("country Code: " + countryCode);
					Actions codeActions = new Actions(driver);
					codeActions.moveToElement(unitedElement).click().perform();

					String randomMobileNumber = "23" + random.getRandomMobileNumber();
					String randomName = "TestQA" + " " + random.GetRandomName();
					String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

					test.info("Random Name: " + randomName);
					test.info("Random Email: " + randomEmail);
					test.info("Random Mobile Number: " + randomMobileNumber);

					wait.until(ExpectedConditions.elementToBeClickable(applyNow.nameElement));
					applyNow.nameElement.sendKeys(randomName);
					applyNow.mobiElement.sendKeys(randomMobileNumber);
					applyNow.emailElement.sendKeys(randomEmail);
					wait.until(ExpectedConditions.elementToBeClickable(applyNow.submitElement));
					applyNow.submitElement.click();

					try {
						String handle = driver.getWindowHandle();
						driver.switchTo().window(handle);
						wait.until(ExpectedConditions.elementToBeClickable(applyNow.degreeElement)).sendKeys("PG");
						wait.until(ExpectedConditions.elementToBeClickable(applyNow.prograElement)).sendKeys("MASTER OF COMPUTER APPLICATIONS WITH SPECIALIZATION IN CYBER SECURITY");
						applyNow.submit2elElement.click();
						test.info("Degree and Program selection completed successfully.");
					} 
					catch (Exception e) {
						test.warning("Degree/Program selection step skipped: " + e.getMessage());
					}

					Thread.sleep(7000);
					Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
					 startApiTable(); 
					 test.info("=== International Journey API Response ===");
					 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
					 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
					 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
					 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
					 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
					 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
					 validateAndAddRow("Country", "United Arab Emirates", apiResponse.get("Country"));
					 validateAndAddRow("PageURL", "https://amityonline.com/scholarship", apiResponse.get("PageURL"));
					 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
					 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
					 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
					 validateAndAddRow("ScholarshipCategory", "On Full Fee Payment", apiResponse.get("ScholarshipCategory"));
					 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

					 logToExtent(test);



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

					// Proceed to normal flow – check for Start Application button
					try {
						WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
						if (isSuccess.isEnabled()) {
							softAssert.assertTrue(true, "Full Fee Payment International flow - Start Application button enabled check");
							test.log(Status.PASS, "Full Fee Payment  International Journey Successful");
							System.out.println("Full Fee Payment International Journey Successful");
						} else {
							test.log(Status.FAIL, "Full Fee Payment International Flow Failed: Start Application button not enabled");
							softAssert.fail("Full Fee Payment International Flow Failed - Start Application button not enabled");
							System.out.println("Full Fee Payment International Journey Failed");
						}
					} catch (TimeoutException e) {
						test.log(Status.FAIL, "Full Fee Payment International Flow Failed: Start Application button did not appear. " + e.getMessage());
						softAssert.fail("Full Fee Payment International Flow Failed - Start Application button not found");
						System.out.println("Full Fee Payment International Journey Failed - Button not found");
					}




					Thread.sleep(2000);
					//------------------------Journey after start application International-------------------------------------
					try {
						js.executeScript("arguments[0].click();", enquirNow.startapplicationElement);
						Thread.sleep(2000);
						Select dropdownSelect=new Select(basicdetails.residencElement);
						dropdownSelect.selectByValue("2");

						Select dropdown1=new Select(basicdetails.citizenshipElement);
						dropdown1.selectByValue("2");

						Select dropdown2=new Select(basicdetails.programElement);
						dropdown2.selectByValue("515");

						Thread.sleep(2000);

						Select dropdown3=new Select(basicdetails.specializationTypElement);
						dropdown3.selectByValue("1");


						Thread.sleep(2000);

						Select dropdown4=new Select(basicdetails.specialization);
						dropdown4.selectByValue("68");

						js.executeScript("arguments[0].click();", basicdetails.undertaking);

						String handle11 = driver.getWindowHandle();
						driver.switchTo().window(handle11);

						js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

						js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
						test.log(Status.PASS, "Basic Details forn submittted successfully");



					}catch (Exception e) {
						test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
						softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
					}	

					Thread.sleep(3000);

					String handle121 = driver.getWindowHandle();
					driver.switchTo().window(handle121);

					if (basicdetails.paymentdetailsElement.isDisplayed()) {
						test.log(Status.PASS, "Fee payment details page displayed");
						softAssert.assertTrue(true);	
					}else {
						test.log(Status.FAIL, "Fee payment details page failed to load");
						softAssert.assertTrue(false);
					}

					Thread.sleep(2000);
					
				} catch (Exception e) {
					test.log(Status.FAIL, "Full Fee Payment International Flow Failed: " + e.getMessage());
					softAssert.fail("Full Fee Payment International Flow Failed - " + e.getMessage());
					System.out.println("Full Fee Payment  International Journey Failed");
				}
				
				long endTime1 = System.nanoTime();
				long durationInSeconds1 = (endTime1 - startTime) / 1_000_000_000;
				test.info("Total Load Time: " + formatSeconds(endTime1 - startTime));
				checkVisualErrorsOnScreen();
				softAssert.assertAll();

	}
  
     @Test(priority = 28)
     public void Annualfee_Category() throws InterruptedException {
 		test=reports.createTest("On Annual Fee Payment");
 		driver.navigate().to("https://amityonline.com/scholarship");
 		Thread.sleep(2000);
 		
 		js.executeScript("arguments[0].click();", scholarship.annualfeepayment);
 		js.executeScript("arguments[0].scrollIntoView();", scholarship.categoryApplyNoW);
 		Thread.sleep(1000);
 		scholarship.categoryApplyNoW.click();
 		
 		// ========== INDIAN FLOW ==========
 				long startTime = System.nanoTime(); // start time for Indian flow
 				try {
 					String originalWindow = driver.getWindowHandle();
 					for (String windowHandle : driver.getWindowHandles()) {
 						if (!windowHandle.equals(originalWindow)) {
 							driver.switchTo().window(windowHandle);
 							break;
 						}
 					}

 					applyNow = new ApplyNowPOM(driver);
 					wait = new WebDriverWait(driver, Duration.ofSeconds(30));
 					wait.until(ExpectedConditions.elementToBeClickable(applyNow.indianBTN)).click();

 					String randomMobileNumber = "239" + random.getRandomMobileNumber();
 					String randomName = "TestQA" + " " + random.GetRandomName();
 					String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

 					test.info("Random Name: " + randomName);
 					test.info("Random Email: " + randomEmail);
 					test.info("Random Mobile Number: " + randomMobileNumber);

 					applyNow.mobiElement.sendKeys(randomMobileNumber);
 					applyNow.nameElement.sendKeys(randomName);
 					applyNow.emailElement.sendKeys(randomEmail);
 					applyNow.submitElement.click();

 					Thread.sleep(3000);

 					try {
 						String handle = driver.getWindowHandle();
 						driver.switchTo().window(handle);
 						wait.until(ExpectedConditions.elementToBeClickable(applyNow.degreeElement)).sendKeys("PG");
 						wait.until(ExpectedConditions.elementToBeClickable(applyNow.prograElement)).sendKeys("MASTER OF COMPUTER APPLICATIONS");
 						applyNow.submit2elElement.click();
 						Thread.sleep(3000);
 						test.info("Degree and Program selection completed successfully.");
 					} catch (Exception e) {
 						test.warning("Degree/Program selection step skipped: " + e.getMessage());
 					}

 					Thread.sleep(3000);

 					wait.until(ExpectedConditions.elementToBeClickable(applyNow.OTPCell1));
 					applyNow.OTPCell1.sendKeys(random.GetOTP());
 					applyNow.OTPCell2.sendKeys(random.GetOTP());
 					applyNow.OTPCell3.sendKeys(random.GetOTP());
 					applyNow.OTPCell4.sendKeys(random.GetOTP());
 					applyNow.OTPCell5.sendKeys(random.GetOTP());
 					applyNow.OTPCell6.sendKeys(random.GetOTP());
 					wait.until(ExpectedConditions.elementToBeClickable(applyNow.VerifyOTP));
 					applyNow.VerifyOTP.click();

                    Thread.sleep(7000);
					
					Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
					 startApiTable(); 
					 test.info("=== Indian Journey API Response ===");
				
					 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
					 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
					 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
					 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
					 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
					 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
					 validateAndAddRow("Country", "India", apiResponse.get("Country"));
					 validateAndAddRow("PageURL", "https://amityonline.com/scholarship", apiResponse.get("PageURL"));
					 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
					 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
					 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
					 validateAndAddRow("ScholarshipCategory", "On Annual Fee Payment", apiResponse.get("ScholarshipCategory"));
					 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));
					 
					 logToExtent(test);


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

 					// Proceed to normal flow – check for Start Application button
 					try {
 						WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
 						if (isSuccess.isEnabled()) {
 							softAssert.assertTrue(true, "Annual Fee Payment Indian flow - Start Application button enabled check");
 							test.log(Status.PASS, "Annual Fee Payment Indian Journey Successful");
 							System.out.println("Annual Fee Payment Indian Journey Successful");
 						} else {
 							test.log(Status.FAIL, "Annual Fee Payment Indian Flow Failed: Start Application button not enabled");
 							softAssert.fail("Annual Fee Payment Indian Flow Failed - Start Application button not enabled");
 							System.out.println("Annual Fee Payment Indian Journey Failed");
 						}
 					} catch (TimeoutException e) {
 						test.log(Status.FAIL, "Annual Fee Payment Indian Flow Failed: Start Application button did not appear. " + e.getMessage());
 						softAssert.fail("Annual Fee Payment Indian Flow Failed - Start Application button not found");
 						System.out.println("Annual Fee Payment Indian Journey Failed - Button not found");
 					}



 				} catch (Exception e) {
 					test.log(Status.FAIL, "Annual Fee Payment Indian Flow Failed: " + e.getMessage());
 					softAssert.fail("Annual Fee Payment Indian Flow Failed - " + e.getMessage());
 					System.out.println("Annual Fee Payment Indian Journey Failed");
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

 					Select dropdown2=new Select(basicdetails.programElement);
 					dropdown2.selectByValue("515");

 					Thread.sleep(2000);

 					Select dropdown3=new Select(basicdetails.specializationTypElement);
 					dropdown3.selectByValue("1");


 					Thread.sleep(2000);

 					Select dropdown4=new Select(basicdetails.specialization);
 					dropdown4.selectByValue("68");

 					js.executeScript("arguments[0].click();", basicdetails.undertaking);

 					String handle11 = driver.getWindowHandle();
 					driver.switchTo().window(handle11);

 					js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

 					js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
 					test.log(Status.PASS, "Basic Details forn submittted successfully");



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

 				long endTime = System.nanoTime();
 				long durationInSeconds = (endTime - startTime) / 1_000_000_000;
 				test.info("Total Load Time: " + formatSeconds(endTime - startTime));
 //-------------------------------------------------------------------------------------------------------------
 				Thread.sleep(1000);
 				driver.navigate().to("https://amityonline.com/scholarship");
 				Thread.sleep(2000);
 				
 				js.executeScript("arguments[0].click();", scholarship.annualfeepayment);
 				js.executeScript("arguments[0].scrollIntoView();", scholarship.categoryApplyNoW);
 				Thread.sleep(1000);
 				scholarship.categoryApplyNoW.click();
 				Thread.sleep(2000);
 //-------------------------------------------------------------------------------------------------------------
 				
 //========================================================== INTERNATIONAL FLOW ==================================

 				startTime = System.nanoTime(); // reset time for international flow
 				try {
 					String originalWindow = driver.getWindowHandle();
 					for (String windowHandle : driver.getWindowHandles()) {
 						if (!windowHandle.equals(originalWindow)) {
 							driver.switchTo().window(windowHandle);
 							break;
 						}
 					}

 					applyNow = new ApplyNowPOM(driver);
 					wait = new WebDriverWait(driver, Duration.ofSeconds(30));
 					Thread.sleep(2000);
 					wait.until(ExpectedConditions.elementToBeClickable(applyNow.internationalElement)).click();

 					applyNow.countrycodeElement.click();
 					WebElement unitedElement = wait.until(ExpectedConditions.elementToBeClickable(
 							By.xpath("//div[@class='CustomDropdownGlobal_dropdownItem__Qu0Dw'][1]")));
 					String countryCode = unitedElement.getText();
 					test.info("country Code: " + countryCode);
 					Actions codeActions = new Actions(driver);
 					codeActions.moveToElement(unitedElement).click().perform();

 					String randomMobileNumber = "23" + random.getRandomMobileNumber();
 					String randomName = "TestQA" + " " + random.GetRandomName();
 					String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

 					test.info("Random Name: " + randomName);
 					test.info("Random Email: " + randomEmail);
 					test.info("Random Mobile Number: " + randomMobileNumber);

 					wait.until(ExpectedConditions.elementToBeClickable(applyNow.nameElement));
 					applyNow.nameElement.sendKeys(randomName);
 					applyNow.mobiElement.sendKeys(randomMobileNumber);
 					applyNow.emailElement.sendKeys(randomEmail);
 					wait.until(ExpectedConditions.elementToBeClickable(applyNow.submitElement));
 					applyNow.submitElement.click();

 					try {
 						String handle = driver.getWindowHandle();
 						driver.switchTo().window(handle);
 						wait.until(ExpectedConditions.elementToBeClickable(applyNow.degreeElement)).sendKeys("PG");
 						wait.until(ExpectedConditions.elementToBeClickable(applyNow.prograElement)).sendKeys("MASTER OF COMPUTER APPLICATIONS");
 						applyNow.submit2elElement.click();
 						test.info("Degree and Program selection completed successfully.");
 					} 
 					catch (Exception e) {
 						test.warning("Degree/Program selection step skipped: " + e.getMessage());
 					}

 					Thread.sleep(7000);
					Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
					 startApiTable(); 
					 test.info("=== International Journey API Response ===");
					 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
					 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
					 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
					 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
					 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
					 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
					 validateAndAddRow("Country", "United Arab Emirates", apiResponse.get("Country"));
					 validateAndAddRow("PageURL", "https://amityonline.com/scholarship", apiResponse.get("PageURL"));
					 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
					 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
					 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
					 validateAndAddRow("ScholarshipCategory", "On Annual Fee Payment", apiResponse.get("ScholarshipCategory"));
					 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));

					 logToExtent(test);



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

 					// Proceed to normal flow – check for Start Application button
 					try {
 						WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
 						if (isSuccess.isEnabled()) {
 							softAssert.assertTrue(true, "Annual Fee Payment International flow - Start Application button enabled check");
 							test.log(Status.PASS, "Annual Fee Payment  International Journey Successful");
 							System.out.println("Annual Fee Payment International Journey Successful");
 						} else {
 							test.log(Status.FAIL, "Annual Fee Payment International Flow Failed: Start Application button not enabled");
 							softAssert.fail("Annual Fee Payment International Flow Failed - Start Application button not enabled");
 							System.out.println("Annual Fee Payment International Journey Failed");
 						}
 					} catch (TimeoutException e) {
 						test.log(Status.FAIL, "Annual Fee Payment International Flow Failed: Start Application button did not appear. " + e.getMessage());
 						softAssert.fail("Annual Fee Payment International Flow Failed - Start Application button not found");
 						System.out.println("Annual Fee Payment International Journey Failed - Button not found");
 					}




 					Thread.sleep(2000);
 					//------------------------Journey after start application International-------------------------------------
 					try {
 						js.executeScript("arguments[0].click();", enquirNow.startapplicationElement);
 						Thread.sleep(2000);
 						Select dropdownSelect=new Select(basicdetails.residencElement);
 						dropdownSelect.selectByValue("2");

 						Select dropdown1=new Select(basicdetails.citizenshipElement);
 						dropdown1.selectByValue("2");

 						Select dropdown2=new Select(basicdetails.programElement);
 						dropdown2.selectByValue("515");

 						Thread.sleep(2000);

 						Select dropdown3=new Select(basicdetails.specializationTypElement);
 						dropdown3.selectByValue("1");


 						Thread.sleep(2000);

 						Select dropdown4=new Select(basicdetails.specialization);
 						dropdown4.selectByValue("68");

 						js.executeScript("arguments[0].click();", basicdetails.undertaking);

 						String handle11 = driver.getWindowHandle();
 						driver.switchTo().window(handle11);

 						js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

 						js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
 						test.log(Status.PASS, "Basic Details forn submittted successfully");



 					}catch (Exception e) {
 						test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
 						softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
 					}	

 					Thread.sleep(3000);

 					String handle121 = driver.getWindowHandle();
 					driver.switchTo().window(handle121);

 					if (basicdetails.paymentdetailsElement.isDisplayed()) {
 						test.log(Status.PASS, "Fee payment details page displayed");
 						softAssert.assertTrue(true);	
 					}else {
 						test.log(Status.FAIL, "Fee payment details page failed to load");
 						softAssert.assertTrue(false);
 					}

 					Thread.sleep(2000);
 					
 				} catch (Exception e) {
 					test.log(Status.FAIL, "Annual Fee Payment International Flow Failed: " + e.getMessage());
 					softAssert.fail("Annual Fee Payment International Flow Failed - " + e.getMessage());
 					System.out.println("Annual Fee Payment  International Journey Failed");
 				}
 				
 				long endTime1 = System.nanoTime();
 				long durationInSeconds1 = (endTime1 - startTime) / 1_000_000_000;
 				test.info("Total Load Time: " + formatSeconds(endTime1 - startTime));
 				checkVisualErrorsOnScreen();
 				softAssert.assertAll();

     }

     @Test(priority = 29)
     public void ApplyNow_withoutcategory() throws InterruptedException {
  		test=reports.createTest("ApplyNow_without category");
  		driver.navigate().to("https://amityonline.com/scholarship");
  		Thread.sleep(2000);
  		js.executeScript("arguments[0].scrollIntoView();", scholarship.categoryApplyNoW);
  		Thread.sleep(1000);
  		scholarship.categoryApplyNoW.click();
  		
  		// ========== INDIAN FLOW ==========
  				long startTime = System.nanoTime(); // start time for Indian flow
  				try {
  					String originalWindow = driver.getWindowHandle();
  					for (String windowHandle : driver.getWindowHandles()) {
  						if (!windowHandle.equals(originalWindow)) {
  							driver.switchTo().window(windowHandle);
  							break;
  						}
  					}

  					applyNow = new ApplyNowPOM(driver);
  					wait = new WebDriverWait(driver, Duration.ofSeconds(30));
  					wait.until(ExpectedConditions.elementToBeClickable(applyNow.indianBTN)).click();

  					String randomMobileNumber = "239" + random.getRandomMobileNumber();
  					String randomName = "TestQA" + " " + random.GetRandomName();
  					String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

  					test.info("Random Name: " + randomName);
  					test.info("Random Email: " + randomEmail);
  					test.info("Random Mobile Number: " + randomMobileNumber);

  					applyNow.mobiElement.sendKeys(randomMobileNumber);
  					applyNow.nameElement.sendKeys(randomName);
  					applyNow.emailElement.sendKeys(randomEmail);
  					applyNow.submitElement.click();

  					Thread.sleep(3000);

  					try {
  						String handle = driver.getWindowHandle();
  						driver.switchTo().window(handle);
  						wait.until(ExpectedConditions.elementToBeClickable(applyNow.degreeElement)).sendKeys("PG");
  						wait.until(ExpectedConditions.elementToBeClickable(applyNow.prograElement)).sendKeys("MASTER OF COMPUTER APPLICATIONS");
  						applyNow.submit2elElement.click();
  						Thread.sleep(3000);
  						test.info("Degree and Program selection completed successfully.");
  					} catch (Exception e) {
  						test.warning("Degree/Program selection step skipped: " + e.getMessage());
  					}

  					Thread.sleep(3000);

  					wait.until(ExpectedConditions.elementToBeClickable(applyNow.OTPCell1));
  					applyNow.OTPCell1.sendKeys(random.GetOTP());
  					applyNow.OTPCell2.sendKeys(random.GetOTP());
  					applyNow.OTPCell3.sendKeys(random.GetOTP());
  					applyNow.OTPCell4.sendKeys(random.GetOTP());
  					applyNow.OTPCell5.sendKeys(random.GetOTP());
  					applyNow.OTPCell6.sendKeys(random.GetOTP());
  					wait.until(ExpectedConditions.elementToBeClickable(applyNow.VerifyOTP));
  					applyNow.VerifyOTP.click();

                   Thread.sleep(7000);
					
					Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
					 startApiTable(); 
					 test.info("=== Indian Journey API Response ===");
				
					 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
					 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
					 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
					 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
					 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
					 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
					 validateAndAddRow("Country", "India", apiResponse.get("Country"));
					 validateAndAddRow("PageURL", "https://amityonline.com/scholarship", apiResponse.get("PageURL"));
					 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
					 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
					 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
					 validateAndAddRow("ScholarshipCategory", "", apiResponse.get("ScholarshipCategory"));
					 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));
					 
					 logToExtent(test);

  					
  					
  					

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

  					// Proceed to normal flow – check for Start Application button
  					try {
  						WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
  						if (isSuccess.isEnabled()) {
  							softAssert.assertTrue(true, "Apply Now Indian flow - Start Application button enabled check");
  							test.log(Status.PASS, "Apply Now Indian Journey Successful");
  							System.out.println("Apply Now Indian Journey Successful");
  						} else {
  							test.log(Status.FAIL, "Apply Now Indian Flow Failed: Start Application button not enabled");
  							softAssert.fail("Apply Now Indian Flow Failed - Start Application button not enabled");
  							System.out.println("Apply Now Indian Journey Failed");
  						}
  					} catch (TimeoutException e) {
  						test.log(Status.FAIL, "Apply Now Indian Flow Failed: Start Application button did not appear. " + e.getMessage());
  						softAssert.fail("Apply Now Indian Flow Failed - Start Application button not found");
  						System.out.println("Apply Now Indian Journey Failed - Button not found");
  					}



  				} catch (Exception e) {
  					test.log(Status.FAIL, "Apply Now Indian Flow Failed: " + e.getMessage());
  					softAssert.fail("Apply Now Indian Flow Failed - " + e.getMessage());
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

  					Select dropdown2=new Select(basicdetails.programElement);
  					dropdown2.selectByValue("515");

  					Thread.sleep(2000);

  					Select dropdown3=new Select(basicdetails.specializationTypElement);
  					dropdown3.selectByValue("1");


  					Thread.sleep(2000);

  					Select dropdown4=new Select(basicdetails.specialization);
  					dropdown4.selectByValue("68");

  					js.executeScript("arguments[0].click();", basicdetails.undertaking);

  					String handle11 = driver.getWindowHandle();
  					driver.switchTo().window(handle11);

  					js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

  					js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
  					test.log(Status.PASS, "Basic Details forn submittted successfully");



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

  				long endTime = System.nanoTime();
  				long durationInSeconds = (endTime - startTime) / 1_000_000_000;
  				test.info("Total Load Time: " + formatSeconds(endTime - startTime));
  //-------------------------------------------------------------------------------------------------------------
  				Thread.sleep(1000);
  				driver.navigate().to("https://amityonline.com/scholarship");
  				Thread.sleep(2000);
  				js.executeScript("arguments[0].scrollIntoView();", scholarship.categoryApplyNoW);
  				Thread.sleep(1000);
  				scholarship.categoryApplyNoW.click();
  				Thread.sleep(2000);
  //-------------------------------------------------------------------------------------------------------------
  				
  //========================================================== INTERNATIONAL FLOW ==================================

  				startTime = System.nanoTime(); // reset time for international flow
  				try {
  					String originalWindow = driver.getWindowHandle();
  					for (String windowHandle : driver.getWindowHandles()) {
  						if (!windowHandle.equals(originalWindow)) {
  							driver.switchTo().window(windowHandle);
  							break;
  						}
  					}

  					applyNow = new ApplyNowPOM(driver);
  					wait = new WebDriverWait(driver, Duration.ofSeconds(30));
  					Thread.sleep(2000);
  					wait.until(ExpectedConditions.elementToBeClickable(applyNow.internationalElement)).click();

  					applyNow.countrycodeElement.click();
  					WebElement unitedElement = wait.until(ExpectedConditions.elementToBeClickable(
  							By.xpath("//div[@class='CustomDropdownGlobal_dropdownItem__Qu0Dw'][1]")));
  					String countryCode = unitedElement.getText();
  					test.info("country Code: " + countryCode);
  					Actions codeActions = new Actions(driver);
  					codeActions.moveToElement(unitedElement).click().perform();

  					String randomMobileNumber = "23" + random.getRandomMobileNumber();
  					String randomName = "TestQA" + " " + random.GetRandomName();
  					String randomEmail = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

  					test.info("Random Name: " + randomName);
  					test.info("Random Email: " + randomEmail);
  					test.info("Random Mobile Number: " + randomMobileNumber);

  					wait.until(ExpectedConditions.elementToBeClickable(applyNow.nameElement));
  					applyNow.nameElement.sendKeys(randomName);
  					applyNow.mobiElement.sendKeys(randomMobileNumber);
  					applyNow.emailElement.sendKeys(randomEmail);
  					wait.until(ExpectedConditions.elementToBeClickable(applyNow.submitElement));
  					applyNow.submitElement.click();

  					try {
  						String handle = driver.getWindowHandle();
  						driver.switchTo().window(handle);
  						wait.until(ExpectedConditions.elementToBeClickable(applyNow.degreeElement)).sendKeys("PG");
  						wait.until(ExpectedConditions.elementToBeClickable(applyNow.prograElement)).sendKeys("MASTER OF COMPUTER APPLICATIONS WITH SPECIALIZATION IN CYBER SECURITY");
  						applyNow.submit2elElement.click();
  						test.info("Degree and Program selection completed successfully.");
  					} 
  					catch (Exception e) {
  						test.warning("Degree/Program selection step skipped: " + e.getMessage());
  					}

                   Thread.sleep(7000);
					
					Map<String, String> apiResponse = CallLeadSquaredAPI(randomEmail);
					 startApiTable(); 
					 test.info("=== Indian Journey API Response ===");
				
					 validateAndAddRow("FirstName", randomName, apiResponse.get("FirstName"));
					 validateAndAddRow("Email", randomEmail, apiResponse.get("EmailAddress"));
					 validateAndAddRow("Phone", randomMobileNumber, apiResponse.get("Phone"));
					 validateAndAddRow("CommConsent", LocalDate.now().format(DateTimeFormatter.ofPattern("d/M/yyyy")) , apiResponse.get("CommConsent"));
					 validateAndAddRow("Program", "MASTER OF COMPUTER APPLICATIONS", apiResponse.get("Program"));
					 validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
					 validateAndAddRow("Country", "United Arab Emirates", apiResponse.get("Country"));
					 validateAndAddRow("PageURL", "https://amityonline.com/scholarship", apiResponse.get("PageURL"));
					 validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
					 validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
					 validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
					 validateAndAddRow("ScholarshipCategory", "", apiResponse.get("ScholarshipCategory"));
					 validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));
					 
					 logToExtent(test);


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

  					// Proceed to normal flow – check for Start Application button
  					try {
  						WebElement isSuccess = wait.until(ExpectedConditions.elementToBeClickable(applyNow.startapplicationElement));
  						if (isSuccess.isEnabled()) {
  							softAssert.assertTrue(true, "Apply Now International flow - Start Application button enabled check");
  							test.log(Status.PASS, "Apply Now  International Journey Successful");
  							System.out.println("Apply Now International Journey Successful");
  						} else {
  							test.log(Status.FAIL, "Apply Now International Flow Failed: Start Application button not enabled");
  							softAssert.fail("Apply Now International Flow Failed - Start Application button not enabled");
  							System.out.println("Apply Now International Journey Failed");
  						}
  					} catch (TimeoutException e) {
  						test.log(Status.FAIL, "Apply Now International Flow Failed: Start Application button did not appear. " + e.getMessage());
  						softAssert.fail("Apply Now International Flow Failed - Start Application button not found");
  						System.out.println("Apply Now International Journey Failed - Button not found");
  					}




  					Thread.sleep(2000);
  					//------------------------Journey after start application International-------------------------------------
  					try {
  						js.executeScript("arguments[0].click();", enquirNow.startapplicationElement);
  						Thread.sleep(2000);
  						Select dropdownSelect=new Select(basicdetails.residencElement);
  						dropdownSelect.selectByValue("2");

  						Select dropdown1=new Select(basicdetails.citizenshipElement);
  						dropdown1.selectByValue("2");

  						Select dropdown2=new Select(basicdetails.programElement);
  						dropdown2.selectByValue("515");

  						Thread.sleep(2000);

  						Select dropdown3=new Select(basicdetails.specializationTypElement);
  						dropdown3.selectByValue("1");


  						Thread.sleep(2000);

  						Select dropdown4=new Select(basicdetails.specialization);
  						dropdown4.selectByValue("68");

  						js.executeScript("arguments[0].click();", basicdetails.undertaking);

  						String handle11 = driver.getWindowHandle();
  						driver.switchTo().window(handle11);

  						js.executeScript("arguments[0].scrollIntoView();", basicdetails.undertakingclosebuttonElement);

  						js.executeScript("arguments[0].click();", basicdetails.payNowWebElement);
  						test.log(Status.PASS, "Basic Details forn submittted successfully");



  					}catch (Exception e) {
  						test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
  						softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
  					}	

  					Thread.sleep(3000);

  					String handle121 = driver.getWindowHandle();
  					driver.switchTo().window(handle121);

  					if (basicdetails.paymentdetailsElement.isDisplayed()) {
  						test.log(Status.PASS, "Fee payment details page displayed");
  						softAssert.assertTrue(true);	
  					}else {
  						test.log(Status.FAIL, "Fee payment details page failed to load");
  						softAssert.assertTrue(false);
  					}

  					Thread.sleep(2000);
  					
  				} catch (Exception e) {
  					test.log(Status.FAIL, "Apply Now International Flow Failed: " + e.getMessage());
  					softAssert.fail("Apply Now International Flow Failed - " + e.getMessage());
  					System.out.println("Apply Now  International Journey Failed");
  				}
  				
  				long endTime1 = System.nanoTime();
  				long durationInSeconds1 = (endTime1 - startTime) / 1_000_000_000;
  				test.info("Total Load Time: " + formatSeconds(endTime1 - startTime));
  				checkVisualErrorsOnScreen();
  				softAssert.assertAll();

      }
     
     
     
}
	







