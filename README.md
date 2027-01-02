# Skins for Tesla steering wheel displays

Skins and startup images for the aftermarket **instrument display that sits behind the steering wheel** in a Tesla Model 3 or Model Y, and **Display Skins**, the Android app that puts them on it. Pick one, tap it, and it is on the display a few seconds later.

![The app on a phone](docs/phone.png)

> **Unofficial and experimental.** It is made and tested on the **TLYARD T13 Pro** (see [which displays](#which-displays-it-is-for)), not for every display sold for these cars. Use it parked and at your own risk.

## Three ways to use it

| | What you need | What you get | Status |
|---|---|---|---|
| **Display alone** | An Android phone on the same Wi-Fi as the display | Every skin, with the data the display already gets from the car | New in 1.2. Tested with a simulated display, **not yet on a real one** |
| **With Screenmate One** | Screenmate One **and the [TwinMate](https://github.com/ngracia/twinmate) app. Both are needed** | The same, plus smoother power, temperatures, charging, cruise speed and [turn signal cameras](#turn-signal-cameras) | **Being tested** |
| **With S3XY Commander** | S3XY Commander plugged into the car | The same skins, with extra car data, in a similar way to how the S3XY Dash gets its data from the Commander. No camera pictures and no map. See [With S3XY Commander](#with-s3xy-commander) | **Expected to work. Not available yet** |

The skins are the same in the three cases. What changes is how much data reaches them.

### With S3XY Commander

**It can be done: the Commander gives the data the skins need.** The skins are not only for Screenmate. They are expected to work with the Commander too, without Screenmate One or TwinMate.

- **Confirmed, from public sources (January 2027):** the Commander shares live car data with other apps. Enhance explains it in [its own guide](https://www.enhauto.com/blogs/all/scanmytesla-and-other-apps), and the open projects listed below read it.
- **Not done yet:** our part, which takes that data to the display. We have not tested it with a real Commander, so it is **not available yet**.

**What each part of a skin would use**

| In the skin | Commander data | Bluetooth | Wi-Fi |
|---|---|:---:|:---:|
| Power, used and recovered energy | Battery voltage and current. The energy is worked out from them | ✓ | ✓ |
| Battery temperature | Highest and lowest cell temperature | ✓ | ✓ |
| Cabin temperature | Cabin temperature estimated by the car | ✕ | ✓ |
| Charging power | Battery voltage and current while charging | ✓ | ✓ |
| Charging time left | Not sent. It can be estimated from the energy missing and the power | ≈ | ≈ |
| Cruise set speed | Set speed of the cruise control | ✕ | ✓ |
| Automatic high beam | Whether it is turned on | ✓ | ✓ |
| Hands-on-wheel warning | Autopilot hands-on state | ✓ | ✓ |
| Arrival time and battery on arrival | Minutes to arrival and energy at arrival. Needs Enhance's Tesla API add-on | ✓ | ✕ |
| Map and next turn | Not in the data found | ✕ | ✕ |
| Turn signal cameras | Not in the data found: it is car data, not video | ✕ | ✕ |

✓ the data is there. ≈ can be estimated. ✕ not found. The Bluetooth column comes from a project checked in a Model 3. The Wi-Fi column comes from the public list of Tesla signals, last updated in 2023: **on newer cars, such as the 2024 Model 3, each one must be checked**.

Speed, gear, battery level, tyres, doors, lights and indicators need nothing from the Commander: the display already gets them from the car.

**What is still to be solved**

- The Commander's Wi-Fi accepts **one device at a time**, so ScanMyTesla or a similar app could not be used at the same moment. Over Bluetooth, Enhance's own app has to be closed.
- How the data reaches the display: directly over Wi-Fi, or through an Android phone.

**Where this comes from**

- [Enhance: linking other apps with the Commander](https://www.enhauto.com/blogs/all/scanmytesla-and-other-apps)
- [S3XYCommander](https://github.com/niklaswa/S3XYCommander): about 130 values over Bluetooth, around 10 times a second
- [S3XY-candump](https://github.com/tumik/S3XY-candump): raw car data over Wi-Fi, tested on a 2022 Model 3
- [S3XY Commander Dashboard](https://github.com/belotte55/s3xy-commander-dashboard): an iPhone dashboard that uses the Bluetooth data
- [model3dbc](https://github.com/joshwardell/model3dbc): public list of Tesla signals

### Why TwinMate is needed with Screenmate

> 🧪 **TwinMate is being tested.** It is a test version, installed in our car for the first time on 2 January 2027. You can use the skins with the [display alone](#what-works-without-screenmate-or-commander) meanwhile.

**Screenmate One alone sends nothing to the display.** TwinMate is the app that does it: it creates the private Wi-Fi link, reads the car data and the pictures, and sends them. Display Skins only changes the look.

| App | What it does |
|---|---|
| **Display Skins** (this one) | Puts skins and startup images on the display |
| **[TwinMate](https://github.com/ngracia/twinmate)** | Sends the car data and the turn signal cameras to the display |

Without TwinMate, or with its **Link to the display** option off, the display behaves as if there were no Screenmate.

## What works without Screenmate or Commander

| Data | Display alone | With Screenmate and TwinMate | With Commander (not available yet) |
|---|:---:|:---:|:---:|
| Speed, gear, speed limit | ✓ | ✓ | ✓ |
| Battery level, range | ✓ | ✓ | ✓ |
| Tyre pressures, open doors and boot | ✓ | ✓ | ✓ |
| Lights, indicators, blind spot, seat belts | ✓ | ✓ | ✓ |
| Outside temperature, time, odometer, trip | ✓ | ✓ | ✓ |
| Motor power, used and recovered energy | ≈ slower, approximate | ✓ | Possible |
| Battery and cabin temperature | Hidden | ✓ | Possible |
| Charging power and time left | Hidden | ✓ | Possible |
| Cruise set speed, automatic high beam, hands-on-wheel warning | Hidden | ✓ | Possible |
| Turn signal cameras, on the display | Hidden | ✓ | ✕ |
| Map and next turn | Hidden | **Being tested** | ✕ |
| Arrival time and battery on arrival | Hidden | **In development** | Possible |

When something has no data, the skin still installs and works: that part is hidden, or taken from the display itself as with the power.

"Possible" means that the Commander gives that data, but our part is not made yet. Details in [With S3XY Commander](#with-s3xy-commander).

### Skin by skin, without Screenmate or Commander

| Skin | Works | Approximate | Not shown |
|---|---|---|---|
| **Classic + map** | Speed, battery, tyres, trip, consumption graph | Power, used, recovered | Map (the car drawing stays in its place), temperatures, charging, cruise speed, cameras |
| **Plaid v15** | Speed ring, battery, outside temperature, time, odometer | Power ring | Map (its place on the left stays empty), charging, cruise speed, cameras |
| **Plaid road** | Speed, road and car drawing, battery, time, odometer | Power bar | Map (its place on the left stays empty), charging, cruise speed, cameras |
| **The other 12** | Speed, battery, tyres, trip, consumption graph | Power, used, recovered | Temperatures, charging, cruise speed, cameras |

The app shows this same list when you open each skin.

## Turn signal cameras

**All 15 skins have them. They need Screenmate One and TwinMate.** *The pictures are drawings, not photos.* These are some examples; [each skin](#available-skins) has its own.

**When you turn on an indicator, the display shows the camera of that side**, and hides it when you turn the indicator off. It uses the car's own cameras: there is nothing to install.

| Left, Classic | Right, Classic |
|---|---|
| ![Left turn signal camera in the Classic look](docs/turn-left-classic.jpg) | ![Right turn signal camera in the Classic look](docs/turn-right-classic.jpg) |

| Left, Plaid v15 | Right, Plaid road |
|---|---|
| ![Left turn signal camera in Plaid v15](docs/turn-left-plaid15.jpg) | ![Right turn signal camera in Plaid road](docs/turn-right-plaidroad.jpg) |

**Where it appears**

| Skin | Left | Right | Shape |
|---|---|---|---|
| **Classic + map and the other 12** | Left side, over battery and consumption | Right side, over the map or the car | Rounded rectangle |
| **Plaid v15** | Left side, over the map | Right side | Mirror with soft edges and a green arrow |
| **Plaid road** | Left side, over the map | In the centre, over the road, so the speed stays visible | Mirror with soft edges and a green arrow |

The speed is never covered.

**How it works:** Tesla shows its side camera on the car's screen when you indicate. TwinMate finds that window in the picture, cuts out only the camera and sends it to the display. Measured while parked, the first picture takes about half a second and then it runs at about 30 pictures a second.

**To turn it on**

1. In Tesla's settings, turn on the blind spot camera that opens with the indicators.
2. In TwinMate, turn on **Link to the display**.
3. Optional: turn off Screenmate's own turn signal camera window, to see it only on the display.

**Limits**

- It needs a skin or our v29 look. The display's factory pages do not have it.
- If Tesla does not show its camera, there is nothing to send.
- The right-hand picture has failed at times.
- **There are no pictures until Screenmate and the display have started and found each other.** From a Screenmate that was off, that took almost 2 minutes in our car; with both already awake, 6 seconds. See [the times, and how to shorten them](https://github.com/ngracia/twinmate#how-long-it-takes-to-start).
- The mirror shape of the Plaid skins has not been seen with real indicators yet.

**The camera is an aid, not a safety system.** The picture arrives with some delay: always use your mirrors and look around. No picture is saved or sent to the Internet.

## Which displays it is for

**The display we test on is the TLYARD T13 Pro**, and it is the only one confirmed:

| | |
|---|---|
| **Sold as** | **TLYARD T13 Pro**, 8.8", advertised for the Model 3 Highland |
| **Type** | Instrument display behind the steering wheel |
| **System** | FlyThings (Linux, program `zkgui`). **It is not an Android display** |
| **Screen** | 1280 x 320, touch |
| **Module** | `HMI_MODULE ZP_A5`, FlyThings V2.1, Allwinner T113 |
| **Software** | **Our own modified version, v29**, made from factory version `V0.0.43_260119` |

**It does not work on a display with its factory software.** The skins are made on top of our v29, which is not published yet. The app compares the display's files with the ones the skin expects. If they are different it stops and says *"This skin is for version v29 of the display. Nothing was changed"*.

### Displays where it could work

This list comes from shop listings and public projects, checked in January 2027. **Apart from the first row, nobody has tried them.** The same model name can hide different hardware, and shops contradict each other.

| Display | Advertised | Could it work? |
|---|---|---|
| **TLYARD T13 Pro** (module `ZP_A5`) | 8.8", 1280 x 320, Linux. Model 3 Highland | ✅ **Yes. This is the one we test on** |
| [TLYARD T12 Pro](https://tlyard.com/products/model-3-y-highland-8-8-inch-touch-dashboard-screen) | 8.8", 1280 x 320 | 🟡 Good candidate: same maker and size. The module must be checked |
| [TLYARD T3 Pro](https://tlyard.com/products/model-3-y-9-inches-front-camera-carplay-instrument-cluster) | 8.8", mounted at the air vents. Model 3 until 2023 and Model Y | 🟡 Possible candidate. The resolution and the module must be checked |
| [Tesery 8.8"](https://www.tesery.com/products/8-8-inch-touch-screen-instrument-cluster-dashboard-display-for-model-3-y) and similar 8.8" ones from other shops | 1280 x 320, "custom Linux". Some listings say 1280 x 480 | 🟡 Possible candidate. The module must be checked |
| [Generic 9.66" sold on Alibaba](https://www.alibaba.com/product-detail/For-Tesla-Y-Juniper-Instrument-Cluster_1601585391617.html) | 1280 x 320, Linux | 🟡 Possible candidate. The module must be checked |
| [Tesery 9.6"](https://www.tesery.com/products/9-6-inch-instrument-cluster-dashboard-display-for-tesla-model-3-y), [Yeslak T9](https://www.yeslak.com/products/9-6-carplay-instrument-cluster-for-tesla-model-3-y-ly) | 1920 x 480, Linux | 🟠 Not with these skins: they would have to be redrawn for that size |
| [Enhance S3XY Dash](https://github.com/oliexe/Dashborne) | 1920 x 480, FlyThings, T113 | 🟠 Same family of system, but other size and other program. Not with these skins |
| Hansshow F9 and other 1920 x 720 displays | Linux or Android, depending on the version | ❌ No |
| TLYARD 8.9" and 10.88" displays | Other sizes, 1920 x 720 in the 8.9" one | ❌ No |
| Any Android display (for example 10.25" ones) | Android | ❌ No |

**How to tell if yours is a candidate:** it must be 1280 x 320, and not Android. The same model can also be sold under other brands. If its information screen says `ZP_A5`, open an issue with the version it shows.

## Display updates

The manufacturer can send updates to these displays over the Internet, and one would remove our software. **In our v29 those updates are turned off**, and every skin keeps them off. **Display updates**, in the app, checks it on your display and tells you.

The app **cannot switch them on or off yet**: that means changing the display's permanent memory. It is planned.

## Available skins

**15 skins**, all with a night and a day version. They come inside the app.

| | Skin | What it is |
|---:|---|---|
| 1 | [**Classic + map**](#classic--map) · New | Today's look, with a place for the map over the car. **Map being tested.** |
| 2 | [**Plaid v15**](#plaid-v15) · New | The current Model S Plaid cluster: speed ring, map on the left, round blinker cameras. **Map being tested.** |
| 3 | [**Plaid road**](#plaid-road) · New | The earlier Plaid cluster, with the road and your car in the middle. **Map being tested.** |
| 4 | [**Explorer**](#explorer) | Map contour lines, trip data first. |
| 5 | [**Grand Tour**](#grand-tour) | Classic dial with a red needle, 0 to 260. |
| 6 | [**Graphite**](#graphite) | Brushed dark metal. Close to today's look. |
| 7 | [**Horizon**](#horizon) | A road into the sunset. |
| 8 | [**Modern S**](#modern-s) | Flat and quiet, with the lane ahead drawn in blue. |
| 9 | [**Night sky**](#night-sky) | Deep blue with stars. |
| 10 | [**Plaid**](#plaid) | Dark tartan with a red power bar. |
| 11 | [**Pulse**](#pulse) | The ring around the speed fills up as you go faster. |
| 12 | [**Signature**](#signature) | Round dial with power climbing on its right side, like the classic Model S. |
| 13 | [**Track**](#track) | Race-style power bars and big numbers. |
| 14 | [**Warp**](#warp) | Stars stretching at light speed. |
| 15 | [**Zen**](#zen) | No boxes, huge speed. The calmest at night. |

*The pictures are drawings with example data, not photos. Each skin shows its night and day versions and, below, the left and right turn signal cameras.*

**The cameras need Screenmate One and TwinMate.** With the display alone, or with S3XY Commander, the skin looks like the first two pictures.

### Classic + map

**The map is being tested:** the one in the picture is an example. With TwinMate and a destination set in Tesla's own navigation, it covers the car when you start moving, and a tap switches between both. We have seen it work in the car while parked, but too slow. This version looks for a new map picture twice as often; **it has not been tried in the car yet**. Battery on arrival is still missing.

| Night | Day |
|---|---|
| ![Classic + map, night](docs/skins/classicmap-night.jpg) | ![Classic + map, day](docs/skins/classicmap-day.jpg) |

| Left turn signal | Right turn signal |
|---|---|
| ![Classic + map, left turn signal camera](docs/turn/classicmap-left.jpg) | ![Classic + map, right turn signal camera](docs/turn/classicmap-right.jpg) |

### Plaid v15

Speed on the left of the ring and power on the right, white going up and green for regeneration. Always dark, like the original.

| Night | Day |
|---|---|
| ![Plaid v15, night](docs/skins/plaid15-night.jpg) | ![Plaid v15, day](docs/skins/plaid15-day.jpg) |

| Left turn signal | Right turn signal |
|---|---|
| ![Plaid v15, left turn signal camera](docs/turn/plaid15-left.jpg) | ![Plaid v15, right turn signal camera](docs/turn/plaid15-right.jpg) |

### Plaid road

**The road and the car are a drawing.** It does not show the cars or objects around you. Always dark.

| Night | Day |
|---|---|
| ![Plaid road, night](docs/skins/plaidroad-night.jpg) | ![Plaid road, day](docs/skins/plaidroad-day.jpg) |

| Left turn signal | Right turn signal |
|---|---|
| ![Plaid road, left turn signal camera](docs/turn/plaidroad-left.jpg) | ![Plaid road, right turn signal camera](docs/turn/plaidroad-right.jpg) |

### Explorer

Map contour lines, trip data first.

| Night | Day |
|---|---|
| ![Explorer, night](docs/skins/mapa-night.jpg) | ![Explorer, day](docs/skins/mapa-day.jpg) |

| Left turn signal | Right turn signal |
|---|---|
| ![Explorer, left turn signal camera](docs/turn/mapa-left.jpg) | ![Explorer, right turn signal camera](docs/turn/mapa-right.jpg) |

### Grand Tour

Classic dial with a red needle, 0 to 260.

| Night | Day |
|---|---|
| ![Grand Tour, night](docs/skins/gt-night.jpg) | ![Grand Tour, day](docs/skins/gt-day.jpg) |

| Left turn signal | Right turn signal |
|---|---|
| ![Grand Tour, left turn signal camera](docs/turn/gt-left.jpg) | ![Grand Tour, right turn signal camera](docs/turn/gt-right.jpg) |

### Graphite

Brushed dark metal. Close to today's look.

| Night | Day |
|---|---|
| ![Graphite, night](docs/skins/grafito-night.jpg) | ![Graphite, day](docs/skins/grafito-day.jpg) |

| Left turn signal | Right turn signal |
|---|---|
| ![Graphite, left turn signal camera](docs/turn/grafito-left.jpg) | ![Graphite, right turn signal camera](docs/turn/grafito-right.jpg) |

### Horizon

A road into the sunset.

| Night | Day |
|---|---|
| ![Horizon, night](docs/skins/horizonte-night.jpg) | ![Horizon, day](docs/skins/horizonte-day.jpg) |

| Left turn signal | Right turn signal |
|---|---|
| ![Horizon, left turn signal camera](docs/turn/horizonte-left.jpg) | ![Horizon, right turn signal camera](docs/turn/horizonte-right.jpg) |

### Modern S

Flat and quiet, with the lane ahead drawn in blue.

| Night | Day |
|---|---|
| ![Modern S, night](docs/skins/esemoderno-night.jpg) | ![Modern S, day](docs/skins/esemoderno-day.jpg) |

| Left turn signal | Right turn signal |
|---|---|
| ![Modern S, left turn signal camera](docs/turn/esemoderno-left.jpg) | ![Modern S, right turn signal camera](docs/turn/esemoderno-right.jpg) |

### Night sky

Deep blue with stars.

| Night | Day |
|---|---|
| ![Night sky, night](docs/skins/noche-night.jpg) | ![Night sky, day](docs/skins/noche-day.jpg) |

| Left turn signal | Right turn signal |
|---|---|
| ![Night sky, left turn signal camera](docs/turn/noche-left.jpg) | ![Night sky, right turn signal camera](docs/turn/noche-right.jpg) |

### Plaid

Dark tartan with a red power bar.

| Night | Day |
|---|---|
| ![Plaid, night](docs/skins/cuadros-night.jpg) | ![Plaid, day](docs/skins/cuadros-day.jpg) |

| Left turn signal | Right turn signal |
|---|---|
| ![Plaid, left turn signal camera](docs/turn/cuadros-left.jpg) | ![Plaid, right turn signal camera](docs/turn/cuadros-right.jpg) |

### Pulse

The ring around the speed fills up as you go faster.

| Night | Day |
|---|---|
| ![Pulse, night](docs/skins/pulso-night.jpg) | ![Pulse, day](docs/skins/pulso-day.jpg) |

| Left turn signal | Right turn signal |
|---|---|
| ![Pulse, left turn signal camera](docs/turn/pulso-left.jpg) | ![Pulse, right turn signal camera](docs/turn/pulso-right.jpg) |

### Signature

Round dial with power climbing on its right side, like the classic Model S.

| Night | Day |
|---|---|
| ![Signature, night](docs/skins/eseclasico-night.jpg) | ![Signature, day](docs/skins/eseclasico-day.jpg) |

| Left turn signal | Right turn signal |
|---|---|
| ![Signature, left turn signal camera](docs/turn/eseclasico-left.jpg) | ![Signature, right turn signal camera](docs/turn/eseclasico-right.jpg) |

### Track

Race-style power bars and big numbers.

| Night | Day |
|---|---|
| ![Track, night](docs/skins/pista-night.jpg) | ![Track, day](docs/skins/pista-day.jpg) |

| Left turn signal | Right turn signal |
|---|---|
| ![Track, left turn signal camera](docs/turn/pista-left.jpg) | ![Track, right turn signal camera](docs/turn/pista-right.jpg) |

### Warp

Stars stretching at light speed.

| Night | Day |
|---|---|
| ![Warp, night](docs/skins/warp-night.jpg) | ![Warp, day](docs/skins/warp-day.jpg) |

| Left turn signal | Right turn signal |
|---|---|
| ![Warp, left turn signal camera](docs/turn/warp-left.jpg) | ![Warp, right turn signal camera](docs/turn/warp-right.jpg) |

### Zen

No boxes, huge speed. The calmest at night.

| Night | Day |
|---|---|
| ![Zen, night](docs/skins/zen-night.jpg) | ![Zen, day](docs/skins/zen-day.jpg) |

| Left turn signal | Right turn signal |
|---|---|
| ![Zen, left turn signal camera](docs/turn/zen-left.jpg) | ![Zen, right turn signal camera](docs/turn/zen-right.jpg) |

## Startup images

The image the display shows when it turns on: **Red**, **Silver** or **White**, one of three designs for **Model 3** and **Model Y**, or a **red Model 3**.

| Red | Silver | White |
|---|---|---|
| ![Red](docs/skins/bootred-night.jpg) | ![Silver](docs/skins/bootsilver-night.jpg) | ![White](docs/skins/bootwhite-night.jpg) |

| | Model 3 | Model Y |
|---|---|---|
| **Badge** | ![Badge, Model 3](docs/skins/bootbadge3-night.jpg) | ![Badge, Model Y](docs/skins/bootbadgey-night.jpg) |
| **Outline and name** | ![Outline and name, Model 3](docs/skins/bootmodel3-night.jpg) | ![Outline and name, Model Y](docs/skins/bootmodely-night.jpg) |
| **Outline** | ![Outline, Model 3](docs/skins/bootline3-night.jpg) | ![Outline, Model Y](docs/skins/bootliney-night.jpg) |

| Model 3 red |
|---|
| ![Model 3 red](docs/skins/bootcar3-night.jpg) |

The outlines are our own drawing, so they are approximate. **The seven Model 3 and Model Y images have not been tried on a real display yet.**

**Picture credits for Model 3 red:** the car is an edited picture that appears to be a Tesla press photo. We do not own it, and the MIT licence does not cover it. If you hold the rights and want it removed, open an issue. The wheel covers come from [this public domain (CC0) photo](https://commons.wikimedia.org/wiki/File:24_Tesla_Model_3_Long_Range.jpg).

**This is different from a skin: it is written to the display's permanent memory.** That block also holds data the display needs to start, so a power cut while saving could leave it **unable to start**. The app only does it in P, only over an image it knows, reads it back afterwards and puts the old one back if something failed. Do not switch the car off until it says **Done**.

## Install

Download `display-skins.apk` from [Releases](../../releases). It is the same app for both.

### On an Android phone

For Android 10 or later. There is no iPhone version.

1. Open the file on the phone and allow the install.
2. Turn the display on and put the phone on **the same Wi-Fi as the display**: either the one the display creates, or the one the display is connected to.
3. Open **Display Skins**. If it does not find the display by itself, tap **Find display**.

The display's own Wi-Fi has no Internet. If the phone asks whether to stay connected, say yes.

### On Screenmate One

1. **Install [TwinMate](https://github.com/ngracia/twinmate) first. It is required**, and turn on **Link to the display**. It makes the private Wi-Fi link to the display; without it, Display Skins cannot reach the display from Screenmate.
2. Turn on **USB debugging** and **Allow rooted debugging** in Developer options.
3. Copy `display-skins.apk` to Screenmate, open it and allow the install.
4. Open **Display Skins**. When Screenmate asks **"Allow USB debugging?"**, tick **Always allow** and accept. If the question does not appear, restart Screenmate and open the app again.

**Security:** "Allow rooted debugging" gives full control of Screenmate to the apps and computers you authorise. Only accept ones you recognise. The phone needs none of this.

![The app on Screenmate](docs/app.png)

## Use

- **Tap a skin** to see it bigger, by night and by day, and to read what it shows without Screenmate. While you look at it, the app gets it ready on the display.
- **Put it on the display** changes it. The display goes dark for a few seconds.
- **New** marks the ones you have not opened yet.
- **Back to the usual look** restarts the display with its own skin.
- **Check for new ones** looks for more on this page.
- **Display updates** checks that the display cannot update itself.

**A skin lasts until the display turns off.** It is loaded over the usual look and nothing permanent is changed, so turning the display off and on always brings the usual look back.

## How it stays safe

- It changes nothing unless the car is **in P and stopped**. It checks twice: before preparing the skin and right before the change. On Screenmate it asks the car; on a phone it reads the gear and speed from the display itself. If it cannot tell, it does nothing.
- Every package is **signed**. One that is damaged, changed or not signed by us is rejected.
- Each file is read back from the display and compared before it is used.
- A file that the display is using is never written over.
- If the display's program does not start with the new skin, the display restarts by itself with the usual look.
- It writes nothing to the car's CAN bus. From the car it only reads the gear and the speed.
- On a phone it only looks for the display on the Wi-Fi you are connected to, and it searches the whole network only when you tap **Find display**.
- Its only Internet connection is to GitHub, to look for new skins. It sends no data about you or the car.

## How it works

- `Root.java` decides where it is running. On Screenmate it connects to Screenmate's own adb (`127.0.0.1:5555`) with a key created on first use, and starts `Pieles.java` as root.
- `Movil.java` is the phone side: it finds the display on the Wi-Fi and runs the same `Pieles.java`, without root.
- `Marcha.java` reads gear and speed from the display with a tiny read-only program (`nativo/marcha.c`).
- `Datos.java` says what each skin shows without Screenmate.
- `Pantalla.java` is a small adb client for the display.
- `Piel.java` reads and checks a package, and writes the short script that the display runs: stop the program, mount the files over the originals, start it again.
- `Bloque.java` changes the startup image.

**A package** is a zip with `skin.txt`, its signature (`firma`), the pictures and the files. Format 1 only has images and layouts. Format 2 can also bring the display's program and its picture receiver. Format 3 is a startup image. Two optional lines say what it needs from Screenmate (`needs`) and what is seen instead of the map (`alone`).

## Build

You need Java 17 or later and the Android SDK (`build-tools;35.0.0` and `platforms;android-34`), in `ANDROID_HOME` or `.sdk`.

```sh
sh probar.sh     # tests, no Android needed
sh compilar.sh   # creates build/display-skins.apk
```

The first build creates a signing key in `keystore/`. **Keep a copy and never upload it.** Code names and comments are in Spanish.

## Tested

- [x] Loading Classic + map, Plaid v15 and Plaid road on the real display, parked, also one after another.
- [x] Recognising the skin and the startup image that are on the display.
- [x] Damaged packages, failed uploads and failed saves, on a simulated display.
- [x] The phone app in an Android 14 emulator against a simulated display: finding it, loading a skin, refusing in gear D, saving a startup image.
- [ ] The phone app on a real phone and the real display.
- [ ] Driving with the three new looks: gear D, round turn signal cameras, day version, tapping the map.
- [ ] Changing the startup image from the app on the real display.
- [ ] The map.

## Notice

Not affiliated with Tesla, Screenmate, Enhance (S3XY), FlyThings or the maker of the display. Tesla, Model S and Plaid are trademarks of Tesla, Inc. The MIT licence covers this app's code, not the third-party files inside the skin packages.
