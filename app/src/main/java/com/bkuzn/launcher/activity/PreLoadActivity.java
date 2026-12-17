package com.bkuzn.launcher.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.shadow.play.R;

/* JADX INFO: loaded from: classes.dex */
public class PreLoadActivity extends AppCompatActivity {
    public Button play;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_pre_load);
        final Animation animationLoadAnimation = AnimationUtils.loadAnimation(this, R.anim.button_click);
        Button button = (Button) findViewById(R.id.brp_launcher_pre_load_download);
        this.play = button;
        button.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.launcher.activity.PreLoadActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                view.startAnimation(animationLoadAnimation);
                Intent intent = new Intent(PreLoadActivity.this, (Class<?>) LoaderActivity.class);
                intent.putExtra("force_verify", true);
                PreLoadActivity.this.startActivity(intent);
                PreLoadActivity.this.overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                PreLoadActivity.this.finish();
            }
        });
    }
}
