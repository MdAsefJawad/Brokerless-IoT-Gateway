import network
import urequests
import time
import socket
from water_level_monitor import get_water_level

SSID = "MBBS2.4"
PASSWORD = "khan1234"

# Ngrok server URL
SERVER_URL = "https://homemonitorpico-default-rtdb.firebaseio.com/random/data.json"

# Connect to Wi-Fi
def connect_wifi(ssid, password):
    wlan = network.WLAN(network.STA_IF)
    wlan.active(True)
    wlan.connect(ssid, password)
    print("Connecting to Wi-Fi...", end="")
    while not wlan.isconnected():
        print(".", end="")
        time.sleep(1)
    print("\nConnected to Wi-Fi")
    print("Network config:", wlan.ifconfig())

# Function to send data to the remote server
def send_data_to_server(water_level, smoke_level, temperature, humidity, door_status):
    data = {
        "water_level": water_level,
        "smoke_level": smoke_level,
        "temperature": temperature,
        "humidity": humidity,
        "door_status": door_status
    }
    try:
        response = urequests.post(SERVER_URL, json=data)
        print("Data sent successfully:", response.text)
        response.close()
    except Exception as e:
        print("Failed to send data:", e)

# Function to handle UDP ping requests
def start_ping_handler():
    udp_socket = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    udp_socket.bind((network.WLAN(network.STA_IF).ifconfig()[0], 12345))
    print("Ping handler active on port 12345")

    while True:
        try:
            data, addr = udp_socket.recvfrom(1024)
            print(f"Ping received from {addr}: {data}")
            udp_socket.sendto(b"Pong", addr)
        except Exception as e:
            print("Ping handler error:", e)

# Connect to Wi-Fi
# This part can be dynamically implemented connected to the android app, where the user will give the SSID and Passwrod to the Pico upon prompting
connect_wifi(SSID, PASSWORD)

# Start the ping handler in a separate thread
import _thread
_thread.start_new_thread(start_ping_handler, ())

# Main loop to send sensor data
# Sending random data for testing urposes only, here you can send data retrieved into other classes
while True:
    send_data_to_server(water_level=80, smoke_level=3, temperature=25, humidity=40, door_status="Locked")
    time.sleep(300)  # Send data every 5 minutes
