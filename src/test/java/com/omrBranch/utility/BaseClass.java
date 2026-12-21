// Git Bash practice change
// Conflict test branch change
// Master branch change
// Direct master push practice
package com.omrBranch.utility;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.Set;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.PointerInput.Kind;
import org.openqa.selenium.interactions.PointerInput.MouseButton;
import org.openqa.selenium.interactions.PointerInput.Origin;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

public class BaseClass {

	AndroidDriver driver;
	Alert alert;
	Select select;
	Actions actions;
	JavascriptExecutor executor;
	WebDriverWait wait;

	public void selectDropDownOptions(List<WebElement> elements, String expOption) {

		for (WebElement webElement : elements) {

			String text = webElement.getText();

			if (text.equals(expOption)) {

				webElement.click();

				break;

			}

		}

	}

	public List<WebElement> findElements(By by) {

		List<WebElement> elements = driver.findElements(by);
		return elements;

	}

	public WebElement findElement(By by) {

		WebElement element = driver.findElement(by);
		return element;

	}

	public void launch(String deviceName, String platformName, String platformVersion, String appPackage,
			String appActivity, String automationName, String type) throws MalformedURLException {
		UiAutomator2Options options = new UiAutomator2Options();
		options.setUdid(deviceName);
		options.setPlatformName(platformName);
		options.setPlatformVersion(platformVersion);
		options.setAutomationName(automationName);

		switch (type.toUpperCase()) {
		case "APP":

			options.setAppPackage(appPackage);
			options.setAppActivity(appActivity);

			break;

		case "Browser":

			options.withBrowserName("Chrome");

			break;

		default:

			throw new IllegalArgumentException("Invalid Execution Type: " + type);

		}

		URL url = URI.create("http://127.0.0.1:4723/").toURL();

		driver = new AndroidDriver(url, options);

	}

	public void swipe() {
		Dimension size = driver.manage().window().getSize();

		int height = size.getHeight();
		int width = size.getWidth();
		int centerX = width / 2;
		int startY = height * (int) 0.8;
		int endY = height * (int) 0.2;

		PointerInput input = new PointerInput(Kind.TOUCH, "finger1");

		Sequence sequence = new Sequence(input, 1);

		sequence.addAction(input.createPointerMove(Duration.ofSeconds(0), Origin.viewport(), centerX, startY));
		sequence.addAction(input.createPointerDown(MouseButton.LEFT.asArg()));
		sequence.addAction(input.createPointerMove(Duration.ofSeconds(1), Origin.viewport(), centerX, endY));
		sequence.addAction(input.createPointerUp(MouseButton.LEFT.asArg()));
		List<Sequence> asList = Arrays.asList(sequence);
		RemoteWebDriver remoteWebDriver = (RemoteWebDriver) driver;
		remoteWebDriver.perform(asList);

	}

	public void swipeToElement(By by) {

		List<WebElement> elements = driver.findElements(by);
		while (elements.size() == 0) {
			swipe();
			elements = driver.findElements(by);

		}

	}

	public byte[] screenShot() {
		TakesScreenshot screenshot = (TakesScreenshot) driver;

		byte[] screenshotAs = screenshot.getScreenshotAs(OutputType.BYTES);
		return screenshotAs;

	}

	public String getProjectPath() {
		String path = System.getProperty("user.dir");
		return path;

	}

	public String getPropertyFileValue(String key) throws IOException {
		Properties properties = new Properties();

		FileInputStream fileInputStream = new FileInputStream(
				getProjectPath() + "\\src\\test\\resources\\config\\config.properties");

		properties.load(fileInputStream);

		String value = properties.getProperty(key);
		return value;

	}

	public void dragAndDrop(WebElement source, WebElement dest) {
		actions = new Actions(driver);
		actions.dragAndDrop(source, dest);

	}

	public void visiblityOfElement(int secs, WebElement element) {
		wait = new WebDriverWait(driver, Duration.ofSeconds(secs));
		wait.until(ExpectedConditions.visibilityOf(element));

	}

	public void visiblityOfElement(WebElement element) {
		wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		wait.until(ExpectedConditions.visibilityOf(element));

	}

	public void implicitWait(int secs) {
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(secs));
	}

	public void implicitWait() {
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(30));
	}

	public void switchToWindow() {
		String windowHandle = driver.getWindowHandle();
		Set<String> windowHandles = driver.getWindowHandles();

		for (String eachWindowId : windowHandles) {

			if (!windowHandle.equals(eachWindowId)) {

				driver.switchTo().window(eachWindowId);

				break;

			}

		}

	}

	public void screenshot(WebElement element, File dest) throws IOException {
		File source = element.getScreenshotAs(OutputType.FILE);
		FileUtils.copyFile(source, dest);
	}

	public void screenshot(File dest) throws IOException {
		TakesScreenshot screenshot = (TakesScreenshot) driver;
		File source = screenshot.getScreenshotAs(OutputType.FILE);

		FileUtils.copyFile(source, dest);

	}

	public void sendkeysElementJs(WebElement element, String data) {

		executor = (JavascriptExecutor) driver;
		executor.executeScript("arguments[0].setAttribute('value'," + data + ")", element);

	}

	public List<String> getAllOptionsText(WebElement element) {
		List<String> allOptionsText = new ArrayList<>();

		select = new Select(element);

		List<WebElement> options = select.getOptions();

		for (WebElement webElement : options) {

			String text = webElement.getText();

			System.out.println(text);

			allOptionsText.add(text);

		}
		return allOptionsText;

	}

	public void selectOptionByIndex(WebElement element, int index) {
		visiblityOfElement(element);

		select = new Select(element);
		select.selectByIndex(index);
	}

	public void selectOptionByText(WebElement element, String text) {
		visiblityOfElement(element);

		select = new Select(element);
		select.selectByVisibleText(text);

	}

	public void selectOptionByValue(WebElement element, String text) {
		visiblityOfElement(element);

		select = new Select(element);
		select.selectByValue(text);

	}

	public void enterApplicationUrl(String url) {
		driver.get(url);
	}
	
	public void maximizeWindow() {
		
		driver.manage().window().maximize();
		
		
		
	}
	
	
	public void isDisplayedElement() {
		
		
		
	}
	
	
	
	public void sendKeysElementEnter(WebElement element) {
		
		visiblityOfElement(element);
		
	//	if (isDisplayedElement(element)) {
			
		}
		
		
	}
	

