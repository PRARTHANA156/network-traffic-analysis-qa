# Network Traffic Analysis — QA & Testing Suite

Tools: Wireshark · Selenium WebDriver · JUnit 5 · JIRA  
Methodology:Agile / Scrum (3 sprints)

---

## Project Summary

This repository contains the complete QA automation suite for a Wireshark-based
Network Traffic Analysis (NTA) web application. It covers:

- 42 test cases across functional, black-box, and boundary-value categories
- Selenium WebDriver + JUnit 5 automated UI regression tests
- 4 modules tested: Display Filters · Traffic Visualization · Protocol Analysis · Wireless Capture
- 17 defects logged in JIRA with severity classification and packet-capture evidence
- 3 Agile sprints of test planning, execution, and retrospectives

---

## Project Structure

```
network-traffic-qa/
├── pom.xml                          ← Maven build & dependency config
├── run-tests.sh                     ← Test runner script
│
├── src/
│   ├── main/java/com/nta/pages/     ← Page Object Model classes
│   │   ├── BasePage.java            ← Common WebDriver utilities
│   │   ├── DashboardPage.java       ← Traffic dashboard & filter bar
│   │   ├── ProtocolAnalysisPage.java← Protocol hierarchy, follow-stream, export
│   │   └── WirelessPage.java        ← 802.11 capture, SSID/BSSID filters, WPA
│   │
│   └── test/java/com/nta/
│       ├── tests/
│       │   ├── DisplayFilterTest.java       ← TC-FILTER-001 → TC-FILTER-012 + P01
│       │   ├── TrafficVisualizationTest.java← TC-VIZ-001    → TC-VIZ-010
│       │   ├── WirelessCaptureTest.java     ← TC-WLAN-001   → TC-WLAN-012
│       │   └── ProtocolAnalysisTest.java    ← TC-PROTO-001  → TC-PROTO-010
│       ├── utils/
│       │   └── TestBase.java        ← WebDriver setup/teardown, screenshots
│       └── listeners/
│           └── ScreenshotListener.java  ← Auto-screenshot on test failure
│
├── jira-reports/
│   ├── defect-log.csv               ← 17 defects with steps & evidence refs
│   └── sprint-plan.md               ← Sprint 1–3 user stories, test results, retros
│
└── wireshark-configs/
    └── display-filter-reference.md  ← Filter syntax cheat sheet & test mapping


---

## Prerequisites

| Requirement | Version |
|---|---|
| Java JDK | 11+ |
| Maven | 3.8+ |
| Chrome or Firefox | Latest stable |

---

## Running Tests

```bash
# Make runner executable
chmod +x run-tests.sh

# Run all tests (headed browser)
./run-tests.sh all

# Run only display filter tests, headless
./run-tests.sh filter --headless

# Run wireless tests in Firefox
./run-tests.sh wireless --browser=firefox

# Run all + generate Allure HTML report
./run-tests.sh all --headless --report

# Point to a remote/staging environment
./run-tests.sh all --url=http://staging.nta.internal:8080
```

### Run via Maven directly

```bash
mvn test -Dtest=DisplayFilterTest -Dbrowser=chrome -Dheadless=true
```

---

## Test Coverage

### Display Filter Tests (TC-FILTER-*)

| TC ID | Scenario | Test Type |
|---|---|---|
| TC-FILTER-001 | Valid protocol: tcp | Functional |
| TC-FILTER-002 | Valid protocol: udp | Functional |
| TC-FILTER-003 | Filter by source IP | Functional |
| TC-FILTER-004 | Filter by destination port | Functional |
| TC-FILTER-005 | Compound AND filter | Black-box |
| TC-FILTER-006 | Compound OR filter | Black-box |
| TC-FILTER-007 | Negation filter !arp | Functional |
| TC-FILTER-008 | Malformed syntax rejected | Black-box |
| TC-FILTER-009 | Clear filter restores packets | Functional |
| TC-FILTER-010 | BVA – port 0 (min) | Boundary Value |
| TC-FILTER-011 | BVA – port 65535 (max) | Boundary Value |
| TC-FILTER-012 | BVA – port 65536 (invalid) | Boundary Value |
| TC-FILTER-P01 | Parameterized: 7 common protocols | Functional |

### Traffic Visualization Tests (TC-VIZ-*)

TC-VIZ-001 through TC-VIZ-010: Dashboard load · Chart rendering · Legend · Protocol stats · Packet count · I/O Graph · Expert Info · Filter + chart sync.

### Protocol Analysis Tests (TC-PROTO-*)

TC-PROTO-001 through TC-PROTO-010: Protocol hierarchy · Packet detail · Follow TCP/UDP streams · Decode-As · CSV export.

### Wireless Capture Tests (TC-WLAN-*)

TC-WLAN-001 through TC-WLAN-012: Monitor mode · Channel selection · SSID/BSSID filter · Beacon/probe frames · WPA decryption keys · BVA capture buffer · Parameterized 2.4GHz channels.

---

## Defect Log Highlights

Logged in `jira-reports/defect-log.csv` — full list with steps, expected/actual results, and evidence references.

| ID | Summary | Severity |
|---|---|---|
| NTA-109 | Double-click starts concurrent captures | Critical |
| NTA-105 | Channel 13 causes JS console error | Major |
| NTA-108 | Follow TCP Stream hangs with no TCP packets | Major |
| NTA-112 | Export 0 packets as CSV → HTTP 500 | Major |
| NTA-117 | Port 65536 accepted without validation error | Major |
| NTA-116 | Loopback interface capture shows no packets | Major |

---

## Agile Ceremonies Participated

- **Sprint Planning** — story point estimation, task breakdown in JIRA
- **Daily Stand-ups** — progress updates, blocker escalation
- **Sprint Reviews** — demo of automated test results to the development team
- **Retrospectives** — documented per sprint in `jira-reports/sprint-plan.md`
- **Backlog Grooming** — test case prioritization aligned with sprint goals

---

## Reports

After running with `--report`, open:
```
target/site/allure-maven/index.html
```

Screenshots on failure are saved to:
```
test-output/screenshots/
```
