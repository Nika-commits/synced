# Synced 

A cross-platform device connectivity application that enables
seamless communication and interaction between personal devices
over a local network.

## Features

Planned:

- [ ] Device discovery
- [ ] File sharing
- [ ] Clipboard synchronization
- [ ] Notification synchronization
- [ ] Link sharing
- [ ] Media controls
- [ ] Device status synchronization
- [ ] Remote commands

## Tech Stack

| Component | Technology |
|---|---|
| Desktop | Rust + GPUI |
| Mobile | Kotlin + Compose Multiplatform |
| Networking | Go |
| Communication | Local network protocols |

## Project Structure

```text
synced/
├── apps/
│   ├── desktop/
│   └── mobile/
├── networking/
│   ├── cmd/
│   └── internal/
├── docs/
│   ├── architecture/
│   └── protocol/
├── .gitignore
└── README.md
```

## Development

### Networking

```bash
cd networking

go mod download
go run ./cmd/synced
```

### Desktop

Desktop application setup is pending.

### Mobile

Mobile application setup is pending.

## Project Status

Early development. Architecture and core networking
functionality are being established.

## License

To be decided.
