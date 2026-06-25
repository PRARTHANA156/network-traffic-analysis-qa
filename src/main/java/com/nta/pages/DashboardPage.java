package com.nta.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;
import org.apache.logging.log4j.*;

/**
 * DashboardPage - Page Object for the Wireshark Web Dashboard.
 * Covers the main traffic visualization panel, interface selector,
 * and capture controls.
 */
public class DashboardPage extends BasePage {

    private static final Logger log = LogManager.getLogger(DashboardPage.class);

    // ── Locators ─────────────────────────────────────────────────────────────
    private final By captureStartBtn        = By.id("btn-capture-start");
    private final By captureStopBtn         = By.id("btn-capture-stop");
    private final By interfaceDropdown      = By.id("capture-interface-select");
    private final By packetTableBody        = By.cssSelector("#packet-list tbody");
    private final By packetRowFirst         = By.cssSelector("#packet-list tbody tr:first-child");
    private final By packetCountLabel       = By.id("packet-count");
    private final By filterInputBar         = By.id("display-filter-input");
    private final By filterApplyBtn         = By.id("btn-apply-filter");
    private final By filterClearBtn         = By.id("btn-clear-filter");
    private final By filterStatusMsg        = By.id("filter-status");
    private final By trafficChartCanvas     = By.id("traffic-chart");
    private final By chartLegend            = By.cssSelector(".chart-legend");
    private final By protocolStatsPanel     = By.id("protocol-statistics");
    private final By ioGraphBtn             = By.id("btn-io-graph");
    private final By expertInfoBtn          = By.id("btn-expert-info");
    private final By errorAlert             = By.cssSelector(".alert-error");
    private final By loadingSpinner         = By.id("loading-spinner");
    private final By wirelessTabBtn         = By.id("tab-wireless");
    private final By captureOptionsModal    = By.id("capture-options-modal");
    private final By promiscuousModeToggle  = By.id("chk-promiscuous-mode");
    private final By captureFilterInput     = By.id("capture-filter-input");
    private final By saveOptionsBtn         = By.id("btn-save-capture-options");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    // ── Capture Controls ─────────────────────────────────────────────────────

    /** Click the Start Capture button. */
    public void startCapture() {
        log.info("Starting packet capture");
        click(captureStartBtn);
    }

    /** Click the Stop Capture button. */
    public void stopCapture() {
        log.info("Stopping packet capture");
        click(captureStopBtn);
    }

    /** Select a network interface by visible text. */
    public void selectInterface(String interfaceName) {
        log.info("Selecting interface: {}", interfaceName);
        WebElement dropdown = waitForVisible(interfaceDropdown);
        new Select(dropdown).selectByVisibleText(interfaceName);
    }

    /** Open capture options modal and configure promiscuous mode. */
    public void setCaptureOptions(boolean promiscuous, String captureFilter) {
        log.info("Opening capture options, promiscuous={}", promiscuous);
        click(By.id("btn-capture-options"));
        waitForVisible(captureOptionsModal);

        WebElement toggle = waitForVisible(promiscuousModeToggle);
        if (toggle.isSelected() != promiscuous) {
            toggle.click();
        }

        if (captureFilter != null && !captureFilter.isEmpty()) {
            type(captureFilterInput, captureFilter);
        }
        click(saveOptionsBtn);
    }

    // ── Display Filter ───────────────────────────────────────────────────────

    /** Apply a Wireshark-style display filter. */
    public void applyDisplayFilter(String filterExpression) {
        log.info("Applying display filter: {}", filterExpression);
        type(filterInputBar, filterExpression);
        click(filterApplyBtn);
        waitForFilterStatus();
    }

    /** Clear the active display filter. */
    public void clearDisplayFilter() {
        log.info("Clearing display filter");
        click(filterClearBtn);
    }

    /** Get the status message shown after filter application. */
    public String getFilterStatusMessage() {
        return getText(filterStatusMsg);
    }

    /** Check whether filter status indicates valid syntax. */
    public boolean isFilterValid() {
        WebElement status = waitForVisible(filterStatusMsg);
        String cls = status.getAttribute("class");
        return cls != null && cls.contains("filter-valid");
    }

    private void waitForFilterStatus() {
        waitForVisible(filterStatusMsg);
    }

    // ── Packet Table ─────────────────────────────────────────────────────────

    /** Return the total packet count shown in the UI. */
    public int getPacketCount() {
        String raw = getText(packetCountLabel).replaceAll("[^0-9]", "");
        return raw.isEmpty() ? 0 : Integer.parseInt(raw);
    }

    /** Check whether the packet list table has any rows. */
    public boolean hasPackets() {
        return isPresent(packetRowFirst);
    }

    /** Get the protocol of the first packet row (column 5). */
    public String getFirstPacketProtocol() {
        WebElement row = waitForVisible(packetRowFirst);
        java.util.List<WebElement> cells = row.findElements(By.tagName("td"));
        return cells.size() >= 5 ? cells.get(4).getText().trim() : "";
    }

    // ── Traffic Visualization ────────────────────────────────────────────────

    /** Verify the I/O graph canvas is rendered. */
    public boolean isTrafficChartVisible() {
        return isPresent(trafficChartCanvas) &&
               waitForVisible(trafficChartCanvas).isDisplayed();
    }

    /** Open the I/O Graph window. */
    public void openIOGraph() {
        log.info("Opening I/O Graph");
        click(ioGraphBtn);
    }

    /** Open the Expert Information dialog. */
    public void openExpertInfo() {
        log.info("Opening Expert Information");
        click(expertInfoBtn);
    }

    /** Check whether the chart legend section is present. */
    public boolean isChartLegendPresent() {
        return isPresent(chartLegend);
    }

    /** Check whether the protocol statistics panel is visible. */
    public boolean isProtocolStatsPanelVisible() {
        return isPresent(protocolStatsPanel) &&
               driver.findElement(protocolStatsPanel).isDisplayed();
    }

    // ── Wireless ─────────────────────────────────────────────────────────────

    /** Switch to the Wireless tab. */
    public void switchToWirelessTab() {
        log.info("Switching to Wireless tab");
        click(wirelessTabBtn);
    }

    // ── Error Handling ───────────────────────────────────────────────────────

    /** Return true if an error alert is displayed on the dashboard. */
    public boolean isErrorAlertPresent() {
        return isPresent(errorAlert);
    }

    /** Get the error alert message text. */
    public String getErrorAlertText() {
        return getText(errorAlert);
    }
}
