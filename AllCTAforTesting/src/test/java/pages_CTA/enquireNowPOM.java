package pages_CTA;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class enquireNowPOM {
	WebDriver driver;
	
	public enquireNowPOM(WebDriver driver) {
		this.driver=driver;
		PageFactory.initElements(driver, this);
		
	}
	
	@FindBy(xpath = "//button[@id='enquire_now_btn_id']")
	public WebElement enquireNowelementElement;
	
	@FindBy(xpath = "//button[@id='nationality_indian']")
	public WebElement indianBTN;

	@FindBy(xpath = "//button[@id='nationality_international']")
	public WebElement internationalElement;

	@FindBy(xpath = "(//input[@id='full_name'])[2]")
	public WebElement nameElement;

	@FindBy(xpath = "(//div[@id='country'])[2]")
	public WebElement countrycodeElement;

	@FindBy(xpath = "//input[@id='mobile_no']	")
	public WebElement mobiElement;

	@FindBy(xpath = "(//input[@id='email_id'])[2]")
	public WebElement emailElement;

	@FindBy(xpath = "(//button[@id='submit-button'])[2]")
	public WebElement submitElement;

	@FindBy(xpath ="//select[@id='degree_lookup']")
	public WebElement degreeElement;


	@FindBy(xpath = "//select[@id='program_lookup']")
	public WebElement prograElement;

	@FindBy(xpath = "(//button[@id='submit-button'])[2]")
	public WebElement submit2elElement;

	@FindBy(xpath = "//input[@id='otp_0']")
	public WebElement OTPCell1;

	@FindBy(xpath = "//input[@id='otp_1']")
	public WebElement OTPCell2;

	@FindBy(xpath = "//input[@id='otp_2']")
	public WebElement OTPCell3;

	@FindBy(xpath = "//input[@id='otp_3']")
	public WebElement OTPCell4;

	@FindBy(xpath = "//input[@id='otp_4']")
	public WebElement OTPCell5;

	@FindBy(xpath = "//input[@id='otp_5']")
	public WebElement OTPCell6;

	@FindBy(xpath = "//span[normalize-space()='VERIFY OTP']")
	public WebElement VerifyOTP;

	@FindBy(xpath = "//button[@id='startApplicationgta']")
	public WebElement startapplicationElement;
	
	@FindBy(xpath = "//span[normalize-space()='Continue Application']")
	public WebElement continueapplicationElement;
	
	

}
