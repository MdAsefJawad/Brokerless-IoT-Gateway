from machine import Pin
import utime as time
from dht import DHT11

pin = Pin(16, Pin.OUT, Pin.PULL_DOWN)
sensor = DHT11(pin)
while True:
    sensor.measure()
    temp = sensor.temperature()
    hum = sensor.humidity()
    print("Current Temperature: {:.2f}C".format(temp))
    if (temp >= 40):
        #Send notification too high temperature
    elif (temp <= 10):
        #Send notification too low temperature
    print("Current Humidity: {:.2f}%".format(hum))
    if (hum >= 90):
        #Send notification too high humidity
    elif (hum <= 10):
        #Send notification too low humidity
    time.sleep(5)
