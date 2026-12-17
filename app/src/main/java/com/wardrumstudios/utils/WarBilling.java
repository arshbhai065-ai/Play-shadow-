package com.wardrumstudios.utils;

/* JADX INFO: loaded from: classes2.dex */
public class WarBilling extends WarBase {
    @Override // com.nvidia.devtech.NvEventQueueActivity
    public native void changeConnection(boolean z);

    @Override // com.nvidia.devtech.NvEventQueueActivity
    public native void notifyChange(String str, int i);

    public void AddSKU(String str) {
        System.out.println("**** AddSKU: " + str);
    }

    public boolean InitBilling() {
        System.out.println("**** InitBilling()");
        return true;
    }

    public String LocalizedPrice(String str) {
        System.out.println("**** LocalizedPrice: " + str);
        return "";
    }

    public boolean RequestPurchase(String str) {
        System.out.println("**** RequestPurchase: " + str);
        return true;
    }

    public void SetBillingKey(String str) {
        System.out.println("**** SetBillingKey: " + str);
    }
}
