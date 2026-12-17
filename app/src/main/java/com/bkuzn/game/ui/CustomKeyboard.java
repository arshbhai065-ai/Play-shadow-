package com.bkuzn.game.ui;

import android.app.Activity;
import android.text.Editable;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.shadow.play.R;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class CustomKeyboard {
    private Button mButtonHistoryNext;
    private Button mButtonHistoryPrev;
    private Activity mContext;
    private EditText mInputEt;
    private ArrayList<String> mInputHistory;
    private View mInputLayout;
    private boolean mIsShowing = false;
    private String mSavedInput = null;
    private final int mMaxHistory = 20;
    private int mCurrentHistoryMessage = 0;
    private Runnable mAnimTask = null;

    public interface InputListener {
        void OnInputEnd(String str);
    }

    static int access$108(CustomKeyboard customKeyboard) {
        int i = customKeyboard.mCurrentHistoryMessage;
        customKeyboard.mCurrentHistoryMessage = i + 1;
        return i;
    }

    static int access$110(CustomKeyboard customKeyboard) {
        int i = customKeyboard.mCurrentHistoryMessage;
        customKeyboard.mCurrentHistoryMessage = i - 1;
        return i;
    }

    public boolean IsShowing() {
        return this.mIsShowing;
    }

    public CustomKeyboard(Activity activity) {
        this.mInputLayout = null;
        this.mInputEt = null;
        this.mButtonHistoryNext = null;
        this.mButtonHistoryPrev = null;
        this.mInputHistory = null;
        this.mContext = activity;
        ConstraintLayout constraintLayout = (ConstraintLayout) activity.getLayoutInflater().inflate(R.layout.layout_keyboard, (ViewGroup) null);
        this.mContext.addContentView(constraintLayout, new FrameLayout.LayoutParams(-1, -1));
        this.mInputLayout = constraintLayout.findViewById(R.id.main_input);
        EditText editText = (EditText) constraintLayout.findViewById(R.id.main_et_input);
        this.mInputEt = editText;
        if (editText != null) {
            editText.setImeOptions(301989894);
        }
        this.mButtonHistoryPrev = (Button) constraintLayout.findViewById(R.id.main_but_input_prev);
        this.mButtonHistoryNext = (Button) constraintLayout.findViewById(R.id.main_but_input_next);
        Button button = (Button) constraintLayout.findViewById(R.id.main_but_cmd_slash);
        Button button2 = (Button) constraintLayout.findViewById(R.id.main_but_cmd_me);
        Button button3 = (Button) constraintLayout.findViewById(R.id.main_but_cmd_do);
        Button button4 = (Button) constraintLayout.findViewById(R.id.main_but_cmd_try);
        Button button5 = (Button) constraintLayout.findViewById(R.id.main_but_cmd_b);
        Button button6 = (Button) constraintLayout.findViewById(R.id.main_but_cmd_a);
        Button button7 = (Button) constraintLayout.findViewById(R.id.main_but_cmd_ans);
        View.OnClickListener onClickListener = new View.OnClickListener() { // from class: com.bkuzn.game.ui.CustomKeyboard.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                String string = ((Button) view).getText().toString();
                if (!string.equals("/")) {
                    string = string + " ";
                }
                CustomKeyboard.this.mInputEt.getText().insert(CustomKeyboard.this.mInputEt.getSelectionStart(), string);
            }
        };
        if (button != null) {
            button.setOnClickListener(onClickListener);
        }
        if (button2 != null) {
            button2.setOnClickListener(onClickListener);
        }
        if (button3 != null) {
            button3.setOnClickListener(onClickListener);
        }
        if (button4 != null) {
            button4.setOnClickListener(onClickListener);
        }
        if (button5 != null) {
            button5.setOnClickListener(onClickListener);
        }
        if (button6 != null) {
            button6.setOnClickListener(onClickListener);
        }
        if (button7 != null) {
            button7.setOnClickListener(onClickListener);
        }
        this.mInputHistory = new ArrayList<>();
        this.mButtonHistoryPrev.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.CustomKeyboard.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                CustomKeyboard.access$110(CustomKeyboard.this);
                if (CustomKeyboard.this.mCurrentHistoryMessage < 0) {
                    CustomKeyboard.this.mCurrentHistoryMessage = 0;
                }
                if (CustomKeyboard.this.mCurrentHistoryMessage <= 0) {
                    CustomKeyboard.this.mInputEt.setText("");
                } else {
                    CustomKeyboard.this.mInputEt.setText((CharSequence) CustomKeyboard.this.mInputHistory.get(CustomKeyboard.this.mCurrentHistoryMessage - 1));
                    CustomKeyboard.this.mInputEt.setSelection(CustomKeyboard.this.mInputEt.getText().length());
                }
            }
        });
        this.mButtonHistoryNext.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.CustomKeyboard.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                CustomKeyboard.access$108(CustomKeyboard.this);
                if (CustomKeyboard.this.mCurrentHistoryMessage - 1 >= CustomKeyboard.this.mInputHistory.size()) {
                    CustomKeyboard.access$110(CustomKeyboard.this);
                }
                if (CustomKeyboard.this.mCurrentHistoryMessage > 0) {
                    CustomKeyboard.this.mInputEt.setText((CharSequence) CustomKeyboard.this.mInputHistory.get(CustomKeyboard.this.mCurrentHistoryMessage - 1));
                    CustomKeyboard.this.mInputEt.setSelection(CustomKeyboard.this.mInputEt.getText().length());
                }
            }
        });
        this.mInputEt.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.bkuzn.game.ui.CustomKeyboard.4
            @Override // android.widget.TextView.OnEditorActionListener
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                Editable text;
                if ((i == 6 || i == 5) && (text = CustomKeyboard.this.mInputEt.getText()) != null) {
                    String string = text.toString();
                    CustomKeyboard.this.mInputEt.setText("");
                    CustomKeyboard.this.OnInputEnd(string);
                }
                return false;
            }
        });
        HideInputLayout();
    }

    public void onHeightChanged(int i) {
        ViewGroup.MarginLayoutParams marginLayoutParams;
        View view = this.mInputLayout;
        if (view == null || (marginLayoutParams = (ViewGroup.MarginLayoutParams) view.getLayoutParams()) == null) {
            return;
        }
        marginLayoutParams.bottomMargin = i;
        this.mInputLayout.setLayoutParams(marginLayoutParams);
    }

    public void ShowInputLayout() {
        this.mIsShowing = true;
        this.mInputLayout.setVisibility(4);
        this.mInputEt.requestFocus();
        ((InputMethodManager) this.mContext.getSystemService("input_method")).showSoftInput(this.mInputEt, 1);
        Runnable runnable = this.mAnimTask;
        if (runnable != null) {
            this.mInputLayout.removeCallbacks(runnable);
            this.mAnimTask = null;
        }
        Runnable runnable2 = new Runnable() { // from class: com.bkuzn.game.ui.CustomKeyboard.5
            @Override // java.lang.Runnable
            public void run() {
                CustomKeyboard.this.mInputLayout.setVisibility(0);
                CustomKeyboard.this.mInputEt.requestFocus();
            }
        };
        this.mAnimTask = runnable2;
        this.mInputLayout.postDelayed(runnable2, 60L);
        this.mCurrentHistoryMessage = 0;
        String str = this.mSavedInput;
        if (str != null) {
            this.mInputEt.setText(str);
            EditText editText = this.mInputEt;
            editText.setSelection(editText.getText().length());
        }
    }

    public void HideInputLayout() {
        this.mCurrentHistoryMessage = 0;
        if (this.mInputEt.getEditableText() != null) {
            this.mSavedInput = this.mInputEt.getEditableText().toString();
        }
        Runnable runnable = this.mAnimTask;
        if (runnable != null) {
            this.mInputLayout.removeCallbacks(runnable);
            this.mAnimTask = null;
        }
        if (this.mContext.getCurrentFocus() != null) {
            ((InputMethodManager) this.mContext.getSystemService("input_method")).hideSoftInputFromWindow(this.mContext.getCurrentFocus().getWindowToken(), 0);
        }
        this.mInputLayout.setVisibility(8);
        this.mIsShowing = false;
    }

    public void OnInputEnd(String str) {
        if (this.mInputHistory.size() >= 20) {
            ArrayList<String> arrayList = this.mInputHistory;
            arrayList.remove(arrayList.size() - 1);
        }
        this.mInputHistory.add(0, str);
        ((InputListener) this.mContext).OnInputEnd(str);
    }
}
