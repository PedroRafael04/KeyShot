# KeyShot

> A lightweight Windows utility that lets you instantly hide or show desktop icons with a global keyboard shortcut — no bloat, no configuration, just one hotkey away.

---

## Overview

**KeyShot** is a Java desktop application for Windows that runs quietly in the system tray and listens for the global hotkey <kbd>Ctrl</kbd> + <kbd>Alt</kbd> + <kbd>D</kbd>. When triggered, it toggles the visibility of all desktop icons by communicating directly with the Windows Shell via the Win32 API through JNA (Java Native Access).

This is particularly useful for users who frequently share their screen and want a quick, distraction-free desktop without manually right-clicking and navigating shell menus.

---

## Features

- **Global hotkey** — `Ctrl + Alt + D` works regardless of which application is focused.
- **System tray integration** — Runs silently in the background with a minimal tray icon and an "Exit" option.
- **Toast notifications** — Displays a brief tray balloon message whenever icons are shown or hidden.
- **Zero configuration** — No settings file, no UI, no friction. Just run and go.
- **Lightweight** — Single executable JAR with no background services.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 25 |
| Build tool | Apache Maven |
| Win32 API bridge | JNA 5.14.0 + JNA Platform |
| Packaging | Executable JAR |

---

## Requirements

- **OS:** Windows 10 or Windows 11
- **Runtime:** Java 25 or later

---

## Getting Started

### Option 1 — Run the pre-built JAR

A compiled JAR is available under `out/artifacts/KeyShot_jar/`:

```bash
java -jar KeyShot.jar
```

Once running, the application will appear in the system tray. Use `Ctrl + Alt + D` to toggle desktop icons at any time.

### Option 2 — Build from source

**Prerequisites:** JDK 25+, Apache Maven 3.6+

```bash
# Clone the repository
git clone https://github.com/your-username/KeyShot.git
cd KeyShot

# Build with Maven
mvn clean package

# Run
java -jar out/artifacts/KeyShot_jar/KeyShot.jar
```

---

## How It Works

KeyShot uses the Windows Win32 API to locate the shell window responsible for rendering desktop icons (`SHELLDLL_DefView`), then sends a `WM_COMMAND` message with the toggle command (`0x7402`). This is the same mechanism used by Windows Explorer internally.

```
RegisterHotKey(Ctrl+Alt+D)
        │
        ▼
   WM_HOTKEY received
        │
        ▼
  FindWindow("Progman")
        │
        ├──► FindWindowEx("SHELLDLL_DefView")  ← direct child
        │
        └──► Fallback: scan WorkerW windows    ← for DWM-composited desktops
                │
                ▼
        SendMessage(WM_COMMAND, 0x7402)
```

The toggle state is tracked in memory and reflected in the tray notification message.

---

## Project Structure

```
KeyShot/
├── src/
│   └── main/
│       ├── java/org/example/
│       │   ├── DesktopToggleListener.java   # Entry point; hotkey registration & message loop
│       │   └── TrayManager.java             # System tray icon, popup menu & notifications
│       └── resources/
│           └── META-INF/
│               └── MANIFEST.MF
├── out/
│   └── artifacts/
│       └── KeyShot_jar/
│           └── KeyShot.jar                  # Pre-built executable JAR
└── pom.xml
```

---

## Usage

| Action | Result |
|---|---|
| Press `Ctrl + Alt + D` | Toggles desktop icons on/off |
| Right-click tray icon → Exit | Unregisters the hotkey and exits cleanly |

---

## Dependencies

| Dependency | Version | Purpose |
|---|---|---|
| `net.java.dev.jna:jna` | 5.14.0 | Native memory and function mapping |
| `net.java.dev.jna:jna-platform` | 5.14.0 | Pre-built Win32 API bindings (User32, WinDef, WinUser) |

---

## License

This project is open-source. Feel free to use, modify, and distribute it.

---

## Contributing

Contributions are welcome! Feel free to open issues for bug reports or feature suggestions, and submit pull requests for improvements.

---

*Built with Java and JNA — minimal by design.*
