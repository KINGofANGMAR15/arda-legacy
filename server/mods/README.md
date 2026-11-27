# Server mods

`tools/setup_server.sh` copies:

- `ardalegacy-2.4.0.jar` from `build/libs/` (this project);
- `curios-forge-5.14.1-1.20.1.jar` (Curios API, required for the ring slot);
- `1.20.X-Legendary-Item-v23.12.29.jar` (Legendarium, optional but required for
  the 54 artifact items and their abilities).

Curios and Legendarium are not redistributed here. Download them from their
official pages and place the jars in this directory. Arda Legacy degrades
gracefully if Legendarium is absent, but refuses to load without Curios.
