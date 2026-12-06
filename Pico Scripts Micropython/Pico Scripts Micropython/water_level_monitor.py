from machine import ADC, Pin
import time

# Create an ADC object for GP26 (ADC0)
water_level_sensor = ADC(Pin(26))

# Maximum voltage output of the water level sensor
max_voltage = 5  
def get_water_level():
    
    water_level = water_level_sensor.read_u16()
    # Convert to voltage
    voltage = (water_level / 65535) * max_voltage
    # Calculate water level percentage
    water_level_percent = (voltage / max_voltage) * 100
    return water_level_percent


while True:
    water_level_percent = get_water_level()
    print("Water Level Percentage: {:.2f}%".format(water_level_percent))
    if water_level_percent >= 90:
        print("Water level too high!")
    elif water_level_percent <= 40:
        print("Water level too low!")
    time.sleep(10)

