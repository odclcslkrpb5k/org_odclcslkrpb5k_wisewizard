# Wise Wizard

An original learning game for children's tablets, in a 90s Saturday-morning cartoon style: a
kindly old wizard, with an owl in his patched hat, crosses a storybook world where spelling a word
makes it real (spell BRIDGE to cross the gorge) and numbers open doors (3 + 4 for the door of 7).
Words are spoken by the tablet's own voice, for a child who cannot read yet. No timers, no failing,
no ads, no purchases, no network.

The first playable draft: six places on a map, opening one after another. Letters are dragged into a
broken bridge and onto a goblin cook's board, number stones into a door, spoken words picked out of
the air, a dragon's gems counted. Everything spelled goes to live in a garden. A slip only fizzles;
after two, the right letter glimmers. What is asked follows how each child is getting on, quietly;
holding the map's top left corner for three seconds shows a parent how it is going.

## Art

Written as SVG by the generators in `tools/art/` (Python: `layers.py`, `things.py`, `scenes3.py` and
`pieces.py` write `out/`; `icon.py ../../app/src/main/res/drawable` the icon), kept in
`app/src/main/assets/art/`, read by the core's SVG reader and drawn by the app's painter.

## Build and check

Needs Docker only.

    docker compose run --build --rm check

runs every check offline: format, lint (detekt and Android Lint), unit tests, licences, a release
build and its merged manifest. Other services: `plants` (each check's planted bug), `vulns`
(known vulnerabilities; needs a network), `ship-tests`, and `tools/emulator <scenario>` (a
headless Android 16 emulator; needs /dev/kvm).

## Play it on this computer

    tools/play            # the tablet as it was left, every app kept
    tools/play --clean    # a tablet fresh from the box

An emulated tablet shaped like hers (1920x1200 landscape, Android 16) opens in a window on this
X desktop, scaled to fit the screen, with the game built and installed: the mouse is her finger
(it has no voice, so the words are not heard). It needs Docker, /dev/kvm and an X display; it changes nothing on
this machine. Its state lives in ~/.local/share/odclcslkrpb5k-android/tablet, shared with the
drawing app's tools/play.

## Configure

Nothing reads the environment. Device: Samsung Galaxy Tab A11+ (Android 16, 1920×1200, landscape).

## Install and operate

The release key is made once by a person with `tools/release/make-key`, kept outside every
repository and backed up offline in two places: a lost key means uninstalling the game, and the
progress in it, to update it. The same key signs the family's other games; `tools/release/sign` and `install`
build, sign and install with it. Installation steps follow the install rehearsal on the tablet.

Parent setup on the tablet: the first time the app opens full screen, Android shows a one-time
"Viewing full screen" notice; dismiss it with "Got it".
