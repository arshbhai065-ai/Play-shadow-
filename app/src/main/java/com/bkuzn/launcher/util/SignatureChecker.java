package com.bkuzn.launcher.util;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/* JADX INFO: loaded from: classes.dex */
public class SignatureChecker {
    static final boolean $assertionsDisabled = false;

    public static boolean isSignatureValid(Context context, String str) {
        return false;
    }

    private static PackageInfo getPackageInfo(Context context, String str) throws PackageManager.NameNotFoundException {
        return context.getPackageManager().getPackageInfo(str, 64);
    }

    private static String getSignature(PackageInfo packageInfo) throws NoSuchAlgorithmException {
        Signature[] signatureArr = packageInfo.signatures;
        MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
        if (signatureArr.length > 0) {
            return byteArrayToHexString(messageDigest.digest(signatureArr[0].toByteArray()));
        }
        return null;
    }

    private static String byteArrayToHexString(byte[] bArr) {
        StringBuilder sb = new StringBuilder(bArr.length * 2);
        for (byte b : bArr) {
            sb.append(String.format("%02x", Byte.valueOf(b)));
        }
        return sb.toString();
    }
}
