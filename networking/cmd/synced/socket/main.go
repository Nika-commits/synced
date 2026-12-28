package main

import (
	"log"
	"net"
)

func main() {
	listener, err := net.Listen("unix", "/tmp/mysocket.sock")
	if err != nil {
		log.Fatalf("Error occured in litener: %v", err)
	}

}
