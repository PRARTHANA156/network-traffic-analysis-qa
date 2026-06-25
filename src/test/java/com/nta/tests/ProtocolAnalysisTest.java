package com.nta.tests;

import com.nta.listeners.ScreenshotListener;
import com.nta.pages.DashboardPage;
import com.nta.pages.ProtocolAnalysisPage;
import com.nta.utils.TestBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TC-PROTO-001 to TC-PROTO-010
 * Covers: protocol hierarchy, Decode-As, Follow-Stream (TCP/UDP),
 * packet detail tree inspection, field validation (IP, TCP),
 * and packet export.
 *
 * JIRA Epic: NTA-PROTO
 */
@ExtendWith(ScreenshotListener.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Protocol Analysis Tests")
class ProtocolAnalysisTest extends TestBase {

    private DashboardPage       dashboard;
    private ProtocolAnalysisPage protoPage;

    @BeforeEach
    void initPages() {
        dashboard = new DashboardPage(driver);
        protoPage = new ProtocolAnalysisPage(driver);
        dashboard.startCapture();
        sleep(2000);
        dashboard.stopCapture();
    }

    // ── TC-PROTO-001: Protocol hierarchy dialog opens ─────────────────────────
    @Test
    @Order(1)
    @DisplayName("TC-PROTO-001: Protocol hierarchy dialog opens successfully")
    void testProtocolHierarchyOpens() {
        assertDoesNotThrow(() -> protoPage.openProtocolHierarchy(),
                "Opening protocol hierarchy should not throw");
    }

    // ── TC-PROTO-002: Protocol hierarchy shows rows ───────────────────────────
    @Test
    @Order(2)
    @DisplayName("TC-PROTO-002: Protocol hierarchy dialog lists at least one protocol")
    void testProtocolHierarchyHasRows() {
        protoPage.openProtocolHierarchy();
        int rows = protoPage.getProtocolRowCount();
        assertTrue(rows >= 1,
                "Protocol hierarchy should list at least one protocol, found: " + rows);
    }

    // ── TC-PROTO-003: Ethernet/IP present in hierarchy ───────────────────────
    @ParameterizedTest
    @ValueSource(strings = { "Ethernet", "Internet Protocol" })
    @Order(3)
    @DisplayName("TC-PROTO-003: Core protocols appear in hierarchy")
    void testCoreProtocolsInHierarchy(String protocol) {
        protoPage.openProtocolHierarchy();
        assertTrue(protoPage.isProtocolPresentInHierarchy(protocol),
                "Protocol hierarchy should contain: " + protocol);
    }

    // ── TC-PROTO-004: Packet detail panel visible ─────────────────────────────
    @Test
    @Order(4)
    @DisplayName("TC-PROTO-004: Packet detail panel is visible after capture")
    void testPacketDetailPanelVisible() {
        assertTrue(protoPage.isPacketDetailVisible(),
                "Packet detail panel should be visible after capture");
    }

    // ── TC-PROTO-005: Expand all layers in detail tree ───────────────────────
    @Test
    @Order(5)
    @DisplayName("TC-PROTO-005: All packet detail layers can be expanded")
    void testExpandAllDetailLayers() {
        assertDoesNotThrow(() -> protoPage.expandAllDetailLayers(),
                "Expanding all detail layers should not throw");
        int layerCount = protoPage.getPacketDetailLayerCount();
        assertTrue(layerCount >= 2,
                "Expanded packet detail should show at least 2 protocol layers (Ethernet + IP)");
    }

    // ── TC-PROTO-006: Source IP field populated ───────────────────────────────
    @Test
    @Order(6)
    @DisplayName("TC-PROTO-006: Source IP address field is populated in packet detail")
    void testSourceIpFieldPopulated() {
        protoPage.expandAllDetailLayers();
        String srcIp = protoPage.getSourceIp();
        assertNotNull(srcIp, "Source IP should not be null");
        assertFalse(srcIp.isEmpty(), "Source IP field should not be empty");
        // Very basic IPv4 pattern check
        assertTrue(srcIp.matches("\\d+\\.\\d+\\.\\d+\\.\\d+") || srcIp.contains(":"),
                "Source IP should be a valid IPv4 or IPv6 address, got: " + srcIp);
    }

    // ── TC-PROTO-007: Follow TCP stream ──────────────────────────────────────
    @Test
    @Order(7)
    @DisplayName("TC-PROTO-007: Follow TCP Stream opens stream content dialog")
    void testFollowTcpStream() {
        dashboard.applyDisplayFilter("tcp");
        sleep(500);
        assertDoesNotThrow(() -> protoPage.followTcpStream(),
                "Following TCP stream should not throw");
        String content = protoPage.getStreamContent();
        assertNotNull(content, "Stream content should not be null");
    }

    // ── TC-PROTO-008: Follow UDP stream ──────────────────────────────────────
    @Test
    @Order(8)
    @DisplayName("TC-PROTO-008: Follow UDP Stream opens stream content dialog")
    void testFollowUdpStream() {
        dashboard.applyDisplayFilter("udp");
        sleep(500);
        assertDoesNotThrow(() -> protoPage.followUdpStream(),
                "Following UDP stream should not throw");
    }

    // ── TC-PROTO-009: Decode-As rule applied ─────────────────────────────────
    @Test
    @Order(9)
    @DisplayName("TC-PROTO-009: Decode-As rule can be applied for a custom port")
    void testDecodeAsRule() {
        assertDoesNotThrow(() -> protoPage.applyDecodeAs("8080", "HTTP"),
                "Applying a Decode-As rule should not throw an exception");
    }

    // ── TC-PROTO-010: Packet export as CSV ───────────────────────────────────
    @Test
    @Order(10)
    @DisplayName("TC-PROTO-010: Packets can be exported in CSV format")
    void testExportPacketsAsCSV() {
        assertDoesNotThrow(() -> protoPage.exportPackets("CSV"),
                "Exporting packets as CSV should not throw");
    }
}
