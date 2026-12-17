package com.bkuzn.game.ui;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.bkuzn.launcher.util.Util;
import com.shadow.play.R;

/* JADX INFO: loaded from: classes.dex */
public class AttachEdit {
    private Activity activity;
    private Button attach_exit_butt;
    private Button attach_left_butt;
    private ConstraintLayout attach_leftright;
    private ConstraintLayout attach_main_layot;
    private ConstraintLayout attach_pushpull;
    private Button attach_right_button;
    private ConstraintLayout attach_rotX;
    private ConstraintLayout attach_rotY;
    private ConstraintLayout attach_rotZ;
    private Button attach_save_butt;
    private ConstraintLayout attach_scale;
    private ConstraintLayout attach_topbott;
    public boolean isShow;
    private final int POSITION_Y = 0;
    private final int POSITION_Z = 1;
    private final int POSITION_X = 2;
    private final int BUTTON_SCALE = 3;
    private final int BUTTON_ROT_X = 4;
    private final int BUTTON_ROT_Y = 5;
    private final int BUTTON_ROT_Z = 6;
    private int active_button = -1;
    int fix_move = 0;
    private View.OnTouchListener touchListener = new View.OnTouchListener() { // from class: com.bkuzn.game.ui.AttachEdit.1
        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View view, MotionEvent motionEvent) {
            int action = motionEvent.getAction() & 255;
            if (action == 0) {
                AttachEdit.this.fix_move = 10;
                return true;
            }
            if (action == 1) {
                if (view == AttachEdit.this.attach_left_butt) {
                    AttachEdit attachEdit = AttachEdit.this;
                    attachEdit.AttachClick(attachEdit.active_button, false);
                } else {
                    AttachEdit attachEdit2 = AttachEdit.this;
                    attachEdit2.AttachClick(attachEdit2.active_button, true);
                }
                return true;
            }
            if (action != 2) {
                return true;
            }
            if (AttachEdit.this.fix_move > 0) {
                AttachEdit.this.fix_move--;
                if (AttachEdit.this.fix_move > 0) {
                    return true;
                }
            }
            if (view == AttachEdit.this.attach_left_butt) {
                AttachEdit attachEdit3 = AttachEdit.this;
                attachEdit3.AttachClick(attachEdit3.active_button, false);
            } else {
                AttachEdit attachEdit4 = AttachEdit.this;
                attachEdit4.AttachClick(attachEdit4.active_button, true);
            }
            return true;
        }
    };

    native void AttachClick(int i, boolean z);

    native void Exit();

    native void Save();

    public AttachEdit(Activity activity) {
        this.activity = activity;
        activity.addContentView((ConstraintLayout) activity.getLayoutInflater().inflate(R.layout.attachedit, (ViewGroup) null), new FrameLayout.LayoutParams(-1, -1));
        Button button = (Button) activity.findViewById(R.id.attach_left_butt);
        this.attach_left_butt = button;
        button.setOnTouchListener(this.touchListener);
        Button button2 = (Button) activity.findViewById(R.id.attach_right_button);
        this.attach_right_button = button2;
        button2.setOnTouchListener(this.touchListener);
        Button button3 = (Button) activity.findViewById(R.id.attach_save_butt);
        this.attach_save_butt = button3;
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.AttachEdit.2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AttachEdit.this.m143lambda$new$0$combkuzngameuiAttachEdit(view);
            }
        });
        Button button4 = (Button) activity.findViewById(R.id.attach_exit_butt);
        this.attach_exit_butt = button4;
        button4.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.AttachEdit.3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AttachEdit.this.m144lambda$new$1$combkuzngameuiAttachEdit(view);
            }
        });
        ConstraintLayout constraintLayout = (ConstraintLayout) activity.findViewById(R.id.attach_leftright);
        this.attach_leftright = constraintLayout;
        constraintLayout.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.AttachEdit.4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AttachEdit.this.m145lambda$new$2$combkuzngameuiAttachEdit(view);
            }
        });
        ConstraintLayout constraintLayout2 = (ConstraintLayout) activity.findViewById(R.id.attach_topbott);
        this.attach_topbott = constraintLayout2;
        constraintLayout2.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.AttachEdit.5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AttachEdit.this.m146lambda$new$3$combkuzngameuiAttachEdit(view);
            }
        });
        ConstraintLayout constraintLayout3 = (ConstraintLayout) activity.findViewById(R.id.attach_pushpull);
        this.attach_pushpull = constraintLayout3;
        constraintLayout3.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.AttachEdit.6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AttachEdit.this.m147lambda$new$4$combkuzngameuiAttachEdit(view);
            }
        });
        ConstraintLayout constraintLayout4 = (ConstraintLayout) activity.findViewById(R.id.attach_scale);
        this.attach_scale = constraintLayout4;
        constraintLayout4.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.AttachEdit.7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AttachEdit.this.m148lambda$new$5$combkuzngameuiAttachEdit(view);
            }
        });
        ConstraintLayout constraintLayout5 = (ConstraintLayout) activity.findViewById(R.id.attach_rotX);
        this.attach_rotX = constraintLayout5;
        constraintLayout5.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.AttachEdit.8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AttachEdit.this.m149lambda$new$6$combkuzngameuiAttachEdit(view);
            }
        });
        ConstraintLayout constraintLayout6 = (ConstraintLayout) activity.findViewById(R.id.attach_rotY);
        this.attach_rotY = constraintLayout6;
        constraintLayout6.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.AttachEdit.9
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AttachEdit.this.m150lambda$new$7$combkuzngameuiAttachEdit(view);
            }
        });
        ConstraintLayout constraintLayout7 = (ConstraintLayout) activity.findViewById(R.id.attach_rotZ);
        this.attach_rotZ = constraintLayout7;
        constraintLayout7.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.AttachEdit.10
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AttachEdit.this.m151lambda$new$8$combkuzngameuiAttachEdit(view);
            }
        });
        ConstraintLayout constraintLayout8 = (ConstraintLayout) activity.findViewById(R.id.attach_main_layot);
        this.attach_main_layot = constraintLayout8;
        this.isShow = false;
        Util.HideLayout(constraintLayout8, true);
    }

    void m143lambda$new$0$combkuzngameuiAttachEdit(View view) {
        Util.HideLayout(this.attach_main_layot, true);
        Save();
    }

    void m144lambda$new$1$combkuzngameuiAttachEdit(View view) {
        Util.HideLayout(this.attach_main_layot, true);
        Exit();
    }

    void m145lambda$new$2$combkuzngameuiAttachEdit(View view) {
        this.active_button = 2;
        SelectetItem(view);
    }

    void m146lambda$new$3$combkuzngameuiAttachEdit(View view) {
        this.active_button = 0;
        SelectetItem(view);
    }

    void m147lambda$new$4$combkuzngameuiAttachEdit(View view) {
        this.active_button = 1;
        SelectetItem(view);
    }

    void m148lambda$new$5$combkuzngameuiAttachEdit(View view) {
        this.active_button = 3;
        SelectetItem(view);
    }

    void m149lambda$new$6$combkuzngameuiAttachEdit(View view) {
        this.active_button = 4;
        SelectetItem(view);
    }

    void m150lambda$new$7$combkuzngameuiAttachEdit(View view) {
        this.active_button = 5;
        SelectetItem(view);
    }

    void m151lambda$new$8$combkuzngameuiAttachEdit(View view) {
        this.active_button = 6;
        SelectetItem(view);
    }

    public void show() {
        this.isShow = true;
        Util.ShowLayout(this.attach_main_layot, true);
    }

    public void hide() {
        this.isShow = false;
        Util.HideLayout(this.attach_main_layot, true);
    }

    public void showWithoutReset() {
        this.attach_main_layot.setVisibility(0);
    }

    public void hideWithoutReset() {
        this.attach_main_layot.setVisibility(8);
    }

    public void SelectetItem(View view) {
        this.attach_leftright.getChildAt(0).setBackgroundTintList(null);
        this.attach_topbott.getChildAt(0).setBackgroundTintList(null);
        this.attach_pushpull.getChildAt(0).setBackgroundTintList(null);
        this.attach_scale.getChildAt(0).setBackgroundTintList(null);
        this.attach_rotX.getChildAt(0).setBackgroundTintList(null);
        this.attach_rotY.getChildAt(0).setBackgroundTintList(null);
        this.attach_rotZ.getChildAt(0).setBackgroundTintList(null);
        ((ConstraintLayout) view).getChildAt(0).setBackgroundTintList(ColorStateList.valueOf(this.activity.getResources().getColor(R.color.colorAccent)));
    }
}
