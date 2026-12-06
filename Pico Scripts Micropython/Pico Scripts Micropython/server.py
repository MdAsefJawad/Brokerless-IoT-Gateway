from flask import Flask, request, jsonify

app = Flask(__name__)

# Store data from the Pico
sensor_data = {
    "water_level": 0,
    "smoke_level": 0,
    "temperature": 0,
    "humidity": 0,
    "door_status": "Locked"
}

@app.route('/random/data', methods=['POST'])
def update_data():
    global sensor_data
    data = request.json
    if data:
        # Update sensor data
        sensor_data.update(data)
        return jsonify({"status": "Data updated successfully"}), 200
    return jsonify({"error": "Invalid data"}), 400

@app.route('/status', methods=['GET'])
def get_status():
    # Return the latest sensor data
    return jsonify(sensor_data), 200

if __name__ == '__main__':
    app.run(host="0.0.0.0", port=5000)
