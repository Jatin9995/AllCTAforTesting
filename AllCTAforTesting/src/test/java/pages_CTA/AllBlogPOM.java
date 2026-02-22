package pages_CTA;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class AllBlogPOM {
	
	WebDriver driver;
	
	public AllBlogPOM(WebDriver driver) {
		this.driver=driver;
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//a[@id='requestCallBtn']")
	public WebElement requestacall;
	
	@FindBy(xpath = "//a[@id='enrollBtn']")
	public WebElement enrollNoWebElement;
	
	
}
