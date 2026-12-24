# Christmas Clock

A native [Kiosk Satellite](https://kiosksatellite.com/) screensaver for Android wall displays. A fixed 24-hour clock sits above a snowy village. Two layers of snow drift past the houses and fade away near the digits. The scene adapts to portrait, landscape and the narrower space next to Now Playing.

<p align="center">
  <img src="docs/screenshots/portrait.webp" width="23%" alt="Stacked hours and minutes during a daytime snowstorm with frost around the edges">
  <img src="docs/screenshots/landscape.webp" width="73%" alt="Single-line clock and German date above a Christmas train crossing the village at night">
</p>

Requires Android 7.0 (API 24) or newer and Kiosk Satellite 2026.10.35 or newer. The plugin only requests `screensaver`. It reads the device time and locale, draws everything locally and sends no data anywhere. It needs no WebView, Home Assistant connection or network access at runtime.

## A winter day

The sky follows the device's local time. Dawn runs from 06:30 to 08:00 and dusk from 16:00 to 17:30. The sun arcs from left to right between 07:15 and 16:45. The crescent moon makes the return to daylight through midnight. These are fixed winter hours, not astronomical calculations. The landscape updates once per minute and the text adapts to the light behind it.

Watch for Santa flying over the rooftops, a curious reindeer or a snowman who builds himself and waves. A flashing red light and a lowering barrier announce the steam train before it crosses the path. During a brief snowstorm, frost crystals spread inward from the edges of the display, then melt away as the wind dies down. After dark, shooting stars can cross the sky too.

The first surprise appears after 15 to 35 seconds. Each animation ends before a random pause of 50 to 110 seconds, and the next one is always different. Kiosk Satellite still handles all touches.

## Installation

### Install in Kiosk Satellite

Open Christmas Clock in your Kiosk Satellite to review the plugin and its permissions before installing.

[![Install in Kiosk Satellite](https://kiosksatellite.com/img/badges/plugin-add.svg)](https://kiosksatellite.com/redirect/plugin/?repository=nquirmbach/kiosk-satellite-christmas-clock)

### Manual

Open **Settings > Plugin Manager** in Kiosk Satellite or Remote Admin:

1. Enable plugins, choose **Add plugin** and paste `https://github.com/nquirmbach/kiosk-satellite-christmas-clock`.
2. Choose **Preview**, review the code and permissions, then select **Trust and install** if you trust the plugin. Enable **Christmas Clock**.
3. Choose **Winter Village (Christmas Clock)** under **Screensaver > Screensaver mode** or in a schedule entry. Start the screensaver from the kiosk menu to preview it.

For a local build, use **Plugin Manager > Developer Tools > Install from ZIP** instead. ZIP installs do not receive GitHub update checks. Use the same source for subsequent updates; switching sources can require uninstalling the plugin and losing its settings.

## Display settings

The default is `HH:MM` with no seconds. Under **Plugin Manager > Christmas Clock**, two independent switches apply immediately:

- **Stack hours above minutes** puts the two hour digits above the two minute digits, without a colon. Turn it off to return to one line.
- **Show weekday and date** adds a localized date below either layout without moving the digits.

Kiosk Satellite controls [scheduling, brightness, widgets and wake triggers](https://kiosksatellite.com/docs/screensavers/). For a completely stationary clock, leave **Pixel shift** off. Disable any existing clock widget if it duplicates the time.

- **Daily schedule:** add a start time for Winter Village and a second entry for the previous mode, such as Clock or Black. Each entry lasts until the next one.
- **Short display period:** set **Turn screen off after** to the desired number of minutes. Enable **Use a black screen instead** to keep the panel powered while showing black at zero brightness. A black overlay is not a physical display-off event; check power consumption on battery-powered displays.
- **Revert:** restore the previous mode and any schedule entries before disabling Christmas Clock. Kiosk Satellite retains unavailable mode IDs and may otherwise show black.

## Build and test

Use Git, Python 3.10+, JDK 17, Maven 3.9 and an Android SDK with platform 35 and build-tools 35.0.0. Set `JAVA_HOME` and `ANDROID_HOME` to the appropriate installations. The first run downloads the pinned [SDK 1 and packaging tools](https://github.com/jxlarrea/kiosk-satellite-plugins) into `.ks-sdk/` and resolves test dependencies.

```sh
python3 tools/test.py
python3 tools/build.py --android-platform 35
```

The JVM tests use Robolectric and do not contact a kiosk. They exercise visibility and wake behavior on API 24, 27 and 34. Native graphics tests render the layouts, sky transitions and visitor scenes as PNGs under `target/` with a substitute typeface. Kiosk Satellite supplies its own font at runtime. Check readability, touch dismissal, wake triggers and power use on a real device before unattended use.

The official builder compiles only the plugin into DEX. `dist/` contains the installable ZIP, its SHA-256 checksum, release manifest and a compile-time SDK JAR. Do not install or publish the SDK JAR.

## Releases

Pull requests and pushes to `main` produce preview images and a test package in GitHub Actions. To distribute an approved version, publish a stable GitHub release from its source tag, for example `v1.0.0`. The workflow uses the tag version, runs the tests, verifies the package and attaches the manifest, ZIP and checksum using GitHub Actions. Kiosk Satellite rejects manually uploaded release assets. See the [plugin release requirements](https://github.com/jxlarrea/kiosk-satellite-plugins/blob/main/docs/creating-plugins.md#repository-and-release).

## License

[Apache License 2.0](LICENSE).
