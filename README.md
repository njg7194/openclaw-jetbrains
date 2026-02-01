# 🦞 OpenClaw for JetBrains

[OpenClaw](https://github.com/openclaw/openclaw) integration plugin for JetBrains IDEs (IntelliJ IDEA, WebStorm, PyCharm, etc.).

## Features

- 🔌 **Status Bar Widget** - Shows gateway connection status with one-click toggle
- 🎛️ **Gateway Control** - Start, stop, and restart the gateway from the IDE
- 🔧 **Quick Access** - Setup wizard, doctor, and dashboard shortcuts
- 💻 **Terminal Integration** - TUI and logs open directly in the IDE terminal

## Requirements

- JetBrains IDE 2024.1 or later
- [OpenClaw CLI](https://github.com/openclaw/openclaw) installed

## Installation

### From JetBrains Marketplace

1. Open **Settings/Preferences** → **Plugins**
2. Search for "OpenClaw"
3. Click **Install**

### Manual Installation

1. Download the latest release from [GitHub Releases](https://github.com/OpenKnots/openclaw-jetbrains/releases)
2. Open **Settings/Preferences** → **Plugins**
3. Click ⚙️ → **Install Plugin from Disk...**
4. Select the downloaded `.zip` file

## Usage

### Status Bar Widget

The status bar shows:
- `🦞 OpenClaw` when connected
- `🦞 ⏸` when disconnected

Click the widget to toggle connection.

### Menu Actions

Access all actions via **Tools** → **OpenClaw**:

| Action | Description |
|--------|-------------|
| Check Status | Show current gateway status |
| Connect | Start the gateway |
| Disconnect | Stop the gateway |
| Restart | Restart the gateway |
| Setup Wizard | Run initial setup |
| Doctor | Run health checks |
| Dashboard | Open web dashboard |
| Open TUI | Terminal UI in IDE |
| View Logs | Live logs in terminal |

## Configuration

**Settings/Preferences** → **Tools** → **OpenClaw**

| Option | Description | Default |
|--------|-------------|---------|
| OpenClaw command | CLI executable path/command | `openclaw` |
| Auto connect | Connect when project opens | `false` |
| Status refresh | Check interval in seconds | `5` |
| Notify on change | Show balloon notifications | `true` |

### WSL Users (Windows)

If running OpenClaw in WSL, set the command to:
```
wsl openclaw
```

## Building from Source

```bash
./gradlew buildPlugin
```

The plugin zip will be in `build/distributions/`.

## Related Projects

- [OpenClaw](https://github.com/openclaw/openclaw) - Your own personal AI assistant
- [openclaw-extension](https://github.com/OpenKnots/openclaw-extension) - VS Code extension
- [openclaw.nvim](https://github.com/OpenKnots/openclaw.nvim) - Neovim plugin

## License

MIT
