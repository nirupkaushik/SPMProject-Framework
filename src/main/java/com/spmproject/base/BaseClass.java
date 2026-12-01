package com.spmproject.base;

import java.io.*;
import java.time.Duration;
import java.util.Properties;
import java.util.concurrent.locks.LockSupport;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.annotations.*;
import com.spmproject.actiondriver.ActionDriver;
import com.spmproject.utilities.ExtentManager;
import com.spmproject.utilities.LoggerManager;

public class BaseClass {

	protected static Properties prop;
	// protected static WebDriver driver;
	// private static ActionDriver actionDriver;
	public static final Logger logger = LoggerManager.getLogger(BaseClass.class);

	private static ThreadLocal<WebDriver> driver = new ThreadLocal<>();
	private static ThreadLocal<ActionDriver> actionDriver = new ThreadLocal<>();

	// Gets the driver
	public static WebDriver getDriver() {
		if (driver.get() == null) {
			System.out.println("Webdriver is not initialized");
			throw new IllegalStateException("Webdriver is not initialized");
		}
		return driver.get();
	}

	// Gets the driver
	public static ActionDriver getActionDriver() {
		if (actionDriver.get() == null) {
			System.out.println("ActionDriver is not initialized");
			throw new IllegalStateException("ActionDriver is not initialized");
		}
		return actionDriver.get();
	}

	// Gets the properties
	public static Properties getProp() {
		return prop;
	}

	@BeforeMethod
	public synchronized void setup() throws IOException {
		logger.info("Setting up webdriver for " + this.getClass().getSimpleName());
		loadConfig();
		launchBrowser();
		configureBrowser();
		staticWait(5);

		/*
		 * if (actionDriver == null) { actionDriver = new ActionDriver(driver);
		 * System.out.println("Action driver is initiated"); }
		 */

		// Initialize action driver for the current thread
		actionDriver.set(new ActionDriver(getDriver()));
		logger.info("Action driver is initialized successfully");
	}

	@BeforeSuite
	public void loadConfig() throws IOException {
		// Load the configuration file
		FileInputStream fis = new FileInputStream("src/main/resources/config.properties");
		prop = new Properties();
		prop.load(fis);
		logger.info("config.properties file loaded");

		// Start extent report
		// ExtentManager.initReports();
		// logger.info("Extent report initialized in BeforeSuite"); - This has been
		// implemented in test listener class
	}

	private void launchBrowser() {
		switch (prop.getProperty("browser").trim().toLowerCase()) {

		case "chrome":

			// Create ChromeOptions
			ChromeOptions options = new ChromeOptions();
			options.addArguments("--headless"); // Run
			options.addArguments("--disable-gpu");
			options.addArguments("--window-size=1920,1080");
			options.addArguments("--disable-notifications");
			options.addArguments("--no-sandbox");
			options.addArguments("--disable-dev-shm-usage");

			driver.set(new ChromeDriver(options));
			ExtentManager.registerDriver(getDriver());
			logger.info("Chrome browser launched");
			break;

		case "firefox":
			driver.set(new FirefoxDriver());
			ExtentManager.registerDriver(getDriver());
			logger.info("Firefox browser launched");
			break;

		case "edge":
			driver.set(new EdgeDriver());
			ExtentManager.registerDriver(getDriver());
			logger.info("Edge browser launched");
			break;

		default:
			throw new IllegalArgumentException("Browser not supported: " + prop.getProperty("browser"));
		}
	}

	private void configureBrowser() {
		// Implicit wait or global wait
		int implicitWait = Integer.parseInt(prop.getProperty("implicitWait"));
		getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
		logger.info("Implicit wait initialized");

		// Maximize the driver
		getDriver().manage().window().maximize();
		logger.info("Page maximized");

		// Navigate to the url
		try {
			getDriver().get(prop.getProperty("url"));
			logger.info("URL loaded");
		} catch (Exception e) {
			logger.error("Failed to load URL");
			System.out.println("Failed to navigate to the url" + e.getMessage());
		}
	}

	@AfterMethod
	public synchronized void tearDown() {
		try {
			if (driver.get() != null) {
				driver.get().quit();
				logger.info("Driver instance closed successfully");
			}

		} catch (Exception e) {
			logger.error("Failed to close driver", e);

		} finally {
			driver.remove();
			actionDriver.remove();
		}
	}

	@AfterSuite
	public void flushExtentReport() {
		ExtentManager.flushReports();
		logger.info("Flushed extent reports successfully");
	}

	// Works like thread.sleep
	public void staticWait(int seconds) {
		logger.info("Waiting for " + seconds + " seconds");
		LockSupport.parkNanos(Duration.ofSeconds(seconds).toNanos());
	}

}
