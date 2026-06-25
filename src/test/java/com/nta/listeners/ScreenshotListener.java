package com.nta.listeners;

import com.nta.utils.TestBase;
import org.junit.jupiter.api.extension.*;
import org.apache.logging.log4j.*;

/**
 * ScreenshotListener – JUnit 5 extension that takes a screenshot automatically
 * whenever a test fails.
 *
 * Register on test classes:
 *   {@code @ExtendWith(ScreenshotListener.class)}
 *
 * Or globally via {@code src/test/resources/junit-platform.properties}:
 *   {@code junit.jupiter.extensions.autodetection.enabled=true}
 */
public class ScreenshotListener implements TestWatcher {

    private static final Logger log = LogManager.getLogger(ScreenshotListener.class);

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        String testName = context.getDisplayName();
        log.warn("TEST FAILED: {}", testName);
        log.warn("Cause: {}", cause.getMessage());

        try {
            String path = TestBase.captureScreenshot(testName);
            if (path != null) {
                log.info("Failure screenshot: {}", path);
            }
        } catch (Exception e) {
            log.error("Could not capture screenshot for failed test '{}': {}", testName, e.getMessage());
        }
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        log.info("TEST PASSED: {}", context.getDisplayName());
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        log.warn("TEST ABORTED: {}", context.getDisplayName());
    }

    @Override
    public void testDisabled(ExtensionContext context, java.util.Optional<String> reason) {
        log.info("TEST DISABLED: {} — {}", context.getDisplayName(), reason.orElse("no reason"));
    }
}
