# Shadowplay Launcher v1.9.4 - changes (NOT built or run on a device)

## Flow
Auth/Login/Register -> HOME -> (PLAY) SERVER SELECTION -> CHARACTER SELECTION -> PASSWORD -> SPAWN -> GAME
* MainActivity no longer forces the server screen first; PLAY opens ServerSelectActivity.
* Spawn choice is still made BEFORE the game starts and is applied by the existing [SPSPAWN] marker after the
  gamemode has authenticated. A true post-login spawn screen needs an in-game overlay (not done).

## 3D skins (launcher/skin/*, assets/skins/*)
* tools/rw.py + tools/convert.py read the supplied DFF/TXD files and write assets/skins/<model>/model.spm + texN.png.
* Six skins, chosen by looking at renders (file names do NOT match the models, e.g. BMYST is a female nurse):
  male: bmydrug (28), dnb1 (121), dwmylc2 (202)   female: bfyri (12), bfyst (13), dwfylc2 (201)
  IDs from the open.mp / MTA skin lists. Not verified against your game client's own skin files.
* SkinPreviewView = OpenGL ES 2.0, drag to rotate, auto-rotate, fade-in. Static bind pose (no animation data supplied).
* Skins.rar and Skins_1.rar are byte-identical and truncated: 52 files fail to extract (17 DFFs empty).

## Login bridge
* PasswordActivity -> Damp.armAutoLogin(pw) -> DialogManager.show() answers the gamemode's login dialog once.
  The gamemode still verifies the password. Wrong password: the gamemode asks again, a toast is shown and the
  normal dialog appears. The password is kept in memory only.
* New characters: skin ID kept in Damp.selectedSkinId; the gamemode's own registration dialogs run. Passing the
  skin ID to the gamemode needs a gamemode change (not done).

## Merged from your uploads
shadowplay_launcher_native_ui_all (HubGui, UiGui, WorldTap, ReportGui, TabletHomeGui, Hud, Speedometer, SAMP, icons).
shadowplay_tablet_files is a subset of it.

## Known gaps
No APK (Gradle/Google/Maven unreachable). Home screen not redesigned. Server list shows only servers in launcher_config.json.
Characters are launcher-side profiles; the gamemode has no character-list protocol. No idle animation.

## Skin -> gamemode connection (added)
Server side is in Shadowplay_Gamemode_v6_skin_patch.zip (new.pwn + shadowplay_interact.inc). Launcher side:
SAMP.answerSkinRequest() answers [SPSKIN] with /spskin <id>; DialogManager auto-answers the registration gender
dialog; CharacterCreateActivity sets Damp.selectedSkinId / selectedGender.

## City Map replaces the GTA pause/map menu
* SAMP.setPauseState(true) / showPauseOverlay() now open the launcher City Map (Hud.openCityMap) and call
  nativeClosePauseMenu(), so the GTA "Resume / Settings / Back" screen is no longer shown.
* layout_city_map.xml header now has back, CITY MAP, PING and support / settings / exit icons.
  Support -> /report, settings -> launcher settings panel, exit -> confirm then leave the game.
* The map image (drawable/city_map_art.jpg) is unchanged. Not run on a device: if the native menu still flashes,
  the native side calls setPauseState before the overlay can open.

## Map fix (Back key) - on top of shadowplay_launcher_source.zip
* Android Back / pause callbacks now open the City Map (Hud.handleBackForMap, SAMP.onBackPressed/onKeyDown/setPauseState/
  showPauseOverlay) instead of the GTA Resume / Settings / Back menu. Back again closes the map.
* On-foot HUD layout untouched (old layout kept).
* Loading screens use the sunset city image, launcher screens use the green image, server name is "Shadowplay Roleplay"
  (card label SERVER 1), Los Santos text removed. New files: res/drawable-nodpi/loading_bg_shadowplay.jpg, sp_green_bg.jpg,
  res/drawable/sp2_bg.xml, sp2_glass.xml, loading_bottom_scrim.xml.

## Map: no GTA buttons
* layout_city_map.xml background is now fully opaque (was 90%), so the GTA Resume / Settings / Back buttons cannot show
  through. Opening the map (minimap tap, Back key, pause) and closing it both call nativeClosePauseMenu().

## All skins (302 with 3D preview, 355 total IDs)
* assets/skins/skins.json lists every skin that converted cleanly; the creator pages through them (arrows, -10 / RANDOM / +10).
  SkinMesh reads SPM1 and the smaller SPM2 (byte normals, jpg textures). IDs and genders are in SKIN_IDS.txt.
* 53 of the 355 files are damaged in the supplied Skins rar (cut-off upload): they have no 3D preview here.
* My earlier fixes (Back key -> City Map, opaque map, loading screens, SERVER 1 name) were merged into your newest source.
