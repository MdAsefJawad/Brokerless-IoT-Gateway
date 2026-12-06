from machine import ADC, Pin
import time

soil_moisture_sensor = ADC(Pin(27))

dry_value = 65535  # Maximum value when the sensor is in dry soil or air
wet_value = 0      # Minimum value when the sensor is fully submerged in water

# Function to calculate soil moisture percentage
def read_soil_moisture():
    sensor_value = soil_moisture_sensor.read_u16()  
    

    moisture_percent = (sensor_value - wet_value) * 100 / (dry_value - wet_value)
    moisture_percent = max(0, min(moisture_percent, 100)) 
    
    return moisture_percent

while True:
    moisture_level = read_soil_moisture()
    print("Soil Moisture: {:.2f}%".format(moisture_level))
    if (moisture_level >= 70):
        #Send notification too much water
    elif (moisture_level <= 10):
        #Send notification too low moisture, watering needed
    
    time.sleep(5)  
