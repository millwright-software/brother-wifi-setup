<p align="center">
  <img src="assets/icon/icon.svg.png" width="128" alt="Brother WiFi Setup icon">
</p>

<h1 align="center">Brother WiFi Setup</h1>

<p align="center">
  Get your older Brother wireless printer onto WiFi from a modern Mac.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/macOS-10.15%2B-blue" alt="macOS 10.15+">
  <img src="https://img.shields.io/badge/Apple%20Silicon-supported-success" alt="Apple Silicon supported">
  <img src="https://img.shields.io/badge/Java-none%20needed-success" alt="No Java install needed">
  <img src="https://img.shields.io/badge/signed%20%26%20notarized-success" alt="Signed and notarized by Apple">
</p>

<p align="center">
  <img src="assets/screenshot.png" width="600" alt="Brother WiFi Setup running on macOS">
</p>

---

Brother's setup tool for these printers dates to 2008 and no longer runs on current macOS. Brother's support pages tell people to stop using it, with no replacement offered. This app is a working replacement. You connect the printer by Ethernet, pick a WiFi network, and enter the password.

## Download

### ⬇️ [**Download for Mac**](https://github.com/millwright-software/brother-wifi-setup/releases/latest/download/Brother-WiFi-Setup.dmg)

Runs on any Mac (Apple Silicon or Intel) with macOS 10.15 or later. There's nothing else to install. The app is signed and notarized by Apple, so macOS opens it without security warnings.

To install, open the `.dmg`, drag **Brother WiFi Setup** to your Applications folder, and open it. You'll need an Ethernet cable to connect the printer during setup.

## How to use it

1. Connect the printer to your router with an Ethernet cable and turn it on
2. Make sure your Mac is on the WiFi network you want the printer to join
3. Open **Brother WiFi Setup**. Your printer shows up in the list
4. Pick your WiFi network and enter the password
5. Click **Next**. The printer saves the settings and restarts on WiFi
6. Unplug the Ethernet cable

<details>
<summary><strong>See the full walkthrough (screenshots)</strong></summary>

<br>

| | |
|:--:|:--:|
| **1. Connect your printer** | **2. Select your printer** |
| <img src="assets/screenshots/01-connect-printer.png" width="380" alt="Connect Your Printer page"> | <img src="assets/screenshots/02-select-printer.png" width="380" alt="Select Your Printer page"> |
| **3. Choose a WiFi network** | **4. Enter the password** |
| <img src="assets/screenshots/03-wifi-networks.png" width="380" alt="Available WiFi Networks page"> | <img src="assets/screenshots/04-enter-password.png" width="380" alt="Enter Password page"> |
| **5. Review and connect** | **6. Confirm Link OK** |
| <img src="assets/screenshots/05-ready-to-connect.png" width="380" alt="Ready to Connect page"> | <img src="assets/screenshots/06-check-status.png" width="380" alt="Check Connection Status page"> |
| **7. Unplug and finish** | |
| <img src="assets/screenshots/07-finish.png" width="380" alt="Disconnect Ethernet Cable page"> | |

</details>

## Will it work with my printer?

It works with Brother wireless printers from that era, generally the models with a W in the name. The list below comes from Brother's own records of machines that shipped with the Wireless Device Setup Wizard, plus models people have reported working.

| Series | Models |
|---|---|
| HL (laser) | HL-2170W, HL-2270DW, HL-2275DW, HL-2280DW, HL-4570CDW, HL-4570CDWT, HL-5370DW ✓ tested, HL-5370DWT |
| MFC (multifunction) | MFC-490CW, MFC-495CW, MFC-5890CN, MFC-6490CW, MFC-6890CDW, MFC-7440N, MFC-7840W, MFC-7860DW, MFC-9560CDW, MFC-9840CDW, MFC-9970CDW, MFC-J265W, MFC-J270W, MFC-J280W, MFC-J410W, MFC-J415W, MFC-J425W, MFC-J430W, MFC-J435W, MFC-J615W, MFC-J625DW, MFC-J630W, MFC-J825DW, MFC-J835DW, MFC-J5910DW, MFC-J6510DW, MFC-J6710DW, MFC-J6910DW |
| DCP | DCP-375CW, DCP-385CW, DCP-395CN, DCP-585CW, DCP-750CW, DCP-770CW |
| QL (label) | QL-710W, QL-720NW |

If your late-2000s Brother wireless printer isn't on the list, it will probably still work. Try it, and open an issue with the result.

## Troubleshooting

**"No printers found"**
- Make sure the printer is on, plugged into your router by Ethernet, and on the same network as your Mac
- Temporarily turn off your Mac's firewall or VPN. Both can block printer discovery
- If your Mac has several connections at once (Ethernet, WiFi, VPN), turn off the extras during setup

**WiFi connection fails after setup**
- Double-check the password. WPA2 with AES works best; these printers are too old for WPA3
- Print the printer's network settings page to see its specific error

## Limitations

- Setup needs a temporary Ethernet connection (USB isn't supported)
- WPA3-only networks won't work
- Enterprise / 802.1x networks have limited support

## License & credits

A community project that revives Brother's discontinued setup tool so these printers keep working. Not affiliated with or endorsed by Brother Industries, Ltd. See [LICENSE](LICENSE) for the provenance and license notice. UI library: [FlatLaf](https://github.com/JFormDesigner/FlatLaf) (Apache 2.0). Provided as-is, without warranty.

*Building from source? See [DEVELOPING.md](DEVELOPING.md).*

<details>
<summary><strong>Background: why the original stopped working</strong></summary>

<br>

Brother shipped `SetupWizard.jar` around 2008, built on Apple's Mac Runtime for Java (MRJ). As Apple wound down Java support on the Mac, the tool broke in stages:

- **10.6 Snow Leopard and earlier**: worked by double-click (Apple's Java was bundled)
- **10.7–10.13**: worked only after installing Apple's [legacy Java 6](https://support.apple.com/en-us/106384)
- **10.15 Catalina and later**: legacy Java 6 won't install, and the app can't launch

Brother's [support page](https://help.brother-usa.com/app/answers/detail/a_id/78315/~/wireless-setup---macintosh) admits the tool *"will crash if you try to double click the icon,"* and for 10.15+ tells users to [stop using it](https://support.brother.com/g/b/faqend.aspx?c=us&lang=en&prod=hl5370dw_us&faqid=faq00100674_000).

This project decompiles the original, replaces the dead `com.apple.mrj.*` quit/about handlers with the `java.awt.Desktop` API, and updates the UI internals (FlatLaf, current Swing APIs). The SNMP configuration protocol is untouched, so it sets up the printer exactly as the original did.

</details>
