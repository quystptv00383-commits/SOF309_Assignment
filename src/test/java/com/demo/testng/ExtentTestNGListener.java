package com.demo.testng;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Ghi Extent Report cho bo TestNG: target/extent-reports/testng-report.html
 */
public class ExtentTestNGListener implements ITestListener, ISuiteListener {
    private final ExtentReports extent = new ExtentReports();
    private final ThreadLocal<ExtentTest> current = new ThreadLocal<>();

    @Override
    public void onStart(ISuite suite) {
        ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-reports/testng-report.html");
        spark.config().setReportName("Mini Shop - TestNG Servlet Report");
        extent.attachReporter(spark);
    }

    @Override
    public void onTestStart(ITestResult result) {
        String name = result.getMethod().getDescription() != null
                ? result.getMethod().getDescription() : result.getName();
        ExtentTest test = extent.createTest(name).assignCategory(result.getMethod().getGroups());
        test.info(result.getTestClass().getRealClass().getSimpleName() + "." + result.getName());
        current.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        current.get().pass("PASS");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        current.get().fail(result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        if (current.get() == null) {
            onTestStart(result);
        }
        current.get().skip("SKIPPED");
    }

    @Override
    public void onFinish(ISuite suite) {
        extent.flush();
    }
}
