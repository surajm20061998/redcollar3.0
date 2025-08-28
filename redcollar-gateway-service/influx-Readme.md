




# 1. Tap the InfluxData repo (if not already tapped)
brew tap influxdata/tap

# 2. Install InfluxDB 2.x
brew install influxdb

# 3. Start the InfluxDB service
brew services start influxdb




You can confirm it’s running by visiting http://localhost:8086 in your browser (you’ll see the InfluxDB UI).

⸻

2. Initial Setup: Create Org, Bucket & Token
    1.	Open the UI at http://localhost:8086.
    2.	Sign up for an initial user, org, and bucket when prompted.
          •	Or run the CLI onboarding if you prefer:






    3.	Note down:
    •	URL: http://localhost:8086
    •	Org name: red-collar
    •	Bucket: clothing_orders
    •	API Token: whatever you chose (you’ll need it for the Java client) - EAw1oOy2MCFXb7IbbPyq_R1y-wqDbZuQkR5qATBedxLSPcnwzt-2l2SfMZbiXsW6j9unpzJDYU5JdPamjm9Cxw==


⸻


