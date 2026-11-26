# Server configuration

Forge generates its configs here on first start. The Arda Legacy settings live in
`ardalegacy-server.toml`; the client HUD settings are in `ardalegacy-client.toml`.

Useful defaults:

- `races.ringDropAllowed=false` — the One Ring cannot be thrown away.
- `races.ringPowerMultiplier=1.0` — scales the Dark Lord/Istari ring attack bonus.
- `races.raceChangeCooldownSeconds=300` — voluntary race changes.
- `targeting.pvpAbilities=false` — offensive abilities do not hit players unless enabled.
- `artifacts.artifactPassivesEnabled=true`, `artifacts.artifactActivesEnabled=true`.

Do not edit `ardalegacy-server.toml` while the server is running; stop it first.
