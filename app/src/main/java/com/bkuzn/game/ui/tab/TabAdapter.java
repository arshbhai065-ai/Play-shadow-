package com.bkuzn.game.ui.tab;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import com.bkuzn.launcher.util.Util;
import com.shadow.play.R;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class TabAdapter extends RecyclerView.Adapter<TabAdapter.ViewHolder> implements Filterable {
    private List<PlayerData> mPlayerData;
    private List<PlayerData> mPlayerDataCopy;

    public TabAdapter(List<PlayerData> list) {
        this.mPlayerData = list;
        this.mPlayerDataCopy = new ArrayList(list);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.hassle_tab_item, viewGroup, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(ViewHolder viewHolder, int i) {
        PlayerData playerData = this.mPlayerData.get(i);
        if (viewHolder.id != null) {
            viewHolder.id.setText(String.valueOf(playerData.getId()));
        }
        if (viewHolder.name != null) {
            viewHolder.name.setText(Util.transfromColors(playerData.getName()));
        }
        if (viewHolder.level != null) {
            viewHolder.level.setText(String.valueOf(playerData.getLevel()));
        }
        if (viewHolder.ping != null) {
            viewHolder.ping.setText(String.valueOf(playerData.getPing()));
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.mPlayerData.size();
    }

    @Override // android.widget.Filterable
    public Filter getFilter() {
        return new Filter() { // from class: com.bkuzn.game.ui.tab.TabAdapter.1
            @Override // android.widget.Filter
            protected Filter.FilterResults performFiltering(CharSequence charSequence) {
                String lowerCase = charSequence.toString().toLowerCase();
                ArrayList arrayList = new ArrayList();
                if (lowerCase.isEmpty()) {
                    arrayList.addAll(TabAdapter.this.mPlayerDataCopy);
                } else {
                    for (PlayerData playerData : TabAdapter.this.mPlayerDataCopy) {
                        if (playerData.getName().toLowerCase().contains(lowerCase)) {
                            arrayList.add(playerData);
                        }
                    }
                }
                Filter.FilterResults filterResults = new Filter.FilterResults();
                filterResults.values = arrayList;
                return filterResults;
            }

            @Override // android.widget.Filter
            protected void publishResults(CharSequence charSequence, Filter.FilterResults filterResults) {
                TabAdapter.this.mPlayerData.clear();
                TabAdapter.this.mPlayerData.addAll((List) filterResults.values);
                TabAdapter.this.notifyDataSetChanged();
            }
        };
    }

    public void updateData(List<PlayerData> list) {
        HashSet hashSet = new HashSet();
        ArrayList arrayList = new ArrayList();
        for (PlayerData playerData : list) {
            if (!hashSet.contains(Integer.valueOf(playerData.getId()))) {
                hashSet.add(Integer.valueOf(playerData.getId()));
                arrayList.add(playerData);
            }
        }
        this.mPlayerData.clear();
        this.mPlayerData.addAll(arrayList);
        this.mPlayerDataCopy.clear();
        this.mPlayerDataCopy.addAll(arrayList);
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView id;
        public ConstraintLayout itemLayout;
        public TextView level;
        public TextView name;
        public TextView ping;

        public ViewHolder(View view) {
            super(view);
            this.itemLayout = (ConstraintLayout) view.findViewById(R.id.hassle_tab_item);
            this.id = (TextView) view.findViewById(R.id.player_id);
            this.name = (TextView) view.findViewById(R.id.player_name);
            this.level = (TextView) view.findViewById(R.id.player_level);
            this.ping = (TextView) view.findViewById(R.id.player_ping);
        }
    }
}
