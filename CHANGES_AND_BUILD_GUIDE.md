# Shadowplay Roleplay — Launcher (Fixed Full Source)

Base used: your developer's fixed project (`java (1).zip`), with the broken/missing
parts repaired from your original `Shayan Kabeer.zip`.

## What was wrong / what was fixed
1. **Native game libraries were in the wrong folder.** The developer put all `.so`
   files in `app/src/main/lib/` — Gradle ignores that folder, so the APK that was
   built contained ONLY `libshadowhook.so` and none of the game/SA-MP libraries
   (libmultiplayer, libSCAnd, libVLADYKAX, bass, OpenAL, etc.). All 23 `.so` files
   are now in `app/src/main/jniLibs/` (verified byte-identical to Shayan Kabeer.zip).
2. **Images restored.** 393 image files in the developer build were replaced with the
   good copies from `Shayan Kabeer.zip` (same names/sizes, verified valid).
3. **Machine-specific paths removed.** `local.properties` (developer's
   `C:\Users\srita\...` SDK path) deleted and the
   `org.gradle.java.home=C:\Program Files\Microsoft\jdk...` line removed from
   `gradle.properties` — these two lines are the classic reason a project
   "cannot make an APK" on anyone else's PC.
4. **Clean source manifest.** The developer zip contained a *merged* build manifest
   in `src`. Replaced with a proper clean source manifest.
5. **Build settings repaired** in `app/build.gradle`: installable release build
   (debug signing, like the original), `arm64-v8a` + `armeabi-v7a` ABI filters,
   and the META-INF exclude list restored (prevents "duplicate META-INF" APK errors).
   Build/cache folders (`.gradle/`, `app/build/`) removed — they are regenerated.

## Your requested changes
- **Landscape:** every launcher screen (Splash, Main, Settings, Pre-Load, Loader)
  is now `sensorLandscape`. The game screen was already landscape. Keyboard untouched.
- **Keyboard: NOT touched.** `CustomKeyboard.java`, `ChatView.java` and
  `layout_keyboard.xml` are byte-identical to the developer's fixed version.
- **Fully English:** all Russian launcher text translated (news/welcome in
  `launcher_config.json`). The only remaining Russian is inside the on-screen
  keyboard language rows (part of the keyboard you asked to keep) and Android
  library locale folders, which never show in English mode.
- **Branding:** app name is now **Shadowplay Roleplay** everywhere (old
  "LIFE VERSE" logo text and "ShadowPlay RP" replaced). Signature on the splash
  screen: **Shadowplay Studio**.
- **Server / place names (English):** server renamed to
  "Shadowplay Roleplay | Los Santos". Loading tips now reference Los Santos,
  San Fierro and Las Venturas. HUD money symbol changed ₹ → $ to match your
  reference screen.
- **Loading screen:** your green "SP Shadowplay Roleplay" artwork
  (`loading_screen.webp` / `ic_loading_screen_bg.webp`, 1920×1080).
- **Home screen:** your sunset city artwork (`launcher_home_background.webp`).
- **Icon:** new launcher icons (all densities, normal + round + adaptive
  foreground) generated from your "Shadowplay RP" poster.
- **Map / HUD placement:** the radar/minimap stays **top-left** exactly as in your
  home-screen reference, with the cash/weapon capsule under it. The in-game world
  map itself is rendered by the game files/server cache (not by this launcher
  source), so the map image/data cannot be swapped from the launcher alone —
  if you want a different world map, that change must be made in the game cache
  files (`api.json` / files CDN) or the server gamemode (.pwn), neither of which
  was inside these ZIPs.

## Kept on purpose
- Server IP/port unchanged: `188.127.241.74:1620`.
- The Telegram and Discord community entries now open the Shadowplay Discord
  invite: `https://discord.gg/nJYp8NP52v`. This is set both in
  `app/src/main/assets/launcher_config.json` and in the fallback URLs in
  `Settings.java`, so the buttons work even if the config cannot be loaded.
  Other legacy links can be changed in the same `launcher_config.json` file.
- Package/applicationId unchanged: `com.shadow.play` (updates install over the old app).

## How to build the APK
1. Open this folder (`ShadowplayRoleplayLauncher`) in **Android Studio** (latest).
2. Let Gradle sync (it downloads Gradle 8.13 + Android SDK 34 automatically).
   Use the JDK bundled with Android Studio — do NOT set a custom JDK path.
3. **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
   Output: `app/build/outputs/apk/debug/app-debug.apk`
   (release: `app/build/outputs/apk/release/`).
4. If sync asks for SDK location, click "Install" — never edit `local.properties`
   by hand; Android Studio creates it for your PC.

Version: versionCode 12, versionName 1.0.0.

## Update (v1.0.1 package)
- Added `res/layout-land/activity_main.xml`: a landscape-tuned main screen
  (shorter News/Servers lists, tighter spacing, same view IDs) so nothing
  clips on wide screens. Other screens are constraint/percent-based and
  already adapt to landscape.
- Green/gold Shadowplay recolor applied to launcher screens and primary buttons
  (old blue accent removed), crisp 1920x1080 loading/home artwork, Settings
  footer signature added, and version bumped to versionCode 13 / versionName 1.0.1.
- Telegram and Discord community buttons now open
  `https://discord.gg/nJYp8NP52v`.

## Update v1.0.2
- The download (Loader) and pre-load screens now use the supplied green
  "Shadowplay Roleplay" loading artwork as their background (`bg_re`), in
  landscape, with compact landscape layouts so all controls stay visible.
- Download progress now shows real sizes, e.g.
  "245 MB / 1.36 GB • file.dat • 5.2 MB/s", plus the existing percent and
  file counter (x / total files).

## Signing (important)
Release builds are now signed with the project's own keystore:
`keystore/shadowplay-release.p12` (alias `shadowplay`,
password `ShadowplayStudio2026!`, valid until 2054).
Because of this, all v1.0.3+ builds share one signature and can be
installed as updates over each other. v1.0.1/v1.0.2 were signed with a
temporary CI debug key, so going from those to v1.0.3 requires ONE
uninstall first. Keep this repository private and back up the keystore:
if it is lost, future updates can never be installed over v1.0.3.

## v1.0.4
- Download/loading screens: removed the duplicate gold "SP" overlay
  logo (`logo_no_map` ImageView); only the big SP logo baked into the
  Shadowplay background art remains. Progress controls moved to a clean
  bottom-anchored strip so they no longer cross the artwork's text.
- Wider device support: minSdk stays 26 (Android 8.0), compileSdk 36
  (Android 16), targetSdk 35 (Android 15). Manifest now declares
  support for all screen sizes (small/normal/large/xlarge), so tablets
  are fully supported alongside phones; no telephony is required.
- Background downloads: LoaderActivity now starts the
  CacheDownloadService foreground service (with a partial wake-lock)
  during file verification/download. Progress is mirrored to a system
  notification (with MB/GB + percent), so users can minimize the app
  and the download continues. Tasks are no longer cancelled when the
  activity is recreated/minimized - only when it is truly finishing.
  Static shared progress lets a recreated LoaderActivity re-attach to
  work that is still running in the background.

<!-- v1.0.4 build -->

<!-- diagnostic rebuild -->

## v1.1.0
- New Home screen (MainActivity layout) in the Shadowplay gold/dark
  style: player nickname, saved spawn point, PLAY / Spawn Location /
  City Map / Settings / Discord, official server card + news.
- New SpawnActivity: Choose Spawn Location (Train Station available;
  Last Location / Faction / Garage shown locked, unlock in game).
  Choice saved in SharedPreferences ("shadowplay_ui") and shown on Home.
- New CityMapActivity: interactive server map (user's City Map art).
  Tapping a marker shows the place name, area and description
  (Police, Hospital, State Government, Train Station, Black Market,
  houses, TSS, SIS, TV and Radio, Military Unit).
- Gamemode add-on in /gamemode: shadowplay_spawn.pwn filterscript
  implementing the matching in-game spawn dialog, /menu Player Menu,
  city-map checkpoints and admin lock grants, plus install README.

## v1.2.0
- Spawn Location screen now uses photo cards cropped from the user's
  "Choose Spawn Location" design (Train Station / Last Location /
  Faction / Garage) with lock chips and a gold selection border.
- New ProfileActivity (Player Menu): nickname, spawn point, server
  quick info, shortcuts to Spawn / City Map / Settings / Discord.
  Open it by tapping your nickname on the Home screen.

## v1.3.0
- Launcher simplified per owner feedback: Spawn Location / City Map /
  Player Menu / Bank are IN-GAME (gamemode) systems, NOT launcher
  screens. Removed SpawnActivity, CityMapActivity, ProfileActivity
  and their layouts/resources from the launcher.
- Home rebuilt: one clean page, no overlapping panels. Left: welcome,
  nickname, PLAY, Settings, Discord. Right: official server selection
  (rvServers) + News (rvNews). Old server selection retained.
- home_bg.jpg replaced with a clean sunset city crop (previous art
  had the Authorization screen baked in and showed as a ghost).

## v1.4.0
- Full GUI flow per owner: AuthActivity (Google/Guest/Discord) gate,
  Home PLAY -> ServerSelectActivity (single official server, old
  rvServers list removed from Home), CharacterSelectActivity
  (3 slots), CharacterCreateActivity (Boy/Girl, Skin 1-4, name ->
  also writes SA-MP settings.ini nickname + Utils.setPlayerNameTemp),
  PasswordActivity (create/login per slot), SpawnActivity
  (Train/Last/House/Faction, NO garage) -> MainActivity autostart.
- Game GUI previews: PlayerMenuActivity, InventoryActivity,
  BankActivity, CityMapActivity, HudActivity, ShopActivity,
  GuiMenuActivity. Full list: GAME_GUI_LIST.md.
- Artwork separated from owner's collage: ui_server_panel,
  ui_characters_panel, ui_skin_boy, ui_city_map, ui_minimap,
  spawn_card_* (train/last/house/Faction).

## v1.5.0
- Gamemode FOUND on GitHub main (df1a8aa): life_verse_server_full.zip
  extracted to gamemode/life_verse/, notes in gamemode/GAMEMODE_NOTES.md
  (MySQL accounts table = nickname accounts with skin model ids,
  old accounts in database/4_*.sql, spawn dialog in vars.inc).
- Home: ONLY Play / Shop / Settings (Discord + Game Screens removed).
  Player Menu / Inventory / Bank / City Map / HUD preview activities
  DELETED from launcher (in-game gamemode GUI now).
- Auth fixed: Google / Email / Guest; new LoginActivity (existing
  game nickname or email -> slot 1 character, skips 2nd password) and
  RegisterActivity (username/email/password/agree).
- CharacterCreate skin preview shows full-body skin MODELS
  (skin_model_1..3 crops from owner's character image + ui_skin_boy).

## v1.6.0
- Home rewritten centered (logo/title/PLAY/Shop/Settings), removed
  rvNews + Donate wiring from MainActivity (fields unused), added
  onNewIntent autostart so Spawn -> game entry always fires.
- ServerSelectActivity: native layout, collage crops deleted
  (ui_server_panel / ui_characters_panel removed).
- CharacterSelect: slot cards show skin models; existing game
  nickname (settings.ini) auto-seeds Character 1 + account_login,
  so old players JOIN -> character -> Spawn -> game directly.

## v1.6.1
- APK built from the owner-provided English source
  (Shadowplay_Roleplay_Launcher_v1.6.0_English_Source.zip, received
  via Google Drive 2026-12-03): repo project updated to that source,
  permanent keystore signing kept; version bumped 1.6.0 -> 1.6.1 so
  it installs over the previous build.

## v1.7.0
- Entry order corrected: Auth/Login/Register -> ServerSelect (JOIN =
  connect, saves server_connected) -> MainActivity (Home). Main has
  auth_done + server_connected gates. Home PLAY now opens
  CharacterSelect directly (server already connected).
- LoaderActivity.onBackPressed: moveTaskToBack + toast instead of
  finish, so the download keeps running in the background under
  CacheDownloadService (foreground notification + WakeLock) when the
  user leaves the app.

## v1.7.1
- Bug fix (Spawn -> Home loop): MainActivity.onClickPlay now sets
  Settings.m_bCalledFromSplash=false before LoaderActivity, so
  LoaderActivity.launchGame always starts the game (SAMP) on the
  Play/Spawn path instead of returning to Home in the same session.
- startTimer() now posts onClickPlay to the main looper (was a
  java.util.Timer thread, where permission requests could fail
  silently and strand the user on Home).
- onRequestPermissionsResult: granting RECORD_AUDIO (1000) or
  storage (101) retries startTimer() into the game.

## v1.7.2
- In-game HUD (launcher game UI: res/layout/bhud_layout.xml,
  game/ui/Hud.java, game/ui/RadarGaugeView.java) restyled to the
  Shadowplay design image: radar health ring red -> Shadowplay green
  0xFF7ED321 (+ translucent green track), "$" red/pink -> green,
  money grouping comma -> space ("$ 8 777 295"), ammo text enlarged,
  "SHADOWPLAY ROLEPLAY" brand line added above player name at
  bottom-left (next to SP logo), chat background made transparent
  (layout_chat.xml) like the design. No Home screen changes.


## v1.7.3
- Integrated the owner-provided v1.7.2 HUD layout from Google Drive
  (`Shadowplay_Roleplay_PHONE_Launcher_v1_7_2_HUD.zip`) instead of
  only editing colours: buttons form a left column, the radar is
  shifted right, money and weapon/ammo use separate pill layouts,
  the top-right controls are lighter, chat starts at _172sdp, and
  the bottom-left is only SP + SHADOWPLAY / ROLEPLAY branding.
- Kept the v1.7.2 space-grouped money format (`$ 8 777 295`).
- Owner's English `hud_grzone.png` and `rpc_greenzone.png` assets are
  included. The gamemode no longer displays its duplicate SP brand
  TextDraws at the bottom; its English GREEN ZONE TextDraw remains.

## v1.7.4
- Vehicle/driving HUD (res/layout/bspeed_layout.xml + Speedometer):
  the left indicator wing (turn left / hazard / turn right) and the
  right wing (engine / lights / lock) are now VISIBLE whenever the
  speedometer shows in a vehicle - previously they were hidden until
  the capsule was tapped. Speed number enlarged, cyan accents replaced
  with Shadowplay green/white like the owner's driving screenshot.
- Home: PLAY is now green with a "SERVER ONLINE" line; only Play /
  Shop / Settings as before.
- Server Selection: server card uses the selected (gold border) style
  and JOIN SERVER is green.
- Character Selection: first character card uses the selected style.

## v1.7.5
- Gamemode check for the driving HUD: speed/HP/fuel display is fed by
  the phone client itself and the gamemode's old speedometer TextDraws
  are commented out, so no server change was needed for the display.
  The ENGINE (/en) and LOCK (/lock) buttons already exist as gamemode
  commands. The LIGHTS button sent /l, which in this gamemode is the
  trucker/faction radio - fixed on both sides: launcher now sends
  /lights and the gamemode gained a CMD:lights that toggles
  vehicle_light_status for the driver (same function as the KEY_NO
  key handler). Requires the updated gamemode package (new.amx).

## v1.8.0
- City Map (launcher, in-game): tapping the minimap opens a full
  screen CITY MAP (purple header, PING, map art + Legend panel,
  OPEN GPS button -> existing /gps). New layout_city_map.xml included
  from main_render_screen.xml, wired in Hud.java.
- Chat: NRP channel prefix was /b, which this gamemode aliases to
  /menu - changed to /n (its local OOC chat). Gamemode gained CMD:d
  department radio for state fractions (2/8/9/10/11/12) for the
  Department chat tab. Other tabs already matched (/r /f /me /do
  /try /s /m).
- Home: Play (purple) + Store side-by-side like the Shadowplay RP
  reference, Settings as top-right gear, SERVER ONLINE line kept.
- Character Selection/Create: purple tint, taller full-body skin
  model previews.
- Gamemode: /menu now opens the Shadowplay TextDraw PLAYER MENU
  (green dashboard style): Statistics, Family, Organization, GPS
  Map, Inventory, Rewards, Settings, Help/Support, Donate Store,
  Promo Codes, Close - all mapped to existing commands only. The
  old dialog menu is still available as /menuold.

## v1.8.1
- City Map art replaced: no generated map - uses the exact map from
  the owner's CITY MAP reference image (Arzamas/Batyrevo region).
  Tapping the map drops a GPS marker pin with an info label; tapping
  a Legend row shows that icon's name; OPEN GPS -> /gps.

## v1.8.2
- Spawn "goes Home first, works on second tap" fixed: Spawn confirm
  now opens LoaderActivity directly (extra sp_from_spawn) instead of
  bouncing through Home; LoaderActivity always enters the game for
  that path. MainActivity.onClickPlay no longer returns early for
  RECORD_AUDIO / storage permissions on the Play/Spawn path (the
  loader handles storage; the game requests the mic itself).
- Loading screen (activity_load): now uses the owner's Shadowplay RP
  artwork (home_art.jpg) full-screen with a dark scrim, logo and
  SHADOWPLAY ROLEPLAY title - it previously showed a plain background.
- Home (activity_main): rebuilt on the owner's Shadowplay RP artwork;
  the real Play/Store tap areas sit exactly over the artwork buttons,
  Settings stays as the top-right gear chip.
- Server Selection: dark-purple header with coin/mail/support chips,
  SELECT SERVER panel, WITH CHARACTER official server card (#001,
  real address kept), ALL: list with #002 RECOMMENDED / #003 rows
  (coming soon), purple JOIN SERVER button.
- Character Selection: dark-purple header (Requests / coins / mail /
  support chips), saved main character in the larger centre slot,
  purple CREATE silhouette slots on both sides.
- Character Creation: CREATION OF A CHARACTER header, CHARACTER'S
  FIRST NAME: input with dice (random name) button, male/female
  toggle, skin choices, "By entering the game, you agree to the
  Server Rules", yellow Select button.

## v1.8.3
- Character Creation/Selection: the photo previews are replaced by
  full-body game character MODEL renders - 4 male + 4 female models.
  Male/Female toggle and Skin 1-4 now both change the model shown.
  Removed the old photos (one had reference UI baked into it).
- Chat: when the keyboard opens, the whole chat card (message input +
  channel type drawer) lifts above the keyboard, so the chat type
  (RP/NRP/Faction/Department/Family/...) can be changed WHILE typing.
  The channel drawer opens automatically with the keyboard.
- Home: rebuilt - owner Shadowplay RP banner art on top, real visible
  purple Play + dark Store buttons, ID chip, ONLINE / SC chips and
  the settings gear. Loading screen uses the same banner art.
- Character Creation layout no longer overflows small landscape
  screens (gender toggle moved onto the preview, "Random" name
  button - the dice emoji did not render on some phones).
- Gamemode GUI (separate ZIP): Player Menu / interaction menu row
  boxes were drawn backwards across the screen (TextSize is the
  box's right edge, it was set to 144). Fixed to 624 so rows sit
  inside the panel; purple title, alternating row shades. Recompiled
  new.amx included. Game data / map files untouched.

## v1.8.4
- Character Creation/Selection use the LAUNCHER'S OWN character
  models again (skin_model_1/2/3 + ui_skin_boy from the launcher
  source). The generated renders added in v1.8.3 were removed -
  no self-made images. (v1.8.3 was never delivered.)
- Gamemode GUI: interaction menus now have real sprite icons per
  row (hud:radar_cash, hud:fist, hud:radar_waypoint, hud:skipicon,
  ... - SA-MP textdraw sprites, font 4), text shifted right of the
  icons. TextDraw array widened to 25. Recompiled new.amx included
  in the gamemode ZIP.

## v1.8.5
- HUD minimap alignment: the game client draws the radar at the map
  frame's position inside hud_radar_container, while the container
  itself sat at marginStart 50sdp - so on this device the map circle
  (and its blips) rendered ~50sdp left of the RadarGauge ring,
  sliding under the left buttons. hud_radar_container now sits at
  the screen corner (0,0), making the native map, the gauge ring
  and the city-map tap area concentric. Money/weapon pills and the
  chat button follow the container as before.

## v1.8.6
- Native Tablet GUI in the launcher - the same GUI as the gamemode's
  TextDraw tablet (shadowplay_interact.inc): the HUD menu button now
  opens a built-in tablet with the 8 sidebar categories (Player,
  Transport, Property, Documents, Organization, Jobs, Finance,
  Settings) x 6 tiles with the same labels, descriptions and commands,
  clock/date header, right-side quick-info panel (name, ID, money)
  and Close button. Tiles run the exact gamemode commands (/stats,
  /inv, /gps, /home, /leaders, ...); #pass and the Finance > Bank tile
  open the same Bank list menu (Show Balance / ATM Locations / Back /
  Close) drawn like the gamemode list menus. The old /menu server
  tablet still works from chat and the Y key.
- Gamemode: synced to the user's shadowplay_gui_compiled.zip -
  shadowplay_interact.inc (29 TextDraws), new.pwn wiring (dialog IDs
  29140/29141, Y-key nearby interact), SHADOWPLAY_GUI_GUIDE.txt, and
  recompiled new.amx (0 errors).

## v1.8.7
- Launcher UI <-> Gamemode bridge (real UI, not TextDraw): opening
  the launcher Tablet now sends /spdata; the gamemode answers with
  one hidden client message (SPUI|money=..|bank=..|level=..|exp=..
  |frac=..|rank=..|job=..|phone=..). SAMP.addChatMessageToView
  routes SPUI packets to SpUiData and never shows them in chat, so
  the Tablet info panel and Bank menu show LIVE gamemode data
  (money, bank, level/EXP, job, faction+rank, phone). Data is
  re-requested every 20s while the tablet is open.
- Gamemode: SPUI_SendData + CMD:spdata added to
  shadowplay_interact.inc (uses pData pMoney/pBank/pLevel/pExp/
  pFraction/pRank/pJob/pPhone). Recompiled new.amx (0 errors).

## v1.8.8
- Splash: background is now the Shadowplay green SP artwork
  (@drawable/loading_screen); the duplicated center logo/title over
  it are hidden so the splash is one clean branded image.
- Spawn UI <-> gamemode connection: the launcher Spawn screen choice
  (Damp.spawnChoice) now drives the gamemode's OWN Select Spawn
  dialog (dSelectSpawn = 1, "Select Spawn Location"). SAMP.showDialog
  auto-answers it once via DialogManager.SendDialogResponse with the
  mapped listitem (last=0, housing=1, faction/family=2, default=3).
  All eligibility checks stay in the gamemode handler; if it re-shows
  the dialog (e.g. no housing) the launcher does not auto-answer a
  second time (8s one-shot guard) and the player picks manually.
  No gamemode change or redeploy required.

## v1.9.0
- Map (existing city_map_art kept, not replaced): gamemode-driven
  locations. Gamemode streams calibration + locations via /spmap
  (gSPLocations in shadowplay_interact.inc, real extracted coords);
  launcher renders always-visible category markers, live player
  marker (nativeGetPlayerCoords), tap popup (name/category/
  description), NAVIGATE -> /spnav checkpoint, drag pan + zoom.
  English names; edit the gamemode table to change markers.
- Shadow Coins (SC): SC = the gamemode premium currency
  (accounts.donate / pDonate), streamed in SPUI (sc=) and cached for
  launcher display. Home now shows REAL money + SC (the hardcoded
  "SC 416" placeholder is removed; shows "-" until first session).
  Store rebuilt: 5 owner-approved packages (100SC ₹49 ... 3500SC
  ₹999), real balance header, transaction-history screen (real
  records only, empty state otherwise). Purchases stay honestly
  gated until the payment backend exists - see SC_BACKEND.md
  (Razorpay server-side verification, idempotent credit SQL).
- Server Selection: real online count via SA-MP UDP query ('i'),
  falling back to configured values when unreachable.
- Character Selection: filled slots show cached real Level/Money
  (per nickname from SPUI) and the character's saved launcher skin
  model.
- Gamemode recompiled (0 errors): sc field, /spmap, /spnav.

## v1.9.1
- Owner-supplied HUD menu fix (shadowplay_launcher_Hud_menu_fix.zip)
  merged: the HUD menu button now opens the server-side TextDraw
  tablet via /menu. The supplied Hud.java was based on a pre-1.9.0
  file, so the fix was merged into the current Hud.java instead of
  replacing it - the v1.9.0 gamemode-driven city map, SPUI bridge
  and native Tablet code are all preserved.

## v1.9.2
- HUD/chat overlap fix (from in-game screenshot audit):
  * hud_left_buttons_stack (Menu/Inventory/Phone) was anchored to
    the parent's top-left corner, drawing ON TOP of the minimap.
    It now hangs below the money/weapon row on the left edge -
    nothing covers the radar anymore.
  * Left-stack buttons 28sdp -> 32sdp, chat toggle 20sdp -> 24sdp:
    consistent, safer touch targets.
  * Chat card (grand_chat_card) started at 172sdp and was 280sdp
    wide, pushing the input row toward the top-right HUD buttons
    on narrow landscape screens. Now starts at 124sdp (right of the
    radar + chat toggle zone) and is 252sdp wide (messages, input
    capsule, channel drawer). Keyboard lift behaviour unchanged.
  * hud_toast_notice moved from 16sdp to 140sdp from the top so
    notices never sit on top of the chat card.
- HUD menu button opens the native Android Tablet GUI again
  (latest instruction; supersedes the v1.9.1 /menu merge). The old
  TextDraw Home Hub is not shown. Tablet overlay is full-screen and
  touch-blocking while open, gone when closed.
- Minimap, speedometer, chat history/channels, spawn dialog
  auto-answer, SPUI bridge: untouched.

## v1.9.3
- USER-PROVIDED UI integrated UNCHANGED (byte-identical copies of
  shadowplay_launcher_native_ui_all.zip): HubGui (Home hub on the
  Menu button), UiGui (native screens driven by the gamemode via
  hidden "[SPUI]" chat lines), WorldTap (tap-and-hold world ->
  /sptap), edited Hud/TabletGui/SAMP/SpawnActivity, sp_ic_*/sp_hub_*
  vector icons. No UI code was modified by the launcher team.
- Paired gamemode updated to user-provided shadowplay_gui_v5
  (CMD:spui / CMD:spinfo / CMD:sptap, "[SPUI]B/R/A/E" screens) -
  repo gamemode/ and Shadowplay_Gamemode_v5.zip.
- NOTE: v5 replaces the v1.9.0 "SPUI|" bridge (/spdata, /spmap,
  /spnav). In-game data now flows through /spinfo + [SPUI] screens.
  The v1.9.2 HUD/chat layout XML fixes are untouched and still apply.
