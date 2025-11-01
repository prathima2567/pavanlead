package reporting;

import com.aventstack.extentreports.*;
import com.aventstack.extentreports.markuputils.*;
import org.testng.*;

import java.util.concurrent.ConcurrentHashMap;

public class ExtentTestNGListener implements ITestListener {
    private static final ConcurrentHashMap<Long, ExtentTest> testMap = new ConcurrentHashMap<>();
    private static final ThreadLocal<ExtentTest> testThread = new ThreadLocal<>();

    private static ExtentReports extent = ExtentManager.getReporter();

    public static ExtentTest getTest() {
        return testThread.get();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String name = result.getMethod().getMethodName();
        ExtentTest test = extent.createTest(name)
                .assignCategory(result.getTestClass().getName());
        testThread.set(test);
        testMap.put(Thread.currentThread().getId(), test);
        test.info(MarkupHelper.createLabel("Test Started: " + name, ExtentColor.BLUE));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        getTest().pass(MarkupHelper.createLabel("PASSED", ExtentColor.GREEN));
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest t = getTest();
        t.fail(result.getThrowable());
        Object path = result.getAttribute("screenshotPath");
        if (path != null) {
            try {
                t.addScreenCaptureFromPath(path.toString(), "Failure Screenshot");
            } catch (Exception ignored) {}
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        getTest().skip(MarkupHelper.createLabel("SKIPPED", ExtentColor.ORANGE));
    }

    @Override
    public void onFinish(ITestContext context) {
        extent.flush();
    }
}
