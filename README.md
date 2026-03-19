# Capital-Converter
## Overview
A TCP client/server application in Java that transfers BMP files between two machines over sockets.
## Project Structure
```
├── server.java        # Server program
├── client.java        # Client program
├── server_files/      # BMP files here
├── client_files/      # Received files saved here automatically
├── Makefile           # Build
└── README.md
```

## Build
```bash
make
make clean
make dirs
```

## Usage

### 1. Prepare files
Place BMP files (e.g., `sample01.bmp` , `sample05.bmp`) into `server_files/` directory on the server machine

### 2. Start server
```bash
java server [port_number]
```

### 3. Start client
```bash
java client [serverURL] [port_number]
```

### 4. Interact
- Type file name to request it from server
- File is saved to `client_files/`
- If file doesn't exist --> server: `file not found`
- `bye` to disconnect gracefully

### 5. RTT Stats
After 5 successful file transfers, client prints:
- **Min**, **Mean**, **Max**, and **StdDev** in milliseconds.