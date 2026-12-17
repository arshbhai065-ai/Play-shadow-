package com.bkuzn.launcher.config;

// Shadow Coins (SC) store configuration.
// SC is the premium currency. Its authoritative balance lives in the
// gamemode database (accounts.donate -> pData[pDonate]) and reaches
// the launcher through the SPUI bridge; it is cached locally only
// for display (shadowplay_ui/cache_sc).
//
// Real-money purchases REQUIRE the backend described in
// SC_BACKEND.md (server-side Razorpay order creation + signature
// verification + idempotent credit). Until PAYMENT_API_URL is set,
// the store shows packages and balances but honestly reports that
// online payments are not activated. NEVER put any payment secret
// (Razorpay Key Secret) in this app - only the public Key ID belongs
// here, and only once the backend exists.
public class ScStore {
    public static class Pack {
        public final String name;
        public final int sc;
        public final int priceInr;

        public Pack(String n, int s, int p) {
            name = n;
            sc = s;
            priceInr = p;
        }
    }

    // Initial configured packages (owner-approved prices - do not change silently).
    public static final Pack[] PACKAGES = {
            new Pack("Starter", 100, 49),
            new Pack("Basic", 250, 99),
            new Pack("Popular", 600, 199),
            new Pack("Premium", 1500, 499),
            new Pack("Ultimate", 3500, 999),
    };

    // Backend base URL; empty = payments not activated.
    public static final String PAYMENT_API_URL = "";
    // Razorpay public Key ID (rzp_...) - NOT a secret. Filled when backend is live.
    public static final String RAZORPAY_KEY_ID = "";
}
