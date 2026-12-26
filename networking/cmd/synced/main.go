package main

import (
	"fmt"
	"log"
	"os"
	"runtime"
)

const PORT string = ":577634"

func main() {
	host, err := os.Hostname()
	if err != nil {
		log.Fatal(err)
	}
	fmt.Printf("User: %s\n", host)
	fmt.Printf("OS: %s\n", runtime.GOOS)
}

func must(action string, err error) {
	if err != nil {
		panic("failed to " + action + ": " + err.Error())
	}
}
