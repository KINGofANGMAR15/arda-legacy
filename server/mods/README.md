# Server mods

`tools/setup_server.sh` copies:

- `ardalegacy-2.0.0.jar` from `build/libs/` (this project);
- `1.20.X-Legendary-Item-v23.12.29.jar` (Legendarium, optional but required for
  the 54 artifact items and their abilities).

Legendarium is not redistributed here. Download it from its CurseForge page and
place the jar in this directory. Arda Legacy degrades gracefully if it is absent.
