package main

import (
	"fmt"
	"log"
	"os"
)

func main() {
	host, err := os.Hostname()
	if err != nil {
		log.Fatal(err)
	}
	fmt.Printf("User: %s\n", host)

}
