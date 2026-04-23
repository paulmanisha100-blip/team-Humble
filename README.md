# City Issue Reporting Platform (Vanilla Java)

A lightweight simulator for the City Issue Reporting Platform showcasing an AI-powered and pseudo-decentralized "ledger" architecture, built exactly to user specifications using **100% Vanilla Java**. No external libraries (`npm`, `mvn`, `hardhat`, `ethers.js`, etc.) are required. 

## Tech Stack
- **Backend**: Java 25 (`com.sun.net.httpserver.HttpServer`)
- **Frontend**: HTML5, Vanilla JavaScript, CSS3
- **Storage**: In-memory Java `Ledger` acting as the mock-blockchain.

## Features
- **Zero-Dependency Architecture**: Runs purely on any standard JDK (11+).
- **Payment Verification Mock**: Logic mimics confirming an external x402 payment before accepting an issue.
- **AI Triage Mock**: Randomly analyzes the issue context (Pothole, Infrastructure, Garbage).
- **Embedded Web Server**: The backend naturally serves the static frontend files and API endpoints simultaneously on port 8080.

## Folder Structure
```text
city-issue-platform/
 ├── src/
 │   ├── Main.java      # HttpServer configuration and API Handlers
 │   ├── Ledger.java    # Pseudo-blockchain in-memory store
 │   └── Report.java    # Issue reporting data model
 ├── public/
 │   ├── index.html     # Web UI
 │   ├── style.css      # CSS styling
 │   └── app.js         # Client-Side logic calling REST endpoints
 ├── run.bat            # Windows auto-compilation and execution
 └── README.md
```

## How to Run

1. Ensure **Java (JDK)** is installed and accessible in your system `PATH`.
2. Double click the **`run.bat`** file inside this repository, or run it through the terminal:
   ```cmd
   cd C:\Users\paulm\Desktop\mani\city-issue-platform
   run.bat
   ```
3. A command prompt will show `Java Vanilla Server started on http://localhost:8080`.
4. Open your browser to [http://localhost:8080](http://localhost:8080).

## Usage
1. Provide a reporter wallet/address alias.
2. Type an issue description.
3. Click **"Pay fee & Submit Report"**.
4. The backend verifies the mock payment, mocks the AI analysis, and saves it to the memory-ledger.
5. The UI dynamically pulls the ledger data representing standard decentralized verification.
