package com.spmproject.test;

import org.testng.Assert;
import org.testng.annotations.*;
import org.testng.annotations.Test;
import com.spmproject.base.BaseClass;
import com.spmproject.pages.HomePage;
import com.spmproject.pages.LoginPage;
import com.spmproject.utilities.ExtentManager;

public class HomePageTest extends BaseClass {
	private LoginPage loginPage;
	private HomePage homePage;

	@BeforeMethod
	public void setupPage() {
		loginPage = new LoginPage();
		homePage = new HomePage();
	}

	@Test
	public void verifyOrangeHRMLogo() {
		ExtentManager.createTest("Valid login test");
		loginPage.login(getProp().getProperty("username"), getProp().getProperty("password"));
		ExtentManager.logStepWithScreenShot(getDriver(), "Login done", "Login done");
		ExtentManager.logSteps("Verify spm logo is visible or not");
		Assert.assertTrue(homePage.verifyOramgeHRMLogo(), "Failed to verify orangehrm logo");
		homePage.logout();
		ExtentManager.logSteps("Logged out successfully");
		staticWait(5);
	}
}
