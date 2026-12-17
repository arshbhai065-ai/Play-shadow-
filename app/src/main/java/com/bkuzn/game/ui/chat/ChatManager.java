package com.bkuzn.game.ui.chat;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.shadow.play.R;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class ChatManager {
    private Activity mActivity;
    private ChatAdapter mAdapter;
    private View mMainLayout;
    private RecyclerView mRecyclerView;
    private final int MAX_MESSAGES = 100;
    private ArrayList<String> mMessages = new ArrayList<>();

    public ChatManager(Activity activity) {
        this.mActivity = activity;
        this.mMainLayout = ((LayoutInflater) activity.getSystemService("layout_inflater")).inflate(R.layout.layout_chat, (ViewGroup) null);
        activity.addContentView(this.mMainLayout, new ConstraintLayout.LayoutParams(-1, -1));
        this.mRecyclerView = (RecyclerView) this.mMainLayout.findViewById(R.id.chat_recycler);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(activity);
        linearLayoutManager.setStackFromEnd(true);
        this.mRecyclerView.setLayoutManager(linearLayoutManager);
        ChatAdapter chatAdapter = new ChatAdapter(this.mMessages);
        this.mAdapter = chatAdapter;
        this.mRecyclerView.setAdapter(chatAdapter);
        this.mRecyclerView.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.chat.ChatManager.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
            }
        });
    }

    public void addMessage(final String str) {
        this.mActivity.runOnUiThread(new Runnable() { // from class: com.bkuzn.game.ui.chat.ChatManager.2
            @Override // java.lang.Runnable
            public void run() {
                if (ChatManager.this.mMessages.size() >= 100) {
                    ChatManager.this.mMessages.remove(0);
                    ChatManager.this.mAdapter.notifyItemRemoved(0);
                }
                ChatManager.this.mMessages.add(str);
                ChatManager.this.mAdapter.notifyItemInserted(ChatManager.this.mMessages.size() - 1);
                ChatManager.this.mRecyclerView.scrollToPosition(ChatManager.this.mMessages.size() - 1);
            }
        });
    }
}
