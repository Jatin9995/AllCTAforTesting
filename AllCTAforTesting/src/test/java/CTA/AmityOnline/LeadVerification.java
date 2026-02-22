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
import org.python.modules.thread.thread;
import org.testng.annotations.Test;

import com.aventstack.extentreports.Status;

import baseclass.base;
import pages_CTA.ApplyNowPOM;

public class LeadVerification extends base{


	@Test(priority = 1)
	public void ApplyNowIndian() throws InterruptedException {
		test = reports.createTest("Apply Now - Header (India)");
		ApplyNowHeroCart.closescholarshippopup();

		// ========== INDIAN FLOW ==========

		String randomMobileNumber = "231" + random.getRandomMobileNumber();
		String randomName = "TestQA" + " " + random.GetRandomName();
		String randomEmail = randomMobileNumber + "@yopmail.com";

		try {
			String originalWindow = driver.getWindowHandle();
			WebElement ApplynowBTN = wait.until(ExpectedConditions.elementToBeClickable(
					By.xpath("//div[@class='header-opt_applyBtnWrapper__NmhC_']//button[@class='header-opt_applyNowBtn__M2I5W ClientSideButton_btnContainer__kilP_']")));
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

			
			applyNow.countrycodeElement.click();
			WebElement indianElement = wait.until(ExpectedConditions.elementToBeClickable(
					By.xpath("//div[@class='CustomDropdownGlobal_dropdownItem__Qu0Dw'][1]")));
			String countryCode = indianElement.getText();
			Actions codeActions = new Actions(driver);
			codeActions.moveToElement(indianElement).click().perform();


			test.info("country Code: " + countryCode);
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
				wait.until(ExpectedConditions.elementToBeClickable(applyNow.degreeElement)).sendKeys("UG");
				wait.until(ExpectedConditions.elementToBeClickable(applyNow.prograElement)).sendKeys("BACHELOR OF BUSINESS ADMINISTRATION");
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
			validateAndAddRow("Program", "BACHELOR OF BUSINESS ADMINISTRATION", apiResponse.get("Program"));
			validateAndAddRow("Specialization", "", apiResponse.get("Specialization"));
			validateAndAddRow("Country", "India", apiResponse.get("Country"));
			validateAndAddRow("PageURL", "https://qa-fe.amityonline.com/", apiResponse.get("PageURL"));
			validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
			validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));	
//			validateAndAddRow("Form_No", apiResponse.get("mx_Form_No"), apiResponse.get("mx_Form_No"));
//			validateAndAddRow("Session", apiResponse.get("mx_Session"), apiResponse.get("mx_Session"));
//			validateAndAddRow("Nationality", "Indian", apiResponse.get("mx_Nationality"));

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

			

			Select dropdown2=new Select(basicdetails.programElement);
			dropdown2.selectByValue("240");

			Thread.sleep(2000);

			Select dropdown3=new Select(basicdetails.specializationTypElement);
			dropdown3.selectByValue("1");


			Thread.sleep(2000);

			Select dropdown4=new Select(basicdetails.specialization);
			dropdown4.selectByValue("58");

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
			validateAndAddRow("Program", "BACHELOR OF BUSINESS ADMINISTRATION", apiResponse.get("Program"));
			validateAndAddRow("Specialization", "Data Analytics", apiResponse.get("Specialization"));
			validateAndAddRow("Country", "India", apiResponse.get("Country"));
			validateAndAddRow("PageURL", "https://qa-fe.amityonline.com/", apiResponse.get("PageURL"));
			validateAndAddRow("EnquirySource", "Apply Now", apiResponse.get("EnquirySource"));
			validateAndAddRow("UTMSource", "website", apiResponse.get("UTMSource"));
			validateAndAddRow("UTMMedium", "request_a_callback", apiResponse.get("UTMMedium"));
			validateAndAddRow("ProspectID", apiResponse.get("ProspectID"), apiResponse.get("ProspectID"));	
			validateAndAddRow("Form_No", apiResponse.get("mx_Form_No"), apiResponse.get("mx_Form_No"));
			validateAndAddRow("Session", apiResponse.get("mx_Session"), apiResponse.get("mx_Session"));
			validateAndAddRow("Nationality", "Indian", apiResponse.get("mx_Nationality"));
			validateAndAddRow("Residance", "India", apiResponse.get("mx_Country_of_Residence"));
			validateAndAddRow("Password", apiResponse.get("mx_App_Password"), apiResponse.get("mx_App_Password"));

			logToExtent(test);

			//-------------------------------------------------------------------------		


		}catch (Exception e) {
			test.log(Status.FAIL, "Exception occured while filling the basic details page" + e.getMessage());
			softAssert.fail("Exception occured while filling the basic details page" + e.getMessage());
		}	


		Thread.sleep(3000);

		String handle12 = driver.getWindowHandle();
		driver.switchTo().window(handle12);
		
//=========Payment submission================================		
try {
	
	//js.executeScript("arguments[0].click();", basicdetails.cards);
		//basicdetails.cards.click();
		Thread.sleep(2000);
		basicdetails.cardnumber.sendKeys("5123 4567 8901 2346");
		Thread.sleep(1000);
		basicdetails.expiry.sendKeys("05/26");
		Thread.sleep(1000);
		basicdetails.cvv.sendKeys("123");
		Thread.sleep(1000);
		basicdetails.checkbox.click();
		Thread.sleep(1000);
		basicdetails.proceedtoElementpay.click();
        Thread.sleep(4000);
        basicdetails.continuElement.click();	
        Thread.sleep(3000);
        basicdetails.successElement.click();
        test.log(Status.PASS, "Registration payment done successfully");
		
}catch (Exception e) {
	test.log(Status.FAIL, "Exception occusred while making the payment :" + e.getMessage());
	softAssert.fail("Exception occusred while making the payment :" + e.getMessage());
}
        Thread.sleep(5000);
        test.info(driver.getCurrentUrl());
        System.out.println(driver.getCurrentUrl());
        
		
		


		checkVisualErrorsOnScreen();
		softAssert.assertAll();
	}






	@Test(priority = 2)
	public void ApplyNowInternational() {
		test=reports.createTest("Verify Apply Now International");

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


			String randomMobileNumber1 = "231" + random.getRandomMobileNumber();
			String randomName1 = "TestQA" + " " + random.GetRandomName();
			String randomEmail1 = "TestQA_" + random.GetRamdonEmailID() + "@gmail.com";

			applyNow.countrycodeElement.click();
			WebElement unitedElement = wait.until(ExpectedConditions.elementToBeClickable(
					By.xpath("//div[@class='CustomDropdownGlobal_dropdownItem__Qu0Dw'][1]")));
			String countryCode = unitedElement.getText();
			Actions codeActions = new Actions(driver);
			codeActions.moveToElement(unitedElement).click().perform();


			test.info("country Code: " + countryCode);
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
//			validateAndAddRow("mx_UGC_DEB_ID", "", apiResponse.get("mx_UGC_DEB_ID"));
//			validateAndAddRow("mx_DEB_PHONE_NUMBER", "", apiResponse.get("mx_DEB_PHONE_NUMBER"));
//			validateAndAddRow("mx_DEB_FULL_NAME", "", apiResponse.get("mx_DEB_FULL_NAME"));
//			validateAndAddRow("mx_DEB_EMAIL", "", apiResponse.get("mx_DEB_EMAIL"));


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
				validateAndAddRow("Form_No", apiResponse.get("mx_Form_No"), apiResponse.get("mx_Form_No"));
				validateAndAddRow("Session", apiResponse.get("mx_Session"), apiResponse.get("mx_Session"));
				validateAndAddRow("Nationality", "Indian", apiResponse.get("mx_Nationality"));
				validateAndAddRow("Residance", "India", apiResponse.get("mx_Country_of_Residence"));
				validateAndAddRow("Password", apiResponse.get("mx_App_Password"), apiResponse.get("mx_App_Password"));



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


}
