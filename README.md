BRIGHT: Broker-Less Residential IoT Gateway over HTTPS
BRIGHT is a residential IoT monitoring prototype built around a Raspberry Pi Pico W, MicroPython, HTTPS, Firebase Realtime Database, and an Android monitoring application. The sensing node sends compact sensor updates directly to Firebase over HTTPS, so the primary architecture does not require a continuously running MQTT broker. The Android client reads synchronized data from Firebase and presents the monitored status to the user.
Research prototype: BRIGHT is intended for experimentation and low-rate residential monitoring. The current prototype should not be treated as a production-ready safety or security system. Read the Security and limitations section before deploying it.

Table of contents
- Architecture
- Main components
- Repository layout
- Hardware
- Software requirements
- Getting started
  - 1. Clone the repository
  - 2. Configure Firebase
  - 3. Set up the Raspberry Pi Pico W
  - 4. Build and run the Android application
- Data flow
- Evaluation reported in the paper
- Security and limitations
- Reproducibility and contributions
- Citation
- License
  
Architecture
The reference system has four functional layers:
1. Sensing layer: GPIO-connected sensors collect environmental readings, including water-level, temperature, and humidity measurements in the demonstrated hardware setup.
2. Edge layer: The Raspberry Pi Pico W samples and conditions readings, constructs a compact JSON payload, and sends it to Firebase using HTTPS.
3. Cloud layer: Firebase Realtime Database stores the current sensor state and synchronizes updates. The reference workflow uses the database path /random/data.
4. User layer: The Android application listens for Firebase updates and displays status information. The paper describes Water, Security, Temperature, and Humidity monitoring modes.
The paper also evaluates a separate locally hosted Mosquitto MQTT/TLS path as a comparison baseline. MQTT is not required by the primary HTTPS/Firebase architecture.
Main components
Component	Role
Raspberry Pi Pico W	Wi-Fi-enabled sensing and edge processing
MicroPython firmware	Sensor sampling, local processing, JSON construction, and HTTPS upload
Firebase Realtime Database	Cloud storage and real-time synchronization
Android application	Reads database updates and displays monitoring status
HTTPS/TLS	Transport between the Pico W and Firebase
Mosquitto MQTT/TLS (evaluation baseline)	Local broker-based comparison path used in the research evaluation


Repository layout
The following is a suggested layout. Adjust directory names to match the files actually present in this repository; do not create empty placeholder directories just to match this diagram.
BRIGHT/
├── app/                         # Android application module
│   └── src/
│       └── main/                 # Android source and resources
├── firmware/                     # Raspberry Pi Pico W MicroPython firmware
├── docs/                         # Wiring, setup, database schema, and screenshots
├── experiments/                  # Optional evaluation scripts, traces, and analysis
├── gradle/
│   └── wrapper/                  # Gradle Wrapper files
├── .gitignore
├── build.gradle                  # Or build.gradle.kts, as used by the project
├── settings.gradle               # Or settings.gradle.kts
├── gradlew
├── gradlew.bat
├── README.md
└── LICENSE
Generated directories such as .gradle/, build/, app/build/, and Android intermediate outputs should normally be recreated by the build and should not be committed. Keep the Gradle Wrapper (gradle/wrapper/, gradlew, and gradlew.bat) and the actual application source, resources, and build configuration.
Hardware
The published prototype uses a Raspberry Pi Pico W connected to environmental sensors through GPIO. The hardware setup described in the paper includes:
- Raspberry Pi Pico W
- Water-level sensor
- Temperature sensor
- Humidity sensor
- Suitable wiring, power supply, and breadboard or equivalent mounting
Check the firmware and wiring documentation in this repository for the exact sensor models, GPIO assignments, voltage requirements, calibration constants, and any additional sensors. Do not assume that different sensor modules share the same pinout or electrical characteristics.
Software requirements
Install the versions required by the project files and firmware. The paper identifies the software stack but does not specify every version number, so use the versions recorded in this repository rather than guessing.
- Android Studio and the Android SDK required by the Gradle project
- A compatible JDK for the Gradle/Android Gradle Plugin version used by the project
- Gradle Wrapper included in this repository
- MicroPython firmware compatible with Raspberry Pi Pico W
- A Firebase project with Realtime Database configured
- A serial/USB connection to flash and access the Pico W
Optional tools for reproducing the network evaluation include Wireshark and a local Mosquitto MQTT/TLS broker.
Getting started
1. Clone the repository
git clone https://github.com/<OWNER>/<REPOSITORY>.git
cd <REPOSITORY>
Replace <OWNER> and <REPOSITORY> with the actual GitHub account and repository name.
2. Configure Firebase
1. Create a Firebase project for your own deployment.
2. Create and configure a Firebase Realtime Database.
3. Configure the authentication method used by the Android client and firmware.
4. Apply restrictive Realtime Database Security Rules. Do not use public read/write rules for a deployed system.
5. Configure the Android application with the Firebase client configuration required by this repository (for example, google-services.json, if the project uses the Google Services Gradle plugin).
6. Configure the Pico W firmware with the correct database URL, database path, and device authentication details expected by the code.
The reference workflow in the paper reads from /random/data. The firmware writer and Android reader must use the same database path and compatible JSON field names. Check the actual source code before changing either side.

Keep Wi-Fi passwords, private tokens, service-account JSON files, administrative credentials, and other private deployment values out of Git. Provide a clearly named example configuration file with placeholder values where helpful (for example, config.example.py or .env.example), and document how each developer creates their local configuration. Firebase client configuration is not a substitute for database security rules.
3. Set up the Raspberry Pi Pico W
1. Install a MicroPython firmware build compatible with the Raspberry Pi Pico W.
2. Connect the Pico W to your computer over USB and use the flashing procedure documented for the firmware version selected by this project.
3. Copy the firmware files from the repository's firmware directory to the board using the deployment method documented by the project.
4. Create the local device configuration containing the Wi-Fi credentials, Firebase endpoint, database path, and any required authentication values. Do not commit this private configuration.
5. Connect the sensors according to the project's wiring/pinout documentation.
6. Power on the board and verify that it connects to Wi-Fi, reads the sensors, and successfully posts an update to Firebase over HTTPS.
The firmware is expected to sample the configured sensors, construct a compact JSON record containing sensor readings and a timestamp, transmit it to Firebase, and wait for the next reporting cycle. Confirm the reporting interval and retry behavior in the actual firmware configuration.
4. Build and run the Android application
1. Open the repository's Android project in Android Studio.
2. Install the Android SDK and JDK versions required by the Gradle configuration.
3. Add/configure the Firebase client file and application settings as described in the Firebase setup above.
4. Allow Gradle to sync and resolve dependencies.
5. Connect an Android device or start an emulator with network access.
6. Build and run the application from Android Studio.
You can also build from a terminal at the Gradle project root:

Windows PowerShell:
.\gradlew.bat assembleDebug
macOS/Linux:
./gradlew assembleDebug
If the repository uses a different module name or build variant, use the corresponding Gradle task shown by ./gradlew tasks (or gradlew.bat tasks on Windows).
Data flow
Sensors
   │ GPIO
   ▼
Raspberry Pi Pico W
   │ Sample, condition, timestamp, and encode JSON
   │ HTTPS request
   ▼
Firebase Realtime Database
   │ Realtime data listener
   ▼
Android monitoring application
   │
   └── Status display for configured monitoring categories
The current-state database design described in the paper overwrites relevant sensor fields on each reporting cycle rather than maintaining a full historical time series. Adapt the database schema and Android parsing logic together if you change this behavior.
Evaluation reported in the paper
The paper compares the HTTPS/Firebase architecture with a locally hosted MQTT/TLS broker under matched hardware and sensing conditions. The published single-node comparison reports:
Metric	HTTPS/Firebase	MQTT/TLS (local broker)
Packet size	247.8 ± 9.4 B	327.1 ± 10.8 B
End-to-end latency	1.34 ± 0.12 s	0.69 ± 0.08 s
Estimated energy per update	8.74 ± 0.38 mJ	9.16 ± 0.41 mJ


Each configuration used 30 independent trials. The energy values are analytical estimates, not direct measurements from a calibrated current trace. The experiments were conducted indoors with up to four nodes. The results should therefore be interpreted within those conditions; they are not a guarantee of performance in other homes, networks, or larger deployments.


Security and limitations

BRIGHT uses HTTPS/TLS for transport and Firebase authentication/database security rules for backend access control. The published prototype nevertheless identifies important remaining work:
- Replay protection is not fully implemented. A previously captured valid request may be replayed because the backend does not fully validate request freshness.
- Per-device identity management is not fully implemented. Do not assume that a shared credential or database path provides adequate device-level isolation.
- Production hardening is required. Use per-device credentials/identity, restrictive rules, secure provisioning, credential rotation, timestamp/nonce validation, and monitored access controls before any real deployment.
- The evaluation is prototype-scale. The reported experiments were indoor and limited to up to four nodes; outdoor and large-scale behavior was not established.
- Energy results are model-based. Direct instrumented current profiling is needed to validate the energy estimates.
- Firebase quotas and pricing may change. Check the current Firebase plan limits and expected usage before deployment; do not assume that a free tier will remain sufficient.
- 
This project is a research and educational prototype. It must not be used as the sole mechanism for fire, water-leak, intrusion, medical, or other life-safety monitoring.
Reproducibility and contributions
When reproducing or extending the research, record at least:
- Pico W firmware version and sensor models/pin assignments
- Android, Gradle, Android Gradle Plugin, JDK, and dependency versions
- Firebase configuration approach and database schema (without publishing secrets)
- Reporting interval, Wi-Fi conditions, number of nodes, and payload format
- Packet-capture, latency, reliability, and power-measurement methods
Contributions are welcome through issues and pull requests. Please do not submit credentials, private database exports, personal sensor data, or generated build/cache directories.
Citation
If you use this implementation or build on the research, please cite:

MD. Asef Jawad, Mohammad Mehedi Hasan Munna, Acramul Haque Kabir, Md. Mansur ul Mulk, and Raihan ul Islam, “BRIGHT: Broker-Less Residential IoT Gateway Over HTTPS for Transmission,” IEEE Access, vol. 14, pp. 138026–138041, 2026. https://doi.org/10.1109/ACCESS.2026.3730690
License
Unless a file states otherwise, the software in this repository is intended to be distributed under the Apache License, Version 2.0. See the LICENSE file for the full terms.

The published IEEE Access article is separately identified as CC BY 4.0. That article licence should not automatically be treated as the software licence for this repository. Third-party libraries, firmware, SDKs, images, and other components remain subject to their own licences and notices.
