
package com.spmproject.utilities;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

public class ExtentManager {

	private static ExtentReports extentReport;
	private static ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();
	private static Map<Long, WebDriver> driverMap = new HashMap<>();

	// Register webdriver for current thread
	public static void registerDriver(WebDriver driver) {
		driverMap.put(Thread.currentThread().threadId(), driver);
	}

	public static synchronized ExtentReports initReports() {

		if (extentReport == null) {
			String reportPath = System.getProperty("user.dir") + "/src/test/resources/ExtentReport/ExtentReport.html";

			ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);

			spark.config().setDocumentTitle("SPM Automation Report");
			spark.config().setReportName("SPM Test Execution");
			spark.config().setTheme(Theme.DARK);

			extentReport = new ExtentReports();

			extentReport.attachReporter(spark);

			extentReport.setSystemInfo("Operating System", System.getProperty("os.name"));
			extentReport.setSystemInfo("Java Version", System.getProperty("java.version"));
			extentReport.setSystemInfo("Project", "SPM Project");
			extentReport.setSystemInfo("Automation Tool", "Selenium");
			extentReport.setSystemInfo("Testing Framework", "TestNG");
		}
		return extentReport;
	}

	// Start the test
	public static synchronized ExtentTest createTest(String testName) {
		ExtentTest test = initReports().createTest(testName);
		extentTest.set(test);
		return test;
	}

	// Get current thread's test
	public static synchronized ExtentTest getTest() {
		return extentTest.get();
	}

	// Method to get the name of the current test
	public static String getTestName() {
		ExtentTest currentTest = getTest();
		if (currentTest != null) {
			return currentTest.getModel().getName();
		} else {
			return "No test is currently active for this thread";
		}
	}

	// Log a step
	public static void logSteps(String info) {
		ExtentTest test = getTest();

		if (test != null) {
			test.info(info);
		} else {
			System.out.println("WARNING: ExtentTest is NULL. " + info);
		}
	}

	// Log a step validation with screenshot
	public static void logStepWithScreenShot(WebDriver driver, String logMessage, String screenShotMessage) {
		getTest().pass(logMessage);

		// Screenshot
		attachScreenShot(driver, screenShotMessage);
	}

	public static synchronized String takeScreenshot(WebDriver driver, String screenShotName) {

		try {
			TakesScreenshot ts = (TakesScreenshot) driver;
			File sourcePath = ts.getScreenshotAs(OutputType.FILE);
			String timeStamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-SSS").format(new Date());
			String screenshotDirectory = System.getProperty("user.dir") + "/src/test/resources/ScreenShots/";

			File directory = new File(screenshotDirectory);
			directory.mkdirs();

			String destinationPath = screenshotDirectory + screenShotName + "_" + timeStamp + ".png";

			File finalPath = new File(destinationPath);

			FileUtils.copyFile(sourcePath, finalPath);

			return convertToBase64(finalPath);

		} catch (Exception e) {
			e.printStackTrace();
			return "Failed to take screenshot";
		}
	}

	private static String convertToBase64(File screenShotFile) {
		String base64Format = "";
		try {
			byte[] fileContent = FileUtils.readFileToByteArray(screenShotFile);
			base64Format = Base64.getEncoder().encodeToString(fileContent);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		// Conversion
		return base64Format;
	}

	// Attach screenshot to report using base64
	private static void attachScreenShot(WebDriver driver, String message) {

		try {
			String screenShotBase64 = takeScreenshot(driver, getTestName());
			if (!screenShotBase64.isEmpty()) {

				getTest().info(message, com.aventstack.extentreports.MediaEntityBuilder
						.createScreenCaptureFromBase64String(screenShotBase64).build());

			} else {
				getTest().warning("Screenshot could not be captured");
			}
		} catch (Exception e) {
			getTest().fail("Failed to attach screenshot: " + message);
		}
	}

	// Log a failure
	public static void logFailure(WebDriver driver, String logMessage, String screenShotMessage) {
		String colourMessage = String.format("<span style='colour:red;'>%s</span>", logMessage);
		getTest().fail(colourMessage);
		attachScreenShot(driver, screenShotMessage);
	}

	// Log a failure
	public static void logSkip(WebDriver driver, String logMessage, String screenShotMessage) {
		getTest().skip(logMessage);
	}

	public static void endTest() {
		extentTest.remove();
	}

	// End the test
	public static synchronized void flushReports() {

		System.out.println("========== EXTENT REPORT FLUSH ==========");

		if (extentReport == null) {
			System.out.println("ERROR: extentReport is NULL");
			return;
		}

		extentReport.flush();

		String reportPath = System.getProperty("user.dir") + "/src/test/resources/ExtentReport/ExtentReport.html";

		File reportFile = new File(reportPath);

		System.out.println("Report path: " + reportFile.getAbsolutePath());
		System.out.println("Report exists: " + reportFile.exists());

		if (reportFile.exists()) {
			System.out.println("Report size: " + reportFile.length() + " bytes");
		}
	}

}
