# Display Skins

**Unofficial** app for the **Screenmate One** (Android 14) that changes the look of an aftermarket **steering wheel display** in a Tesla: pick a skin, tap it, and it is on the display a few seconds later. It also changes the display's startup image.

![The app, with every skin](docs/app.png)

> **Version 1.0, experimental.** Made for one car, a 2025 Model 3, and tested there **while parked**. The skins marked *New* below have not been driven yet. It uses root access on Screenmate. Use it parked and at your own risk.

## Which display it is for

| | |
|---|---|
| **Type** | Extra instrument display that sits behind the steering wheel, for Model 3 and Model Y |
| **System** | FlyThings (Linux, program `zkgui`). **It is not an Android display** |
| **Screen** | 1280 x 320 |
| **Module** | `HMI_MODULE ZP_A5`, FlyThings V2.1, Allwinner T113 |
| **Software** | **Our own modified version, v29** |

**It does not work on a display with its factory software.** Every skin is made on top of our version v29, which is not published here. The app compares the display's files with the ones the skin expects before changing anything. If they are different it stops and says *"This skin is for version v29 of the display. Nothing was changed"*.

Other displays that look the same may be different inside. Hansshow-style Android displays, and displays of another size, will not work.

## What you need

1. The display above, with our software v29.
2. A **Screenmate One** with **USB debugging** and **Allow rooted debugging** turned on.
3. [**Screenmate Plus**](https://github.com/ngracia/screenmate-plus), with **Steering wheel display** turned on. It makes the small private Wi-Fi link that this app uses to reach the display. The published 0.16 has that link; the newest data and the map need a later version.

## Which data needs Screenmate

The display already gets the basic data from the car by itself. The rest arrives from Screenmate, through Screenmate Plus. A skin keeps working without it, but those parts are empty, hidden or less exact.

| Data | Display alone | Needs Screenmate + Screenmate Plus |
|---|:---:|:---:|
| Speed, gear, speed limit | ✓ | |
| Battery level, range | ✓ | |
| Tyre pressures, open doors and boot | ✓ | |
| Lights, indicators, blind spot, seat belts | ✓ | |
| Outside temperature, time, odometer, trip | ✓ | |
| Motor power, used and recovered energy | approximate | ✓ |
| Battery and cabin temperature | | ✓ |
| Charging power and time left | | ✓ |
| Cruise set speed, Autopilot, hands-on-wheel warning | | ✓ |
| Turn signal camera | | ✓ |
| Map, next turn, arrival time and battery on arrival | | **In development** |

**The map is not ready yet.** The skins have its place prepared, and the map in the pictures is an example. Until Screenmate sends it, the skins show the car or an empty space.

## Available skins

**15 skins**, all with a night and a day version. They come inside the app.

| | Skin | What it is |
|---:|---|---|
| 1 | [**Classic + map**](#classic--map) · New | Today's look, with a place for the map over the car. **Map in development.** |
| 2 | [**Plaid v15**](#plaid-v15) · New | The current Model S Plaid cluster: speed ring, map on the left, round blinker cameras. **Map in development.** |
| 3 | [**Plaid road**](#plaid-road) · New | The earlier Plaid cluster, with the road and your car in the middle. **Map in development.** |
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

*The pictures are drawings with example data, not photos. Left: night. Right: day.*

### Classic + map

**The map does not work yet:** the one in the picture is an example, and for now you see the car and the tyre pressures. When it is ready, it will cover the car only with a destination set, with arrival time and battery on arrival at the top, and a tap will switch between both.

| Night | Day |
|---|---|
| ![Classic + map, night](docs/skins/classicmap-night.jpg) | ![Classic + map, day](docs/skins/classicmap-day.jpg) |

### Plaid v15

Speed on the left of the ring and power on the right, white going up and green for regeneration. Always dark, like the original.

| Night | Day |
|---|---|
| ![Plaid v15, night](docs/skins/plaid15-night.jpg) | ![Plaid v15, day](docs/skins/plaid15-day.jpg) |

### Plaid road

**The road and the car are a drawing.** It does not show the cars or objects around you. Always dark.

| Night | Day |
|---|---|
| ![Plaid road, night](docs/skins/plaidroad-night.jpg) | ![Plaid road, day](docs/skins/plaidroad-day.jpg) |

### Explorer

Map contour lines, trip data first.

| Night | Day |
|---|---|
| ![Explorer, night](docs/skins/mapa-night.jpg) | ![Explorer, day](docs/skins/mapa-day.jpg) |

### Grand Tour

Classic dial with a red needle, 0 to 260.

| Night | Day |
|---|---|
| ![Grand Tour, night](docs/skins/gt-night.jpg) | ![Grand Tour, day](docs/skins/gt-day.jpg) |

### Graphite

Brushed dark metal. Close to today's look.

| Night | Day |
|---|---|
| ![Graphite, night](docs/skins/grafito-night.jpg) | ![Graphite, day](docs/skins/grafito-day.jpg) |

### Horizon

A road into the sunset.

| Night | Day |
|---|---|
| ![Horizon, night](docs/skins/horizonte-night.jpg) | ![Horizon, day](docs/skins/horizonte-day.jpg) |

### Modern S

Flat and quiet, with the lane ahead drawn in blue.

| Night | Day |
|---|---|
| ![Modern S, night](docs/skins/esemoderno-night.jpg) | ![Modern S, day](docs/skins/esemoderno-day.jpg) |

### Night sky

Deep blue with stars.

| Night | Day |
|---|---|
| ![Night sky, night](docs/skins/noche-night.jpg) | ![Night sky, day](docs/skins/noche-day.jpg) |

### Plaid

Dark tartan with a red power bar.

| Night | Day |
|---|---|
| ![Plaid, night](docs/skins/cuadros-night.jpg) | ![Plaid, day](docs/skins/cuadros-day.jpg) |

### Pulse

The ring around the speed fills up as you go faster.

| Night | Day |
|---|---|
| ![Pulse, night](docs/skins/pulso-night.jpg) | ![Pulse, day](docs/skins/pulso-day.jpg) |

### Signature

Round dial with power climbing on its right side, like the classic Model S.

| Night | Day |
|---|---|
| ![Signature, night](docs/skins/eseclasico-night.jpg) | ![Signature, day](docs/skins/eseclasico-day.jpg) |

### Track

Race-style power bars and big numbers.

| Night | Day |
|---|---|
| ![Track, night](docs/skins/pista-night.jpg) | ![Track, day](docs/skins/pista-day.jpg) |

### Warp

Stars stretching at light speed.

| Night | Day |
|---|---|
| ![Warp, night](docs/skins/warp-night.jpg) | ![Warp, day](docs/skins/warp-day.jpg) |

### Zen

No boxes, huge speed. The calmest at night.

| Night | Day |
|---|---|
| ![Zen, night](docs/skins/zen-night.jpg) | ![Zen, day](docs/skins/zen-day.jpg) |

## Startup images

The image the display shows when it turns on: **Red**, **Silver** or **White**.

| Red | Silver | White |
|---|---|---|
| ![Red](docs/skins/bootred-night.jpg) | ![Silver](docs/skins/bootsilver-night.jpg) | ![White](docs/skins/bootwhite-night.jpg) |

**This is different from a skin: it is written to the display's permanent memory.** That block also holds data the display needs to start, so a power cut while saving could leave it **unable to start**. The app only does it in P, only over an image it knows, reads it back afterwards and puts the old one back if something failed. Do not switch the car off until it says **Done**.

## Install

1. Download `display-skins.apk` from [Releases](https://github.com/ngracia/display-skins/releases), copy it to Screenmate, open it and allow the install.
2. Open **Display Skins**. When Screenmate asks **"Allow USB debugging?"**, tick **Always allow** and accept. If the question does not appear, restart Screenmate and open the app again.
3. The skins appear. They come inside the app, so it works without Internet.

**Security:** "Allow rooted debugging" gives full control of Screenmate to the apps and computers you authorise. Only accept ones you recognise.

## Use

- **Tap a skin** to see it bigger, by night and by day. While you look at it, the app gets it ready on the display.
- **Put it on the display** changes it. The display goes dark for a few seconds.
- **New** marks the ones you have not opened yet.
- **Back to the usual look** restarts the display with its own skin.
- **Check for new ones** looks for more on this page.

**A skin lasts until the display turns off.** It is loaded over the usual look and nothing permanent is changed, so turning the display off and on always brings the usual look back.

## How it stays safe

- It changes nothing unless the car is **in P and stopped**. It checks twice: before preparing the skin and right before the change.
- Every package is **signed**. One that is damaged, changed or not signed by us is rejected.
- Each file is read back from the display and compared before it is used.
- A file that the display is using is never written over.
- If the display's program does not start with the new skin, the display restarts by itself with the usual look.
- It writes nothing to the car's CAN bus. From the car it only reads the gear and the speed.
- Its only Internet connection is to GitHub, to look for new skins. It sends no data about you or the car.

## How it works

- `Root.java` connects to Screenmate's own adb (`127.0.0.1:5555`) with a key created on first use, and starts `Pieles.java` as root.
- `Pantalla.java` is a small adb client for the display, at `10.77.0.2` on Screenmate Plus's private link.
- `Piel.java` reads and checks a package, and writes the short script that the display runs: stop the program, mount the files over the originals, start it again.
- `Bloque.java` changes the startup image.

**A package** is a zip with `skin.txt`, its signature (`firma`), the pictures and the files. Format 1 only has images and layouts. Format 2 can also bring the display's program and its picture receiver. Format 3 is a startup image.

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
- [ ] Driving with the three new looks: gear D, round turn signal cameras, day version, tapping the map.
- [ ] Changing the startup image from the app on the real display.
- [ ] The map.

## Notice

Not affiliated with Tesla, Screenmate, FlyThings or the maker of the display. Tesla, Model S and Plaid are trademarks of Tesla, Inc. The MIT licence covers this app's code, not the third-party files inside the skin packages.
