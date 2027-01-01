# Nyx Launcher backgrounds

The launcher selects an image based on the current Android orientation:

- `nyx-portrait.jpg`: portrait / 9:16 artwork.
- `nyx-landscape.jpg`: landscape / 16:9 artwork.

Place both original user-provided images in this directory. They are loaded from
the Android app assets at runtime and are not stretched: the ImageView uses
CENTER_CROP, with a dark gradient overlay to preserve text contrast.

The current source includes a purple gradient fallback when either asset is
missing. Keep the game renderer separate: these images belong to the launcher
UI only, never the GTA surface.
