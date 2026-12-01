package com.spmproject.listners;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.annotations.ITestAnnotation;
import org.testng.internal.annotations.IAnnotationTransformer;

import com.spmproject.utilities.ExtentManager;
import com.spmproject.utilities.RetryAnalyzer;

public class TestListener implements ITestListener , IAnnotationTransformer{

	@Override
	public void onStart(ITestContext context) {
		ExtentManager.initReports();
		System.out.println("Extent Reports initialized");
	}

	@Override
	public void onTestStart(ITestResult result) {

		String testName = result.getMethod().getMethodName();

		System.out.println("Starting test: " + testName);

		ExtentManager.createTest(testName);

		System.out.println("ExtentTest created: " + ExtentManager.getTest());

		ExtentManager.logSteps("Test started: " + testName);
	}

	@Override
	public void onTestSuccess(ITestResult result) {

		if (ExtentManager.getTest() != null) {
			ExtentManager.getTest().pass("Test passed successfully");
		}
	}

	@Override
	public void onTestFailure(ITestResult result) {

		String testName = result.getMethod().getMethodName();

		if (ExtentManager.getTest() == null) {
			System.out.println("ERROR: ExtentTest is NULL in onTestFailure");
			return;
		}

		Throwable throwable = result.getThrowable();

		ExtentManager.getTest().fail(throwable);

		System.out.println("Test failed: " + testName);
	}

	@Override
	public void onTestSkipped(ITestResult result) {

		if (ExtentManager.getTest() != null) {
			ExtentManager.getTest().skip("Test skipped");
		}
	}

	@Override
	public void onFinish(ITestContext context) {

		ExtentManager.endTest();

		System.out.println("Test context finished: " + context.getName());
	}
	
	@Override
	public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
		annotation.setRetryAnalyzer(RetryAnalyzer.class);
	}
}