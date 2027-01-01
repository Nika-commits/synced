package main

import (
	"fmt"
	"log"

	"github.com/Nika-commits/synced/networking/internal/ble"
)

func main() {
	fmt.Println("Welcome to synced")

	err := ble.StartBluetoothAdvertising()
	if err != nil {
		log.Fatalf("Bluetooth advertising failed: %v", err)
	}
}
