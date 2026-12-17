package com.bkuzn.game.ui.chat;

import android.graphics.Color;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.shadow.play.R;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ViewHolder> {
    private final Pattern colorPattern = Pattern.compile("\\{([a-fA-F0-9]{6})\\}");
    private ArrayList<String> mMessages;

    public ChatAdapter(ArrayList<String> arrayList) {
        this.mMessages = arrayList;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_chat_message, viewGroup, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder viewHolder, int i) {
        viewHolder.textView.setText(parseColors(this.mMessages.get(i)));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.mMessages.size();
    }

    private SpannableStringBuilder parseColors(String str) {
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
        Matcher matcher = this.colorPattern.matcher(str);
        int iEnd = 0;
        int color = -1;
        while (matcher.find()) {
            if (matcher.start() > iEnd) {
                int length = spannableStringBuilder.length();
                spannableStringBuilder.append((CharSequence) str.substring(iEnd, matcher.start()));
                spannableStringBuilder.setSpan(new ForegroundColorSpan(color), length, spannableStringBuilder.length(), 33);
            }
            try {
                color = Color.parseColor("#" + matcher.group(1));
            } catch (Exception unused) {
            }
            iEnd = matcher.end();
        }
        if (iEnd < str.length()) {
            int length2 = spannableStringBuilder.length();
            spannableStringBuilder.append((CharSequence) str.substring(iEnd));
            spannableStringBuilder.setSpan(new ForegroundColorSpan(color), length2, spannableStringBuilder.length(), 33);
        }
        return spannableStringBuilder;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textView;

        public ViewHolder(View view) {
            super(view);
            this.textView = (TextView) view.findViewById(R.id.chat_message_text);
        }
    }
}
