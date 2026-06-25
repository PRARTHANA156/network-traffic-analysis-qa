package com.nta.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;
import org.apache.logging.log4j.*;

/**
 * WirelessPage - Page Object for the Wireless Packet Capture module.
 * Covers channel selection, SSID filtering, 802.11 packet capture,
 * WPA decryption key management, and WLAN statistics.
 */
public class WirelessPage extends BasePage {

    private static final Logger log = LogManager.getLogger(WirelessPage.class);

    // ── Locators ─────────────────────────────────────────────────────────────
    private final By wirelessInterfaceSelect = By.id("wireless-interface-select");
    private final By channelSelect           = By.id("channel-select");
    private final By channelHopToggle        = By.id("chk-channel-hop");
    private final By monitorModeBtn          = By.id("btn-enable-monitor-mode");
    private final By monitorModeStatus       = By.id("monitor-mode-status");
    private final By ssidFilterInput         = By.id("ssid-filter-input");
    private final By bssidFilterInput        = By.id("bssid-filter-input");
    private final By applyWirelessFilterBtn  = By.id("btn-apply-wireless-filter");
    private final By wlanStartCaptureBtn     = By.id("btn-wlan-start-capture");
    private final By wlanStopCaptureBtn      = By.id("btn-wlan-stop-capture");
    private final By wlanPacketTable         = By.id("wlan-packet-table");
    private final By beaconFrameRows         = By.cssSelector(".wlan-row-beacon");
    private final By probeRequestRows        = By.cssSelector(".wlan-row-probe-req");
    private final By dataFrameRows           = By.cssSelector(".wlan-row-data");
    private final By wlanStatsPanel          = By.id("wlan-statistics");
    private final By signalStrengthCol       = By.cssSelector(".col-signal-strength");
    private final By wpaKeyInput             = By.id("wpa-decryption-key-input");
    private final By addWpaKeyBtn            = By.id("btn-add-wpa-key");
    private final By keyListTable            = By.id("decryption-key-list");
    private final By wlanPacketCountLabel    = By.id("wlan-packet-count");
    private final By channelFrequencyLabel   = By.id("channel-frequency-label");
    private final By captureBufferInput      = By.id("capture-buffer-size");

    public WirelessPage(WebDriver driver) {
        super(driver);
    }

    // ── Interface & Channel ──────────────────────────────────────────────────

    /** Select the wireless adapter to capture from. */
    public void selectWirelessInterface(String interfaceName) {
        log.info("Selecting wireless interface: {}", interfaceName);
        WebElement sel = waitForVisible(wirelessInterfaceSelect);
        new Select(sel).selectByVisibleText(interfaceName);
    }

    /** Select the 802.11 channel to capture on. */
    public void selectChannel(String channel) {
        log.info("Setting channel: {}", channel);
        WebElement sel = waitForVisible(channelSelect);
        new Select(sel).selectByVisibleText(channel);
    }

    /** Enable or disable channel hopping mode. */
    public void setChannelHopping(boolean enable) {
        WebElement toggle = waitForVisible(channelHopToggle);
        if (toggle.isSelected() != enable) {
            toggle.click();
        }
    }

    /** Enable monitor mode for the selected adapter. */
    public void enableMonitorMode() {
        log.info("Enabling monitor mode");
        click(monitorModeBtn);
        waitForVisible(monitorModeStatus);
    }

    /** Get the monitor mode status text. */
    public String getMonitorModeStatus() {
        return getText(monitorModeStatus);
    }

    /** Get the frequency label for the currently selected channel. */
    public String getChannelFrequency() {
        return getText(channelFrequencyLabel);
    }

    // ── Filters ──────────────────────────────────────────────────────────────

    /** Filter captured packets by SSID. */
    public void filterBySSID(String ssid) {
        log.info("Filtering by SSID: {}", ssid);
        type(ssidFilterInput, ssid);
        click(applyWirelessFilterBtn);
    }

    /** Filter captured packets by BSSID (access point MAC address). */
    public void filterByBSSID(String bssid) {
        log.info("Filtering by BSSID: {}", bssid);
        type(bssidFilterInput, bssid);
        click(applyWirelessFilterBtn);
    }

    // ── Capture ──────────────────────────────────────────────────────────────

    /** Start the wireless packet capture. */
    public void startWlanCapture() {
        log.info("Starting WLAN capture");
        click(wlanStartCaptureBtn);
        waitForVisible(wlanPacketTable);
    }

    /** Stop the wireless packet capture. */
    public void stopWlanCapture() {
        log.info("Stopping WLAN capture");
        click(wlanStopCaptureBtn);
    }

    /** Set the ring buffer capture size in MB. */
    public void setCaptureBufferSizeMB(int mb) {
        type(captureBufferInput, String.valueOf(mb));
    }

    // ── Packet Inspection ────────────────────────────────────────────────────

    /** Return count of 802.11 beacon frames in the capture. */
    public int getBeaconFrameCount() {
        return driver.findElements(beaconFrameRows).size();
    }

    /** Return count of probe request frames. */
    public int getProbeRequestCount() {
        return driver.findElements(probeRequestRows).size();
    }

    /** Return count of data frames. */
    public int getDataFrameCount() {
        return driver.findElements(dataFrameRows).size();
    }

    /** Get total WLAN packet count from the label. */
    public int getWlanPacketCount() {
        String raw = getText(wlanPacketCountLabel).replaceAll("[^0-9]", "");
        return raw.isEmpty() ? 0 : Integer.parseInt(raw);
    }

    /** Check if signal-strength column data is visible. */
    public boolean isSignalStrengthDataPresent() {
        return isPresent(signalStrengthCol) &&
               !driver.findElements(signalStrengthCol).isEmpty();
    }

    /** Check if WLAN statistics panel is displayed. */
    public boolean isWlanStatsPanelVisible() {
        return isPresent(wlanStatsPanel) &&
               driver.findElement(wlanStatsPanel).isDisplayed();
    }

    // ── WPA Decryption ───────────────────────────────────────────────────────

    /** Add a WPA pre-shared key for packet decryption. */
    public void addWpaDecryptionKey(String key) {
        log.info("Adding WPA decryption key");
        type(wpaKeyInput, key);
        click(addWpaKeyBtn);
        waitForVisible(keyListTable);
    }

    /** Return count of configured decryption keys. */
    public int getDecryptionKeyCount() {
        return driver.findElements(By.cssSelector("#decryption-key-list tr.key-row")).size();
    }
}
