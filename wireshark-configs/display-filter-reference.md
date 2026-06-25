# Wireshark Display Filter Reference
## Network Traffic Analysis QA Project

---

## Protocol Filters

| Filter | Description | Example |
|--------|-------------|---------|
| `tcp` | Show only TCP packets | `tcp` |
| `udp` | Show only UDP packets | `udp` |
| `http` | HTTP traffic (port 80) | `http` |
| `dns` | DNS queries and responses | `dns` |
| `icmp` | ICMP (ping) traffic | `icmp` |
| `arp` | ARP broadcasts | `arp` |
| `ftp` | FTP control channel | `ftp` |
| `ssh` | SSH traffic | `ssh` |
| `ssl` or `tls` | TLS/SSL encrypted traffic | `tls` |
| `dhcp` | DHCP discover/offer/request/ack | `dhcp` |
| `smtp` | SMTP email traffic | `smtp` |
| `802.11` | All Wi-Fi (WLAN) frames | `wlan` |

---

## IP Address Filters

```wireshark
ip.src == 192.168.1.1          # Source IP
ip.dst == 10.0.0.1             # Destination IP
ip.addr == 172.16.0.5          # Source OR destination
ip.src == 192.168.0.0/24       # Source subnet (CIDR notation)
```

## Port Filters

```wireshark
tcp.port == 443                # TCP source OR destination port
tcp.dstport == 8080            # TCP destination port
tcp.srcport == 49152           # TCP source port
udp.port == 53                 # UDP port (DNS)

# Boundary values
tcp.port == 0                  # Minimum valid port
tcp.port == 65535              # Maximum valid port
```

## Compound Filters (Boolean Operators)

```wireshark
tcp && ip.dst == 10.0.0.1      # AND
http || dns                    # OR
!arp                           # NOT (negation)
not broadcast                  # Exclude broadcasts
tcp && !(tcp.port == 22)       # TCP excluding SSH
```

## Wireless (802.11) Filters

```wireshark
wlan                           # All WLAN frames
wlan.fc.type == 0              # Management frames
wlan.fc.type == 1              # Control frames
wlan.fc.type == 2              # Data frames
wlan.fc.subtype == 8           # Beacon frames
wlan.fc.subtype == 4           # Probe requests
wlan.ssid == "MyNetwork"       # Filter by SSID
wlan.bssid == aa:bb:cc:dd:ee:ff  # Filter by BSSID
```

## Packet Length Filters (Boundary Value Tests)

```wireshark
frame.len == 64                # Minimum Ethernet frame
frame.len == 1518              # Maximum standard Ethernet frame
frame.len > 1500               # Jumbo frames / fragments
frame.len < 100                # Small packets
```

## Time Filters

```wireshark
frame.time_relative > 5        # Packets after 5 seconds
frame.time_delta > 1           # Packets with >1s inter-arrival
```

## Error / Anomaly Filters

```wireshark
tcp.analysis.retransmission    # TCP retransmissions
tcp.analysis.lost_segment      # Lost TCP segments
tcp.flags.reset == 1           # TCP RST packets
icmp.type == 3                 # ICMP Destination Unreachable
```

---

## Filter Validation Rules (Test Reference)

| Scenario | Filter | Expected Status | Test Case |
|---|---|---|---|
| Valid protocol | `tcp` | Green (valid) | TC-FILTER-001 |
| Valid protocol | `udp` | Green (valid) | TC-FILTER-002 |
| Valid IP filter | `ip.src == 192.168.1.1` | Green (valid) | TC-FILTER-003 |
| Valid port filter | `tcp.dstport == 443` | Green (valid) | TC-FILTER-004 |
| Invalid syntax | `tcp && && udp` | Red (invalid) | TC-FILTER-008 |
| BVA min port | `tcp.port == 0` | Green (valid) | TC-FILTER-010 |
| BVA max port | `tcp.port == 65535` | Green (valid) | TC-FILTER-011 |
| BVA out-of-range | `tcp.port == 65536` | Red (invalid) | TC-FILTER-012 |

---

## Common Capture Filters (Pre-capture, not display filters)

```bash
# Capture only HTTP/HTTPS traffic
port 80 or port 443

# Capture from specific host
host 192.168.1.100

# Capture WLAN management frames
type mgt

# Capture only data frames
type data

# Exclude loopback
not loopback
```

---

## Useful tshark Commands (CLI Reference)

```bash
# List interfaces
tshark -D

# Capture and write to file
tshark -i eth0 -w capture.pcap

# Apply display filter
tshark -r capture.pcap -Y "tcp.dstport == 443"

# Extract specific fields
tshark -r capture.pcap -T fields -e ip.src -e ip.dst -e tcp.dstport

# Count packets by protocol
tshark -r capture.pcap -q -z io,phs

# Decrypt WPA traffic
tshark -r wireless.pcap -o "wlan.enable_decryption:TRUE" \
       -o "uat:80211_keys:\"wpa-pwd\",\"MyPassword:MySSID\""
```
