package main

import (
	"encoding/binary"
	"fmt"
	"io"
	"log"
	"net"
	"os"
	"path/filepath"
	"sync"
)

type FileServer struct {
	listener net.Listener
	conn     net.Conn
}

func (fs *FileServer) start() error {
	listener, err := net.Listen("tcp", ":8080")
	if err != nil {
		return err
	}
	defer listener.Close()
	fs.listener = listener

	log.Printf("File server listening on %s\n", ":8080")

	for {
		conn, err := listener.Accept()
		if err != nil {
			log.Printf("Accept Error: %v", err)
			continue
		}

		log.Printf("Client connected: %s\n", conn.RemoteAddr())

		go fs.handleConnection(conn)

	}
}

func (fs *FileServer) handleConnection(conn net.Conn) {
	defer conn.Close()
	var wg sync.WaitGroup
	wg.Add(2)

	go func() {
		defer wg.Done()
		fs.readLoop(conn)
	}()
	go func() {
		defer wg.Done()
		if err := sendFile(conn, "data.txt"); err != nil {
			log.Printf("Error sendingg file from server: %v", err)
		}
	}()

	wg.Wait()
}

func (fs *FileServer) readLoop(conn net.Conn) {
	var size int64
	err := binary.Read(conn, binary.LittleEndian, &size)
	if err != nil {
		log.Printf("(66) Failed to read file size: %v\n", err)
		return
	}

	if size < 0 {
		log.Println("Invalid file size")
		return
	}

	if err := os.MkdirAll("received", 0755); err != nil {
		log.Printf("Error creating dir in server: %v", err)
		return
	}

	file, err := os.Create(filepath.Join("received", "recieved_file"))
	if err != nil {
		log.Printf("Failed to create file: %v\n", err)
		return
	}
	defer file.Close()

	n, err := io.CopyN(file, conn, size)
	if err != nil {
		log.Printf("File transfer failed: %v\n", err)
		return
	}
	log.Printf("Successfully received %d bytes\n", n)
}

func sendFile(conn net.Conn, filePath string) error {
	file, err := os.Open(filePath)
	if err != nil {
		return err
	}

	fStat, err := file.Stat()
	if err != nil {
		return err
	}

	fSize := fStat.Size()

	if err := binary.Write(conn, binary.LittleEndian, int64(fSize)); err != nil {
		return err
	}

	n, err := io.CopyN(conn, file, fSize)
	if err != nil {
		return err
	}
	fmt.Printf("written %d bytes over network.\n\n", n)
	return nil
}

// Server
func main() {
	fs := &FileServer{}
	if err := fs.start(); err != nil {
		log.Fatal(err)
	}
}
