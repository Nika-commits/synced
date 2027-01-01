package ble

import (
	"context"
	"errors"
	"fmt"
	"log"
	"time"

	"github.com/Nika-commits/synced/networking/internal/system"
	"tinygo.org/x/bluetooth"
)

var adapter = bluetooth.DefaultAdapter

func StartBluetoothAdvertising() (err error) {
	if err := adapter.Enable(); err != nil {
		return err
	}

	ctx, cancel := context.WithCancel(context.Background())
	defer cancel()
	adapter.SetConnectionStateHandler(func(d bluetooth.Device, state bluetooth.ConnectionState) {
		if state.Connected {
			log.Printf("connected: %d", d.Address.MAC)
			return
		}

		log.Printf("disconnected: %v", d.Address)
		if state.Err != nil {
			log.Printf("reason: %v", state.Err)
		}
		cancel()
	})

	adv := adapter.DefaultAdvertisement()

	var userName string
	user, err := system.GetUser()
	if err != nil {
		log.Printf("error getting user: %v", err)
		userName = "Guest"
	} else {
		userName = user.Name
	}

	err = adv.Configure(bluetooth.AdvertisementOptions{
		LocalName: userName,
		ManufacturerData: []bluetooth.ManufacturerDataElement{
			{CompanyID: 0xffff, Data: []byte{0x01, 0x02}},
		},
	})
	if err != nil {
		return err
	}

	err = adv.Start()
	if err != nil {
		return err
	}

	defer func() {
		stopErr := adv.Stop()
		if stopErr != nil {
			err = errors.Join(err, stopErr)
		}
	}()

	log.Printf("Advertising .....")

	address, _ := adapter.Address()

	ticker := time.NewTicker(5 * time.Second)
	defer ticker.Stop()

	for {
		select {
		case <-ticker.C:
			fmt.Printf("%s - %s\n", userName, address.MAC.String())

		case <-ctx.Done():
			return
		}
	}
}
