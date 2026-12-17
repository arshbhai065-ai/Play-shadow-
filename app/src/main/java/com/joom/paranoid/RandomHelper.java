package com.joom.paranoid;

import okhttp3.internal.ws.WebSocketProtocol;

/* JADX INFO: loaded from: classes2.dex */
public class RandomHelper {
    private static short rotl(short s, int i) {
        return (short) ((s >>> (32 - i)) | (s << i));
    }

    public static long seed(long j) {
        long j2 = (j ^ (j >>> 33)) * 7109453100751455733L;
        return ((j2 ^ (j2 >>> 28)) * (-3808689974395783757L)) >>> 32;
    }

    private RandomHelper() {
    }

    public static long next(long j) {
        short s = (short) (j & WebSocketProtocol.PAYLOAD_SHORT_MAX);
        short s2 = (short) ((j >>> 16) & WebSocketProtocol.PAYLOAD_SHORT_MAX);
        short s3 = (short) (s + s2);
        short s4 = (short) (s2 ^ s);
        return ((long) ((short) (((short) (s4 ^ rotl(s, 13))) ^ (s4 << 5)))) | (((((long) ((short) (rotl(s3, 9) + s))) << 16) | ((long) rotl(s4, 10))) << 16);
    }
}
