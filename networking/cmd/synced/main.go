package main

import (
	"context"
	"fmt"
	"log"
	"os"
	"runtime"

	"tinygo.org/x/bluetooth"
)

const PORT string = ":577634"

var adapter = bluetooth.DefaultAdapter

func main() {
	host, err := os.Hostname()
	if err != nil {
		log.Fatal(err)
	}
	fmt.Printf("User: %s\n", host)
	fmt.Printf("OS: %s\n", runtime.GOOS)

	must("enable BLE stack", adapter.Enable())

	ctx, cancel := context.WithCancel(context.Background())
	adapter.SetConnectionStateHandler(func(device bluetooth.Device, state bluetooth.ConnectionState) {

		if state.Connected {
			fmt.Printf("device connected: %s\n", device.Address.String())
		}

		fmt.Printf("device disconnected: %s\n", device.Address.String())
		if state.Err != nil {
			fmt.Printf("reason: %s", state.Err.Error())
		}
		cancel()
	})

	adv := adapter.DefaultAdvertisement()
	must("config adv", adv.Configure(bluetooth.AdvertisementOptions{
		LocalName: "synced-go",
	}))

	must("start adv", adv.Start())
	defer adv.Stop()
	fmt.Println("Advertising...")

	<-ctx.Done()

}

func must(action string, err error) {
	if err != nil {
		panic("failed to " + action + ": " + err.Error())
	}
}
