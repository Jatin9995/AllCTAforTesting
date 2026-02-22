package pages_CTA;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class certification_header {
	
	WebDriver driver;

	public certification_header(WebDriver driver) {
		this.driver=driver;
		PageFactory.initElements(driver, this);

	}
	
	@FindBy(xpath = "//span[@class='mr-1 uppercase laptop:font-medium headFootSprite serviceMenu pr-5 header_menuText__KlhzO flex gap-1 items-center']")
	public WebElement programsElement;
	
	@FindBy(xpath = "//span[@class='mr-1 uppercase laptop:font-medium header_menuText__KlhzO'][normalize-space()='CAREER SERVICES']")
	public WebElement careerservicElement;
	
	@FindBy(xpath = "//div[@class='header_searchIcon__bLdgL header_searchIconNew__5aGyK']")
	public WebElement searchbuttotElement;
	
	@FindBy(xpath = "//div[@id='searchContainer']//input[@type='text']")
	public WebElement searchbuttoncontentElement;
	
	@FindBy(xpath = "//body/header[contains(@class,'container header_showOnDesktop__jDEbU z-[1]')]/div[contains(@class,'mt-2 bg-primary-blue text-white mb-3 xl:mt-5 xl:flex xl:justify-between xl:items-center header_containerRadius__HLowV')]/div[contains(@class,'header_desktopMenu__TgI48')]/div[contains(@class,'header_menuContainer__00BgW')]/div[contains(@class,'flex items-center group w-max header_menuItem__2qruK')]/div[contains(@class,'container w-full fixed header_programMenu__D5RVR')]/div[contains(@class,'ProgramsMenu_container__RPdmP program-menu rounded-2xl relative')]/div[2]/div[1]")
	public WebElement allProgramElement;
	
	@FindBy(xpath = "//div[@id='searchContainer']//a[contains(@title,'Online MBA )')][contains(text(),'Master of Business Administration (')]")
	public WebElement mbaElement;
	
	@FindBy(xpath = "//button[@class='ml-0 btn btn-warning pay_btn payment px-lg-5']")
	public WebElement continuepaymentElement;
	
	
	
	
	
	
	
	public void Career() {
		careerservicElement.click();
	}

}
