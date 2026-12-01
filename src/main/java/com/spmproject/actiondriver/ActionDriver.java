package com.spmproject.actiondriver;

import java.time.Duration;
import java.util.*;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import com.spmproject.base.BaseClass;
import com.spmproject.utilities.ExtentManager;
import com.spmproject.utilities.LoggerManager;

public class ActionDriver {

	private WebDriver driver;
	private WebDriverWait wait;

	// public static final Logger logger = BaseClass.logger;
	private static final Logger logger = LoggerManager.getLogger(ActionDriver.class);

	// Constructor
	public ActionDriver(WebDriver driver) {
		this.driver = driver;
		int explicitWait = Integer.parseInt(BaseClass.getProp().getProperty("explicitWait"));
		wait = new WebDriverWait(driver, Duration.ofSeconds(explicitWait));
	}

	public void click(By by) {
		try {
			applyBorder(by, "green");
			getEelmentDescription(by);
			waitForElementToBeClickable(by);
			driver.findElement(by).click();
			ExtentManager.logSteps("Click on element: " + getEelmentDescription(by));
			logger.info("Element by name " + by + " clicked successfully");
		} catch (Exception e) {
			applyBorder(by, "red");
			ExtentManager.logFailure(driver, "Unable to click element: ", "Unable to click element: ");
			logger.error("Unable to click the element" + e.getMessage());
		}
	}

	public void enterText(By by, String text) {
		try {
			applyBorder(by, "green");
			getEelmentDescription(by);
			waitForElementToBeVisible(by);
			WebElement element = driver.findElement(by);
			element.clear();
			ExtentManager.logSteps("Cleared textbox");
			logger.info("Textbox cleared");
			element.sendKeys(text);
			ExtentManager.logSteps("Entered text: " + text);
			logger.info("Entered text: " + text);
		} catch (Exception e) {
			applyBorder(by, "red");
			logger.error("Unable to enter the value:" + e.getMessage());
		}
	}

	public String getText(By by) {
		try {
			applyBorder(by, "green");
			getEelmentDescription(by);
			waitForElementToBeVisible(by);
			return driver.findElement(by).getText();
		} catch (Exception e) {
			applyBorder(by, "red");
			logger.error("Unable to get the text:" + e.getMessage());
		}
		return "";
	}

	public boolean compareText(By by, String expectedText) {
		try {
			applyBorder(by, "green");
			getEelmentDescription(by);
			waitForElementToBeVisible(by);
			String actualText = driver.findElement(by).getText();
			logger.info("Expected text is: " + expectedText);
			logger.info("Actual text is: " + actualText);
			logger.info("Text comparison result: " + actualText.equals(expectedText));
			ExtentManager.logStepWithScreenShot(driver, "Compare text", "Text verified successfully");
			return actualText.equals(expectedText);
		} catch (Exception e) {
			applyBorder(by, "red");
			String actualText = driver.findElement(by).getText();
			logger.error("Failed to validate the text. " + expectedText + " not equal to actual text " + actualText
					+ e.getMessage());
			ExtentManager.logFailure(driver, "Compare text", "Text not verified successfully");
		}
		return false;
	}

	public boolean isDisplayed(By by) {
		try {
			applyBorder(by, "green");
			getEelmentDescription(by);
			waitForElementToBeVisible(by);
			logger.info("Element is displayed: " + driver.findElement(by).isDisplayed());
			return driver.findElement(by).isDisplayed();
		} catch (Exception e) {
			applyBorder(by, "red");
			logger.error("Element is not displayed " + e.getMessage());
		}
		return false;
	}

	public void scrollToElement(By by) {
		try {
			JavascriptExecutor js = (JavascriptExecutor) driver;
			js.executeScript("arguments[0].scrollIntoView(true)", by);
			applyBorder(by, "green");
		} catch (Exception e) {
			applyBorder(by, "red");
			System.out.println("Unable to scroll to the element: " + e.getMessage());
		}
	}

	public void jsClick(By by) {
		try {
			applyBorder(by, "green");
			getEelmentDescription(by);
			waitForElementToBeClickable(by);
			JavascriptExecutor js = (JavascriptExecutor) driver;
			js.executeScript("arguments[0].click();", by);
		} catch (Exception e) {
			applyBorder(by, "red");
			logger.error("Unable to click the element using jsclick: " + e.getMessage());
		}
	}

	// Wait until the element is clickable
	public void waitForElementToBeClickable(By by) {
		try {
			applyBorder(by, "green");
			getEelmentDescription(by);
			wait.until(ExpectedConditions.elementToBeClickable(by));
		} catch (Exception e) {
			applyBorder(by, "red");
			logger.error("Element is not clickable:" + e.getMessage());
		}
	}

	public void waitForElementToBeVisible(By by) {
		try {
			applyBorder(by, "green");
			getEelmentDescription(by);
			wait.until(ExpectedConditions.visibilityOfElementLocated(by));
			logger.info("Element is now visible");
		} catch (Exception e) {
			applyBorder(by, "red");
			logger.error("Element is not visible:" + e.getMessage());
		}
	}

	public void waitForPageLoad(int timeOutInSeconds) {
		try {
			logger.info("Waiting for " + timeOutInSeconds + "seconds");
			wait.withTimeout(Duration.ofSeconds(timeOutInSeconds)).until(webDriver -> ((JavascriptExecutor) webDriver)
					.executeScript("return document.readyState").equals("complete"));
		} catch (Exception e) {
			logger.error("Unable to load within timeout " + timeOutInSeconds + "Exceptio: " + e.getMessage());
		}
	}

	// Method to get the element description
	public List<String> getEelmentDescription(By locator) {
		List<String> list = new ArrayList<>();
		try {
			if (driver == null) {
				logger.error("Driver is null");
				throw new IllegalStateException("Driver is null");
			}
			if (locator == null) {
				logger.error("Driver is null");
				throw new IllegalArgumentException("Locator is null");
			}

			list.add(driver.findElement(locator).getDomAttribute("name"));
			list.add(driver.findElement(locator).getDomAttribute("id"));
			list.add(driver.findElement(locator).getText());
			list.add(driver.findElement(locator).getDomAttribute("class"));
			list.add(driver.findElement(locator).getDomAttribute("placeholder"));
			list.removeIf(value -> value == null || value.trim().isEmpty());

			for (String description : list) {
				logger.info("The element description is: " + description);
			}
		} catch (Exception e) {
			logger.error("Unable to get the element description");
		}
		return list;
	}

	// Method to add the border color to the element
	public void applyBorder(By by, String color) {
		try {
			WebElement element = driver.findElement(by);
			String script = "arguments[0].style.border='3px solid " + color + "'";
			JavascriptExecutor js = (JavascriptExecutor) driver;
			js.executeScript(script, element);
			logger.info("Applied border with color " + color + " to element: " + getEelmentDescription(by));
		} catch (Exception e) {
			logger.warn("Failed to apply border to an element: " + getEelmentDescription(by));
			e.printStackTrace();
		}
	}
}
