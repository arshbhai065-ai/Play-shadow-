package com.bkuzn.launcher.network;

import com.bkuzn.launcher.model.News;
import com.bkuzn.launcher.model.Servers;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;

/* JADX INFO: loaded from: classes.dex */
public interface Interface {
    @GET("https://pub-9abc60059cca4e89b65a2a7462860b19.r2.dev/news.json")
    Call<List<News>> getNews();

    @GET("https://pub-9abc60059cca4e89b65a2a7462860b19.r2.dev/servers.json")
    Call<List<Servers>> getServers();
}
