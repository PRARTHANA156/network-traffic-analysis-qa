package com.nta.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.apache.logging.log4j.*;
import java.util.List;

/**
 * ProtocolAnalysisPage - Page Object for the Protocol Analysis module.
 * Covers protocol hierarchy, decode-as, follow-stream dialogs,
 * and packet detail inspection.
 */
public class ProtocolAnalysisPage extends BasePage {

    private static final Logger log = LogManager.getLogger(ProtocolAnalysisPage.class);

    // ── Locators ─────────────────────────────────────────────────────────────
    private final By protocolHierarchyBtn   = By.id("btn-protocol-hierarchy");
    private final By hierarchyTable         = By.id("protocol-hierarchy-table");
    private final By hierarchyRows          = By.cssSelector("#protocol-hierarchy-table tr.proto-row");
    private final By decodeAsBtn            = By.id("btn-decode-as");
    private final By decodeAsPortInput      = By.id("decode-port-input");
    private final By decodeAsProtocolSelect = By.id("decode-protocol-select");
    private final By decodeAsApplyBtn       = By.id("btn-decode-apply");
    private final By followTcpBtn           = By.id("btn-follow-tcp");
    private final By followUdpBtn           = By.id("btn-follow-udp");
    private final By streamContentArea      = By.id("stream-content");
    private final By packetDetailPanel      = By.id("packet-detail-tree");
    private final By detailExpandAll        = By.id("btn-expand-all-detail");
    private final By layerItems             = By.cssSelector(".packet-detail-layer");
    private final By checksumField          = By.cssSelector("[data-field='checksum']");
    private final By ttlField               = By.cssSelector("[data-field='ip.ttl']");
    private final By srcIpField             = By.cssSelector("[data-field='ip.src']");
    private final By dstIpField             = By.cssSelector("[data-field='ip.dst']");
    private final By srcPortField           = By.cssSelector("[data-field='tcp.srcport']");
    private final By dstPortField           = By.cssSelector("[data-field='tcp.dstport']");
    private final By exportPacketsBtn       = By.id("btn-export-packets");
    private final By exportFormatSelect     = By.id("export-format-select");
    private final By confirmExportBtn       = By.id("btn-confirm-export");

    public ProtocolAnalysisPage(WebDriver driver) {
        super(driver);
    }

    // ── Protocol Hierarchy ───────────────────────────────────────────────────

    /** Open the Protocol Hierarchy Statistics dialog. */
    public void openProtocolHierarchy() {
        log.info("Opening protocol hierarchy dialog");
        click(protocolHierarchyBtn);
        waitForVisible(hierarchyTable);
    }

    /** Return the number of protocol rows shown in the hierarchy. */
    public int getProtocolRowCount() {
        return driver.findElements(hierarchyRows).size();
    }

    /** Check if a protocol name appears in the hierarchy table. */
    public boolean isProtocolPresentInHierarchy(String protocolName) {
        List<WebElement> rows = driver.findElements(hierarchyRows);
        for (WebElement row : rows) {
            if (row.getText().toLowerCase().contains(protocolName.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    // ── Decode As ────────────────────────────────────────────────────────────

    /** Apply a Decode-As rule for a specific port and protocol. */
    public void applyDecodeAs(String port, String protocol) {
        log.info("Applying Decode-As: port={}, protocol={}", port, protocol);
        click(decodeAsBtn);
        type(decodeAsPortInput, port);
        WebElement sel = waitForVisible(decodeAsProtocolSelect);
        new Select(sel).selectByVisibleText(protocol);
        click(decodeAsApplyBtn);
    }

    // ── Follow Stream ────────────────────────────────────────────────────────

    /** Follow the TCP stream of the currently selected packet. */
    public void followTcpStream() {
        log.info("Following TCP stream");
        click(followTcpBtn);
        waitForVisible(streamContentArea);
    }

    /** Follow the UDP stream of the currently selected packet. */
    public void followUdpStream() {
        log.info("Following UDP stream");
        click(followUdpBtn);
        waitForVisible(streamContentArea);
    }

    /** Get the text content from the stream follow dialog. */
    public String getStreamContent() {
        return getText(streamContentArea);
    }

    // ── Packet Detail Inspection ─────────────────────────────────────────────

    /** Expand all layers in the packet detail panel. */
    public void expandAllDetailLayers() {
        log.info("Expanding all packet detail layers");
        click(detailExpandAll);
    }

    /** Return the number of protocol layers shown in packet detail. */
    public int getPacketDetailLayerCount() {
        return driver.findElements(layerItems).size();
    }

    /** Get the value of a specific named field from the packet detail tree. */
    public String getDetailFieldValue(String fieldSelector) {
        return waitForVisible(By.cssSelector(fieldSelector)).getText().trim();
    }

    public String getSourceIp()     { return getText(srcIpField); }
    public String getDestinationIp(){ return getText(dstIpField); }
    public String getSourcePort()   { return getText(srcPortField); }
    public String getDestinationPort() { return getText(dstPortField); }
    public String getTtlValue()     { return getText(ttlField); }
    public String getChecksumValue(){ return getText(checksumField); }

    /** Check whether the packet detail panel is displayed. */
    public boolean isPacketDetailVisible() {
        return isPresent(packetDetailPanel) &&
               driver.findElement(packetDetailPanel).isDisplayed();
    }

    // ── Export ───────────────────────────────────────────────────────────────

    /** Export filtered packets in the specified format (e.g., "CSV", "PCAP"). */
    public void exportPackets(String format) {
        log.info("Exporting packets as: {}", format);
        click(exportPacketsBtn);
        WebElement sel = waitForVisible(exportFormatSelect);
        new Select(sel).selectByVisibleText(format);
        click(confirmExportBtn);
    }
}
