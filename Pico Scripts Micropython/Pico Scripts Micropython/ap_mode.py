import network
import socket

ssid = "AsefPicoW"
password = "Cars2468@"

apoint = network.WLAN(network.AP_IF)
apoint.config(ssid = ssid, password = password)
apoint.active(True)

while (apoint.active == False):
    pass

print("Active")
print(apoint.ifconfig())