.PHONY: build run test

build:
	go build -o bin/app ./cmd/synced

run: build
	./bin/app

test:
	go test -v ./... -count=1
