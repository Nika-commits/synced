package system

import (
	"os/user"
)

func GetUser() (*user.User, error) {
	u, err := user.Current()
	if err != nil {
		return nil, err
	}

	return u, nil
}
