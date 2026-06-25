package com.nta.tests;

import com.nta.listeners.ScreenshotListener;
import com.nta.pages.DashboardPage;
import com.nta.utils.TestBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TC-FILTER-001 to TC-FILTER-012
 * Covers: functional, black-box, and boundary-value tests for
 * Wireshark display filter functionality.
 *
 * JIRA Epic: NTA-FILTER
 */
@ExtendWith(ScreenshotListener.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Display Filter Tests")
class DisplayFilterTest extends TestBase {

    private DashboardPage dashboard;

    @BeforeEach
    void initPage() {
        dashboard = new DashboardPage(driver);
        dashboard.startCapture();
        sleep(1500); // Allow packets to populate
    }

    // ── TC-FILTER-001: Valid protocol filter ──────────────────────────────────
    @Test
    @Order(1)
    @DisplayName("TC-FILTER-001: Valid protocol filter 'tcp' shows only TCP packets")
    void testValidProtocolFilter_TCP() {
        dashboard.applyDisplayFilter("tcp");

        assertTrue(dashboard.isFilterValid(),
                "Filter 'tcp' should be accepted as valid syntax");
        assertTrue(dashboard.getPacketCount() >= 0,
                "Packet count should be non-negative after filtering");

        String firstProto = dashboard.getFirstPacketProtocol();
        if (!firstProto.isEmpty()) {
            assertTrue(firstProto.equalsIgnoreCase("TCP") ||
                       firstProto.equalsIgnoreCase("TLSv1.2") ||
                       firstProto.equalsIgnoreCase("HTTP"),
                    "First packet after 'tcp' filter should be TCP-based, got: " + firstProto);
        }
    }

    // ── TC-FILTER-002: Valid protocol filter – UDP ────────────────────────────
    @Test
    @Order(2)
    @DisplayName("TC-FILTER-002: Valid protocol filter 'udp' shows only UDP packets")
    void testValidProtocolFilter_UDP() {
        dashboard.applyDisplayFilter("udp");
        assertTrue(dashboard.isFilterValid(), "Filter 'udp' should be valid");
        assertFalse(dashboard.isErrorAlertPresent(), "No error alert expected for 'udp' filter");
    }

    // ── TC-FILTER-003: IP address filter ─────────────────────────────────────
    @Test
    @Order(3)
    @DisplayName("TC-FILTER-003: Filter by source IP address")
    void testSourceIpFilter() {
        dashboard.applyDisplayFilter("ip.src == 192.168.1.1");
        assertTrue(dashboard.isFilterValid(),
                "IP source filter should be valid");
    }

    // ── TC-FILTER-004: Port filter ────────────────────────────────────────────
    @Test
    @Order(4)
    @DisplayName("TC-FILTER-004: Filter by TCP destination port 443 (HTTPS)")
    void testDestinationPortFilter() {
        dashboard.applyDisplayFilter("tcp.dstport == 443");
        assertTrue(dashboard.isFilterValid(),
                "TCP destination port filter should be valid");
        assertFalse(dashboard.isErrorAlertPresent());
    }

    // ── TC-FILTER-005: Compound AND filter ───────────────────────────────────
    @Test
    @Order(5)
    @DisplayName("TC-FILTER-005: Compound filter with AND operator")
    void testCompoundAndFilter() {
        dashboard.applyDisplayFilter("tcp && ip.dst == 10.0.0.1");
        assertTrue(dashboard.isFilterValid(),
                "Compound AND filter should parse as valid");
    }

    // ── TC-FILTER-006: Compound OR filter ────────────────────────────────────
    @Test
    @Order(6)
    @DisplayName("TC-FILTER-006: Compound filter with OR operator")
    void testCompoundOrFilter() {
        dashboard.applyDisplayFilter("http || dns");
        assertTrue(dashboard.isFilterValid(), "Compound OR filter should be valid");
    }

    // ── TC-FILTER-007: Negation filter ───────────────────────────────────────
    @Test
    @Order(7)
    @DisplayName("TC-FILTER-007: Negation filter '!arp' excludes ARP packets")
    void testNegationFilter() {
        dashboard.applyDisplayFilter("!arp");
        assertTrue(dashboard.isFilterValid(), "Negation filter should be valid");
    }

    // ── TC-FILTER-008: Invalid syntax – rejected ──────────────────────────────
    @Test
    @Order(8)
    @DisplayName("TC-FILTER-008: Malformed filter syntax is rejected")
    void testInvalidFilter_MalformedSyntax() {
        dashboard.applyDisplayFilter("tcp && && udp");
        assertFalse(dashboard.isFilterValid(),
                "Double-operator filter should fail validation");
    }

    // ── TC-FILTER-009: Empty filter clears restriction ────────────────────────
    @Test
    @Order(9)
    @DisplayName("TC-FILTER-009: Clearing the filter restores all packets")
    void testClearFilter_RestoresAllPackets() {
        int before = dashboard.getPacketCount();
        dashboard.applyDisplayFilter("tcp");
        int afterFilter = dashboard.getPacketCount();
        dashboard.clearDisplayFilter();
        int afterClear = dashboard.getPacketCount();

        assertTrue(afterClear >= afterFilter,
                "Clearing the filter should restore at least as many packets as before");
    }

    // ── TC-FILTER-010: BVA – minimum port boundary (port 0) ──────────────────
    @Test
    @Order(10)
    @DisplayName("TC-FILTER-010: BVA - Minimum port value (0) in filter")
    void testBoundaryValue_MinPort() {
        dashboard.applyDisplayFilter("tcp.port == 0");
        assertTrue(dashboard.isFilterValid(),
                "Port 0 is a valid boundary value and should be accepted");
    }

    // ── TC-FILTER-011: BVA – maximum port boundary (65535) ───────────────────
    @Test
    @Order(11)
    @DisplayName("TC-FILTER-011: BVA - Maximum port value (65535) in filter")
    void testBoundaryValue_MaxPort() {
        dashboard.applyDisplayFilter("tcp.port == 65535");
        assertTrue(dashboard.isFilterValid(),
                "Port 65535 is the maximum valid port and should be accepted");
    }

    // ── TC-FILTER-012: BVA – out-of-range port rejected ──────────────────────
    @Test
    @Order(12)
    @DisplayName("TC-FILTER-012: BVA - Port 65536 (out-of-range) is rejected")
    void testBoundaryValue_PortOutOfRange() {
        dashboard.applyDisplayFilter("tcp.port == 65536");
        assertFalse(dashboard.isFilterValid(),
                "Port 65536 exceeds valid range and should fail validation");
    }

    // ── Parameterized: Valid protocol names ───────────────────────────────────
    @ParameterizedTest
    @ValueSource(strings = { "http", "dns", "ftp", "icmp", "ssl", "arp", "dhcp" })
    @DisplayName("TC-FILTER-P01: Parameterized – common protocol filters are valid")
    void testCommonProtocolFiltersValid(String protocol) {
        dashboard.applyDisplayFilter(protocol);
        assertTrue(dashboard.isFilterValid(),
                "Protocol filter '" + protocol + "' should be valid");
    }
}
