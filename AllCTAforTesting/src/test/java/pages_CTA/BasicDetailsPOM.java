package pages_CTA;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class BasicDetailsPOM {

	WebDriver driver;

	public BasicDetailsPOM(WebDriver driver) {
		this.driver=driver;

		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//select[@id='CountryId']")
	public WebElement residencElement;
	
	@FindBy(xpath = "//select[@id='NationalityId']")
	public WebElement citizenshipElement;
	
	@FindBy(xpath = "//select[@id='ProgramId']")
	public WebElement programElement;
	
	@FindBy(xpath = "//select[@id='SpecializationType']")
	public WebElement specializationTypElement;
	
	@FindBy(xpath = "//select[@id='SpecializationList']")
	public WebElement specialization;
	
	@FindBy(xpath = "//input[@id='txtUndertaking']")
	public WebElement undertaking;
	
	@FindBy(xpath = "//button[@id='checkifchecked']")
	public WebElement undertakingclosebuttonElement;
	
	@FindBy(xpath = "//button[@id='btnFSave']")
	public WebElement payNowWebElement;
	
	@FindBy(xpath = "//article[normalize-space()='Netbanking']")
	public WebElement netbankingElement;
	
	@FindBy(xpath = "//h2[normalize-space()='Payment Details']")
	public WebElement paymentdetailsElement;
	
	@FindBy(xpath = "//article[normalize-space()='Cards']")
	public WebElement cards;
	
	@FindBy(xpath = "//input[@placeholder='Enter Card Number']")
	public WebElement cardnumber;
	
	@FindBy(xpath = "//input[@placeholder='MM/YY']")
	public WebElement expiry;
	
	@FindBy(xpath = "//input[@placeholder='CVV']")
	public WebElement cvv;
	
	@FindBy(xpath = "//article[normalize-space()='Proceed to Pay']")
	public WebElement proceedtoElementpay;
	
	@FindBy(xpath ="//img[@id='10000217']")
    public WebElement checkbox;
	
	@FindBy(xpath = "//button[normalize-space()='Continue']")
	public WebElement continuElement;
	
	@FindBy(xpath = "//button[normalize-space()='Success']")
	public WebElement successElement;
	
	
	
	
	




}
