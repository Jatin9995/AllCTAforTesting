package baseclass;

import java.io.File;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.json.JSONArray;
import org.json.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeTest;
import org.testng.asserts.SoftAssert;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import Random.RandomDetails;
import io.github.bonigarcia.wdm.WebDriverManager;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import kong.unirest.HttpResponse;
import kong.unirest.Unirest;
import pages_CTA.AllBlogPOM;
import pages_CTA.ApplyNowPOM;
import pages_CTA.ApplyNow_HeroCart;
import pages_CTA.BCA_Cloud_Security_POM;
import pages_CTA.BasicDetailsPOM;
import pages_CTA.BcaDownloadBrochure;
import pages_CTA.BlueRFIPOM;
import pages_CTA.DownloadBrochure;
import pages_CTA.EnrollNowPOM;
import pages_CTA.LandingPagesPOM;
import pages_CTA.MBAlandingPagesPOM;
import pages_CTA.OpenFormMBA;
import pages_CTA.ScholarshipPOM;
import pages_CTA.amybotPOM;
import pages_CTA.certification_header;
import pages_CTA.downloadBrochureMBALP;
import pages_CTA.enquireNowPOM;
import report.Extent;
import screenshot.ScreenShot;


public class base {
	
	protected	WebDriver driver;
	protected	ExtentReports reports;
	protected static ExtentTest test;
	protected Extent headerExtent;
	protected RandomDetails random;
	protected WebDriverWait wait;
	protected JavascriptExecutor js;
	protected SoftAssert softAssert;
	protected enquireNowPOM enquirNow;
	protected ApplyNowPOM applyNow;
	protected ApplyNow_HeroCart ApplyNowHeroCart;
	protected BlueRFIPOM blueRFI;
	protected OpenFormMBA openformmba;
	protected DownloadBrochure dbrochure;
	protected BCA_Cloud_Security_POM bcaspecialization;
	protected BcaDownloadBrochure bcaBrochure;
	protected ScholarshipPOM scholarship;
	protected certification_header certiHeader;
	protected EnrollNowPOM enrollnow;
	protected LandingPagesPOM lppages;
	protected MBAlandingPagesPOM mbalandingpage;
	protected downloadBrochureMBALP mbadowbloadbrochureLP;
	protected AllBlogPOM AllBlog;
	protected BasicDetailsPOM basicdetails;
	protected amybotPOM amybot;
	
	
	@BeforeMethod
	public void LaunchBrowser() throws InterruptedException {

		WebDriverManager.chromedriver().setup();
		ChromeOptions options = new ChromeOptions();
		options.addArguments("--headless=new"); // ✅ new headless mode (preferred)
	    options.addArguments("user-data-dir=C:\\ChromeAutomation");
	    options.addArguments("profile-directory=Default");
		options.addArguments("--disable-notifications");
		options.addArguments("--start-maximized");
	  //options.addArguments("--window-size=1920,1080"); // ✅ sets correct resolution
		options.addArguments("--disable-gpu"); // ✅ necessary on some systems
		options.addArguments("--no-sandbox");
		 options.addArguments("--disable-extensions");
		driver = new ChromeDriver(options);
		driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
	    driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		driver.navigate().to("https://amityonline.com/");

		Thread.sleep(2000);
		softAssert=new SoftAssert();
		js=((JavascriptExecutor)driver);
		wait=new WebDriverWait(driver, Duration.ofSeconds(40));
		random=new RandomDetails(driver);
		enquirNow=new enquireNowPOM(driver);
		applyNow=new ApplyNowPOM(driver);	
		blueRFI=new BlueRFIPOM(driver);
		ApplyNowHeroCart=new ApplyNow_HeroCart(driver);
		openformmba=new OpenFormMBA(driver);
		dbrochure=new DownloadBrochure(driver);
		bcaspecialization=new BCA_Cloud_Security_POM(driver);
		bcaBrochure=new BcaDownloadBrochure(driver);
		scholarship=new ScholarshipPOM(driver);
		certiHeader=new certification_header(driver);
		enrollnow=new EnrollNowPOM(driver);
		lppages=new LandingPagesPOM(driver);
		mbalandingpage=new MBAlandingPagesPOM(driver);
		mbadowbloadbrochureLP=new downloadBrochureMBALP(driver);
		AllBlog=new AllBlogPOM(driver);
		basicdetails=new BasicDetailsPOM(driver);
		amybot=new amybotPOM(driver);
	
		
		


}
	
	@BeforeTest
	public void setupReport() {
		cleanScreenshotFolders();
		headerExtent=new Extent();
		reports = headerExtent.generateReport();

	}
	
	
	public void cleanScreenshotFolders() {
		String screenshotDir = System.getProperty("user.dir") + "/Reports/Screenshot";
		deleteFilesInFolder(screenshotDir);
	}
	
	public void deleteFilesInFolder(String folderpath) {
		File folder=new File(folderpath);
		if (folder.exists() && folder.isDirectory()) {
			for (File file : folder.listFiles()) {
				if (file.isDirectory()) {
					deleteFilesInFolder(file.getAbsolutePath()); // recursive delete


				}else {	
					boolean deleted = file.delete();
					if (!deleted) {
						System.out.println("Failed to delete: " + file.getAbsolutePath());
					}
				}
			}
		}
	
	
	}
	
	@AfterMethod(alwaysRun = true)
	public void CloseBrowser(ITestResult result) throws IOException {
		 String testname = result.getName();
		    String screenshotPath = ScreenShot.takeScreenshot(driver, testname);

		    if (screenshotPath != null) {
		        switch (result.getStatus()) {
		            case ITestResult.FAILURE:
		                test.addScreenCaptureFromPath(screenshotPath);
		                test.log(Status.FAIL, "❌ Test failed: " + result.getThrowable());
		                break;

		            case ITestResult.SUCCESS:
		                test.addScreenCaptureFromPath(screenshotPath);
		                test.log(Status.PASS, "✅ Test passed");
		                break;

		            case ITestResult.SKIP:
		                test.addScreenCaptureFromPath(screenshotPath);
		                test.log(Status.SKIP, "⚠️ Test skipped");
		                break;
		        }
		    } else {
		        test.log(Status.WARNING, "⚠️ Screenshot not captured.");
		    }
		    
		   //  ✅ Add this line to ensure browser closes after each test
		    if (driver != null) {
		        driver.quit();
		    }

		}
		

	
	@AfterSuite
	public void tearDown() {
		    if (reports != null) {
		        reports.flush();  // ✅ Finalize and write the ExtentReport
		    }
	}
	
	public WebElement waitForElementWithTiming(Function<WebDriver, WebElement> condition, String elementName) {
	    WebElement element = null;
	    long startTime = System.currentTimeMillis(); // Start time in milliseconds
	    try {
	        element = new WebDriverWait(driver, Duration.ofSeconds(30)).until(condition); // Try to locate the element
	    } catch (Exception e) {
	        long endTime = System.currentTimeMillis(); // End time in milliseconds
	        long durationInSeconds = (endTime - startTime) / 1000; // Convert to seconds
	        test.log(Status.FAIL, "❌ Failed to load element '" + elementName + "' in " + durationInSeconds + " sec: " + e.getMessage());
	        softAssert.fail("Element '" + elementName + "' failed to load: " + e.getMessage());
	    }
	    return element;
	}

	 // ✅ Add this once here
    protected String formatSeconds(long nanos) {
        return String.format("%.2f", (double) nanos / 1_000_000_000) + " seconds";
    }
    
 
    
  //--------------check visual error on screen.--------------------------  
    
    public void checkVisualErrorsOnScreen() {
        List<String> errorTexts = Arrays.asList(
            "404 Not Found", "404 - Page Not Found", "Something went wrong!", "500 Internal Server Error", "502 Bad Gateway",
            "503 Service Unavailable", "504 Gateway Timeout",
            "0:[\"live_19_03_24_1\"", "We’re currently experiencing heavy traffic. Please try again later.", "403 Forbidden", "401 Unauthorized",
            "400 Bad Request", "408 Request Timeout", "405 Method Not Allowed",
            "This page isn’t working", "HTTP ERROR 502",
            "{\"statusCode\":502,\"description\":\"Bad Gateway\"}",
            "{\"statusCode\":504,\"description\":\"Gateway Timeout\"}"
        );

        try {
            String fullPageText = driver.findElement(By.tagName("body")).getText();
            for (String error : errorTexts) {
                if (fullPageText.contains(error)) {
                    test.log(Status.FAIL, "Page displayed error text: " + error);
                    System.out.println("❌ Error detected on screen: " + error);
                    softAssert.fail("Visual error message found on screen: " + error);
                    break;
                }
            }
        } catch (Exception e) {
            test.log(Status.WARNING, "Error checking screen content: " + e.getMessage());
        }
    }

    
    
 //--------------CallLeadSquaredAPI---------------------------  
    
    public Map<String, String> CallLeadSquaredAPI(String emailAddress) {
    	Map<String, String> apiData = new HashMap<>();
    	//https://api-in21.leadsquared.com/v2/LeadManagement.svc/Leads.GetByEmailaddress?accessKey=AccessKey&secretKey=SecretKey&emailaddress=EmailAddress

        String baseUrl = "https://api-in21.leadsquared.com/v2/LeadManagement.svc/Leads.GetByEmailaddress";
    	String accessKey = "u$re540f94ad666e67771a528bf0492603c";
    	String secretKey = "190edcdb360bd74b60c5adccbde164e205bb1138";
    	
    	int maxRetries = 8;
        int[] waitSeconds = {2, 15, 25, 35, 45, 80, 90, 100};
        
        boolean isSuccess = false;

        for (int i = 0; i < maxRetries; i++) {

    	Response response = RestAssured.given().queryParam("accessKey", accessKey)
    	.queryParam("secretKey", secretKey)
    	.queryParam("emailaddress", emailAddress)
    	.when().get(baseUrl).then()
    	.extract().response();
    	
    	  int statusCode = response.getStatusCode();
    	  test.info("ℹ️ Attempt " + (i + 1) + ": Status Code - " + statusCode);
         
    	
    	    if (statusCode== 200) {
    	    	String countryoriginal = response.jsonPath().getString("[0].mx_Country");
    	    	
    	    	if (countryoriginal != null && !countryoriginal.trim().isEmpty()) {
    	    // Proceed to extract all fields
    	        String actualFirstName = response.jsonPath().getString("[0].FirstName");
    	    	String actualEmail = response.jsonPath().getString("[0].EmailAddress");
    	    	String actualPhonewithcode = response.jsonPath().getString("[0].Phone");
    	   //Normalize phone number
                String actualPhone = actualPhonewithcode.replaceAll("\\+\\d{1,3}-", "").trim();
    	    	
    	    	String commConsentwithtime = response.jsonPath().getString("[0].mx_Comm_Consent");
    	    	//remove time from date
    	    	String commConsent = commConsentwithtime.split(",")[0].trim();
    	    	
    	    	String actualProgram = response.jsonPath().getString("[0].mx_Program");
    	    	String Specialization = response.jsonPath().getString("[0].mx_Specialization");
    	        String PageURL = response.jsonPath().getString("[0].mx_PageURL");
    	        String EnquerySource = response.jsonPath().getString("[0].mx_Enquery_Source");
    	        String UtmSource = response.jsonPath().getString("[0].mx_utm_source");
    	        String utmmedium = response.jsonPath().getString("[0].mx_mx_utm_medium");
    	        String prospectID = response.jsonPath().getString("[0].ProspectID");
    	        String ScholarshipCategory=response.jsonPath().getString("[0].mx_Scholarship_Category");
    	        String UGCDEBID = response.jsonPath().getString("[0].mx_UGC_DEB_ID");
    	        
    	        String DEBphoneNumber = response.jsonPath().getString("[0].mx_DEB_PHONE_NUMBER");
    	     //   String DEBphoneNumber = actualDEBphoneNumber.replaceAll("\\+\\d{1,3}-", "").trim();
    	        
    	        String DEBfullName = response.jsonPath().getString("[0].mx_DEB_FULL_NAME");
    	        String DEBemail = response.jsonPath().getString("[0].mx_DEB_EMAIL");
    	        
    	        String country = countryoriginal.replace("[", "").replace("]", "");
    	        String FormNo = response.jsonPath().getString("[0].mx_Form_No");
    	        String Session = response.jsonPath().getString("[0].mx_Session");
    	        String Nationality = response.jsonPath().getString("[0].mx_Nationality");
    	        String Residence = response.jsonPath().getString("[0].mx_Country_of_Residence");
    	        String password = response.jsonPath().getString("[0].mx_App_Password");
    	      
    	        
  //-------------------------------------------------------------  	        
    	       
  	    	
    	        
    	     // Print all values
    	        System.out.println("FirstName : " + actualFirstName);
    	        System.out.println("EmailAddress : " + actualEmail);
    	        System.out.println("Phone : " + actualPhone);
    	        System.out.println("mx_Comm_Consent :" + commConsentwithtime);
    	        System.out.println("mx_Program : " + actualProgram);
    	        System.out.println("mx_Specialization: " + Specialization);
    	        System.out.println("mx_Country :" + country);
    	        System.out.println("mx_PageURL : " + PageURL);
    	        System.out.println("mx_Enquery_Source : " + EnquerySource);
    	        System.out.println("mx_utm_source : " + UtmSource);
    	        System.out.println("mx_mx_utm_medium :" + utmmedium);
    	        System.out.println("ProspectID : " + prospectID);
    	        System.out.println("mx_Scholarship_Category : " + ScholarshipCategory);
    	        System.out.println("mx_UGC_DEB_ID :" + UGCDEBID);
    	        System.out.println("mx_DEB_PHONE_NUMBER :" + DEBphoneNumber);
    	        System.out.println("mx_DEB_FULL_NAME :" + DEBfullName);
    	        System.out.println("mx_DEB_EMAIL :" + DEBemail);
    	        System.out.println("mx_Form_No :" + FormNo);
    	        System.out.println("mx_Session :" + Session);
    	        System.out.println("mx_Nationality :" + Nationality);
    	        System.out.println("mx_Country_of_Residence :" + Residence);
    	        System.out.println("mx_App_Password :" + password);
    	        
    	// Put in map for return with null checks
    	     apiData.put("FirstName", actualFirstName != null ? actualFirstName : "");
    	     apiData.put("EmailAddress", actualEmail != null ? actualEmail : "");
    	     apiData.put("Phone", actualPhone != null ? actualPhone : "");
    	     apiData.put("CommConsent", commConsent != null ? commConsent : "");
    	     apiData.put("Program", actualProgram != null ? actualProgram : "");
    	     apiData.put("Specialization", Specialization != null ? Specialization : "");
    	     apiData.put("Country", country != null ? country : "");
    	     apiData.put("PageURL", PageURL != null ? PageURL : "");
    	     apiData.put("EnquirySource", EnquerySource != null ? EnquerySource : "");
    	     apiData.put("UTMSource", UtmSource != null ? UtmSource : "");
    	     apiData.put("UTMMedium", utmmedium != null ? utmmedium : "");
    	     apiData.put("ProspectID", prospectID != null ? prospectID : "");
    	     apiData.put("ScholarshipCategory", ScholarshipCategory != null ? ScholarshipCategory : "");
    	     apiData.put("mx_UGC_DEB_ID", UGCDEBID != null ? UGCDEBID : "");
    	     apiData.put("mx_DEB_PHONE_NUMBER", DEBphoneNumber != null ? DEBphoneNumber : "");
    	     apiData.put("mx_DEB_FULL_NAME", DEBfullName != null ? DEBfullName : "");
    	     apiData.put("mx_DEB_EMAIL", DEBemail != null ? DEBemail : "");
    	     apiData.put("mx_Form_No", FormNo != null ? FormNo : "");
    	     apiData.put("mx_Session", Session != null ? Session : "");
    	     apiData.put("mx_Nationality", Nationality != null ? Nationality : "");
    	     apiData.put("mx_Country_of_Residence", Residence != null ? Residence : "");
    	     apiData.put("mx_App_Password", password != null ? password : "");
    	     
    	     
    	     
    	    	
    	     isSuccess = true;
    	     break; // success — exit retry loop
    	     
    	    }else {
              //  test.warning("⚠️ Attempt " + (i + 1) + ": mx_Country is null or empty. Retrying whole API...");
    	    	test.info("ℹ️ Attempt " + (i + 1) + ": mx_Country was empty, retrying...");
    	    	
    	    }
    	    } else {
               // test.warning("❌ Attempt " + (i + 1) + ": API returned status: " + statusCode);
    	    	test.info("ℹ️ Attempt " + (i + 1) + ": API failed with status " + statusCode);
            }
    	    
                try {
                    Thread.sleep(waitSeconds[i] * 1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
    	    }
        
       
        return apiData; // might contain empty strings
    	    
	    
    }
    
    
    
 //---------------------------------------------------
    
    public StringBuilder apiTableLog;

    // Start the table
    public void startApiTable() {
        apiTableLog = new StringBuilder();
        apiTableLog.append("<table border='1' style='border-collapse: collapse; width: 100%;'>")
                   .append("<tr style='background-color: #f2f2f2;'>")
                   .append("<th>Field</th><th>Expected</th><th>Actual</th><th>Status</th>")
                   .append("</tr>");
    }

    // Add a row
    public void addRow(String fieldName, String expected, String actual) {
    	
    	expected = (expected == null) ? "" : expected.trim();
        actual = (actual == null) ? "" : actual.trim();
        
        // ✅ If both are blank, treat as pass
        boolean status ;
        
     // ✅ Match masking logic used in validateAndAddRow
        if ((fieldName.equalsIgnoreCase("Email") || fieldName.equalsIgnoreCase("Phone"))
            && (actual.contains("x") || actual.contains("*"))) {
            status = true; // Treat masked values as valid
        } else {
            status = expected.equals(actual); // Strict match
        }
    	
        
        String rowColor = status ? "" : " style='background-color: #ffcccc;'";
        String statusText = status ? "Pass ✅" : "Fail ❌";
        String statusColor = status ? "green" : "red";

        // Add fixed width and padding to cells
        String cellStyle = " style='padding: 8px; width: 250px;'";

        apiTableLog.append("<tr").append(rowColor).append(">")
        .append("<td").append(cellStyle).append(">").append(fieldName).append("</td>")
        .append("<td").append(cellStyle).append(">").append(expected).append("</td>")
        .append("<td").append(cellStyle).append(">").append(actual).append("</td>")
        .append("<td style='color:").append(statusColor)
        .append("; font-weight:bold; padding: 8px; width: 150px;'>")
        .append(statusText).append("</td>")
        .append("</tr>");
    }
    
    // Log to Extent
    public void logToExtent(ExtentTest test) {
        apiTableLog.append("</table>");
        test.info(apiTableLog.toString());
    }
    


    public void validateAndAddRow(String fieldName, String expectedValue, String actualValue) {
    	boolean isMasked = false;
        boolean isMatch = false;
     // Check for masked values in Email or Phone
        if ((fieldName.equalsIgnoreCase("Email") || fieldName.equalsIgnoreCase("Phone")) 
            && actualValue != null 
            && (actualValue.contains("x") || actualValue.contains("*"))) {
            isMasked = true;
            isMatch = true; // consider it a pass if it's masked
        } else {
            isMatch = 
                (expectedValue == null && actualValue == null) ||
                (expectedValue != null && expectedValue.equals(actualValue));
        }

        // Assert result and log row
        softAssert.assertTrue(isMatch, fieldName + " mismatch: expected [" + expectedValue + "], got [" + actualValue + "]");
        addRow(fieldName, expectedValue, actualValue);
    }

    
    
    
    
   //----------------------CallLeadSquaredAPI2--------------------------------------
    
    public Map<String, String> CallLeadSquaredAPI2(String emailAddress	) throws ParseException{
    	Map<String, String> apiData=new HashMap<>(); 
    	//https://api-in21.leadsquared.com/v2/LeadManagement.svc/Leads.GetByEmailaddress?accessKey=AccessKey&secretKey=SecretKey&emailaddress=EmailAddress

        String baseUrl = "https://api-in21.leadsquared.com/v2/LeadManagement.svc/Leads.GetByEmailaddress";
    	String accessKey = "u$raf1f94cefee49a084042db4bc3d0a173";
    	String secretKey = "2f7384daff84fe5aebceffd927a53f1d14a5db64";
    	
    	int maxRetries = 6;
        int[] waitSeconds = {2, 15, 25, 35, 45, 80};
        boolean success = false;

        for (int i = 0; i < maxRetries; i++) {

    	Response response = RestAssured.given().queryParam("accessKey", accessKey)
    	.queryParam("secretKey", secretKey)
    	.queryParam("emailaddress", emailAddress)
    	.when().get(baseUrl).then()
    	.extract().response();
    	
    	  int statusCode = response.getStatusCode();
          test.info("Status Code: " + statusCode);
          test.info("Requested Email: " + emailAddress);
         
    	
    	    if (statusCode == 200) {
    	    	String countryoriginal = response.jsonPath().getString("[0].mx_Country");
    	    	
    	    	if (countryoriginal != null && !countryoriginal.trim().isEmpty()) {
    	    		
    	    // Proceed to extract all fields
    	        String actualFirstName = response.jsonPath().getString("[0].FirstName");
    	    	String actualEmail = response.jsonPath().getString("[0].EmailAddress");
    	    	String actualPhonewithcode = response.jsonPath().getString("[0].Phone");
    	   //Normalize phone number
                String actualPhone = actualPhonewithcode.replaceAll("\\+\\d{1,3}-", "").trim();
    	    	
           //Normalize Date
    	    	String CreatedOn = response.jsonPath().getString("[0].CreatedOn");
    	    	SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
    	    	SimpleDateFormat outputFormat = new SimpleDateFormat("d/M/yyyy");

    	    	Date date = inputFormat.parse(CreatedOn);
    	    	String formattedDate = outputFormat.format(date);
   
    	    	
    	    	String actualProgramName = response.jsonPath().getString("[0].mx_Program_Name");
    	    	String actualProgramVertical = response.jsonPath().getString("[0].mx_Program_Vertical");
    	        String PageURL = response.jsonPath().getString("[0].mx_Page_Url");
    	        String EnquerySource = response.jsonPath().getString("[0].mx_Enquiry_Source");
    	        String UtmSource = response.jsonPath().getString("[0].mx_utm_source");
    	        String utmmedium = response.jsonPath().getString("[0].mx_utm_medium");
    	        String prospectID = response.jsonPath().getString("[0].ProspectID");
    	        
    	        String country = countryoriginal.replace("[", "").replace("]", "");
    	        
  //-------------------------------------------------------------  	        
    	       
  	    	
    	        
    	     // Print all values
    	        System.out.println("FirstName : " + actualFirstName);
    	        System.out.println("EmailAddress : " + actualEmail);
    	        System.out.println("Phone : " + actualPhone);
    	        System.out.println("CreatedOn :" + formattedDate);
    	        System.out.println("mx_Program : " + actualProgramName);
    	        System.out.println("mx_Program_Vertical : " + actualProgramVertical);
    	        System.out.println("mx_Country :" + country);
    	        System.out.println("mx_PageURL : " + PageURL);
    	        System.out.println("mx_Enquery_Source : " + EnquerySource);
    	        System.out.println("mx_utm_source : " + UtmSource);
    	        System.out.println("mx_utm_medium :" + utmmedium);
    	        System.out.println("ProspectID : " + prospectID);
    	        
    	// Put in map for return with null checks
    	     apiData.put("FirstName", actualFirstName != null ? actualFirstName : "");
    	     apiData.put("EmailAddress", actualEmail != null ? actualEmail : "");
    	     apiData.put("Phone", actualPhone != null ? actualPhone : "");
    	     apiData.put("CreatedDate", formattedDate != null ? formattedDate : "");
    	     apiData.put("ProgramName", actualProgramName != null ? actualProgramName : "");
    	     apiData.put("ProgramVertical", actualProgramVertical != null ? actualProgramVertical : "");
    	     apiData.put("Country", country != null ? country : "");
    	     apiData.put("PageURL", PageURL != null ? PageURL : "");
    	     apiData.put("EnquirySource", EnquerySource != null ? EnquerySource : "");
    	     apiData.put("UTMSource", UtmSource != null ? UtmSource : "");
    	     apiData.put("UTMMedium", utmmedium != null ? utmmedium : "");
    	     apiData.put("ProspectID", prospectID != null ? prospectID : "");
    	    	
    	     success = true;
    	     test.log(Status.PASS, "✅ mx_Country found in attempt " + (i + 1));
    	     break; // success — exit retry loop
    	     
    	    }else {
               // test.warning("⚠️ Attempt " + (i + 1) + ": mx_Country is null or empty. Retrying whole API...");
    	    	 test.info("ℹ️ Attempt " + (i + 1) + ": mx_Country is null or empty. Retrying...");

    	    }
    	    } else {
               // test.warning("❌ Attempt " + (i + 1) + ": API returned status: " + statusCode);
    	    	 test.info("ℹ️ Attempt " + (i + 1) + ": API returned status: " + statusCode);

            }
    	    
                try {
                    Thread.sleep(waitSeconds[i] * 1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
    	    }
        
        if (!success) {
            test.log(Status.FAIL, "❌ API failed after all retries. mx_Country was not retrieved.");
      
    	    
	
    }
		return apiData;
    

    }
    
    
 // Closing popup if appears
	   public void closePopupIfPresent() {
	       try {
	           WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(33));
	           WebElement popupCloseButton = wait.until(
	                   ExpectedConditions.elementToBeClickable(By.xpath("//div[@class='bg-white padding-0-imp Modal_callUsModalClass__gzcBP Modal_dialog__e3Pgf']//*[name()='svg']")));
	           popupCloseButton.click();
	           System.out.println("30 second Popup closed.");
	       } catch (Exception e) {
	           System.out.println("30 second No popup found.");
	       }
	   }
	   
	   public void closescholarshippopup() {
			 try {
				 WebDriverWait wait2=new WebDriverWait(driver, Duration.ofSeconds(5));
			WebElement popscholarship = wait2.until(ExpectedConditions.elementToBeClickable(By.cssSelector("path[fill='#fff'][stroke='#fff']")));
			popscholarship.click();
			System.out.println("Scholarship Popup closed.");
	 } catch (Exception e) {
	     System.out.println("No Scholarship popup found.");
	 }
	}
}

