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

const (
	AppearanceUnknown  uint16 = 0
	AppearanceComputer uint16 = 0x0080
)

var (
	serviceUUID = bluetooth.NewUUID([16]byte{
		0x8b, 0x2c, 0x9d, 0x8e,
		0x38, 0x01,
		0x4b, 0x96,
		0xbd, 0x99,
		0x24, 0x5a, 0x97, 0xff, 0x9c, 0x3f,
	})
	charUUID = bluetooth.NewUUID([16]byte{
		0x8b, 0x2c, 0x9d, 0x8e,
		0x38, 0x01,
		0x4b, 0x96,
		0xbd, 0x99,
		0x24, 0x5a, 0x97, 0xff, 0x9c, 0x3f,
	})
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
			log.Printf("connected: %s", d.Address.MAC)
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
			{CompanyID: 0xffff, Data: []byte("Synced")},
		},
		ServiceData:       []bluetooth.ServiceDataElement{},
		Appearance:        AppearanceComputer,
		AdvertisementType: bluetooth.AdvertisingTypeInd,
	})
	if err != nil {
		return err
	}

	err = adapter.AddService(&bluetooth.Service{
		UUID: serviceUUID,
		Characteristics: []bluetooth.CharacteristicConfig{
			{
				UUID:  charUUID,
				Value: []byte("ready"),
				Flags: bluetooth.CharacteristicWritePermission | bluetooth.CharacteristicReadPermission | bluetooth.CharacteristicNotifyPermission,
				WriteEvent: func(client bluetooth.Connection, offset int, value []byte) {
					log.Printf("recieved from %v: %s", client, string(value))
				},
			},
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
