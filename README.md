# Neural voice skin for Kiosk Satellite

A voice skin for [Kiosk Satellite](https://kiosksatellite.com/): composed, precise and a little technical.

![The skin answering a question](assets/voice-skin.png)

On one side sits an instrument: a lit sphere with a small neural net at its centre, inside a dial of fine ticks.

- **Listening:** the outer ring glows with your voice and a field of particles opens across the instrument.
- **Thinking:** signals race along the net's links, an arc sweeps the outer ring and the dial turns faster.
- **Speaking:** the sphere moves with the answer and a waveform runs through its centre.

On the other side is the conversation: what you said, the answer as it arrives, and the actions that were taken.

It draws both overlay modes, full screen and docked, in light and dark, and follows Voice Satellite's
Appearance settings: Theme, Text size and Reactive activity bar. The backdrop stays nearly opaque unless you
turn off **Solid backdrop** in the plugin's settings, after which it follows Background too. It is designed
for landscape screens.

## Seasonal touches

From 25 November to 1 January the skin dresses for Christmas: gentle snowfall behind everything, a ring of
twinkling fairy lights around the dial, red, green and gold in the net and a star at its top. Set **Seasonal
touches** to Off to keep it plain, or to Christmas to have it all year.

## Who is speaking

The skin can show the speaker's name under the instrument and colour the instrument for them. The name comes straight
from Voice Match on the kiosk, so there is no sensor to choose and nothing to set per kiosk. It needs Ground
Control with Voice Match and **Show who is talking** on, and Kiosk Satellite 2026.12.20 or later.
Recognised speakers get a cool blue, one person of your choice gets a warm accent, and anyone
unrecognised is shown as a guest in grey.

## Install

In Kiosk Satellite, open **Settings > Plugin Manager > Add plugin** and enter this repository's address. Review
it, choose **Trust and install**, then enable it. Pick **Neural** under **Voice Satellite > Appearance** for
the assistant that should use it.

## What it can access

The plugin declares `overlay`, `host.read`, `voice.skin`, `voice.text` and `voice.match`. It reads the voice turn's state,
level and text from Kiosk Satellite, and the name of whoever Voice Match recognised. It
changes nothing in Home Assistant, makes no network connections of its own and stores nothing.

Kiosk Satellite plugins are not sandboxed, so read the source before you trust any plugin, this one included.
It is three short files under `src/`.

The motion measures the voice against its own recent loudest level, so a quiet microphone still fills the
instrument. Turn on **Reactive activity bar** in Voice Satellite, or nothing moves with the voice.

## Building

`python3 tools/build.py` with JDK 17 or newer and an Android SDK. Pushes build a test ZIP through GitHub
Actions, and publishing a release attaches the installable package.

## Licence

Apache-2.0. The `sdk/` and `tools/` folders come from the
[Kiosk Satellite plugin template](https://github.com/jxlarrea/kiosk-satellite-plugins), also Apache-2.0.
