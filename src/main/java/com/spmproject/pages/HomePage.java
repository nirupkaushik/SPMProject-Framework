package com.spmproject.pages;

import org.openqa.selenium.By;
import org.testng.Assert;

import com.spmproject.actiondriver.ActionDriver;
import com.spmproject.base.BaseClass;

public class HomePage {
	ActionDriver actionDriver;

	public HomePage() {
		actionDriver = BaseClass.getActionDriver();
	}

	private By userIDButton = By.xpath("//span[contains(@class, 'userdropdown')]");
	private By orangeHRMLogo = By.xpath("//div[@class='oxd-brand-banner']//img");
	//private By employeeNameTextField = By.xpath("//label[text()='Employee Name']/../..//input");
	//private By searchButton = By.xpath("//button[@type='submit']");

	private By getMainMenuOption(String optionName) {
		String.format("//ul[@class='oxd-main-menu']//span[text()='%s']", optionName);
		return By.xpath(optionName);
	}

	private By getUserDropDownOption(String optionName) {
		String xpath = String.format("//a[@role='menuitem' and text()='%s']", optionName);
		return By.xpath(xpath);
	}

	public boolean isAdminTabVisible(String mainMenuOption) {
		return actionDriver.isDisplayed(getMainMenuOption(mainMenuOption));
	}

	public boolean verifyOramgeHRMLogo() {
		return actionDriver.isDisplayed(orangeHRMLogo);
	}

	public void logout() {
		actionDriver.click(userIDButton);
		actionDriver.click(getUserDropDownOption("Logout"));
		Assert.assertFalse(actionDriver.isDisplayed(userIDButton));
	}

}