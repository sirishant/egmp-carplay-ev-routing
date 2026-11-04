# Hyundai Creta Electric, India, long range (51.4 kWh)

Estimates, not measurements; the shape of every curve is the Ioniq 5 profile's.

- **Battery:** 46.4 kWh, the usable capacity the car's BMS reports (EV logs of 31 Oct to 3 Nov 2026).
- **Charging:** the Ioniq 5 curve scaled to the battery, power x 0.19 (about 45 kW at the start),
  which gives roughly Hyundai's 58 minutes for 10-80% on DC. CCS2 up to 50 kW, Type 2 AC up to 11 kW.
- **Consumption:** the Ioniq 5 values x 0.6 (103-155 Wh/km). Logged driving in India used 80-140 Wh/km.
- **Climbing:** for about 1.6 t: 4.9 Wh per metre up, 3.3 back down (the Ioniq 5's ratio).
- **Live data:** charge from the cluster's display SOC (HEV DISPLAY_SOC, half percent; valid in the
  logs), range from HSCAN (not yet seen on this car). Auxiliary power from the HEV service: the
  electronics load (PWR_OTHER_ECU) reads 260-450 W in the logs.
