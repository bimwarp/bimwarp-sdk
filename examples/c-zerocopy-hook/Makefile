BIMWARP_SDK ?= $(HOME)/.bimwarp-sdk

all: bimwarp_hook_demo

bimwarp_hook_demo: main.c
	cc -O2 -std=c11 -I../../include main.c -L$(BIMWARP_SDK)/lib -lbimwarp_sdk -Wl,-rpath,$(BIMWARP_SDK)/lib -o bimwarp_hook_demo

clean:
	rm -f bimwarp_hook_demo
