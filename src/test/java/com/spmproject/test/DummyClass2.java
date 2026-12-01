package com.spmproject.test;

import org.openqa.selenium.By;
import org.testng.annotations.*;

import com.spmproject.base.BaseClass;

public class DummyClass2 extends BaseClass {

	@Test
	public void dummyTest() {
		String title = getDriver().getTitle();
		assert title.equals("OrangeHRM") : "Test failed : Title not matching";

		getDriver().findElement(By.xpath("//input[@name='username']")).sendKeys(prop.getProperty("username"));
		System.out.println("Test passed : Title is matching");
	}
}
