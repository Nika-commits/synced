package p2p

import "context"

type P2P interface {
	Discover(ctx context.Context) error
	Connect(ctx context.Context, pId string) error
	Disconnect() error
	GetPeers() ([]Peer, error)
	GetStatus() Status
	Close()
}

type Peer struct {
	PeerId string
	Name   string
}

type Status int

const (
	StatusIdle Status = iota
	StatusDisovering
	StatusConnecting
	StatusConnected
	StatusConnectionError
	StatusDisconnected
)
