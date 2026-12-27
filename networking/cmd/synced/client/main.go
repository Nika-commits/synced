package main

import (
	"encoding/binary"
	"errors"
	"io"
	"log"
	"net"
	"os"
	"path/filepath"
	"sync"
)

type FileClient struct {
}

func (fc *FileClient) start() {
	conn, err := net.Dial("tcp", "127.0.0.1:8080")
	if err != nil {
		log.Fatal(err)
	}

	fc.handleConnection(conn)
}

func (fc *FileClient) handleConnection(conn net.Conn) {
	defer conn.Close()

	var wg sync.WaitGroup
	wg.Add(2)

	go func() {
		defer wg.Done()
		if err := receiveFile(conn); err != nil {
			log.Panicf("Error receiving file in client: %v", err)
		}
	}()

	go func() {
		defer wg.Done()
		if err := fc.sendFile(conn); err != nil {
			log.Printf("Error sending file from client: %v", err)
		}
	}()

	wg.Wait()
}

// Client
func main() {
	fc := &FileClient{}
	fc.start()
}

func (fs *FileClient) sendFile(conn net.Conn) error {
	f, err := os.Open("image.png")
	if err != nil {
		return err
	}
	defer f.Close()

	fStat, err := f.Stat()
	if err != nil {
		return err
	}

	fSize := fStat.Size()
	if err := binary.Write(conn, binary.LittleEndian, fSize); err != nil {
		return err
	}

	log.Printf("Streaming %d bytes over the network\n", fSize)

	n, err := io.CopyN(conn, f, fSize)
	if err != nil {
		return err
	}

	log.Printf("Sent %d bytes over network\n", n)
	return nil
}

func receiveFile(conn net.Conn) error {
	var fSize int64

	if err := binary.Read(conn, binary.LittleEndian, &fSize); err != nil {
		return err
	}

	if fSize < 0 {
		return errors.New("File Size Invalid")
	}

	if err := os.Mkdir("received", 0755); err != nil {
		return err
	}

	newFile, err := os.Create(filepath.Join("received", "newFile"))
	if err != nil {
		return err
	}
	defer newFile.Close()

	n, err := io.CopyN(newFile, conn, fSize)
	if err != nil {
		return err
	}

	log.Printf("Received %d bytes over the network\n", n)
	return nil
}
