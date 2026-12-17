package com.bkuzn.launcher.adapter;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.bkuzn.launcher.model.News;
import com.bumptech.glide.Glide;
import com.shadow.play.R;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.NewsViewHolder> {
    private static final String KEY_READ_NEWS = "read_news_titles";
    private static final String PREFS_NAME = "news_read_state";
    Context context;
    ArrayList<News> nlist;
    SharedPreferences prefs;
    Set<String> readNews;

    public NewsAdapter(Context context, ArrayList<News> arrayList) {
        this.context = context;
        this.nlist = arrayList;
        this.prefs = context.getSharedPreferences(PREFS_NAME, 0);
        this.readNews = new HashSet(this.prefs.getStringSet(KEY_READ_NEWS, new HashSet()));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public NewsViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new NewsViewHolder(LayoutInflater.from(this.context).inflate(R.layout.item_news, viewGroup, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(final NewsViewHolder newsViewHolder, int i) {
        final News news = this.nlist.get(i);
        newsViewHolder.title.setText(news.getTitle());
        Glide.with(this.context).load(news.getImageUrl()).into(newsViewHolder.image);
        if (newsViewHolder.newBadge != null) {
            if (this.readNews.contains(news.getTitle())) {
                newsViewHolder.newBadge.setVisibility(8);
            } else {
                newsViewHolder.newBadge.setVisibility(0);
            }
        }
        newsViewHolder.itemView.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.launcher.adapter.NewsAdapter.1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                NewsAdapter.this.m233lambda$onBindViewHolder$0$combkuznlauncheradapterNewsAdapter(news, newsViewHolder, view);
            }
        });
    }

    void m233lambda$onBindViewHolder$0$combkuznlauncheradapterNewsAdapter(News news, final NewsViewHolder newsViewHolder, View view) {
        if (this.readNews.contains(news.getTitle())) {
            return;
        }
        this.readNews.add(news.getTitle());
        this.prefs.edit().putStringSet(KEY_READ_NEWS, this.readNews).apply();
        if (newsViewHolder.newBadge == null || newsViewHolder.newBadge.getVisibility() != 0) {
            return;
        }
        AlphaAnimation alphaAnimation = new AlphaAnimation(1.0f, 0.0f);
        alphaAnimation.setDuration(300L);
        alphaAnimation.setAnimationListener(new Animation.AnimationListener() { // from class: com.bkuzn.launcher.adapter.NewsAdapter.2
            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationRepeat(Animation animation) {
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationStart(Animation animation) {
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationEnd(Animation animation) {
                newsViewHolder.newBadge.setVisibility(8);
            }
        });
        newsViewHolder.newBadge.startAnimation(alphaAnimation);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.nlist.size();
    }

    public static class NewsViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView newBadge;
        TextView title;

        public NewsViewHolder(View view) {
            super(view);
            this.title = (TextView) view.findViewById(R.id.tvNewsText);
            this.image = (ImageView) view.findViewById(R.id.ivNewsImage);
            this.newBadge = (TextView) view.findViewById(R.id.tvNewsBadge);
        }
    }
}
