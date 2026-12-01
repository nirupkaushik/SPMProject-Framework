package com.spmproject.utilities;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

public class DBConnection {

	private static final String DB_URL = "jdbc:mysql://localhost:3306/orangehrm";
	private static final String DB_USERNAME = "root";
	private static final String DB_PASSWORD = "";

	public static Connection getdBConnection() {
		try {
			System.out.println("Starting DB Connection...");
			Connection conn = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
			System.out.println("DB Connection Successful");
			return conn;
		} catch (SQLException e) {
			System.out.println("Error while establishing the db connection");
			return null;
		}
	}

	public static Map<String, String> getEmployeeDetails(String employee_id) {
		String query = "Select emp_first_name, emp_middl_name, emp_last_name FROM hs_hr_employee WHERE employee_id="
				+ employee_id;

		Map<String, String> employeeDetails = new HashMap<>();
		try (Connection conn = getdBConnection();
				Statement statement = conn.createStatement();
				ResultSet rs = statement.executeQuery(query)) {
			System.out.println("Executing query " + query);
			if (rs.next()) {
				String firstName = rs.getString("emp_first_name");
				String middleName = rs.getString("emp_middl_name");
				String lastName = rs.getString("emp_last_name");

				employeeDetails.put("firstName", firstName);
				employeeDetails.put("middleName", middleName);
				employeeDetails.put("lastName", lastName);

				System.out.println("Query executed successfully");
			} else {
				System.out.println("Employee details not found");
			}
		} catch (Exception e) {
			System.out.println("Error while executing the query");
			e.printStackTrace();
		}
		return employeeDetails;
	}
}