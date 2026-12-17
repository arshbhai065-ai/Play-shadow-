package com.bkuzn.game.ui.dialog;
import com.bkuzn.game.ui.Damp;

import android.app.Activity;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.SimpleItemAnimator;
import com.bkuzn.launcher.util.CustomRecyclerView;
import com.bkuzn.launcher.util.Util;
import com.shadow.play.R;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class DialogManager {
    public final int DIALOG_STYLE_INPUT;
    public final int DIALOG_STYLE_LIST;
    public final int DIALOG_STYLE_MSGBOX;
    public final int DIALOG_STYLE_PASSWORD;
    public final int DIALOG_STYLE_TABLIST;
    public final int DIALOG_STYLE_TABLIST_HEADERS;
    private Activity activity;
    public boolean isShow;
    public Animation mAnimBtn;
    private Animation mAnimHide;
    private Animation mAnimShow;
    private String mButtonNegative;
    private String mButtonPositive;
    private String mCaption;
    private int mCurrentDialogId;
    public String mCurrentInputtext;
    public int mCurrentListitem;
    public View mDialogBody;
    private View mDialogButtonNegative;
    private TextView mDialogButtonNegativeText;
    private View mDialogButtonPositive;
    private TextView mDialogButtonPositiveText;
    private TextView mDialogCaption;
    private EditText mDialogInput;
    private View mDialogInputLayout;
    public View mDialogList;
    public View mDialogListLayout;
    public CustomRecyclerView mDialogListRecycler;
    public int mDialogStyle;
    public final TextView[] mDialogTabField;
    private View mDialogTabListRow;
    private TextView mDialogText;
    private View mDialogTextLayout;
    public DialogAdapter mListAdapter;
    public ConstraintLayout mMainLayout;
    private final ArrayList<String> mRowsList;
    public int[] mTabSizes;
    private String mText;

    public native void sendDialogResponse(int i, int i2, int i3, byte[] bArr);

    public DialogManager(Activity activity) {
        this.activity = activity;
        ConstraintLayout constraintLayout = (ConstraintLayout) activity.getLayoutInflater().inflate(R.layout.sd_dialog, (ViewGroup) null);
        activity.addContentView(constraintLayout, new FrameLayout.LayoutParams(-1, -1));
        this.DIALOG_STYLE_MSGBOX = 0;
        this.DIALOG_STYLE_INPUT = 1;
        this.DIALOG_STYLE_LIST = 2;
        this.DIALOG_STYLE_PASSWORD = 3;
        this.DIALOG_STYLE_TABLIST = 4;
        this.DIALOG_STYLE_TABLIST_HEADERS = 5;
        this.mDialogTabField = new TextView[]{(TextView) constraintLayout.findViewById(R.id.dialog_field1), (TextView) constraintLayout.findViewById(R.id.dialog_field2), (TextView) constraintLayout.findViewById(R.id.dialog_field3), (TextView) constraintLayout.findViewById(R.id.dialog_field4)};
        this.mRowsList = new ArrayList<>();
        this.mCurrentDialogId = 0;
        this.mDialogStyle = 0;
        this.mCaption = "";
        this.mText = "";
        this.mButtonPositive = "";
        this.mButtonNegative = "";
        this.mCurrentListitem = -1;
        this.mCurrentInputtext = "";
        this.mTabSizes = new int[]{0, 0, 0, 0};
        this.mMainLayout = constraintLayout;
        this.mDialogBody = constraintLayout.findViewById(R.id.sd_dialog_body);
        this.mDialogTextLayout = constraintLayout.findViewById(R.id.sd_dialog_text_layout);
        this.mDialogInputLayout = constraintLayout.findViewById(R.id.sd_dialog_input_layout);
        this.mDialogListLayout = constraintLayout.findViewById(R.id.sd_dialog_list_layout);
        this.mDialogTabListRow = constraintLayout.findViewById(R.id.sd_dialog_tablist_row);
        this.mDialogList = constraintLayout.findViewById(R.id.dialog_list);
        this.mDialogCaption = (TextView) constraintLayout.findViewById(R.id.sd_dialog_caption);
        this.mDialogText = (TextView) constraintLayout.findViewById(R.id.sd_dialog_text);
        this.mDialogInput = (EditText) constraintLayout.findViewById(R.id.sd_dialog_input);
        this.mDialogListRecycler = (CustomRecyclerView) constraintLayout.findViewById(R.id.sd_dialog_list_recycler);
        this.mDialogButtonPositive = constraintLayout.findViewById(R.id.sd_button_positive);
        this.mDialogButtonNegative = constraintLayout.findViewById(R.id.sd_button_negative);
        this.mDialogButtonPositiveText = (TextView) constraintLayout.findViewById(R.id.sd_button_positive_text);
        this.mDialogButtonNegativeText = (TextView) constraintLayout.findViewById(R.id.sd_button_negative_text);
        this.mAnimBtn = AnimationUtils.loadAnimation(this.activity, R.anim.scale);
        this.mAnimShow = AnimationUtils.loadAnimation(this.activity, R.anim.button_show_alpha);
        this.mAnimHide = AnimationUtils.loadAnimation(this.activity, R.anim.button_hide_alpha);
        this.isShow = false;
        Util.HideLayout(this.mMainLayout, false);
        Util.scaleViewAndChildren(this.activity, this.mMainLayout);
        this.mDialogInput.addTextChangedListener(new TextWatcher() { // from class: com.bkuzn.game.ui.dialog.DialogManager.1
            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
            }

            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                DialogManager.this.mCurrentInputtext = charSequence.toString();
            }
        });
    }

    // Set to false to disable the launcher->gamemode password auto-answer (the normal login dialog is shown instead).
    private static final boolean AUTO_LOGIN = true;

    public void show(int i, int i2, String str, String str2, String str3, String str4) {
        EditText editText;
        // Brevo: answer the gamemode's own login dialog with the password typed on the launcher
        // Password screen. The gamemode still verifies it (SHA256 + salt in MySQL); nothing is bypassed.
        // Only one attempt is made. If the gamemode asks again the password was wrong, so the normal
        // dialog is shown for a retry.
        // New character from the 3D creator: answer the registration "gender" message box with the creator's choice.
        try {
            if (i2 == 0 && Damp.newCharacter && Damp.selectedGender != null && !Damp.selectedGender.isEmpty()
                    && str2 != null && str2.toLowerCase().contains("gender")) {
                this.mCurrentDialogId = i;
                this.mDialogStyle = i2;
                final int maleOrFemale = "male".equals(Damp.selectedGender) ? 1 : 0;
                new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        SendDialogResponse(maleOrFemale, -1, "");
                    }
                });
                return;
            }
        } catch (Throwable ignored) {
        }
        try {
            boolean loginDialog = AUTO_LOGIN && i2 == 3 && str != null && str.toLowerCase().contains("login");
            if (loginDialog) {
                final String autoPw = Damp.takeAutoLoginPassword();
                if (autoPw != null) {
                    this.mCurrentDialogId = i;
                    this.mDialogStyle = i2;
                    final int dlgId = i;
                    new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            SendDialogResponse(1, -1, autoPw);
                        }
                    }, 1500L);
                    return;
                }
                if (Damp.autoLoginAttempted) {
                    Damp.autoLoginAttempted = false;
                    try {
                        android.widget.Toast.makeText(this.activity, "Incorrect password - please try again", android.widget.Toast.LENGTH_LONG).show();
                    } catch (Throwable ignored) {
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            this.isShow = true;
            this.mCurrentDialogId = i;
            this.mDialogStyle = i2;
            this.mCaption = str;
            this.mText = str2;
            this.mButtonPositive = str3;
            this.mButtonNegative = str4;
            View view = this.mDialogTextLayout;
            if (view != null && (view.getLayoutParams() instanceof ConstraintLayout.LayoutParams)) {
                ConstraintLayout.LayoutParams layoutParams = (ConstraintLayout.LayoutParams) this.mDialogTextLayout.getLayoutParams();
                layoutParams.height = -2;
                this.mDialogTextLayout.setLayoutParams(layoutParams);
            }
            ConstraintLayout constraintLayout = this.mMainLayout;
            if (constraintLayout != null && (constraintLayout.getLayoutParams() instanceof FrameLayout.LayoutParams)) {
                FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) this.mMainLayout.getLayoutParams();
                layoutParams2.gravity = 17;
                this.mMainLayout.setLayoutParams(layoutParams2);
            }
            loadDialog();
            ConstraintLayout constraintLayout2 = this.mMainLayout;
            if (constraintLayout2 != null) {
                Util.ShowLayout(constraintLayout2, true);
            }
            int i3 = this.mDialogStyle;
            if ((i3 == 1 || i3 == 3) && (editText = this.mDialogInput) != null) {
                editText.requestFocus();
                this.mDialogInput.postDelayed(new Runnable() { // from class: com.bkuzn.game.ui.dialog.DialogManager.2
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            InputMethodManager inputMethodManager = (InputMethodManager) DialogManager.this.activity.getSystemService("input_method");
                            if (inputMethodManager == null || !DialogManager.this.isShow || DialogManager.this.mDialogInput == null) {
                                return;
                            }
                            inputMethodManager.showSoftInput(DialogManager.this.mDialogInput, 1);
                        } catch (Throwable unused) {
                        }
                    }
                }, 200L);
            }
        } catch (Throwable th) {
            Log.e("DialogManager", "show error: " + th.getMessage(), th);
        }
    }

    public void hideWithoutReset() {
        this.mMainLayout.setVisibility(8);
    }

    public void showWithOldContent() {
        this.mMainLayout.setVisibility(0);
    }

    public void Hide() {
        try {
            InputMethodManager inputMethodManager = (InputMethodManager) this.activity.getSystemService("input_method");
            if (inputMethodManager != null) {
                View currentFocus = this.activity.getCurrentFocus();
                if (currentFocus != null) {
                    inputMethodManager.hideSoftInputFromWindow(currentFocus.getWindowToken(), 0);
                } else {
                    EditText editText = this.mDialogInput;
                    if (editText != null) {
                        inputMethodManager.hideSoftInputFromWindow(editText.getWindowToken(), 0);
                    }
                }
            }
        } catch (Throwable unused) {
        }
        this.isShow = false;
        ConstraintLayout constraintLayout = this.mMainLayout;
        if (constraintLayout != null) {
            Util.HideLayout(constraintLayout, true);
        }
    }

    public void onHeightChanged(int i) {
        if (this.mMainLayout.getVisibility() == 0) {
            int i2 = this.mDialogStyle;
            if (i2 == 1 || i2 == 3) {
                if (i <= 150) {
                    ConstraintLayout.LayoutParams layoutParams = (ConstraintLayout.LayoutParams) this.mDialogTextLayout.getLayoutParams();
                    layoutParams.height = -2;
                    this.mDialogTextLayout.setLayoutParams(layoutParams);
                    FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) this.mMainLayout.getLayoutParams();
                    layoutParams2.gravity = 17;
                    this.mMainLayout.setLayoutParams(layoutParams2);
                    return;
                }
                ConstraintLayout.LayoutParams layoutParams3 = (ConstraintLayout.LayoutParams) this.mDialogTextLayout.getLayoutParams();
                layoutParams3.height = (int) Util.scale(this.activity, 104.0f);
                this.mDialogTextLayout.setLayoutParams(layoutParams3);
                FrameLayout.LayoutParams layoutParams4 = (FrameLayout.LayoutParams) this.mMainLayout.getLayoutParams();
                layoutParams4.gravity = 49;
                this.mMainLayout.setLayoutParams(layoutParams4);
            }
        }
    }

    public void SendDialogResponse(int i, int i2, String str) {
        byte[] bytes;
        int i3;
        if (i2 == -1 && ((i3 = this.mDialogStyle) == 2 || i3 == 4 || i3 == 5)) {
            i2 = 0;
        }
        if (str == null) {
            str = "";
        }
        try {
            try {
                bytes = str.getBytes("windows-1251");
            } catch (Exception unused) {
                bytes = str.getBytes(StandardCharsets.UTF_8);
            }
            Hide();
            sendDialogResponse(i, this.mCurrentDialogId, i2, bytes);
        } catch (Throwable th) {
            Log.e("DialogManager", "sendDialogResponse error: " + th.getMessage(), th);
        }
    }

    public void loadDialog() {
        try {
            if (this.activity.getCurrentFocus() != null) {
                ((InputMethodManager) this.activity.getSystemService("input_method")).hideSoftInputFromWindow(this.activity.getCurrentFocus().getWindowToken(), 0);
                System.out.println("[loadDialog] closed input");
            }
            clearDialogData();
            loadDialogData();
            loadButtons();
            loadRecycler();
            loadSizes();
        } catch (Throwable th) {
            Log.e("DialogManager", "loadDialog error: " + th.getMessage(), th);
        }
    }

    public void clearDialogData() {
        this.mRowsList.clear();
        this.mDialogInput.setText("");
        this.mCurrentListitem = -1;
        this.mCurrentInputtext = "";
        int[] iArr = this.mTabSizes;
        iArr[0] = 0;
        iArr[1] = 0;
        iArr[2] = 0;
        iArr[3] = 0;
    }

    public void loadDialogData() {
        setDialogStyle(this.mDialogStyle);
        TextView textView = this.mDialogCaption;
        String str = this.mCaption;
        if (str == null) {
            str = "";
        }
        textView.setText(Util.getColoredString(str));
        int i = this.mDialogStyle;
        String str2 = this.mText;
        String string = str2 != null ? str2 : "";
        if (i == 0 || i == 1 || i == 3) {
            this.mDialogText.setText(Util.getColoredString(string));
            return;
        }
        if (i != 2 && i != 4 && i != 5) {
            StringBuilder sb = new StringBuilder(string);
            for (int i2 = 0; i2 < sb.length(); i2++) {
                if (sb.charAt(i2) == '\t' && i2 < sb.length() - 1) {
                    while (true) {
                        int i3 = i2 + 1;
                        if (sb.charAt(i3) != '\t') {
                            break;
                        } else {
                            sb.deleteCharAt(i3);
                        }
                    }
                }
            }
            string = sb.toString();
            this.mText = string;
        }
        this.mCurrentListitem = 0;
        String[] strArrSplit = string.split("\n");
        for (int i4 = 0; i4 < strArrSplit.length; i4++) {
            if (i4 == 0 && this.mDialogStyle == 5) {
                String[] strArrSplit2 = strArrSplit[i4].split("\t");
                int length = strArrSplit2.length;
                if (length > 4) {
                    length = 4;
                }
                for (int i5 = 0; i5 < 4; i5++) {
                    if (length > i5) {
                        this.mDialogTabField[i5].setVisibility(0);
                        this.mTabSizes[i5] = Util.getTextWidth(Util.getColoredString(strArrSplit2[i5]).toString(), this.mDialogTabField[i5].getPaint()) + ((int) Util.scale(this.activity, 32.0f));
                        this.mDialogTabField[i5].setText(Util.getColoredString(strArrSplit2[i5]));
                    } else {
                        this.mDialogTabField[i5].setVisibility(8);
                    }
                }
            } else {
                if ((i4 == 1 && this.mDialogStyle == 5) || i4 == 0) {
                    String stringWithoutColors = Util.getStringWithoutColors(strArrSplit[i4]);
                    int i6 = this.mDialogStyle;
                    if (i6 == 5 || i6 == 4) {
                        stringWithoutColors = stringWithoutColors.split("\n")[0];
                    }
                    this.mCurrentInputtext = stringWithoutColors;
                }
                this.mRowsList.add(strArrSplit[i4]);
            }
        }
    }

    public void loadSizes() {
        ConstraintLayout.LayoutParams layoutParams = (ConstraintLayout.LayoutParams) this.mDialogListLayout.getLayoutParams();
        layoutParams.width = -2;
        this.mDialogListLayout.setLayoutParams(layoutParams);
        ConstraintLayout.LayoutParams layoutParams2 = (ConstraintLayout.LayoutParams) this.mDialogList.getLayoutParams();
        layoutParams2.width = -2;
        this.mDialogList.setLayoutParams(layoutParams2);
        ConstraintLayout.LayoutParams layoutParams3 = (ConstraintLayout.LayoutParams) this.mDialogListRecycler.getLayoutParams();
        layoutParams3.width = -2;
        this.mDialogListRecycler.setLayoutParams(layoutParams3);
        this.mDialogBody.post(new Runnable() { // from class: com.bkuzn.game.ui.dialog.DialogManager.3
            @Override // java.lang.Runnable
            public void run() {
                if (DialogManager.this.mDialogBody.getWidth() > DialogManager.this.mDialogList.getWidth()) {
                    if (DialogManager.this.mDialogBody.getWidth() > DialogManager.this.mDialogListLayout.getWidth()) {
                        ConstraintLayout.LayoutParams layoutParams4 = (ConstraintLayout.LayoutParams) DialogManager.this.mDialogListLayout.getLayoutParams();
                        layoutParams4.width = 0;
                        DialogManager.this.mDialogListLayout.setLayoutParams(layoutParams4);
                    }
                    ConstraintLayout.LayoutParams layoutParams5 = (ConstraintLayout.LayoutParams) DialogManager.this.mDialogList.getLayoutParams();
                    layoutParams5.width = 0;
                    DialogManager.this.mDialogList.setLayoutParams(layoutParams5);
                    ConstraintLayout.LayoutParams layoutParams6 = (ConstraintLayout.LayoutParams) DialogManager.this.mDialogListRecycler.getLayoutParams();
                    layoutParams6.width = 0;
                    DialogManager.this.mDialogListRecycler.setLayoutParams(layoutParams6);
                    DialogManager.this.mListAdapter.setMatchParent(true);
                } else {
                    DialogManager.this.mListAdapter.setMatchParent(false);
                }
                if (DialogManager.this.mDialogStyle == 5) {
                    DialogManager dialogManager = DialogManager.this;
                    dialogManager.mTabSizes = dialogManager.mListAdapter.mergeTabSizes(DialogManager.this.mTabSizes);
                    for (int i = 0; i < 4; i++) {
                        ViewGroup.LayoutParams layoutParams7 = DialogManager.this.mDialogTabField[i].getLayoutParams();
                        layoutParams7.width = DialogManager.this.mTabSizes[i];
                        DialogManager.this.mDialogTabField[i].setLayoutParams(layoutParams7);
                    }
                }
            }
        });
    }

    public void loadButtons() {
        String str = this.mButtonPositive;
        if (str == null) {
            str = "";
        }
        String str2 = this.mButtonNegative;
        String str3 = str2 != null ? str2 : "";
        this.mDialogButtonPositive.setVisibility(0);
        this.mDialogButtonNegative.setVisibility(0);
        this.mDialogButtonPositiveText.setText(Util.getColoredString(str));
        this.mDialogButtonNegativeText.setText(Util.getColoredString(str3));
        this.mDialogButtonPositive.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.dialog.DialogManager.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                view.startAnimation(DialogManager.this.mAnimBtn);
                DialogManager dialogManager = DialogManager.this;
                String string = dialogManager.mCurrentInputtext;
                if ((dialogManager.mDialogStyle == 1 || dialogManager.mDialogStyle == 3) && dialogManager.mDialogInput != null && dialogManager.mDialogInput.getText() != null) {
                    string = dialogManager.mDialogInput.getText().toString();
                }
                dialogManager.SendDialogResponse(1, dialogManager.mCurrentListitem, string);
            }
        });
        if (str3.length() == 0) {
            this.mDialogButtonNegative.setVisibility(8);
        } else {
            this.mDialogButtonNegative.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.dialog.DialogManager.5
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    view.startAnimation(DialogManager.this.mAnimBtn);
                    DialogManager dialogManager = DialogManager.this;
                    String string = dialogManager.mCurrentInputtext;
                    if ((dialogManager.mDialogStyle == 1 || dialogManager.mDialogStyle == 3) && dialogManager.mDialogInput != null && dialogManager.mDialogInput.getText() != null) {
                        string = dialogManager.mDialogInput.getText().toString();
                    }
                    dialogManager.SendDialogResponse(0, dialogManager.mCurrentListitem, string);
                }
            });
        }
        EditText editText = this.mDialogInput;
        if (editText != null) {
            editText.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.bkuzn.game.ui.dialog.DialogManager.6
                @Override // android.widget.TextView.OnEditorActionListener
                public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                    if (i != 6 && i != 2 && (keyEvent == null || keyEvent.getKeyCode() != 66 || keyEvent.getAction() != 0)) {
                        return false;
                    }
                    String string = DialogManager.this.mDialogInput.getText() != null ? DialogManager.this.mDialogInput.getText().toString() : "";
                    DialogManager dialogManager = DialogManager.this;
                    dialogManager.SendDialogResponse(1, dialogManager.mCurrentListitem, string);
                    return true;
                }
            });
        }
    }

    public void setDialogStyle(int i) {
        if (i == 0) {
            this.mDialogTextLayout.setVisibility(0);
            this.mDialogInputLayout.setVisibility(8);
            this.mDialogListLayout.setVisibility(8);
            return;
        }
        if (i == 1) {
            this.mDialogTextLayout.setVisibility(0);
            this.mDialogInputLayout.setVisibility(0);
            this.mDialogInput.setInputType(524353);
            this.mDialogListLayout.setVisibility(8);
            return;
        }
        if (i == 2) {
            this.mDialogTextLayout.setVisibility(8);
            this.mDialogInputLayout.setVisibility(8);
            this.mDialogListLayout.setVisibility(0);
            this.mDialogTabListRow.setVisibility(8);
            return;
        }
        if (i == 3) {
            this.mDialogTextLayout.setVisibility(0);
            this.mDialogInputLayout.setVisibility(0);
            this.mDialogInput.setInputType(524417);
            this.mDialogListLayout.setVisibility(8);
            return;
        }
        if (i == 4) {
            this.mDialogTextLayout.setVisibility(8);
            this.mDialogInputLayout.setVisibility(8);
            this.mDialogListLayout.setVisibility(0);
            this.mDialogTabListRow.setVisibility(8);
            return;
        }
        if (i == 5) {
            this.mDialogTextLayout.setVisibility(8);
            this.mDialogInputLayout.setVisibility(8);
            this.mDialogListLayout.setVisibility(0);
            this.mDialogTabListRow.setVisibility(0);
        }
    }

    public void loadRecycler() {
        SimpleItemAnimator simpleItemAnimator = (SimpleItemAnimator) this.mDialogListRecycler.getItemAnimator();
        if (simpleItemAnimator != null) {
            simpleItemAnimator.setSupportsChangeAnimations(false);
            this.mDialogListRecycler.setItemAnimator(simpleItemAnimator);
        }
        this.mDialogListRecycler.setLayoutManager(new LinearLayoutManager(this.activity, 1, false));
        ArrayList<String> arrayList = this.mRowsList;
        Activity activity = this.activity;
        Animation animation = this.mAnimShow;
        Animation animation2 = this.mAnimHide;
        Animation animation3 = this.mAnimBtn;
        int i = this.mDialogStyle;
        DialogAdapter dialogAdapter = new DialogAdapter(arrayList, activity, animation, animation2, animation3, i == 4 || i == 5);
        this.mListAdapter = dialogAdapter;
        this.mDialogListRecycler.setAdapter(dialogAdapter);
        this.mListAdapter.setOnClickListener(new DialogAdapter.OnClickListener() { // from class: com.bkuzn.game.ui.dialog.DialogManager.7
            @Override // com.bkuzn.game.ui.dialog.DialogAdapter.OnClickListener
            public void onClick(int i2, String str) {
                if (i2 != -1) {
                    DialogManager.this.mCurrentListitem = i2;
                    DialogManager.this.mCurrentInputtext = str;
                }
            }
        });
        this.mListAdapter.setOnDoubleClickListener(new DialogAdapter.OnDoubleClickListener() { // from class: com.bkuzn.game.ui.dialog.DialogManager.8
            @Override // com.bkuzn.game.ui.dialog.DialogAdapter.OnDoubleClickListener
            public void onDoubleClick() {
                DialogManager dialogManager = DialogManager.this;
                dialogManager.SendDialogResponse(1, dialogManager.mCurrentListitem, DialogManager.this.mCurrentInputtext);
            }
        });
    }
}
