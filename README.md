# Skins for Tesla steering wheel displays

Skins and startup images for the aftermarket **instrument display that sits behind the steering wheel** in a Tesla Model 3 or Model Y, and **Display Skins**, the Android app that puts them on it. Pick one, tap it, and it is on the display a few seconds later.

![The app on a phone](docs/phone.png)

> **Unofficial and experimental.** It is made and tested on the **TLYARD T13 Pro** (see [which displays](#which-displays-it-is-for)), not for every display sold for these cars. Use it parked and at your own risk.

## Three ways to use it

| | What you need | What you get | Status |
|---|---|---|---|
| **Display alone** | An Android phone on the same Wi-Fi as the display | Every skin, with the data the display already gets from the car | New in 1.2. Tested with a simulated display, **not yet on a real one** |
| **With Screenmate One** | Screenmate One **and the [Screenmate Plus](https://github.com/ngracia/screenmate-plus) app. Both are needed** | The same, plus smoother power, temperatures, charging, cruise speed, [turn signal cameras](#turn-signal-cameras) and the [front camera on Screenmate](#front-camera-on-screenmate) | Works. The front camera needs a Screenmate Plus newer than the published 0.16 |
| **With S3XY Commander** | S3XY Commander plugged into the car | Extra car data, in a similar way to how the S3XY Dash gets its data from the Commander. **No cameras and no map** | **Planned. Not available yet** |

The skins are the same in the three cases. What changes is how much data reaches them.

### Why Screenmate Plus is needed

**Screenmate One alone sends nothing to the display.** Screenmate Plus is the app that does it: it creates the private Wi-Fi link, reads the car data and the pictures, and sends them. Display Skins only changes the look.

| App | What it does |
|---|---|
| **Display Skins** (this one) | Puts skins and startup images on the display |
| **[Screenmate Plus](https://github.com/ngracia/screenmate-plus)** | Sends the car data and the turn signal cameras to the display, and shows the display's front camera on Tesla's screen |

Without Screenmate Plus, or with its **Steering wheel display** option off, the display behaves as if there were no Screenmate.

## What works without Screenmate or Commander

| Data | Display alone | With Screenmate and Screenmate Plus | With Commander (planned) |
|---|:---:|:---:|:---:|
| Speed, gear, speed limit | ✓ | ✓ | ✓ |
| Battery level, range | ✓ | ✓ | ✓ |
| Tyre pressures, open doors and boot | ✓ | ✓ | ✓ |
| Lights, indicators, blind spot, seat belts | ✓ | ✓ | ✓ |
| Outside temperature, time, odometer, trip | ✓ | ✓ | ✓ |
| Motor power, used and recovered energy | ≈ slower, approximate | ✓ | To be studied |
| Battery and cabin temperature | Hidden | ✓ | To be studied |
| Charging power and time left | Hidden | ✓ | To be studied |
| Cruise set speed, automatic high beam, hands-on-wheel warning | Hidden | ✓ | To be studied |
| Turn signal cameras, on the display | Hidden | ✓ | ✕ |
| Front camera, if you have one wired to the display | On the display | On Tesla's screen, through Screenmate. Needs a version after 0.16 | On the display |
| Map, next turn, arrival | Hidden | **In development** | ✕ |

When something has no data, the skin still installs and works: that part is hidden, or taken from the display itself as with the power.

### Skin by skin, without Screenmate or Commander

| Skin | Works | Approximate | Not shown |
|---|---|---|---|
| **Classic + map** | Speed, battery, tyres, trip, consumption graph | Power, used, recovered | Map (the car drawing stays in its place), temperatures, charging, cruise speed, cameras |
| **Plaid v15** | Speed ring, battery, outside temperature, time, odometer | Power ring | Map (its place on the left stays empty), charging, cruise speed, cameras |
| **Plaid road** | Speed, road and car drawing, battery, time, odometer | Power bar | Map (its place on the left stays empty), charging, cruise speed, cameras |
| **The other 12** | Speed, battery, tyres, trip, consumption graph | Power, used, recovered | Temperatures, charging, cruise speed, cameras |

The app shows this same list when you open each skin.

## Cameras, with Screenmate and Screenmate Plus

*The pictures in this section are drawings, not photos.*

### Turn signal cameras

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

**How it works:** Tesla shows its side camera on the car's screen when you indicate. Screenmate Plus finds that window in the picture, cuts out only the camera and sends it to the display. Measured while parked, the first picture takes about half a second and then it runs at about 30 pictures a second.

**To turn it on**

1. In Tesla's settings, turn on the blind spot camera that opens with the indicators.
2. In Screenmate Plus, turn on **Steering wheel display**.
3. Optional: turn off Screenmate's own turn signal camera window, to see it only on the display.

**Limits**

- It needs a skin or our v29 look. The display's factory pages do not have it.
- If Tesla does not show its camera, there is nothing to send.
- The right-hand picture has failed at times.
- The mirror shape of the Plaid skins has not been seen with real indicators yet.

### Front camera on Screenmate

**Shows on Tesla's big screen, through Screenmate, the front camera that is wired to the steering wheel display**, next to Tesla's side and rear cameras, when you are moving slowly.

![The front camera is wired to the steering wheel display, which sends the picture over the private Wi-Fi to the Screenmate box, which is wired to Tesla's screen](docs/front-camera.jpg)

**What you need, besides Screenmate and Screenmate Plus:** a front camera connected to the display's own camera input. Many of these displays offer one as an accessory.

**Why not Tesla's own front camera?** Tesla started to offer a front camera in the Model 3 with the 2026 models. Our test car is an earlier one and did not come with it, so we use the one connected to the display.

**When it appears**

| Situation | What happens |
|---|---|
| You select **D** while stopped | The front camera appears together with Tesla's cameras |
| You go above **20 km/h** | It goes away by itself |
| You slow down below **10 km/h** | It comes back |
| You are in **R** | Rear view first. Tap the picture to switch between rear and front |
| You press the **camera button** on the steering wheel | Shows or hides it, along with Tesla's cameras |
| You select **P** | It closes |

When Tesla shows nearby obstacles, its obstacle map is shown with it.

**How it works:** the display reads its camera and sends the pictures to the Screenmate box over the private Wi-Fi link, at 960 x 540 and about 25 pictures a second. Screenmate, connected by cable, shows them on Tesla's screen. While it is used this way, the display does not open its own camera page, so the speed stays visible. Without Screenmate, the camera can still be seen on the display itself.

**To turn it on:** in Screenmate Plus, turn on **Steering wheel display** and then **Front camera from the display**.

**Limits**

- **It is not in the published Screenmate Plus 0.16.** It works in our test version and will come in a later one.
- To open Tesla's cameras when you select D, Screenmate Plus taps the **Camera** icon on Tesla's bar, so that icon must be there.
- A weak Wi-Fi signal can make the picture less smooth.

**Both cameras are an aid, not a safety system.** The pictures arrive with some delay: always use your mirrors and look around. No picture is saved or sent to the Internet.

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

Download `display-skins.apk` from [Releases](../../releases). It is the same app for both.

### On an Android phone

For Android 10 or later. There is no iPhone version.

1. Open the file on the phone and allow the install.
2. Turn the display on and put the phone on **the same Wi-Fi as the display**: either the one the display creates, or the one the display is connected to.
3. Open **Display Skins**. If it does not find the display by itself, tap **Find display**.

The display's own Wi-Fi has no Internet. If the phone asks whether to stay connected, say yes.

### On Screenmate One

1. **Install [Screenmate Plus](https://github.com/ngracia/screenmate-plus) first. It is required**, and turn on **Steering wheel display**. It makes the private Wi-Fi link to the display; without it, Display Skins cannot reach the display from Screenmate.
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
