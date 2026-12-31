package main

import (
	"fmt"
	"log"

	"github.com/Nika-commits/synced/networking/internal/ble"
)

func main() {
	fmt.Println("Welcome to synced")

	err := ble.ScanForBluetoothDevices()
	if err != nil {
		log.Panicf("%v", err)
	}
}
