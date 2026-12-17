# Shadow Coins (SC) - Backend Specification

Status: **backend does NOT exist yet in this project.** The launcher
(v1.9.0) shows real SC balances and the 5 configured packages, and
the store honestly reports "payments not activated" until this
backend is deployed. No SC is ever credited client-side.

## What already exists
- Gamemode currency: `pData[playerid][pDonate]`, persisted in the
  MySQL `accounts` table column `donate` (loaded on login, saved via
  `UpdatePlayerData(playerid, "donate", ...)`). **This IS the SC
  balance** - the launcher displays it as "SC" through the SPUI
  bridge (`SPUI|...|sc=<pDonate>|...`, cached in
  `shadowplay_ui/cache_sc` for Home/Store display).
- In-game spending already exists via the gamemode donate systems
  (`/donate`, `cmd.inc`). New premium products should debit
  `pDonate` server-side the same way.

## Database additions (run once on the game MySQL)
```sql
CREATE TABLE IF NOT EXISTS sc_transactions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  account_id INT NOT NULL,
  nickname VARCHAR(24) NOT NULL,
  txn_id VARCHAR(64) NOT NULL UNIQUE,          -- idempotency key
  gateway_order_id VARCHAR(64) NOT NULL UNIQUE, -- Razorpay order id
  gateway_payment_id VARCHAR(64) DEFAULT NULL UNIQUE,
  pack_name VARCHAR(32) NOT NULL,
  sc_amount INT NOT NULL,
  amount_paise INT NOT NULL,
  currency CHAR(3) NOT NULL DEFAULT 'INR',
  status ENUM('created','paid','failed','credited') NOT NULL DEFAULT 'created',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX(account_id), INDEX(status)
);
CREATE TABLE IF NOT EXISTS sc_admin_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  admin VARCHAR(24) NOT NULL,
  target_account INT NOT NULL,
  delta_sc INT NOT NULL,
  reason VARCHAR(128) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```
No change to `accounts` is needed (SC = existing `donate` column).

## Backend API (new, small service - PHP/Node on the game host)
Secrets (Razorpay Key Secret, DB password) live ONLY here.
- `POST /sc/order` {nickname, pack} -> creates Razorpay order,
  inserts sc_transactions(status=created, txn_id), returns
  {order_id, amount, currency, key_id}.
- App opens Razorpay checkout with key_id + order_id (app holds NO
  secret; `ScStore.RAZORPAY_KEY_ID` is the public key id).
- `POST /sc/webhook` (Razorpay webhook, signature verified with the
  webhook secret) OR `POST /sc/verify` {order_id, payment_id,
  signature} verified with the Key Secret:
  1. verify signature, 2. check amount/currency/order match,
  3. in ONE DB transaction: mark paid -> credit accounts.donate +=
  sc_amount -> mark credited. UNIQUE keys make replays harmless
  (idempotent: a duplicate webhook updates nothing twice).
- `GET /sc/history?nickname=...` (authenticated) -> rows for the
  in-app history screen.
- Admin endpoints (admin-auth only): balance view, transaction
  list, manual adjust {target, delta, reason} -> writes
  sc_admin_log AND updates donate. Never expose to players.

## Launcher wiring once live
Set `ScStore.PAYMENT_API_URL` and `ScStore.RAZORPAY_KEY_ID`, add
the Razorpay checkout SDK call in `ShopActivity.startPayment()`,
then on app resume fetch /sc/history and the SPUI `sc=` value keeps
balances in sync in game. Credit ALWAYS comes from the gamemode DB,
so the launcher can never invent SC.

## Packages (initial, owner-approved)
Starter 100 SC ₹49 · Basic 250 SC ₹99 · Popular 600 SC ₹199 ·
Premium 1,500 SC ₹499 · Ultimate 3,500 SC ₹999
(`ScStore.PACKAGES` - keep server-side copy in sync.)
