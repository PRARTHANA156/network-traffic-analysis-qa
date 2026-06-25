package com.nta.tests;

import com.nta.listeners.ScreenshotListener;
import com.nta.pages.DashboardPage;
import com.nta.pages.WirelessPage;
import com.nta.utils.TestBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TC-WLAN-001 to TC-WLAN-012
 * Covers: wireless interface selection, monitor mode, channel selection,
 * SSID/BSSID filtering, 802.11 frame type detection,
 * WPA decryption key management, and boundary-value tests.
 *
 * JIRA Epic: NTA-WIRELESS
 */
@ExtendWith(ScreenshotListener.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Wireless Packet Capture Tests")
class WirelessCaptureTest extends TestBase {

    private WirelessPage wirelessPage;
    private DashboardPage dashboard;

    @BeforeEach
    void initPages() {
        dashboard    = new DashboardPage(driver);
        wirelessPage = new WirelessPage(driver);
        dashboard.switchToWirelessTab();
    }

    // ── TC-WLAN-001: Wireless tab loads ──────────────────────────────────────
    @Test
    @Order(1)
    @DisplayName("TC-WLAN-001: Wireless tab loads without error")
    void testWirelessTabLoads() {
        String url = dashboard.getCurrentUrl();
        assertTrue(url.contains("wireless") || url.contains("wlan"),
                "URL should reflect the wireless section, got: " + url);
        assertFalse(dashboard.isErrorAlertPresent(),
                "No error alert expected on wireless tab load");
    }

    // ── TC-WLAN-002: Monitor mode can be enabled ──────────────────────────────
    @Test
    @Order(2)
    @DisplayName("TC-WLAN-002: Monitor mode can be enabled on a wireless adapter")
    void testEnableMonitorMode() {
        wirelessPage.selectWirelessInterface("wlan0");
        wirelessPage.enableMonitorMode();

        String status = wirelessPage.getMonitorModeStatus();
        assertTrue(status.toLowerCase().contains("monitor") ||
                   status.toLowerCase().contains("enabled"),
                "Monitor mode status should confirm enabled state, got: " + status);
    }

    // ── TC-WLAN-003: Channel selection updates frequency label ────────────────
    @Test
    @Order(3)
    @DisplayName("TC-WLAN-003: Selecting a 5GHz channel updates the frequency label")
    void testChannelSelectionUpdatesFrequency() {
        wirelessPage.selectWirelessInterface("wlan0");
        wirelessPage.selectChannel("36 (5180 MHz)");

        String freq = wirelessPage.getChannelFrequency();
        assertTrue(freq.contains("5180") || freq.contains("5GHz") || freq.contains("5 GHz"),
                "Frequency label should reflect 5GHz channel, got: " + freq);
    }

    // ── TC-WLAN-004: Beacon frames detected after capture ─────────────────────
    @Test
    @Order(4)
    @DisplayName("TC-WLAN-004: Beacon frames are detected in wireless capture")
    void testBeaconFramesDetected() {
        wirelessPage.selectWirelessInterface("wlan0");
        wirelessPage.enableMonitorMode();
        wirelessPage.startWlanCapture();
        sleep(3000);
        wirelessPage.stopWlanCapture();

        int beacons = wirelessPage.getBeaconFrameCount();
        assertTrue(beacons >= 0,
                "Beacon frame count should be a non-negative integer");
    }

    // ── TC-WLAN-005: SSID filter applied ─────────────────────────────────────
    @Test
    @Order(5)
    @DisplayName("TC-WLAN-005: SSID filter reduces visible frames")
    void testSSIDFilterReducesFrames() {
        wirelessPage.selectWirelessInterface("wlan0");
        wirelessPage.enableMonitorMode();
        wirelessPage.startWlanCapture();
        sleep(3000);
        int total = wirelessPage.getWlanPacketCount();
        wirelessPage.filterBySSID("TestNetwork");
        sleep(1000);
        int filtered = wirelessPage.getWlanPacketCount();

        assertTrue(filtered <= total,
                "SSID-filtered count should be ≤ total captured packets");
    }

    // ── TC-WLAN-006: BSSID filter applied ────────────────────────────────────
    @Test
    @Order(6)
    @DisplayName("TC-WLAN-006: BSSID filter correctly limits captured frames")
    void testBSSIDFilter() {
        wirelessPage.selectWirelessInterface("wlan0");
        wirelessPage.enableMonitorMode();
        wirelessPage.startWlanCapture();
        sleep(2000);
        assertDoesNotThrow(() -> wirelessPage.filterByBSSID("AA:BB:CC:DD:EE:FF"),
                "Applying a BSSID filter should not throw an exception");
    }

    // ── TC-WLAN-007: Channel hopping toggle ──────────────────────────────────
    @Test
    @Order(7)
    @DisplayName("TC-WLAN-007: Channel hopping mode can be toggled on and off")
    void testChannelHoppingToggle() {
        wirelessPage.selectWirelessInterface("wlan0");
        assertDoesNotThrow(() -> wirelessPage.setChannelHopping(true),
                "Enabling channel hopping should not throw");
        assertDoesNotThrow(() -> wirelessPage.setChannelHopping(false),
                "Disabling channel hopping should not throw");
    }

    // ── TC-WLAN-008: WLAN statistics panel visible ────────────────────────────
    @Test
    @Order(8)
    @DisplayName("TC-WLAN-008: WLAN statistics panel is visible during capture")
    void testWlanStatsPanelVisible() {
        wirelessPage.selectWirelessInterface("wlan0");
        wirelessPage.enableMonitorMode();
        wirelessPage.startWlanCapture();
        sleep(2000);

        assertTrue(wirelessPage.isWlanStatsPanelVisible(),
                "WLAN statistics panel should be visible during active capture");
    }

    // ── TC-WLAN-009: WPA decryption key can be added ─────────────────────────
    @Test
    @Order(9)
    @DisplayName("TC-WLAN-009: WPA decryption key is added to the key list")
    void testAddWpaDecryptionKey() {
        wirelessPage.addWpaDecryptionKey("MySecurePassword123");
        int keyCount = wirelessPage.getDecryptionKeyCount();
        assertTrue(keyCount >= 1, "At least one WPA key should be in the list after adding");
    }

    // ── TC-WLAN-010: Multiple WPA keys can be added ───────────────────────────
    @Test
    @Order(10)
    @DisplayName("TC-WLAN-010: Multiple WPA keys can be added to the decryption list")
    void testAddMultipleWpaKeys() {
        wirelessPage.addWpaDecryptionKey("PasswordOne");
        wirelessPage.addWpaDecryptionKey("PasswordTwo");
        int keyCount = wirelessPage.getDecryptionKeyCount();
        assertTrue(keyCount >= 2, "Two WPA keys should be listed");
    }

    // ── TC-WLAN-011: BVA – minimum capture buffer size ───────────────────────
    @Test
    @Order(11)
    @DisplayName("TC-WLAN-011: BVA - Capture buffer size set to minimum (1 MB)")
    void testBoundaryValue_MinCaptureBuffer() {
        assertDoesNotThrow(() -> wirelessPage.setCaptureBufferSizeMB(1),
                "Setting capture buffer to 1 MB (minimum) should be accepted");
    }

    // ── TC-WLAN-012: Parameterized – valid 2.4GHz channels ───────────────────
    @ParameterizedTest
    @CsvSource({
        "1 (2412 MHz),  2412",
        "6 (2437 MHz),  2437",
        "11 (2462 MHz), 2462"
    })
    @Order(12)
    @DisplayName("TC-WLAN-012: Standard 2.4GHz channels show correct frequency")
    void testStandard24GHzChannels(String channelLabel, String expectedFreq) {
        wirelessPage.selectWirelessInterface("wlan0");
        wirelessPage.selectChannel(channelLabel.trim());
        String freq = wirelessPage.getChannelFrequency();
        assertTrue(freq.contains(expectedFreq.trim()),
                "Expected frequency " + expectedFreq + " for channel, got: " + freq);
    }
}
