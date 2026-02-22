package pages_CTA;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;



public class downloadBrochureMBALP {
	
	WebDriver driver;
	
	public downloadBrochureMBALP(WebDriver driver) {
		this.driver=driver;
		PageFactory.initElements(driver, this);
	}
	
	@FindBy(xpath = "//span[normalize-space()='Download brochure']")
	public WebElement downloadbrochurElement;
	
	@FindBy(xpath = "//input[@placeholder='Enter your no.']")
	public WebElement mobilenumberElement;
	
	@FindBy(xpath = "//input[@placeholder='Enter your full name']")
	public WebElement fullnamElement;
	
	@FindBy(xpath = "//input[@placeholder='Enter your email']")
	public WebElement emailidElement;
	
	@FindBy(xpath = "//span[normalize-space()='SUBMIT']")
	public WebElement submitbuttonElement;
	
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
	
	@FindBy(xpath = "//span[normalize-space()='Continue Application']")
	public WebElement continueapplicationElement;
	
	@FindBy(xpath = "//button[@id='startApplicationgta']")
	public WebElement startapplicationElement;
	
	
	@FindBy(css = "button[class='button_root__RRK9v whitespace-nowrap button_bl__6i8Qi'] span")
	public WebElement explorecurriculum;
	
	@FindBy(xpath = "//span[normalize-space()='SUBMIT']")
	public WebElement explorecurriculumsubmitbutton;
	

}
