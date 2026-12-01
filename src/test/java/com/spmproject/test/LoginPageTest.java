package com.spmproject.test;

import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import com.spmproject.actiondriver.ActionDriver;
import com.spmproject.base.BaseClass;
import com.spmproject.pages.HomePage;
import com.spmproject.pages.LoginPage;
import com.spmproject.utilities.ExtentManager;
import com.spmproject.utilities.LoggerManager;
import com.spmproject.utilities.RetryAnalyzer;
import com.spmproject.listners.TestListener;

@Listeners(TestListener.class)
public class LoginPageTest extends BaseClass {
	private LoginPage loginPage;
	private HomePage homePage;
	private ActionDriver actionDriver;
	private static final Logger logger = LoggerManager.getLogger(LoginPageTest.class);

	@BeforeMethod
	public void setupPages() {
		loginPage = new LoginPage();
		homePage = new HomePage();
		actionDriver = new ActionDriver(getDriver());
	}

	// (dataProvider = "validLoginData", dataProviderClass = DataProviders.class)
	@Test(retryAnalyzer = RetryAnalyzer.class)
	public void verifyLogin() {
		// ExtentManager.createTest("Valid login test"); - This has been implemented in
		// test listener class

		loginPage.login(prop.getProperty("username"), prop.getProperty("password"));

		ExtentManager.logStepWithScreenShot(getDriver(), "Login done", "Valid login test");

		staticWait(2);

		ExtentManager.logSteps("Waited for 2 seconds");

		Assert.assertTrue(homePage.verifyOramgeHRMLogo(), "Failed to login to home page");

		homePage.logout();

		ExtentManager.logSteps("Logged out successfully");
		staticWait(2);

		ExtentManager.logSteps("Waited for 2 seconds");
		ExtentManager.logStepWithScreenShot(getDriver(), "Valid login test verified", "Valid login test verified");
	}

	@Test()
	public void inValidLoginTest() {

		// ExtentManager.createTest("Invalid login test"); - This has been implemented
		// in test listener class
		logger.info("The method inValidLoginTest has started");
		loginPage.login(getProp().getProperty("invalidusername"), getProp().getProperty("password"));
		ExtentManager.logStepWithScreenShot(getDriver(), "Invalid login test", "Invalid login test");
		ExtentManager.logSteps("Validate the invalid scenario");

		if (!loginPage.getErrorMessage().equals("Invalid credentialss")) {
			ExtentManager.logFailure(getDriver(), "Failed to validate inValidLoginTest",
					"Failed to validate inValidLoginTest");
		}

		Assert.assertTrue(
				actionDriver.isDisplayed(loginPage.geterrorMessageField())
						&& loginPage.getErrorMessage().equals("Invalid credentialss"),
				"Failed to validate error message");
	}
}
