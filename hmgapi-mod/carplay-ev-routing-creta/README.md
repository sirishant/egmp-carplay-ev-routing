# CarPlay EV routing (Creta)

Creta Electric India (SU2IEV.IND, 260430) only. Gives Apple Maps the car's charge, range and
charging curve over CarPlay, for EV routing with charging stops, where iOS offers it.

Built from this repository's shared code with the Creta profile
(`vehicles/hyundai/creta-electric/ind-51kwh`), whose numbers are estimates.
Needs HMG-API 1.0.1 and the Wireless CarPlay + Android Auto mod.

After installing it (and after any update that changes what the car offers), delete the
iPhone in the car's phone list and the car in the iPhone's Bluetooth settings, then pair
again: iOS keeps the car's features from the first pairing. Then add the car in Apple Maps
(your picture, then Vehicles).
