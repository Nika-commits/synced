# Synced

A cross-platform device connectivity app for Android, Linux and Windows
that lets your personal devices communicate and interact.

Synced works over the local network first. Wi-Fi Direct and BLE support
are planned for use without a shared network.

## Features

Planned:

- [ ] Device discovery
- [ ] File sharing
- [ ] Link sharing
- [ ] Clipboard synchronization
- [ ] Device status synchronization
- [ ] Notification synchronization
- [ ] Media controls
- [ ] Remote commands

## Architecture

```text
Desktop app (Rust + GPUI)
        |
        | local API (gRPC over Unix socket / named pipe)
        |
Go daemon  <== Protobuf over TLS ==>  Android app (Kotlin)
```

The Go daemon runs in the background and handles all desktop networking.
The desktop app is only a client. Android implements the same protocol
natively in a foreground service.

## Tech Stack (Planned)

| Component       | Technology                              |
|-----------------|-----------------------------------------|
| Desktop app     | Rust + GPUI                             |
| Desktop daemon  | Go                                      |
| Mobile          | Kotlin                                  |
| Device protocol | Protobuf over TLS/TCP                   |
| Local API       | REST                                    |
| Discovery       | mDNS (BLE planned)                      |
| Transport       | Local network (Wi-Fi Direct planned)    |

## Project Structure

```text
synced/
├── apps/
│   ├── desktop/              # Rust + GPUI client (later)
│   └── mobile/               # Android app (Gradle project)
├── networking/               # Go daemon
│   ├── cmd/
│   │   ├── synced/           # daemon
│   │   └── syncedctl/        # CLI client
│   ├── internal/
│   │   ├── api/              # local gRPC server
│   │   ├── discovery/        # mDNS, later BLE
│   │   ├── transport/        # TLS, framing, connections
│   │   ├── session/          # sessions and message routing
│   │   ├── trust/            # pairing and permissions
│   │   ├── features/         # files, clipboard, media, etc.
│   │   ├── platform/         # OS adapters (*_linux.go, *_windows.go) 
│   │   └── gen/              # generated Protobuf code
│   └── go.mod
├── proto/
│   ├── device/v1/            # daemon <-> phone
├── docs/
│   ├── architecture/
│   └── protocol/
│       └── local-api.yaml    # app or CLI <-> daemon (OpenAPI)
├── .gitignore
└── README.md
```

## Roadmap

1. Discovery, pairing and file sharing on one network
2. Links, clipboard and device status
3. Notifications and media controls
4. Remote commands
5. Windows Support
5. BLE and Wi-Fi Direct

## Development

### Daemon

```bash
cd networking
go mod download
go run ./cmd/synced
```
To build for Windows from Linux (once Windows support is added):

```bash
GOOS=windows GOARCH=amd64 go build ./cmd/synced
```

### Desktop

Setup pending.

### Mobile

Setup pending.

## Security

Devices must be paired before they can communicate. Remote commands are
limited to a predefined list.

## Project Status

Early development. Architecture and core networking are being established.

## License

To be decided.o be decided.t
