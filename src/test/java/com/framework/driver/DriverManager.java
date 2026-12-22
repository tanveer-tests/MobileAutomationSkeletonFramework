package com.framework.driver;

import com.framework.config.Config;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;

/** One AppiumDriver per thread, so scenarios can run in parallel later. */
public final class DriverManager {

    private static final Logger LOG = LoggerFactory.getLogger(DriverManager.class);
    private static final ThreadLocal<AppiumDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static void start() {
        String platform = Config.get("platform").toLowerCase();
        URL server = serverUrl();
        LOG.info("Starting {} session on {}", platform, server);
        DRIVER.set(switch (platform) {
            case "android" -> new AndroidDriver(server, new UiAutomator2Options()
                    .setDeviceName(Config.get("android.deviceName"))
                    .setApp(Config.get("android.app")));
            case "ios" -> new IOSDriver(server, new XCUITestOptions()
                    .setDeviceName(Config.get("ios.deviceName"))
                    .setPlatformVersion(Config.get("ios.platformVersion"))
                    .setApp(Config.get("ios.app")));
            default -> throw new IllegalArgumentException("Unsupported platform: " + platform);
        });
    }

    public static AppiumDriver get() {
        AppiumDriver driver = DRIVER.get();
        if (driver == null) throw new IllegalStateException("Driver not started; DriverManager.start() must run first");
        return driver;
    }

    public static boolean isStarted() {
        return DRIVER.get() != null;
    }

    public static void quit() {
        AppiumDriver driver = DRIVER.get();
        if (driver == null) return;
        try {
            driver.quit();
        } finally {
            DRIVER.remove();
        }
    }

    private static URL serverUrl() {
        try {
            return URI.create(Config.get("appium.url")).toURL();
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new IllegalStateException("Invalid appium.url: " + Config.get("appium.url"), e);
        }
    }
}
