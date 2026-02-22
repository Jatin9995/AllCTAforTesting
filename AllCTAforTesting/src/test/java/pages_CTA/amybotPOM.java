package pages_CTA;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.devtools.v121.runtime.model.UniqueDebuggerId;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class amybotPOM {
	WebDriver driver;
	
	public amybotPOM(WebDriver driver) {
		this.driver=driver;
		PageFactory.initElements(driver, this);

	
	}	
	
	@FindBy(xpath = "//h3[normalize-space()='Browse Courses']")
	public WebElement brousecoursesElement;
	
	@FindBy(xpath = "//h4[normalize-space()='UG Courses']")
	public WebElement uGelElement;
	
	@FindBy(xpath = "//h4[normalize-space()='Bachelor of Computer Applications (BCA)']")
	public WebElement bcaElement;
	
	@FindBy(xpath = "//button[normalize-space()='Apply Now']")
	public WebElement applynoWebElement;
	
	@FindBy(xpath = "//input[@id='fullName']")
	public WebElement namElement;
	
	@FindBy(xpath = "//input[@id='email']")
	public WebElement emailElement;
	
	@FindBy(xpath = "//input[@id='phoneNumber']")
	public WebElement numberElement;
	
	@FindBy(xpath = "//div[@class='pt-4']")
	public WebElement submitElement;
	
	@FindBy(xpath = "//input[@autocomplete='one-time-code']")
	public WebElement otpElement;

	@FindBy(xpath = "//button[normalize-space()='Verify OTP']")
	public WebElement verifyOTP;
	
	@FindBy(xpath = "//button[normalize-space()='Continue with Application']")
	public WebElement continueapplicationElement;
	
	@FindBy(xpath = "//input[@id='Deb_id_Abcid']")
	public WebElement DebID;
	
	@FindBy(xpath = "//button[@role='combobox']")
	public WebElement countrycodElement;
	
	@FindBy(xpath = "//h4[normalize-space()='PG Courses']")
	public WebElement pGprograElement;
	
	@FindBy(xpath = "//h4[normalize-space()='Master of Business Administration (MBA)']")
	public WebElement mbaElement;
	
	@FindBy(xpath = "//img[@id='whatsapp-link-icon']")
	public WebElement Whatsappicon;
	
	@FindBy(xpath = "//a[@id='action-button']")
	public WebElement continuetochat;
	
	@FindBy(xpath = "//span[normalize-space()='use WhatsApp Web']")
	public WebElement usewhatsappWeb;
	
	@FindBy(xpath = "//button[@aria-label='Send']")
	public WebElement whatsappsendbutton;
	
	@FindBy(xpath = "//button[@title='Options']")
	public WebElement whatsappOptions;
	
	@FindBy(xpath = "//button[@role='radio']//span[@data-icon='checkbox-round-passive']")
	public WebElement newadmissionraiobutton;
	
	@FindBy(xpath = "//div[@class='x78zum5 x6s0dn4 xl56j7k xexx8yu xyri2b x18d9i69 x1c1uobl x1f6kntn xk50ysn x7o08j2 xtvhhri x1rluvsa x1c9tyrk xeusxvb x1pahc9y x1ertn4p xu306ak x12s1jxh xkdsq27 xwwtwea x1gfkgh9 x1247r65 xng8ra']")
	public WebElement popupsendbutton;	
	
	@FindBy(xpath = "//div[@class='x1n2onr6 x1hm9lzh']//button[@title='Menu']")
	public WebElement threedots;
	
	@FindBy(xpath = "//span[normalize-space()='Delete chat']")
	public WebElement deletechat;
	
	@FindBy(xpath = "//button[@class='x889kno x1a8lsjc x13jy36j x64bnmy x1n2onr6 x1rg5ohu xk50ysn x1f6kntn xyesn5m x1rl75mt x19t5iym xz7t8uv x13xmedi x178xt8z x1lun4ml xso031l xpilrb4 x13fuv20 x18b5jzi x1q0q8m5 x1t7ytsu x1v8p93f x1o3jo1z x16stqrj xv5lvn5 x1hl8ikr xfagghw x9dyr19 x9lcvmn x1fk166o x1qd5adx x17dtpw8 xcjl5na x1k3x3db xuxw1ft xv52azi']")
	public WebElement deletconfirmtion;
	
	
}
