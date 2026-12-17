package com.bkuzn.game.ui.tab;

import android.app.Activity;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bkuzn.launcher.util.Util;
import com.nvidia.devtech.NvEventQueueActivity;
import com.shadow.play.R;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class Tab {
    public Activity activity;
    public ImageView mClearImg;
    public View mCloseButton;
    public ConstraintLayout mMainLayout;
    private int mMaxPlayers = 1000;
    public TextView mOnline;
    public List<PlayerData> mPlayerData;
    public RecyclerView mPlayersList;
    public EditText mSearch;
    public ImageView mSearchImg;
    private TabAdapter mTabAdapter;

    public Tab(final Activity activity) {
        this.activity = activity;
        ConstraintLayout constraintLayout = (ConstraintLayout) activity.findViewById(R.id.hassle_tab_main);
        this.mMainLayout = constraintLayout;
        EditText editText = (EditText) activity.findViewById(R.id.search_view);
        this.mSearch = editText;
        editText.addTextChangedListener(new TextWatcher() { // from class: com.bkuzn.game.ui.tab.Tab.1
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                if (Tab.this.mTabAdapter != null) {
                    Tab.this.mTabAdapter.getFilter().filter(editable);
                }
                Tab.this.setVisibleIconInSearchView(editable.toString());
            }
        });
        this.mSearchImg = (ImageView) activity.findViewById(R.id.icon_search_view);
        ImageView imageView = (ImageView) activity.findViewById(R.id.icon_clear_search_text);
        this.mClearImg = imageView;
        imageView.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.tab.Tab.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Tab.this.clearEditText();
            }
        });
        this.mSearchImg.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.tab.Tab.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Tab.this.clearEditText();
            }
        });
        this.mOnline = (TextView) activity.findViewById(R.id.players_list_value_players);
        RecyclerView recyclerView = (RecyclerView) activity.findViewById(R.id.players_list);
        this.mPlayersList = recyclerView;
        recyclerView.setLayoutManager(new LinearLayoutManager(activity));
        this.mPlayerData = new ArrayList();
        TabAdapter tabAdapter = new TabAdapter(this.mPlayerData);
        this.mTabAdapter = tabAdapter;
        this.mPlayersList.setAdapter(tabAdapter);
        View viewFindViewById = activity.findViewById(R.id.players_list_close);
        this.mCloseButton = viewFindViewById;
        if (viewFindViewById != null) {
            viewFindViewById.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.tab.Tab.4
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    view.startAnimation(AnimationUtils.loadAnimation(activity, R.anim.click));
                    Tab.this.close();
                }
            });
        }
        Util.HideLayout(constraintLayout, false);
    }

    public void clearEditText() {
        this.mSearch.setText("");
        setVisibleIconInSearchView("");
    }

    public void close() {
        EditText editText;
        InputMethodManager inputMethodManager = (InputMethodManager) this.activity.getSystemService("input_method");
        if (inputMethodManager != null && (editText = this.mSearch) != null) {
            inputMethodManager.hideSoftInputFromWindow(editText.getWindowToken(), 0);
        }
        Util.HideLayout(this.mMainLayout, true);
        if (NvEventQueueActivity.getInstance() != null) {
            NvEventQueueActivity.getInstance().onTabClose();
        }
        clearData();
    }

    private void clearData() {
        RecyclerView recyclerView = this.mPlayersList;
        if (recyclerView != null) {
            recyclerView.getRecycledViewPool().clear();
        }
        List<PlayerData> list = this.mPlayerData;
        if (list != null) {
            list.clear();
        }
        TabAdapter tabAdapter = this.mTabAdapter;
        if (tabAdapter != null) {
            tabAdapter.notifyDataSetChanged();
        }
    }

    public void clearStat() {
        List<PlayerData> list = this.mPlayerData;
        if (list != null) {
            list.clear();
        }
        TabAdapter tabAdapter = this.mTabAdapter;
        if (tabAdapter != null) {
            tabAdapter.notifyDataSetChanged();
        }
        updateOnlineCount();
    }

    public void setStat(Integer num, String str, Integer num2, Integer num3) {
        if (this.mPlayerData == null) {
            this.mPlayerData = new ArrayList();
        }
        boolean z = false;
        for (int i = 0; i < this.mPlayerData.size(); i++) {
            PlayerData playerData = this.mPlayerData.get(i);
            if (playerData.getId() == num.intValue()) {
                playerData.setName(str);
                playerData.setLevel(num2.intValue());
                playerData.setPing(num3.intValue());
                TabAdapter tabAdapter = this.mTabAdapter;
                if (tabAdapter != null) {
                    tabAdapter.notifyItemChanged(i);
                }
                z = true;
                break;
            }
        }
        if (!z) {
            this.mPlayerData.add(new PlayerData(num.intValue(), str, num2.intValue(), num3.intValue()));
            TabAdapter tabAdapter2 = this.mTabAdapter;
            if (tabAdapter2 != null) {
                tabAdapter2.notifyItemInserted(this.mPlayerData.size() - 1);
            }
        }
        updateOnlineCount();
    }

    public void setStats(List<PlayerData> list) {
        if (this.mPlayerData == null) {
            this.mPlayerData = new ArrayList();
        }
        this.mPlayerData.clear();
        HashSet hashSet = new HashSet();
        ArrayList arrayList = new ArrayList();
        for (PlayerData playerData : list) {
            if (!hashSet.contains(Integer.valueOf(playerData.getId()))) {
                hashSet.add(Integer.valueOf(playerData.getId()));
                arrayList.add(playerData);
            }
        }
        this.mPlayerData.addAll(arrayList);
        TabAdapter tabAdapter = this.mTabAdapter;
        if (tabAdapter != null) {
            tabAdapter.updateData(this.mPlayerData);
        }
        updateOnlineCount();
    }

    public void setMaxPlayers(int i) {
        this.mMaxPlayers = i;
        updateOnlineCount();
    }

    private void updateOnlineCount() {
        TextView textView = this.mOnline;
        if (textView == null || this.mPlayerData == null) {
            return;
        }
        textView.setText(this.mPlayerData.size() + "/" + this.mMaxPlayers);
    }

    public void show(boolean z) {
        List<PlayerData> list;
        updateOnlineCount();
        TabAdapter tabAdapter = this.mTabAdapter;
        if (tabAdapter != null && (list = this.mPlayerData) != null) {
            tabAdapter.updateData(list);
        }
        EditText editText = this.mSearch;
        if (editText != null) {
            editText.setText("");
        }
        setVisibleIconInSearchView("");
        ConstraintLayout constraintLayout = this.mMainLayout;
        if (constraintLayout != null) {
            Util.ShowLayout(constraintLayout, z);
        }
    }

    public void setVisibleIconInSearchView(String str) {
        if (this.mSearchImg == null || this.mClearImg == null) {
            return;
        }
        if (str.isEmpty()) {
            this.mSearchImg.setVisibility(0);
            this.mClearImg.setVisibility(4);
        } else {
            this.mSearchImg.setVisibility(4);
            this.mClearImg.setVisibility(0);
        }
    }

    public ConstraintLayout getMainLayout() {
        return this.mMainLayout;
    }

    public boolean isVisible() {
        ConstraintLayout constraintLayout = this.mMainLayout;
        return constraintLayout != null && constraintLayout.getVisibility() == 0;
    }
}
