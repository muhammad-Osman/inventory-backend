INSERT INTO products (name, quantity, price)
SELECT
  (ARRAY['Pro','Ultra','Max','Mini','Prime','Plus','Lite','Air','Edge','Neo'])
    [1 + FLOOR(random()*10)::int] || ' ' ||
  (ARRAY['Laptop','Mouse','Keyboard','Monitor','Headphones','Webcam','Microphone',
         'Speaker','USB Hub','Charger','SSD','HDD','Graphics Card','Motherboard',
         'CPU','RAM','Power Supply','PC Case','Cooling Fan','Router','Switch',
         'Access Point','NAS','HDMI Cable','Dock','Tablet','Phone','Smartwatch',
         'Camera','Tripod','Lens','Printer','Scanner','Projector','TV','Soundbar',
         'Game Console','Gamepad','VR Headset','Drone','E-Reader','Smart Bulb',
         'Thermostat','Doorbell','Action Cam','BT Adapter','WiFi Adapter'])
    [1 + FLOOR(random()*45)::int] || ' ' ||
  (100 + FLOOR(random()*900))::text AS name,
  CASE WHEN random() < 0.12 THEN 0 ELSE FLOOR(random()*100)::int END AS quantity,
  ROUND((5 + random()*1495)::numeric, 2) AS price
FROM generate_series(1,200);