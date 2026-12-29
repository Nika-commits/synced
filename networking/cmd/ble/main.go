package ble

import (
	"fmt"
	"log"

	"tinygo.org/x/bluetooth"
)

var adapter = bluetooth.DefaultAdapter

func Main() {
	err := adapter.Enable()
	if err != nil {
		log.Panicf("error in ble: %v", err)
	}
	//
	// 	ctx, cancel := context.WithCancel(context.Background())
	// 	adapter.SetConnectionStateHandler(func(device bluetooth.Device, state bluetooth.ConnectionState) {
	// 		if state.Connected {
	// 			fmt.Println("device connected: ", device.Address.MAC)
	// 			err := device.RequestConnectionParams(bluetooth.ConnectionParams{})
	// 			if err != nil {
	// 				log.Panicf("failed to request connection")
	// 				return
	// 			}
	// 			return
	// 		}
	// 		fmt.Println("device disconnected: ", device.Address.MAC)
	// 		if state.Err != nil {
	// 			println("reson: ", state.Err.Error())
	// 		}
	// 		cancel()
	// 	})
	//
	// 	adv := adapter.DefaultAdvertisement()
	// 	err = adv.Configure(bluetooth.AdvertisementOptions{
	// 		LocalName: "Pranish",
	// 	})
	// 	if err != nil {
	// 		log.Panicf("failed to configure ble: %v", err)
	// 	}
	//
	// 	adv.Start()
	// 	defer adv.Stop()

	host := adapter.Scan(func(ad *bluetooth.Adapter, scanResult bluetooth.ScanResult) {
		fmt.Printf("%s- %s \n", scanResult.LocalName(), scanResult.Address.MAC)
	})
	if host != nil {
		log.Panicf("eror scanning")
	}

	println("advertising....")

	// <-ctx.Done()
}
