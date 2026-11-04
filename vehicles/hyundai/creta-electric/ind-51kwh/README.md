# Hyundai Creta Electric, India, long range (51.4 kWh)

Estimates. The consumption shape is the Ioniq 5 profile's; the charging curve is the Creta's own.

- **Battery:** 46.4 kWh, the usable capacity the car's BMS reports (EV logs of 31 Oct to 3 Nov 2026).
- **Charging:** the curve of the Android Auto EV model (egmp-aa-ev-feat, Creta), fitted to the
  owner's DC sessions after the January 2026 update: 70 kW to 50%, 56 kW at 70%, then the taper to
  6.5 kW at 100% (about 38 minutes for 10-80%; Hyundai says 39). CCS2 rated 100 kW, Type 2 AC 11 kW.
- **Consumption:** the Ioniq 5 values x 0.6 (103-155 Wh/km). Logged driving in India used 80-140 Wh/km.
- **Climbing:** for about 1.6 t: 4.9 Wh per metre up, 3.3 back down (the Ioniq 5's ratio).
- **Live data:** charge from the cluster's display SOC (HEV DISPLAY_SOC, half percent; valid in the
  logs), range from HSCAN (not yet seen on this car). Auxiliary power from the HEV service: the
  electronics load (PWR_OTHER_ECU) reads 260-450 W in the logs.
