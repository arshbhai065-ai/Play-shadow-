package io.github.ytam.customtoast;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.shadow.play.R;

/* JADX INFO: loaded from: classes2.dex */
public class CustomToast extends Toast {
    public CustomToast(Context context) {
        super(context);
    }

    public static Toast success(Context context, String str, int i) {
        Toast toast = new Toast(context);
        toast.setDuration(i);
        View viewInflate = LayoutInflater.from(context).inflate(R.layout.toast_layout, (ViewGroup) null, false);
        TextView textView = (TextView) viewInflate.findViewById(R.id.toast_text);
        LinearLayout linearLayout = (LinearLayout) viewInflate.findViewById(R.id.toast_layout);
        ImageView imageView = (ImageView) viewInflate.findViewById(R.id.toast_icon);
        textView.setText(str);
        linearLayout.setBackgroundResource(R.drawable.bg_success);
        imageView.setImageResource(R.drawable.ic_done_black_24dp);
        toast.setView(viewInflate);
        toast.show();
        return toast;
    }

    public static Toast error(Context context, String str, int i) {
        Toast toast = new Toast(context);
        toast.setDuration(i);
        View viewInflate = LayoutInflater.from(context).inflate(R.layout.toast_layout, (ViewGroup) null, false);
        TextView textView = (TextView) viewInflate.findViewById(R.id.toast_text);
        LinearLayout linearLayout = (LinearLayout) viewInflate.findViewById(R.id.toast_layout);
        ImageView imageView = (ImageView) viewInflate.findViewById(R.id.toast_icon);
        textView.setText(str);
        linearLayout.setBackgroundResource(R.drawable.bg_error);
        imageView.setImageResource(R.drawable.ic_error_black_24dp);
        toast.setView(viewInflate);
        toast.show();
        return toast;
    }

    public static Toast info(Context context, String str, int i) {
        Toast toast = new Toast(context);
        toast.setDuration(i);
        View viewInflate = LayoutInflater.from(context).inflate(R.layout.toast_layout, (ViewGroup) null, false);
        TextView textView = (TextView) viewInflate.findViewById(R.id.toast_text);
        LinearLayout linearLayout = (LinearLayout) viewInflate.findViewById(R.id.toast_layout);
        ImageView imageView = (ImageView) viewInflate.findViewById(R.id.toast_icon);
        textView.setText(str);
        linearLayout.setBackgroundResource(R.drawable.bg_info);
        imageView.setImageResource(R.drawable.ic_info_black_24dp);
        toast.setView(viewInflate);
        toast.show();
        return toast;
    }

    public static Toast warning(Context context, String str, int i) {
        Toast toast = new Toast(context);
        toast.setDuration(i);
        View viewInflate = LayoutInflater.from(context).inflate(R.layout.toast_layout, (ViewGroup) null, false);
        TextView textView = (TextView) viewInflate.findViewById(R.id.toast_text);
        LinearLayout linearLayout = (LinearLayout) viewInflate.findViewById(R.id.toast_layout);
        ImageView imageView = (ImageView) viewInflate.findViewById(R.id.toast_icon);
        textView.setText(str);
        linearLayout.setBackgroundResource(R.drawable.bg_warning);
        imageView.setImageResource(R.drawable.ic_warning_black_24dp);
        toast.setView(viewInflate);
        toast.show();
        return toast;
    }

    public static Toast normal(Context context, String str, int i) {
        Toast toastMakeText = Toast.makeText(context, str, i);
        toastMakeText.setText(((TextView) toastMakeText.getView().findViewById(android.R.id.message)).getText());
        toastMakeText.show();
        return toastMakeText;
    }

    public static Toast iconToast(Context context, String str, int i, int i2, int i3) {
        Toast toast = new Toast(context);
        toast.setDuration(i);
        View viewInflate = LayoutInflater.from(context).inflate(R.layout.toast_layout, (ViewGroup) null, false);
        viewInflate.setBackgroundColor(i2);
        TextView textView = (TextView) viewInflate.findViewById(R.id.toast_text);
        LinearLayout linearLayout = (LinearLayout) viewInflate.findViewById(R.id.toast_layout);
        ImageView imageView = (ImageView) viewInflate.findViewById(R.id.toast_icon);
        textView.setText(str);
        imageView.setImageResource(i3);
        linearLayout.setBackgroundColor(i2);
        toast.setView(viewInflate);
        toast.show();
        return toast;
    }
}
