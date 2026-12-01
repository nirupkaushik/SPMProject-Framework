package com.spmproject.pages;

import org.openqa.selenium.By;
import com.spmproject.actiondriver.ActionDriver;
import com.spmproject.base.BaseClass;

public class LoginPage {

	ActionDriver actionDriver;

	public LoginPage() {
		actionDriver = BaseClass.getActionDriver();
	}

	private By userNameField = By.name("username");
	private By passwordField = By.cssSelector("input[type='password']");
	private By loginButton = By.xpath("//button[@type='submit']");
	private By errorMessageField = By.xpath("//div[@role='alert']//p");

	public By getUserNameField() {
		return userNameField;
	}

	public By getpasswordField() {
		return passwordField;
	}

	public By getloginButton() {
		return loginButton;
	}

	public By geterrorMessageField() {
		return errorMessageField;
	}

	// Method to login
	public void login(String userName, String password) {
		actionDriver.enterText(getUserNameField(), userName);
		actionDriver.enterText(getpasswordField(), password);
		actionDriver.click(getloginButton());
	}

	// Method to verify if error message is displayed
	public void isErrorMessageDisplayed() {
		actionDriver.isDisplayed(geterrorMessageField());
	}

	public String getErrorMessage() {
		return actionDriver.getText(errorMessageField);
	}

	public void verifyErrorMessage(String expectedErrorMessage) {
		actionDriver.compareText(errorMessageField, expectedErrorMessage);
	}
}
