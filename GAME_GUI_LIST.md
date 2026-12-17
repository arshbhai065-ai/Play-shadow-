# Shadowplay Roleplay — Launcher + Game GUI List(v1.6.0)

All screens are English, landscape, Shadowplay dark/gold/green style.
The launcher screens 1-7 are the player flow. Screens 8-13 are
IN-GAME GUI: they live in the GAMEMODE (see ../gamemode/GAMEMODE_NOTES.md
for the exact .inc files). v1.5.0 removed the in-game preview screens
from the launcher - Home has ONLY Play / Shop / Settings buttons.

## Player flow (launcher)
1. **Authorization** (`AuthActivity` / `activity_auth.xml`)
   First screen for new players: Sign in with **Google**, **I am a
   Guest**, Sign in with **Discord**. Shown once, then Home opens.
2. **Home** (`MainActivity` / `activity_main.xml`)
   Welcome + nickname, **PLAY**, **Shop**, **Settings** (only these
   three buttons, per owner), official server info, News & Updates.
3. **Server Selection** (`ServerSelectActivity` / `activity_server_select.xml`)
   New design from the owner's image (old launcher server list
   removed). One official server: Shadowplay Roleplay | Los Santos,
   `188.127.241.74:1620`, **JOIN SERVER**.
4. **Character Selection** (`CharacterSelectActivity` / `activity_character_select.xml`)
   **3 character slots (+ + +)** per server. Empty slot = CREATE,
   filled slot shows name / gender / skin.
5. **Creation of a Character** (`CharacterCreateActivity` / `activity_character_create.xml`)
   **Boy / Girl** gender choice, **Skin 1–4** choice, character name
   (`Name_Lastname`). The name is also written to the game
   `settings.ini` nickname so PLAY uses this character.
6. **Account Password** (`PasswordActivity` / `activity_password.xml`)
   Create + confirm password for a new character; enter password for
   an existing character. Stored per character slot (1–3).
7. **Spawn Location** (`SpawnActivity` / `activity_spawn.xml`)
   Photo cards: **Train Station**, **Last Location** (unlocks after
   first session), **House / Apartment**, **Faction** (locked until
   the player joins a Faction). **No Garage** (removed on request).
   Confirm = **ENTER GAME** (goes to the real game loading).

## In-game GUI (built for the gamemode, preview screens in launcher)
8. **Player Menu / Tablet** (`PlayerMenuActivity` / `activity_player_menu.xml`)
   Sidebar: Player, Transport, Property, Documents, Organization,
   Jobs, Finance, Settings. Profile card: name, level/EXP, Quick Info
   (money, bank, job, Faction, phone, passport), Inventory & Bank
   shortcuts.
9. **Inventory** (`InventoryActivity` / `activity_inventory.xml`)
   4×3 item grid (Phone, Money, Keys, Food, Water, Medkit, Radio,
   Backpack, Passport, Tools, Fuel Can, Box) + weight/money line.
10. **Bank** (`BankActivity` / `activity_bank.xml`)
    Balance, cash/card line, Deposit / Withdraw / Transfer.
11. **City Map** (`CityMapActivity` / `activity_city_map.xml`)
    Owner's game map + legend: Vacant House, Acquired House, Black
    Market, TSS, SIS, Police, Hospital, State Government, TV and
    Radio Company, Military Unit.
12. **Game HUD Layout** (`HudActivity` / `activity_hud.xml`)
    In-game layout from the owner's HUD image: minimap (top-left),
    chat lines, money `$` pill, back button. Weapon/ammo and
    job/Faction lines belong to the gamemode HUD textdraws.
13. **Store / Shop** (`ShopActivity` / `activity_shop.xml`)
    VIP Status, Game Money, Premium cards with BUY (donate link).
14. **Game Screens menu** (`GuiMenuActivity` / `activity_gui_menu.xml`)
    Index of screens 8–12 + Spawn, opened from Home.

## Gamemode side (to set in the server)
`../gamemode/shadowplay_spawn.pwn` — spawn dialog module matching
screen 7 (Train Station / Last Location / House / Faction lock logic,
`/spawnmenu`, `/menu`). Character, password, bank, inventory and
player-menu data must be stored by the gamemode per account; the
launcher stores its copies in `SharedPreferences "shadowplay_ui"`
(keys: `char_name_1..3`, `char_gender_1..3`, `char_skin_1..3`,
`char_pass_1..3`, `selected_char`, `spawn_choice`).

## Artwork (separated from the owner's collage image)
`res/drawable/ui_server_panel.jpg`, `ui_characters_panel.jpg`,
`ui_skin_boy.jpg`, `ui_city_map.jpg`, `ui_minimap.jpg`,
`spawn_card_train.jpg`, `spawn_card_last.jpg`, `spawn_card_house.jpg`,
`spawn_card_faction.jpg`, clean `home_bg.jpg` (sunset city, no baked UI).
