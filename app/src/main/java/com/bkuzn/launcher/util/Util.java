package com.bkuzn.launcher.util;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Activity;
import android.content.Context;
import android.graphics.Point;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.text.Html;
import android.text.Layout;
import android.text.Spanned;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedList;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public class Util {
    private static final float MULT_X = 5.2083336E-4f;
    private static final float MULT_Y = 9.259259E-4f;
    public static String responseFiles = "";
    public static int responseFilesInt;

    public static String InputStreamToString(InputStream inputStream) {
        StringBuilder sb = new StringBuilder();
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8), 8192);
            while (true) {
                String line = bufferedReader.readLine();
                if (line == null) {
                    break;
                }
                sb.append(line);
                sb.append('\n');
            }
            bufferedReader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sb.toString();
    }

    public static void delete(File file) {
        if (file.exists()) {
            if (file.isDirectory()) {
                for (File file2 : file.listFiles()) {
                    delete(file2);
                }
            }
            file.delete();
        }
    }

    public static Spanned transfromColors(String str) {
        StringBuilder sb;
        String strQuote;
        StringBuilder sb2;
        String str2;
        int i;
        LinkedList<String> linkedList = new LinkedList();
        int i2 = 0;
        int i3 = 0;
        for (int i4 = 0; i4 < str.length(); i4++) {
            if (str.charAt(i4) == '{' && (i = i4 + 7) < str.length()) {
                StringBuilder sb3 = new StringBuilder();
                sb3.append("#");
                int i5 = i4 + 1;
                sb3.append(str.substring(i5, i));
                linkedList.addLast(sb3.toString());
                str = str.substring(0, i5) + "repl" + i3 + str.substring(i);
                i3++;
            }
        }
        for (String str3 : linkedList) {
            if (i2 == 0) {
                sb = new StringBuilder();
                strQuote = Pattern.quote(sb.append("{repl").append(i2).append("}").toString());
                sb2 = new StringBuilder();
                str2 = "<font color='";
            } else {
                sb = new StringBuilder();
                strQuote = Pattern.quote(sb.append("{repl").append(i2).append("}").toString());
                sb2 = new StringBuilder();
                str2 = "</font><font color='";
            }
            str = str.replaceAll(strQuote, sb2.append(str2).append(str3).append("'>").toString());
            i2++;
        }
        if (linkedList.size() >= 1) {
            str = str + "</font>";
        }
        return Html.fromHtml(str.replaceAll(Pattern.quote("\n"), "<br>"));
    }

    public static void ShowLayout(View view, boolean z) {
        if (view != null) {
            view.setAlpha(1.0f);
            view.setVisibility(0);
        }
    }

    public static void HideLayout(View view, boolean z) {
        if (view != null) {
            view.setAlpha(0.0f);
            view.setVisibility(8);
        }
    }

    private static void fadeIn(View view) {
        if (view != null) {
            view.animate().setDuration(500L).setListener(new AnimatorListenerAdapter() { // from class: com.bkuzn.launcher.util.Util.1
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    super.onAnimationEnd(animator);
                }
            }).alpha(1.0f);
        }
    }

    private static void fadeOut(final View view) {
        if (view != null) {
            view.animate().setDuration(500L).setListener(new AnimatorListenerAdapter() { // from class: com.bkuzn.launcher.util.Util.2
                @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                public void onAnimationEnd(Animator animator) {
                    view.setVisibility(8);
                    super.onAnimationEnd(animator);
                }
            }).alpha(0.0f);
        }
    }

    public static CharSequence getColoredString(String str) {
        return Html.fromHtml(getStringWithColors(str));
    }

    public static String getStringWithColors(String str) {
        int i;
        StringBuilder sb = new StringBuilder();
        int i2 = 0;
        boolean z = false;
        int i3 = 0;
        while (i2 < str.length()) {
            if (str.charAt(i2) == '{' && (i = i2 + 7) < str.length() && str.charAt(i) == '}') {
                if (z) {
                    sb.append("</font>");
                }
                sb.append("<font color=#");
                while (true) {
                    i2++;
                    if (i2 >= i) {
                        break;
                    }
                    sb.append(str.charAt(i2));
                }
                sb.append('>');
                i2 = i;
                z = true;
            } else {
                sb.append(str.charAt(i2));
            }
            i2++;
            i3++;
        }
        if (z) {
            sb.append("</font>");
        }
        return i3 > 0 ? sb.toString().replace("\n", "<br/>") : str;
    }

    public static void scaleViewAndChildren(Activity activity, View view) {
        Display defaultDisplay = activity.getWindowManager().getDefaultDisplay();
        Point point = new Point();
        defaultDisplay.getSize(point);
        float fMin = Math.min(point.x * MULT_X, point.y * MULT_Y);
        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        if (layoutParams.width != -1 && layoutParams.width != -2 && ((int) (layoutParams.width * fMin)) != 0) {
            layoutParams.width = (int) (layoutParams.width * fMin);
        }
        if (layoutParams.height != -1 && layoutParams.height != -2 && ((int) (layoutParams.height * fMin)) != 0) {
            layoutParams.height = (int) (layoutParams.height * fMin);
        }
        if (layoutParams instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) layoutParams;
            marginLayoutParams.leftMargin = (int) (marginLayoutParams.leftMargin * fMin);
            marginLayoutParams.rightMargin = (int) (marginLayoutParams.rightMargin * fMin);
            marginLayoutParams.topMargin = (int) (marginLayoutParams.topMargin * fMin);
            marginLayoutParams.bottomMargin = (int) (marginLayoutParams.bottomMargin * fMin);
        }
        if (layoutParams instanceof ConstraintLayout.LayoutParams) {
            ConstraintLayout.LayoutParams layoutParams2 = (ConstraintLayout.LayoutParams) layoutParams;
            layoutParams2.matchConstraintMinHeight = (int) (layoutParams2.matchConstraintMinHeight * fMin);
            layoutParams2.matchConstraintMinWidth = (int) (layoutParams2.matchConstraintMinWidth * fMin);
            layoutParams2.matchConstraintMaxHeight = (int) (layoutParams2.matchConstraintMaxHeight * fMin);
            layoutParams2.matchConstraintMaxWidth = (int) (layoutParams2.matchConstraintMaxWidth * fMin);
        }
        view.setLayoutParams(layoutParams);
        view.setPadding((int) (view.getPaddingLeft() * fMin), (int) (view.getPaddingTop() * fMin), (int) (view.getPaddingRight() * fMin), (int) (view.getPaddingBottom() * fMin));
        view.setMinimumHeight((int) (view.getMinimumHeight() * fMin));
        view.setMinimumWidth((int) (view.getMinimumWidth() * fMin));
        if (view instanceof TextView) {
            TextView textView = (TextView) view;
            textView.setTextSize(0, textView.getTextSize() * fMin);
        }
        if (view instanceof CustomRecyclerView) {
            CustomRecyclerView customRecyclerView = (CustomRecyclerView) view;
            customRecyclerView.setScrollBarSize((int) (customRecyclerView.getScrollBarSize() * fMin));
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                scaleViewAndChildren(activity, viewGroup.getChildAt(i));
            }
        }
    }

    public static float scale(Activity activity, float f) {
        Display defaultDisplay = activity.getWindowManager().getDefaultDisplay();
        Point point = new Point();
        defaultDisplay.getSize(point);
        return Math.min(point.x * MULT_X, point.y * MULT_Y) * f;
    }

    public static int getTextWidth(String str, TextPaint textPaint) {
        return (int) new StaticLayout(str, textPaint, Integer.MAX_VALUE, Layout.Alignment.ALIGN_NORMAL, 1.0f, 0.0f, false).getLineWidth(0);
    }

    public static String getStringWithoutColors(String str) {
        int i;
        StringBuilder sb = new StringBuilder();
        int i2 = 0;
        while (i2 < str.length()) {
            if (str.charAt(i2) == '{' && (i = i2 + 7) < str.length() && str.charAt(i) == '}') {
                i2 = i;
            } else {
                sb.append(str.charAt(i2));
            }
            i2++;
        }
        return sb.toString();
    }

    public static String convertToReadableValue(int i) {
        StringBuilder sb = new StringBuilder(String.valueOf(i));
        int i2 = 0;
        for (int length = sb.length() - 1; length >= 0; length--) {
            i2++;
            if (i2 == 3 && length != 0 && sb.charAt(length - 1) != '-') {
                sb.insert(length, ' ');
                i2 = 0;
            }
        }
        return sb.toString();
    }

    public static boolean isNetworkConnected(Context context) {
        NetworkInfo activeNetworkInfo = ((ConnectivityManager) context.getSystemService("connectivity")).getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnectedOrConnecting();
    }
}
