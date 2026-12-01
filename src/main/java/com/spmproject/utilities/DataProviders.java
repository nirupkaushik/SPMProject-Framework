package com.spmproject.utilities;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.*;

import org.testng.annotations.DataProvider;

public class DataProviders {

	private static final String File_Path = System.getProperty("user.dir")
			+ "/src/test/resources/testdata/TestData.xlsx";

	@DataProvider(name = "validLoginData")
	private static Object[][] validLoginData() throws FileNotFoundException, IOException {
		return getSheetData("ValidLoginData");
	}

	@DataProvider(name = "inValidLoginData")
	private static Object[][] inValidLoginData() throws FileNotFoundException, IOException {
		return getSheetData("InvalidLoginData");
	}

	private static Object[][] getSheetData(String sheetName) throws FileNotFoundException, IOException {
		List<String[]> sheetData = ExcelReaderUtility.getSheetData(File_Path, sheetName);

		Object[][] data = new Object[sheetData.size()][sheetData.get(0).length];

		for (int i = 0; i < data.length; i++) {
			data[i] = sheetData.get(i);

		}
		return data;
	}
}
