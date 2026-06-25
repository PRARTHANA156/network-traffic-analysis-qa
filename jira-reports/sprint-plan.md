# Sprint Planning & Test Management
## Network Traffic Analysis QA Project

---

## Project Overview

| Field | Detail |
|---|---|
| Project | Network Traffic Analysis (NTA) – Wireshark UI |
| Methodology | Agile / Scrum |
| Tools | Wireshark · Selenium WebDriver · JUnit 5 · JIRA |
| Sprints Covered | Sprint 1, Sprint 2, Sprint 3 |
| Total Test Cases | 42 |
| Automation Coverage | UI regression via Selenium + JUnit |
| Total Defects Logged | 17 |

---

## Sprint 1 — Foundation & Display Filters

**Goal:** Establish test infrastructure and validate core display filter functionality.

**Duration:** 2 weeks  
**Sprint Capacity:** 40 story points

### User Stories

| Story ID | Title | Points | Status |
|---|---|---|---|
| NTA-US-01 | As a QA engineer I can set up Selenium + JUnit framework | 5 | Done |
| NTA-US-02 | As a tester I can verify display filter syntax validation | 8 | Done |
| NTA-US-03 | As a tester I can verify protocol-based filtering (TCP/UDP/HTTP) | 8 | Done |
| NTA-US-04 | As a tester I can validate boundary values for port filters | 5 | Done |
| NTA-US-05 | As a tester I can verify compound filter operators (AND/OR/NOT) | 5 | Done |
| NTA-US-06 | As a tester I can document defects in JIRA with packet captures | 3 | Done |

**Total:** 34 points

### Sprint 1 Test Cases

| TC ID | Title | Type | Priority | Result |
|---|---|---|---|---|
| TC-FILTER-001 | Valid protocol filter 'tcp' | Functional | High | Pass |
| TC-FILTER-002 | Valid protocol filter 'udp' | Functional | High | Pass |
| TC-FILTER-003 | Filter by source IP | Functional | Medium | Pass |
| TC-FILTER-004 | Filter by TCP destination port 443 | Functional | Medium | Pass |
| TC-FILTER-005 | Compound AND filter | Functional | Medium | Pass |
| TC-FILTER-006 | Compound OR filter | Functional | Medium | Pass |
| TC-FILTER-007 | Negation filter !arp | Functional | Low | Pass |
| TC-FILTER-008 | Malformed syntax rejected | Black-box | High | Pass |
| TC-FILTER-009 | Clearing filter restores packets | Functional | High | Pass |
| TC-FILTER-010 | BVA – Minimum port (0) | Boundary Value | Medium | Pass |
| TC-FILTER-011 | BVA – Maximum port (65535) | Boundary Value | Medium | Pass |
| TC-FILTER-012 | BVA – Port 65536 out-of-range rejected | Boundary Value | High | Fail → NTA-117 |

**Defects raised this sprint:** NTA-101, NTA-110, NTA-117

### Sprint 1 Retrospective Notes
- **What went well:** JUnit 5 parameterized tests saved significant time for protocol filter variations.
- **What to improve:** Need earlier environment setup — Selenium WebDriver configuration took 1.5 days.
- **Action:** Create shared `TestBase` class (done) to speed up setup in Sprint 2.

---

## Sprint 2 — Traffic Visualization & Protocol Analysis

**Goal:** Validate the traffic visualization dashboard and protocol analysis modules.

**Duration:** 2 weeks  
**Sprint Capacity:** 40 story points

### User Stories

| Story ID | Title | Points | Status |
|---|---|---|---|
| NTA-US-07 | As a user I can view a real-time I/O traffic chart | 8 | Done |
| NTA-US-08 | As a user I can see protocol statistics during capture | 5 | Done |
| NTA-US-09 | As a user I can open protocol hierarchy dialog | 5 | Done |
| NTA-US-10 | As a user I can follow TCP/UDP streams | 8 | Done |
| NTA-US-11 | As a user I can apply Decode-As rules | 5 | Done |
| NTA-US-12 | As a user I can export filtered packet sets | 3 | Done |

**Total:** 34 points

### Sprint 2 Test Cases

| TC ID | Title | Type | Priority | Result |
|---|---|---|---|---|
| TC-VIZ-001 | Dashboard page loads with correct title | Functional | High | Pass |
| TC-VIZ-002 | I/O traffic chart canvas rendered | Functional | High | Fail → NTA-103 |
| TC-VIZ-003 | Chart legend present | Functional | Medium | Fail → NTA-111 |
| TC-VIZ-004 | Protocol statistics panel visible | Functional | Medium | Pass |
| TC-VIZ-005 | Packet count increases during capture | Functional | High | Pass |
| TC-VIZ-006 | Packet count freezes after stop | Functional | Medium | Pass |
| TC-VIZ-007 | I/O Graph dialog opens | Functional | Medium | Pass |
| TC-VIZ-008 | Expert Information dialog opens | Functional | Low | Fail → NTA-115 |
| TC-VIZ-009 | No error alert on initial load | Black-box | High | Pass |
| TC-VIZ-010 | Filter updates chart visualization | Functional | High | Fail → NTA-103 |
| TC-PROTO-001 | Protocol hierarchy dialog opens | Functional | High | Pass |
| TC-PROTO-002 | Protocol hierarchy lists protocols | Functional | Medium | Pass |
| TC-PROTO-003 | Core protocols in hierarchy | Functional | Medium | Fail → NTA-107 |
| TC-PROTO-004 | Packet detail panel visible | Functional | High | Pass |
| TC-PROTO-005 | Expand all detail layers | Functional | Medium | Pass |
| TC-PROTO-006 | Source IP field populated | Functional | High | Pass |
| TC-PROTO-007 | Follow TCP Stream opens dialog | Functional | High | Fail → NTA-108 |
| TC-PROTO-008 | Follow UDP Stream opens dialog | Functional | High | Pass |
| TC-PROTO-009 | Decode-As rule applied | Functional | Medium | Fail → NTA-113 |
| TC-PROTO-010 | Export packets as CSV | Functional | Medium | Fail → NTA-112 |

**Defects raised this sprint:** NTA-102, NTA-103, NTA-107, NTA-108, NTA-112, NTA-113, NTA-115

### Sprint 2 Retrospective Notes
- **What went well:** Selenium Page Object Model made refactoring quick when selectors changed.
- **What to improve:** More complex integration tests need dedicated test data (pcap files).
- **Action:** Add sample pcap files to `/wireshark-configs/` folder for Sprint 3 replay testing.

---

## Sprint 3 — Wireless Capture & Regression

**Goal:** Validate wireless packet capture module and run full UI regression suite.

**Duration:** 2 weeks  
**Sprint Capacity:** 40 story points

### User Stories

| Story ID | Title | Points | Status |
|---|---|---|---|
| NTA-US-13 | As a user I can enable monitor mode on a wireless adapter | 8 | Done |
| NTA-US-14 | As a user I can filter wireless traffic by SSID/BSSID | 5 | Done |
| NTA-US-15 | As a user I can configure WPA decryption keys | 5 | Done |
| NTA-US-16 | As a user I can select specific 802.11 channels | 5 | Done |
| NTA-US-17 | Regression run: re-test all Sprint 1 + Sprint 2 test cases | 8 | Done |
| NTA-US-18 | Document and close resolved defects | 3 | In Progress |

**Total:** 34 points

### Sprint 3 Test Cases

| TC ID | Title | Type | Priority | Result |
|---|---|---|---|---|
| TC-WLAN-001 | Wireless tab loads without error | Functional | High | Pass |
| TC-WLAN-002 | Monitor mode can be enabled | Functional | High | Fail → NTA-104 |
| TC-WLAN-003 | Channel selection updates frequency label | Functional | Medium | Pass |
| TC-WLAN-004 | Beacon frames detected in capture | Functional | High | Pass |
| TC-WLAN-005 | SSID filter reduces visible frames | Functional | High | Pass |
| TC-WLAN-006 | BSSID filter limits frames | Functional | Medium | Fail → NTA-114 |
| TC-WLAN-007 | Channel hopping toggle | Functional | Low | Pass |
| TC-WLAN-008 | WLAN statistics panel visible | Functional | Medium | Pass |
| TC-WLAN-009 | WPA decryption key added | Functional | High | Fail → NTA-106 |
| TC-WLAN-010 | Multiple WPA keys added | Functional | Medium | Pass |
| TC-WLAN-011 | BVA – Minimum capture buffer (1MB) | Boundary Value | Medium | Pass |
| TC-WLAN-012 | Standard 2.4GHz channel frequencies | Boundary Value | Medium | Fail → NTA-105 |

**Regression results (re-run of Sprint 1 + 2 critical cases):**
- 22 critical/high cases re-run
- 19 passed (86%)
- 3 remained failed (NTA-109, NTA-116, NTA-103 – not yet fixed by dev)

**Defects raised this sprint:** NTA-104, NTA-105, NTA-106, NTA-109, NTA-114, NTA-116

### Sprint 3 Retrospective Notes
- **What went well:** Automated regression in JUnit 5 ran 22 tests in under 8 minutes.
- **What to improve:** Wireless tests require physical hardware — consider a mock/stub layer.
- **Action:** Create a mock WirelessInterface stub for CI environments without physical adapters.

---

## Defect Summary by Sprint

| Sprint | Defects Raised | Critical | Major | Minor |
|---|---|---|---|---|
| Sprint 1 | 3 | 0 | 2 | 1 |
| Sprint 2 | 7 | 0 | 4 | 3 |
| Sprint 3 | 7 | 1 | 4 | 2 |
| **Total** | **17** | **1** | **10** | **6** |

---

## Test Metrics Summary

| Metric | Value |
|---|---|
| Total test cases designed | 42 |
| Test cases automated | 32 (76%) |
| Manual test cases | 10 (24%) |
| Pass rate (latest run) | 71% (30/42) |
| Open defects | 17 |
| Defects with pcap evidence | 11 |
| Average defects per sprint | 5.7 |
| Regression time (automated) | ~8 minutes for 32 tests |
| Manual re-test time saved (vs 3 sprints) | ~14 hours |
