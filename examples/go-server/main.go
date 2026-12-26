package main

import (
	"fmt"
	"log"
	"os"

	bimwarp "github.com/bimwarp/bimwarp-sdk/bindings/go"
)

func main() {
	if len(os.Args) < 3 {
		fmt.Println("Usage: go run . <input.rvt|ifc|dwg|nwd> <output.glb>")
		os.Exit(1)
	}

	licenseKey := os.Getenv("BIMWARP_LICENSE_KEY")
	session, err := bimwarp.NewSession(licenseKey, true /* strictAirGapped */)
	if err != nil {
		log.Fatalf("Failed to start Bimwarp session: %v", err)
	}
	defer session.Close()

	if err := session.ConvertFile(os.Args[1], os.Args[2], bimwarp.ExportGlb); err != nil {
		log.Fatalf("Conversion failed: %v", err)
	}
	fmt.Printf("Converted %s -> %s (100%% offline air-gapped)\n", os.Args[1], os.Args[2])
}
