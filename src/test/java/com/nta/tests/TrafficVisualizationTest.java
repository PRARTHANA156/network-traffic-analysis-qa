package com.nta.tests;

import com.nta.listeners.ScreenshotListener;
import com.nta.pages.DashboardPage;
import com.nta.utils.TestBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TC-VIZ-001 to TC-VIZ-010
 * Covers: traffic visualization dashboard, I/O graph, chart legend,
 * protocol statistics panel, and expert information dialog.
 *
 * JIRA Epic: NTA-VISUAL
 */
@ExtendWith(ScreenshotListener.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Traffic Visualization Tests")
class TrafficVisualizationTest extends TestBase {

    private DashboardPage dashboard;

    @BeforeEach
    void initPage() {
        dashboard = new DashboardPage(driver);
    }

    // ── TC-VIZ-001: Dashboard loads correctly ─────────────────────────────────
    @Test
    @Order(1)
    @DisplayName("TC-VIZ-001: Dashboard page loads with correct title")
    void testDashboardPageLoads() {
        String title = dashboard.getPageTitle();
        assertTrue(title != null && !title.isEmpty(),
                "Page title should not be empty");
        assertTrue(title.toLowerCase().contains("wireshark") ||
                   title.toLowerCase().contains("network") ||
                   title.toLowerCase().contains("traffic"),
                "Page title should reference the NTA application, got: " + title);
    }

    // ── TC-VIZ-002: Traffic chart renders ────────────────────────────────────
    @Test
    @Order(2)
    @DisplayName("TC-VIZ-002: I/O traffic chart canvas is rendered on the dashboard")
    void testTrafficChartRendered() {
        dashboard.startCapture();
        sleep(2000);
        assertTrue(dashboard.isTrafficChartVisible(),
                "The traffic visualization chart canvas should be visible");
    }

    // ── TC-VIZ-003: Chart legend present ─────────────────────────────────────
    @Test
    @Order(3)
    @DisplayName("TC-VIZ-003: Chart legend is displayed alongside the traffic chart")
    void testChartLegendPresent() {
        dashboard.startCapture();
        sleep(2000);
        assertTrue(dashboard.isChartLegendPresent(),
                "Chart legend should be present to identify data series");
    }

    // ── TC-VIZ-004: Protocol statistics panel ────────────────────────────────
    @Test
    @Order(4)
    @DisplayName("TC-VIZ-004: Protocol statistics panel is visible")
    void testProtocolStatsPanelVisible() {
        dashboard.startCapture();
        sleep(2000);
        assertTrue(dashboard.isProtocolStatsPanelVisible(),
                "Protocol statistics panel should display protocol breakdown");
    }

    // ── TC-VIZ-005: Packet count updates ─────────────────────────────────────
    @Test
    @Order(5)
    @DisplayName("TC-VIZ-005: Packet count increases during active capture")
    void testPacketCountIncreasesDuringCapture() {
        dashboard.startCapture();
        sleep(1000);
        int countAt1s = dashboard.getPacketCount();
        sleep(3000);
        int countAt4s = dashboard.getPacketCount();
        dashboard.stopCapture();

        assertTrue(countAt4s >= countAt1s,
                "Packet count should not decrease during capture. Before=" +
                countAt1s + " After=" + countAt4s);
    }

    // ── TC-VIZ-006: Capture stop freezes count ───────────────────────────────
    @Test
    @Order(6)
    @DisplayName("TC-VIZ-006: Packet count freezes when capture is stopped")
    void testPacketCountFreezesOnStop() {
        dashboard.startCapture();
        sleep(2000);
        dashboard.stopCapture();
        int countAfterStop = dashboard.getPacketCount();
        sleep(2000);
        int countAfterWait = dashboard.getPacketCount();

        assertEquals(countAfterStop, countAfterWait,
                "Packet count should not change after capture is stopped");
    }

    // ── TC-VIZ-007: I/O Graph opens ──────────────────────────────────────────
    @Test
    @Order(7)
    @DisplayName("TC-VIZ-007: I/O Graph dialog opens successfully")
    void testIOGraphOpens() {
        dashboard.startCapture();
        sleep(1500);
        assertDoesNotThrow(() -> dashboard.openIOGraph(),
                "Opening the I/O Graph should not throw an exception");
    }

    // ── TC-VIZ-008: Expert Information dialog opens ───────────────────────────
    @Test
    @Order(8)
    @DisplayName("TC-VIZ-008: Expert Information dialog can be opened")
    void testExpertInfoOpens() {
        dashboard.startCapture();
        sleep(1500);
        assertDoesNotThrow(() -> dashboard.openExpertInfo(),
                "Opening Expert Information should not throw");
    }

    // ── TC-VIZ-009: No error on initial load ──────────────────────────────────
    @Test
    @Order(9)
    @DisplayName("TC-VIZ-009: No error alert on dashboard initial load")
    void testNoErrorOnLoad() {
        assertFalse(dashboard.isErrorAlertPresent(),
                "No error alert should appear on dashboard initial load");
    }

    // ── TC-VIZ-010: Filtered view updates chart ──────────────────────────────
    @Test
    @Order(10)
    @DisplayName("TC-VIZ-010: Applying a display filter updates the visualization")
    void testFilterUpdatesVisualization() {
        dashboard.startCapture();
        sleep(2000);
        int totalCount = dashboard.getPacketCount();

        dashboard.applyDisplayFilter("tcp");
        sleep(1000);
        int filteredCount = dashboard.getPacketCount();

        // After TCP filter the chart should still be visible
        assertTrue(dashboard.isTrafficChartVisible(),
                "Traffic chart should remain visible after filter");

        // Filtered count should be ≤ total
        assertTrue(filteredCount <= totalCount,
                "TCP-filtered count (" + filteredCount +
                ") should be ≤ total (" + totalCount + ")");
    }
}
