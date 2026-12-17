package com.bkuzn.game.ui;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.core.content.res.ResourcesCompat;
import androidx.exifinterface.media.ExifInterface;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.shadow.play.R;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.ini4j.Config;
import org.ini4j.Registry;
import org.slf4j.Marker;

/* JADX INFO: loaded from: classes.dex */
public class ChatView {
    private static final int MAX_HISTORY = 20;
    private static final int MAX_MESSAGES = 50;
    private static final String TAG = "ChatView";
    private Activity mActivity;
    private ChatAdapter mAdapter;
    private LinearLayout mChannelDrawer;
    private TextView mChannelSelectorBtn;
    private View mGrandCard;
    private PopupWindow mHistoryPopup;
    private ImageView mHistoryPrev;
    private Runnable mIdleDimRunnable;
    private EditText mInput;
    private View mInputCapsule;
    private LinearLayout mKeyboardPanel;
    private LinearLayoutManager mLayoutManager;
    private InputListener mListener;
    private RecyclerView mRecyclerView;
    private View mRootView;
    private LinearLayout mRow1;
    private LinearLayout mRow2;
    private LinearLayout mRow3;
    private LinearLayout mRowBottom;
    private LinearLayout mRowNumbers;
    private TextView mSendBtn;
    private static final String[] NUMBERS = {"1", ExifInterface.GPS_MEASUREMENT_2D, ExifInterface.GPS_MEASUREMENT_3D, "4", "5", "6", "7", "8", "9", "0"};
    private static final String[] EN_ROW1 = {"q", "w", "e", "r", "t", "y", "u", "i", "o", "p"};
    private static final String[] EN_ROW2 = {"a", "s", "d", "f", "g", "h", "j", "k", "l"};
    private static final String[] EN_ROW3 = {"z", "x", "c", "v", "b", "n", "m"};
    private static final String[] RU_ROW1 = {"й", "ц", "у", "к", "е", "н", "г", "ш", "щ", "з", "х"};
    private static final String[] RU_ROW2 = {"ф", "ы", "в", "а", "п", "р", "о", "л", "д", "ж", "э"};
    private static final String[] RU_ROW3 = {"я", "ч", "с", "м", "и", "т", "ь", "б", "ю"};
    private static final String[] SYM_ROW1 = {"!", Registry.Key.DEFAULT_NAME, "#", "$", "%", "^", "&", Marker.ANY_MARKER, "(", ")"};
    private static final String[] SYM_ROW2 = {"-", Marker.ANY_NON_NULL_MARKER, "=", "_", ":", ";", "'", "\"", "~"};
    private static final String[] SYM_ROW3 = {".", ",", Config.DEFAULT_GLOBAL_SECTION_NAME, "/", "<", ">", "[", "]"};
    private static final Pattern COLOR_PATTERN = Pattern.compile("\\{([0-9A-Fa-f]{6})\\}");
    private List<ChatMessage> mMessages = new ArrayList();
    private ArrayList<String> mHistory = new ArrayList<>();
    private int mHistoryIndex = 0;
    private boolean mIsVisible = true;
    private boolean mInputActive = false;
    private final Handler mIdleHandler = new Handler(Looper.getMainLooper());
    private boolean mShiftActive = false;
    private boolean mCapsLock = false;
    private int mKeyboardMode = 0;
    private int mLangMode = 0;
    private String mCurrentChannelPrefix = "";
    private final android.graphics.Rect mKbRect = new android.graphics.Rect();
    private boolean mKbShown = false;

    public interface InputListener {
        void onChatInput(String str);
    }

    public ChatView(Activity activity, InputListener inputListener) {
        this.mActivity = activity;
        this.mListener = inputListener;
        FrameLayout frameLayout = (FrameLayout) LayoutInflater.from(activity).inflate(R.layout.layout_chat, (ViewGroup) null);
        activity.addContentView(frameLayout, new FrameLayout.LayoutParams(-1, -1));
        frameLayout.setClickable(false);
        frameLayout.setFocusable(false);
        if (frameLayout instanceof TouchPassFrameLayout) {
            ((TouchPassFrameLayout) frameLayout).setOnOutsideTouchListener(new TouchPassFrameLayout.OnOutsideTouchListener() { // from class: com.bkuzn.game.ui.ChatView.1
                @Override // com.bkuzn.game.ui.TouchPassFrameLayout.OnOutsideTouchListener
                public final void onOutsideTouch() {
                    ChatView.this.m161lambda$new$0$combkuzngameuiChatView();
                }
            });
        }
        this.mRootView = frameLayout;
        this.mGrandCard = frameLayout.findViewById(R.id.grand_chat_card);
        this.mChannelDrawer = (LinearLayout) frameLayout.findViewById(R.id.chat_channel_drawer);
        this.mChannelSelectorBtn = (TextView) frameLayout.findViewById(R.id.chat_btn_channel_selector);
        View viewFindViewById = frameLayout.findViewById(R.id.chat_input_capsule);
        this.mInputCapsule = viewFindViewById;
        if (viewFindViewById != null) {
            viewFindViewById.setVisibility(8);
        }
        this.mIdleDimRunnable = new Runnable() { // from class: com.bkuzn.game.ui.ChatView.2
            @Override // java.lang.Runnable
            public void run() {
                if (ChatView.this.mInputActive || ChatView.this.mGrandCard == null || !ChatView.this.mIsVisible) {
                    return;
                }
                ChatView.this.mGrandCard.animate().alpha(0.35f).setDuration(400L).start();
            }
        };
        this.mRecyclerView = (RecyclerView) frameLayout.findViewById(R.id.chat_recycler);
        this.mKeyboardPanel = (LinearLayout) frameLayout.findViewById(R.id.chat_keyboard_panel);
        this.mInput = (EditText) frameLayout.findViewById(R.id.chat_input);
        this.mSendBtn = (TextView) frameLayout.findViewById(R.id.chat_send_btn);
        this.mHistoryPrev = (ImageView) frameLayout.findViewById(R.id.chat_history_prev);
        this.mRowNumbers = (LinearLayout) frameLayout.findViewById(R.id.keyboard_row_numbers);
        this.mRow1 = (LinearLayout) frameLayout.findViewById(R.id.keyboard_row_1);
        this.mRow2 = (LinearLayout) frameLayout.findViewById(R.id.keyboard_row_2);
        this.mRow3 = (LinearLayout) frameLayout.findViewById(R.id.keyboard_row_3);
        this.mRowBottom = (LinearLayout) frameLayout.findViewById(R.id.keyboard_row_bottom);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(activity);
        this.mLayoutManager = linearLayoutManager;
        linearLayoutManager.setStackFromEnd(true);
        this.mRecyclerView.setLayoutManager(this.mLayoutManager);
        ChatAdapter chatAdapter = new ChatAdapter();
        this.mAdapter = chatAdapter;
        this.mRecyclerView.setAdapter(chatAdapter);
        this.mRecyclerView.setOnTouchListener(new View.OnTouchListener() { // from class: com.bkuzn.game.ui.ChatView.3
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return ChatView.this.m162lambda$new$1$combkuzngameuiChatView(view, motionEvent);
            }
        });
        this.mInput.setShowSoftInputOnFocus(true);
        this.mInput.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.bkuzn.game.ui.ChatView.4
            @Override // android.widget.TextView.OnEditorActionListener
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i != 4 && i != 6 && (keyEvent == null || keyEvent.getKeyCode() != 66 || keyEvent.getAction() != 0)) {
                    return false;
                }
                ChatView.this.sendMessage();
                return true;
            }
        });
        this.mInput.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.bkuzn.game.ui.ChatView.5
            @Override // android.view.View.OnFocusChangeListener
            public final void onFocusChange(View view, boolean z) {
                ChatView.this.m164lambda$new$2$combkuzngameuiChatView(view, z);
            }
        });
        this.mInput.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.ChatView.6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ChatView.this.m165lambda$new$3$combkuzngameuiChatView(view);
            }
        });
        this.mSendBtn.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.ChatView.7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ChatView.this.m166lambda$new$4$combkuzngameuiChatView(view);
            }
        });
        this.mHistoryPrev.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.ChatView.8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ChatView.this.m167lambda$new$5$combkuzngameuiChatView(view);
            }
        });
        this.mHistoryPrev.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.bkuzn.game.ui.ChatView.9
            @Override // android.view.View.OnLongClickListener
            public final boolean onLongClick(View view) {
                return ChatView.this.m168lambda$new$6$combkuzngameuiChatView(view);
            }
        });
        TextView textView = (TextView) frameLayout.findViewById(R.id.chat_cmd_slash);
        if (textView != null) {
            textView.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.ChatView.10
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    ChatView.this.m169lambda$new$7$combkuzngameuiChatView(view);
                }
            });
        }
        TextView textView2 = (TextView) frameLayout.findViewById(R.id.chat_scroll_up);
        TextView textView3 = (TextView) frameLayout.findViewById(R.id.chat_scroll_down);
        if (textView2 != null) {
            textView2.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.ChatView.11
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    ChatView.this.m170lambda$new$8$combkuzngameuiChatView(view);
                }
            });
        }
        if (textView3 != null) {
            textView3.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.ChatView.12
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    ChatView.this.m171lambda$new$9$combkuzngameuiChatView(view);
                }
            });
        }
        TextView textView4 = (TextView) frameLayout.findViewById(R.id.chat_toggle_btn);
        if (textView4 != null) {
            textView4.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.ChatView.13
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    ChatView.this.m163lambda$new$10$combkuzngameuiChatView(view);
                }
            });
        }
        setupQuickChannelTabs(frameLayout);
        buildChannelStrip();
        buildKeyboard();
        this.mKeyboardPanel.setVisibility(8);
    }

    void m161lambda$new$0$combkuzngameuiChatView() {
        if (this.mInputActive) {
            hideInput();
        }
    }

    boolean m162lambda$new$1$combkuzngameuiChatView(View view, MotionEvent motionEvent) {
        if (motionEvent.getAction() != 1) {
            return false;
        }
        if (this.mInputActive) {
            hideInput();
        } else {
            showInput();
        }
        return true;
    }

    void m164lambda$new$2$combkuzngameuiChatView(View view, boolean z) {
        InputMethodManager inputMethodManager;
        if (!z || (inputMethodManager = (InputMethodManager) this.mActivity.getSystemService("input_method")) == null) {
            return;
        }
        inputMethodManager.showSoftInput(this.mInput, 1);
    }

    void m165lambda$new$3$combkuzngameuiChatView(View view) {
        openKeyboard();
    }

    // second tap: make the field focusable and raise the system keyboard
    public void openKeyboard() {
        if (this.mInput == null) {
            return;
        }
        if (!this.mInputActive) {
            showInput();
        }
        this.mInput.setFocusable(true);
        this.mInput.setFocusableInTouchMode(true);
        this.mInput.requestFocus();
        InputMethodManager inputMethodManager = (InputMethodManager) this.mActivity.getSystemService("input_method");
        if (inputMethodManager != null) {
            inputMethodManager.showSoftInput(this.mInput, 1);
        }
    }

    void m166lambda$new$4$combkuzngameuiChatView(View view) {
        sendMessage();
    }

    void m167lambda$new$5$combkuzngameuiChatView(View view) {
        navigateHistory(-1);
    }

    boolean m168lambda$new$6$combkuzngameuiChatView(View view) {
        showHistoryPopup();
        return true;
    }

    void m169lambda$new$7$combkuzngameuiChatView(View view) {
        if (!this.mInputActive) {
            showInput();
        }
        int selectionStart = this.mInput.getSelectionStart();
        if (selectionStart < 0) {
            selectionStart = this.mInput.getText().length();
        }
        this.mInput.getText().insert(selectionStart, "/");
        openKeyboard();
    }

    void m170lambda$new$8$combkuzngameuiChatView(View view) {
        this.mRecyclerView.smoothScrollBy(0, -150);
    }

    void m171lambda$new$9$combkuzngameuiChatView(View view) {
        scrollToBottom();
    }

    void m163lambda$new$10$combkuzngameuiChatView(View view) {
        if (this.mRecyclerView.getVisibility() == 0) {
            this.mRecyclerView.setVisibility(8);
        } else {
            this.mRecyclerView.setVisibility(0);
            scrollToBottom();
        }
    }

    public void addMessage(final String str, final int i) {
        this.mActivity.runOnUiThread(new Runnable() { // from class: com.bkuzn.game.ui.ChatView.14
            @Override // java.lang.Runnable
            public final void run() {
                ChatView.this.m156lambda$addMessage$11$combkuzngameuiChatView(str, i);
            }
        });
    }

    void m156lambda$addMessage$11$combkuzngameuiChatView(String str, int i) {
        this.mMessages.add(new ChatMessage(str, i, null, 0));
        trimMessages();
        this.mAdapter.notifyItemInserted(this.mMessages.size() - 1);
        scrollToBottom();
        resetIdleTimer();
    }

    public void addChatMessage(final String str, final int i, final String str2) {
        this.mActivity.runOnUiThread(new Runnable() { // from class: com.bkuzn.game.ui.ChatView.15
            @Override // java.lang.Runnable
            public final void run() {
                ChatView.this.m154lambda$addChatMessage$12$combkuzngameuiChatView(str2, str, i);
            }
        });
    }

    void m154lambda$addChatMessage$12$combkuzngameuiChatView(String str, String str2, int i) {
        this.mMessages.add(new ChatMessage(str, -1, str2, i));
        trimMessages();
        this.mAdapter.notifyItemInserted(this.mMessages.size() - 1);
        scrollToBottom();
        resetIdleTimer();
    }

    // When the system keyboard opens it covers the lower screen, including
    // the channel drawer. Lift the whole chat card (input + channel types)
    // above the keyboard so the chat type can be changed WHILE typing.
    private void installKeyboardWatcher() {
        final android.view.View decor = this.mActivity.getWindow().getDecorView();
        decor.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                if (ChatView.this.mGrandCard == null) {
                    return;
                }
                decor.getWindowVisibleDisplayFrame(ChatView.this.mKbRect);
                int screenH = decor.getRootView().getHeight();
                boolean shown = (screenH - ChatView.this.mKbRect.bottom) > (screenH * 0.15);
                if (!shown) {
                    if (ChatView.this.mKbShown) {
                        ChatView.this.mKbShown = false;
                        ChatView.this.mGrandCard.animate().translationY(0.0f).setDuration(180L).start();
                    }
                    return;
                }
                ChatView.this.mKbShown = true;
                if (!ChatView.this.mInputActive) {
                    return;
                }
                final android.view.View card = ChatView.this.mGrandCard;
                card.post(new Runnable() {
                    @Override
                    public void run() {
                        int[] loc = new int[2];
                        card.getLocationOnScreen(loc);
                        int cardBottom = loc[1] + card.getHeight() - (int) card.getTranslationY();
                        int overlap = cardBottom - ChatView.this.mKbRect.bottom + 12;
                        float target = overlap > 0 ? -overlap : 0.0f;
                        if (Math.abs(card.getTranslationY() - target) > 2.0f) {
                            card.animate().translationY(target).setDuration(180L).start();
                        }
                    }
                });
            }
        });
    }

    public void showChat() {
        this.mActivity.runOnUiThread(new Runnable() { // from class: com.bkuzn.game.ui.ChatView.16
            @Override // java.lang.Runnable
            public void run() {
                ChatView.this.mIsVisible = true;
                if (ChatView.this.mRootView != null) {
                    ChatView.this.mRootView.setVisibility(0);
                }
                if (ChatView.this.mGrandCard != null) {
                    ChatView.this.mGrandCard.setVisibility(0);
                    ChatView.this.mGrandCard.animate().alpha(1.0f).setDuration(180L).start();
                }
                ChatView.this.resetIdleTimer();
            }
        });
    }

    public void hideChat() {
        this.mActivity.runOnUiThread(new Runnable() { // from class: com.bkuzn.game.ui.ChatView.17
            @Override // java.lang.Runnable
            public void run() {
                ChatView.this.mIsVisible = false;
                if (ChatView.this.mGrandCard != null) {
                    ChatView.this.mGrandCard.animate().alpha(0.0f).setDuration(180L).withEndAction(new Runnable() { // from class: com.bkuzn.game.ui.ChatView.17.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (ChatView.this.mGrandCard != null) {
                                ChatView.this.mGrandCard.setVisibility(8);
                            }
                        }
                    }).start();
                }
                ChatView.this.hideInput();
            }
        });
    }

    public void toggleChat() {
        this.mActivity.runOnUiThread(new Runnable() { // from class: com.bkuzn.game.ui.ChatView.18
            @Override // java.lang.Runnable
            public void run() {
                if (ChatView.this.mGrandCard != null && ChatView.this.mGrandCard.getVisibility() == 0 && ChatView.this.mGrandCard.getAlpha() > 0.1f) {
                    ChatView.this.hideChat();
                } else {
                    ChatView.this.showChat();
                    ChatView.this.showInput();
                }
            }
        });
    }

    public void showInput() {
        this.mActivity.runOnUiThread(new Runnable() { // from class: com.bkuzn.game.ui.ChatView.19
            @Override // java.lang.Runnable
            public void run() {
                ChatView.this.mInputActive = true;
                if (ChatView.this.mGrandCard != null) {
                    ChatView.this.mGrandCard.setVisibility(0);
                    ChatView.this.mGrandCard.setAlpha(1.0f);
                }
                if (ChatView.this.mInputCapsule != null) {
                    ChatView.this.mInputCapsule.setVisibility(0);
                }
                ChatView.this.setStripVisible(true);
                // Grand Mobile style: the FIRST tap only shows the chat bar. The keyboard opens when
                // the input field itself is tapped (second tap).
                if (ChatView.this.mInput != null) {
                    ChatView.this.mInput.clearFocus();
                    ChatView.this.mInput.setFocusableInTouchMode(false);
                    ChatView.this.mInput.setFocusable(false);
                }
            }
        });
    }

    public void hideInput() {
        this.mActivity.runOnUiThread(new Runnable() { // from class: com.bkuzn.game.ui.ChatView.20
            @Override // java.lang.Runnable
            public void run() {
                ChatView.this.mInputActive = false;
                ChatView.this.mKbShown = false;
                if (ChatView.this.mGrandCard != null) {
                    ChatView.this.mGrandCard.setTranslationY(0.0f);
                }
                if (ChatView.this.mChannelDrawer != null) {
                    ChatView.this.mChannelDrawer.setVisibility(8);
                }
                if (ChatView.this.mInputCapsule != null) {
                    ChatView.this.mInputCapsule.setVisibility(8);
                }
                ChatView.this.setStripVisible(false);
                if (ChatView.this.mInput != null) {
                    ChatView.this.mInput.clearFocus();
                    ChatView.this.mInput.setFocusableInTouchMode(false);
                    ChatView.this.mInput.setFocusable(false);
                    InputMethodManager inputMethodManager = (InputMethodManager) ChatView.this.mActivity.getSystemService("input_method");
                    if (inputMethodManager != null) {
                        inputMethodManager.hideSoftInputFromWindow(ChatView.this.mInput.getWindowToken(), 0);
                    }
                }
                ChatView.this.resetIdleTimer();
            }
        });
    }

    public void resetIdleTimer() {
        Runnable runnable;
        Handler handler = this.mIdleHandler;
        if (handler == null || (runnable = this.mIdleDimRunnable) == null) {
            return;
        }
        handler.removeCallbacks(runnable);
        View view = this.mGrandCard;
        if (view != null && this.mIsVisible) {
            view.animate().alpha(1.0f).setDuration(150L).start();
        }
        this.mIdleHandler.postDelayed(this.mIdleDimRunnable, 12000L);
    }

    public boolean isInputActive() {
        return this.mInputActive;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendMessage() {
        String str;
        String strTrim = this.mInput.getText().toString().trim();
        if (strTrim.isEmpty()) {
            this.mInput.setText("");
            hideInput();
            return;
        }
        this.mHistory.add(strTrim);
        if (this.mHistory.size() > 20) {
            this.mHistory.remove(0);
        }
        this.mHistoryIndex = this.mHistory.size();
        this.mInput.setText("");
        hideInput();
        if (!strTrim.startsWith("/") && (str = this.mCurrentChannelPrefix) != null && !str.isEmpty()) {
            strTrim = this.mCurrentChannelPrefix + strTrim;
        }
        InputListener inputListener = this.mListener;
        if (inputListener != null) {
            inputListener.onChatInput(strTrim);
        }
    }

    private void navigateHistory(int i) {
        if (this.mHistory.isEmpty()) {
            return;
        }
        int i2 = this.mHistoryIndex + i;
        this.mHistoryIndex = i2;
        if (i2 < 0) {
            this.mHistoryIndex = 0;
        }
        if (this.mHistoryIndex >= this.mHistory.size()) {
            this.mHistoryIndex = this.mHistory.size();
            this.mInput.setText("");
        } else {
            this.mInput.setText(this.mHistory.get(this.mHistoryIndex));
            EditText editText = this.mInput;
            editText.setSelection(editText.getText().length());
        }
    }

    private void showHistoryPopup() {
        if (this.mHistory.isEmpty()) {
            return;
        }
        PopupWindow popupWindow = this.mHistoryPopup;
        if (popupWindow != null && popupWindow.isShowing()) {
            this.mHistoryPopup.dismiss();
            this.mHistoryPopup = null;
            return;
        }
        LinearLayout linearLayout = new LinearLayout(this.mActivity);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundResource(R.drawable.keyboard_bg_glass);
        int i = 16;
        linearLayout.setPadding(20, 16, 20, 16);
        TextView textView = new TextView(this.mActivity);
        textView.setText("📋 Tarix");
        textView.setTextColor(Color.parseColor("#AAFFFFFF"));
        textView.setTextSize(11.0f);
        Typeface font = ResourcesCompat.getFont(this.mActivity, R.font.montserrat_bold);
        if (font != null) {
            textView.setTypeface(font);
        }
        textView.setPadding(4, 0, 0, 8);
        linearLayout.addView(textView);
        ScrollView scrollView = new ScrollView(this.mActivity);
        LinearLayout linearLayout2 = new LinearLayout(this.mActivity);
        linearLayout2.setOrientation(1);
        int iMin = Math.min(this.mHistory.size(), 10);
        int size = this.mHistory.size() - 1;
        while (size >= this.mHistory.size() - iMin) {
            final String str = this.mHistory.get(size);
            int size2 = this.mHistory.size() - size;
            LinearLayout linearLayout3 = new LinearLayout(this.mActivity);
            linearLayout3.setOrientation(0);
            linearLayout3.setGravity(i);
            linearLayout3.setPadding(12, 10, 12, 10);
            linearLayout3.setBackgroundResource(R.drawable.key_selector);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
            layoutParams.setMargins(0, 3, 0, 3);
            linearLayout3.setLayoutParams(layoutParams);
            TextView textView2 = new TextView(this.mActivity);
            textView2.setText(String.valueOf(size2));
            textView2.setTextColor(Color.parseColor("#0A84FF"));
            textView2.setTextSize(10.0f);
            textView2.setPadding(0, 0, 12, 0);
            Typeface font2 = ResourcesCompat.getFont(this.mActivity, R.font.montserrat_bold);
            if (font2 != null) {
                textView2.setTypeface(font2);
            }
            linearLayout3.addView(textView2);
            TextView textView3 = new TextView(this.mActivity);
            textView3.setText(str);
            textView3.setTextColor(-1);
            textView3.setTextSize(12.0f);
            textView3.setSingleLine(true);
            textView3.setMaxWidth(500);
            Typeface font3 = ResourcesCompat.getFont(this.mActivity, R.font.montserrat_regular);
            if (font3 != null) {
                textView3.setTypeface(font3);
            }
            linearLayout3.addView(textView3);
            linearLayout2.addView(linearLayout3);
            linearLayout3.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.ChatView.21
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    ChatView.this.m177lambda$showHistoryPopup$18$combkuzngameuiChatView(str, view);
                }
            });
            size--;
            i = 16;
        }
        scrollView.addView(linearLayout2);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(-1, 300));
        linearLayout.addView(scrollView);
        PopupWindow popupWindow2 = new PopupWindow((View) linearLayout, 600, -2, true);
        this.mHistoryPopup = popupWindow2;
        popupWindow2.setElevation(12.0f);
        this.mHistoryPopup.setAnimationStyle(android.R.style.Animation_Dialog);
        this.mHistoryPopup.showAsDropDown(this.mHistoryPrev, -500, -400);
    }

    void m177lambda$showHistoryPopup$18$combkuzngameuiChatView(String str, View view) {
        this.mInput.setText(str);
        this.mInput.setSelection(str.length());
        PopupWindow popupWindow = this.mHistoryPopup;
        if (popupWindow != null) {
            popupWindow.dismiss();
        }
    }

    private void trimMessages() {
        while (this.mMessages.size() > 50) {
            this.mMessages.remove(0);
            this.mAdapter.notifyItemRemoved(0);
        }
    }

    private void scrollToBottom() {
        if (this.mMessages.size() > 0) {
            this.mRecyclerView.scrollToPosition(this.mMessages.size() - 1);
        }
    }

    private void buildKeyboard() {
        View view = this.mRootView;
        View viewFindViewById = view != null ? view.findViewById(R.id.keyboard_container) : null;
        if (viewFindViewById != null) {
            viewFindViewById.setVisibility(8);
        }
    }

    private void refreshKeyboardLayout() {
        String[] strArr;
        String[] strArr2;
        String[] strArr3;
        this.mRowNumbers.removeAllViews();
        this.mRow1.removeAllViews();
        this.mRow2.removeAllViews();
        this.mRow3.removeAllViews();
        this.mRowBottom.removeAllViews();
        if (this.mKeyboardMode == 1) {
            strArr = SYM_ROW1;
            strArr2 = SYM_ROW2;
            strArr3 = SYM_ROW3;
        } else if (this.mLangMode == 1) {
            strArr = RU_ROW1;
            strArr2 = RU_ROW2;
            strArr3 = RU_ROW3;
        } else {
            strArr = EN_ROW1;
            strArr2 = EN_ROW2;
            strArr3 = EN_ROW3;
        }
        addKeysToRow(this.mRowNumbers, NUMBERS, 1.0f);
        addKeysToRow(this.mRow1, strArr, 1.0f);
        addKeysToRow(this.mRow2, strArr2, 1.0f);
        addSpecialKey(this.mRow3, "⇧", 1.4f, new View.OnClickListener() { // from class: com.bkuzn.game.ui.ChatView.22
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ChatView.this.m172lambda$refreshKeyboardLayout$19$combkuzngameuiChatView(view);
            }
        });
        addKeysToRow(this.mRow3, strArr3, 1.0f);
        addBackspaceKey(this.mRow3);
        if (this.mKeyboardMode == 1) {
            addSpecialKey(this.mRowBottom, "ABC", 1.2f, new View.OnClickListener() { // from class: com.bkuzn.game.ui.ChatView.23
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    ChatView.this.m173lambda$refreshKeyboardLayout$20$combkuzngameuiChatView(view);
                }
            });
        } else {
            addSpecialKey(this.mRowBottom, "?123", 1.2f, new View.OnClickListener() { // from class: com.bkuzn.game.ui.ChatView.24
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    ChatView.this.m174lambda$refreshKeyboardLayout$21$combkuzngameuiChatView(view);
                }
            });
        }
        if (this.mKeyboardMode == 0) {
            addSpecialKey(this.mRowBottom, this.mLangMode == 0 ? "RU" : "EN", 1.0f, new View.OnClickListener() { // from class: com.bkuzn.game.ui.ChatView.25
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    ChatView.this.m175lambda$refreshKeyboardLayout$22$combkuzngameuiChatView(view);
                }
            });
        }
        addCharKey(this.mRowBottom, ",", 0.7f);
        addSpaceKey(this.mRowBottom);
        addCharKey(this.mRowBottom, ".", 0.7f);
        addEnterKey(this.mRowBottom);
    }

    void m172lambda$refreshKeyboardLayout$19$combkuzngameuiChatView(View view) {
        toggleShift();
    }

    void m173lambda$refreshKeyboardLayout$20$combkuzngameuiChatView(View view) {
        this.mKeyboardMode = 0;
        refreshKeyboardLayout();
    }

    void m174lambda$refreshKeyboardLayout$21$combkuzngameuiChatView(View view) {
        this.mKeyboardMode = 1;
        refreshKeyboardLayout();
    }

    void m175lambda$refreshKeyboardLayout$22$combkuzngameuiChatView(View view) {
        this.mLangMode = this.mLangMode == 0 ? 1 : 0;
        refreshKeyboardLayout();
    }

    private void addKeysToRow(LinearLayout linearLayout, String[] strArr, float f) {
        for (String str : strArr) {
            addCharKey(linearLayout, str, f);
        }
    }

    private void addCharKey(LinearLayout linearLayout, String str, float f) {
        TextView textView = new TextView(this.mActivity);
        final String keyText = ((this.mShiftActive || this.mCapsLock) && this.mKeyboardMode != 1) ? str.toUpperCase() : str;
        textView.setText(keyText);
        textView.setTextColor(-1);
        textView.setTextSize(2, 13.0f);
        textView.setGravity(17);
        textView.setBackgroundResource(R.drawable.key_selector);
        Typeface font = ResourcesCompat.getFont(this.mActivity, R.font.montserrat_medium);
        if (font != null) {
            textView.setTypeface(font);
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -1, f);
        layoutParams.setMargins(2, 1, 2, 1);
        textView.setLayoutParams(layoutParams);
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.ChatView.26
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ChatView.this.m153lambda$addCharKey$23$combkuzngameuiChatView(keyText, view);
            }
        });
        linearLayout.addView(textView);
    }

    void m153lambda$addCharKey$23$combkuzngameuiChatView(String str, View view) {
        onKeyPress(str);
    }

    private void addSpecialKey(LinearLayout linearLayout, String str, float f, View.OnClickListener onClickListener) {
        TextView textView = new TextView(this.mActivity);
        textView.setText(str);
        textView.setTextColor(-1);
        textView.setTextSize(2, 12.0f);
        textView.setGravity(17);
        textView.setBackgroundResource(R.drawable.key_special_selector);
        Typeface font = ResourcesCompat.getFont(this.mActivity, R.font.montserrat_medium);
        if (font != null) {
            textView.setTypeface(font);
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -1, f);
        layoutParams.setMargins(2, 1, 2, 1);
        textView.setLayoutParams(layoutParams);
        textView.setOnClickListener(onClickListener);
        linearLayout.addView(textView);
    }

    private void addSpaceKey(LinearLayout linearLayout) {
        TextView textView = new TextView(this.mActivity);
        textView.setText("space");
        textView.setTextColor(Color.parseColor("#66FFFFFF"));
        textView.setTextSize(2, 10.0f);
        textView.setGravity(17);
        textView.setBackgroundResource(R.drawable.key_selector);
        Typeface font = ResourcesCompat.getFont(this.mActivity, R.font.montserrat_regular);
        if (font != null) {
            textView.setTypeface(font);
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -1, 4.5f);
        layoutParams.setMargins(2, 1, 2, 1);
        textView.setLayoutParams(layoutParams);
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.ChatView.27
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ChatView.this.m157lambda$addSpaceKey$24$combkuzngameuiChatView(view);
            }
        });
        linearLayout.addView(textView);
    }

    void m157lambda$addSpaceKey$24$combkuzngameuiChatView(View view) {
        onKeyPress(" ");
    }

    private void addBackspaceKey(LinearLayout linearLayout) {
        TextView textView = new TextView(this.mActivity);
        textView.setText("⌫");
        textView.setTextColor(-1);
        textView.setTextSize(2, 13.0f);
        textView.setGravity(17);
        textView.setBackgroundResource(R.drawable.key_special_selector);
        Typeface font = ResourcesCompat.getFont(this.mActivity, R.font.montserrat_medium);
        if (font != null) {
            textView.setTypeface(font);
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -1, 1.4f);
        layoutParams.setMargins(2, 1, 2, 1);
        textView.setLayoutParams(layoutParams);
        final Handler handler = new Handler();
        final Runnable runnable = new Runnable() { // from class: com.bkuzn.game.ui.ChatView.28
            @Override // java.lang.Runnable
            public void run() {
                ChatView.this.onBackspace();
                handler.postDelayed(this, 50L);
            }
        };
        textView.setOnTouchListener(new View.OnTouchListener() { // from class: com.bkuzn.game.ui.ChatView.29
            @Override // android.view.View.OnTouchListener
            public final boolean onTouch(View view, MotionEvent motionEvent) {
                return ChatView.this.m152lambda$addBackspaceKey$25$combkuzngameuiChatView(handler, runnable, view, motionEvent);
            }
        });
        linearLayout.addView(textView);
    }

    boolean m152lambda$addBackspaceKey$25$combkuzngameuiChatView(Handler handler, Runnable runnable, View view, MotionEvent motionEvent) {
        int action = motionEvent.getAction();
        if (action == 0) {
            onBackspace();
            handler.postDelayed(runnable, 300L);
            view.setPressed(true);
            return true;
        }
        if (action != 1 && action != 3) {
            return false;
        }
        handler.removeCallbacks(runnable);
        view.setPressed(false);
        return true;
    }

    private void addEnterKey(LinearLayout linearLayout) {
        TextView textView = new TextView(this.mActivity);
        textView.setText("➤");
        textView.setTextColor(-1);
        textView.setTextSize(2, 15.0f);
        textView.setGravity(17);
        textView.setBackgroundResource(R.drawable.send_btn_bg);
        Typeface font = ResourcesCompat.getFont(this.mActivity, R.font.montserrat_medium);
        if (font != null) {
            textView.setTypeface(font);
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -1, 1.6f);
        layoutParams.setMargins(3, 1, 3, 1);
        textView.setLayoutParams(layoutParams);
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.ChatView.30
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ChatView.this.m155lambda$addEnterKey$26$combkuzngameuiChatView(view);
            }
        });
        linearLayout.addView(textView);
    }

    void m155lambda$addEnterKey$26$combkuzngameuiChatView(View view) {
        sendMessage();
    }

    private void onKeyPress(String str) {
        int selectionStart = this.mInput.getSelectionStart();
        int selectionEnd = this.mInput.getSelectionEnd();
        if (selectionStart < 0) {
            selectionStart = this.mInput.getText().length();
        }
        if (selectionEnd < 0) {
            selectionEnd = selectionStart;
        }
        this.mInput.getText().replace(selectionStart, selectionEnd, str);
        if (!this.mShiftActive || this.mCapsLock) {
            return;
        }
        this.mShiftActive = false;
        refreshKeyboardLayout();
    }

    public void onBackspace() {
        int selectionStart = this.mInput.getSelectionStart();
        int selectionEnd = this.mInput.getSelectionEnd();
        if (selectionStart < 0) {
            return;
        }
        if (selectionStart != selectionEnd) {
            this.mInput.getText().delete(selectionStart, selectionEnd);
        } else if (selectionStart > 0) {
            this.mInput.getText().delete(selectionStart - 1, selectionStart);
        }
    }

    private void toggleShift() {
        if (this.mCapsLock) {
            this.mCapsLock = false;
            this.mShiftActive = false;
        } else if (this.mShiftActive) {
            this.mCapsLock = true;
        } else {
            this.mShiftActive = true;
        }
        refreshKeyboardLayout();
    }

    public static Spanned parseColorCodes(String str, int i) {
        if (str == null) {
            return new SpannableStringBuilder("");
        }
        if ((i & (-16777216)) == 0) {
            i |= -16777216;
        }
        String strTrim = str.trim();
        if (strTrim.startsWith("* ") || strTrim.contains(" takes out ") || strTrim.contains(" достал")) {
            i = -2575106;
        } else if (strTrim.startsWith("((") && strTrim.endsWith("))")) {
            i = -7035976;
        }
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
        Matcher matcher = COLOR_PATTERN.matcher(str);
        int color = i;
        int iEnd = 0;
        while (matcher.find()) {
            String strSubstring = str.substring(iEnd, matcher.start());
            if (!strSubstring.isEmpty()) {
                int length = spannableStringBuilder.length();
                spannableStringBuilder.append((CharSequence) strSubstring);
                spannableStringBuilder.setSpan(new ForegroundColorSpan(color), length, spannableStringBuilder.length(), 33);
            }
            try {
                color = Color.parseColor("#" + matcher.group(1));
            } catch (Exception unused) {
                color = i;
            }
            iEnd = matcher.end();
        }
        String strSubstring2 = str.substring(iEnd);
        if (!strSubstring2.isEmpty()) {
            int length2 = spannableStringBuilder.length();
            spannableStringBuilder.append((CharSequence) strSubstring2);
            spannableStringBuilder.setSpan(new ForegroundColorSpan(color), length2, spannableStringBuilder.length(), 33);
        }
        String string = spannableStringBuilder.toString();
        int iIndexOf = string.indexOf(": ");
        if (iIndexOf > 0 && iIndexOf < 30 && !string.startsWith("((")) {
            String strSubstring3 = string.substring(0, iIndexOf);
            if (strSubstring3.contains("_") && !strSubstring3.contains(" ")) {
                spannableStringBuilder.setSpan(new ForegroundColorSpan(-13058568), 0, iIndexOf, 33);
                spannableStringBuilder.setSpan(new StyleSpan(1), 0, iIndexOf, 33);
            }
        }
        return spannableStringBuilder;
    }

    private static class ChatMessage {
        int color;
        SpannableStringBuilder formattedText;
        String nick;
        int nickColor;
        String text;
        String time;

        ChatMessage(String str, int i, String str2, int i2) {
            this.text = str;
            this.color = i;
            this.nick = str2;
            this.nickColor = i2;
            try {
                this.time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
            } catch (Exception unused) {
                this.time = "";
            }
            buildFormattedText();
        }

        private void buildFormattedText() {
            this.formattedText = new SpannableStringBuilder();
            String str = this.time;
            if (str != null && !str.isEmpty()) {
                String str2 = this.text;
                String strTrim = str2 != null ? str2.trim() : "";
                if (!strTrim.matches("^\\d{1,2}:\\d{2}.*") && !strTrim.matches("^\\[\\d{1,2}:\\d{2}.*")) {
                    int length = this.formattedText.length();
                    this.formattedText.append((CharSequence) this.time).append((CharSequence) " ");
                    this.formattedText.setSpan(new ForegroundColorSpan(-7035976), length, this.formattedText.length(), 33);
                }
            }
            String str3 = this.nick;
            if (str3 != null && !str3.isEmpty()) {
                int length2 = this.formattedText.length();
                this.formattedText.append((CharSequence) this.nick);
                int i = this.nickColor;
                if (i == 0 || i == -1) {
                    i = -13058568;
                }
                this.formattedText.setSpan(new ForegroundColorSpan(i), length2, this.formattedText.length(), 33);
                this.formattedText.setSpan(new StyleSpan(1), length2, this.formattedText.length(), 33);
                this.formattedText.append((CharSequence) ": ");
                this.formattedText.append((CharSequence) ChatView.parseColorCodes(this.text, -1));
                return;
            }
            this.formattedText.append((CharSequence) ChatView.parseColorCodes(this.text, this.color));
        }
    }

    private class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ViewHolder> {
        private ChatAdapter() {
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
            TextView textView = new TextView(viewGroup.getContext());
            textView.setTextSize(12.5f);
            textView.setPadding(8, 3, 8, 3);
            textView.setShadowLayer(2.5f, 1.0f, 1.0f, -16777216);
            textView.setLineSpacing(2.0f, 1.15f);
            Typeface font = ResourcesCompat.getFont(ChatView.this.mActivity, R.font.montserrat_medium);
            if (font != null) {
                textView.setTypeface(font);
            }
            textView.setLayoutParams(new RecyclerView.LayoutParams(-1, -2));
            return new ViewHolder(textView);
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public void onBindViewHolder(ViewHolder viewHolder, int i) {
            ChatMessage chatMessage = (ChatMessage) ChatView.this.mMessages.get(i);
            viewHolder.textView.setText(chatMessage.formattedText != null ? chatMessage.formattedText : chatMessage.text);
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemCount() {
            return ChatView.this.mMessages.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView textView;

            ViewHolder(View view) {
                super(view);
                this.textView = (TextView) view;
            }
        }
    }

    public void clearChat() {
        this.mActivity.runOnUiThread(new Runnable() { // from class: com.bkuzn.game.ui.ChatView.31
            @Override // java.lang.Runnable
            public void run() {
                ChatView.this.mMessages.clear();
                if (ChatView.this.mAdapter != null) {
                    ChatView.this.mAdapter.notifyDataSetChanged();
                }
            }
        });
    }

    // ---- Channel strip: ONE scrolling row of chat modes that sits ABOVE the input box, so the
    // on-screen keyboard can never cover it and the mode can be changed while typing.
    private android.widget.HorizontalScrollView mChannelStrip;
    private final java.util.ArrayList<TextView> mStripChips = new java.util.ArrayList<TextView>();
    private final java.util.ArrayList<String> mStripPrefixes = new java.util.ArrayList<String>();
    private int mRecyclerOrigHeight = -1;

    private void buildChannelStrip() {
        View card = this.mGrandCard;
        if (!(card instanceof LinearLayout) || this.mInputCapsule == null) {
            return;
        }
        LinearLayout cardLl = (LinearLayout) card;
        if (this.mChannelDrawer != null) {
            this.mChannelDrawer.setVisibility(8);
        }
        final float d = this.mActivity.getResources().getDisplayMetrics().density;
        android.widget.HorizontalScrollView sv = new android.widget.HorizontalScrollView(this.mActivity);
        sv.setHorizontalScrollBarEnabled(false);
        sv.setOverScrollMode(2);
        sv.setBackgroundResource(R.drawable.speedo_wing_glass);
        sv.setVisibility(8);
        LinearLayout row = new LinearLayout(this.mActivity);
        row.setOrientation(0);
        row.setGravity(16);
        row.setPadding((int) (4 * d), (int) (3 * d), (int) (4 * d), (int) (3 * d));
        String[][] chans = {
                {"RP", ""}, {"NRP", "/n "}, {"OOC", "/b "}, {"Whisper", "/w "}, {"Scream", "/s "},
                {"Action", "/me "}, {"Event", "/do "}, {"Attempt", "/try "}, {"Faction", "/r "},
                {"Dept", "/d "}, {"Family", "/f "}, {"Mega", "/m "}, {"Ad", "/ad "}, {"Report", "/report "}};
        for (int i = 0; i < chans.length; i++) {
            final String label = chans[i][0];
            final String prefix = chans[i][1];
            TextView chip = new TextView(this.mActivity);
            chip.setText(label);
            chip.setTextSize(11.0f);
            chip.setTextColor(-1);
            chip.setGravity(17);
            chip.setIncludeFontPadding(false);
            chip.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            chip.setBackgroundResource(R.drawable.btn_chat_channel);
            chip.setPadding((int) (11 * d), 0, (int) (11 * d), 0);
            chip.setClickable(true);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ChatView.this.selectChannel(label, prefix);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, (int) (26 * d));
            lp.rightMargin = (int) (4 * d);
            row.addView(chip, lp);
            this.mStripChips.add(chip);
            this.mStripPrefixes.add(prefix);
        }
        sv.addView(row);
        int w = this.mInputCapsule.getLayoutParams() != null ? this.mInputCapsule.getLayoutParams().width : -1;
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(w, -2);
        slp.topMargin = (int) (3 * d);
        int idx = cardLl.indexOfChild(this.mInputCapsule);
        cardLl.addView(sv, idx < 0 ? cardLl.getChildCount() : idx, slp);
        this.mChannelStrip = sv;
        selectChannelHighlight();
    }

    private void selectChannelHighlight() {
        for (int i = 0; i < this.mStripChips.size(); i++) {
            boolean on = this.mStripPrefixes.get(i).equals(this.mCurrentChannelPrefix == null ? "" : this.mCurrentChannelPrefix);
            this.mStripChips.get(i).setTextColor(on ? 0xFF4CE65E : -1);
        }
    }

    private void selectChannel(String label, String prefix) {
        this.mCurrentChannelPrefix = prefix;
        if (this.mChannelSelectorBtn != null) {
            this.mChannelSelectorBtn.setText(label + " \u25BE");
            this.mChannelSelectorBtn.setTextColor(-1);
        }
        selectChannelHighlight();
        if (this.mInput != null && this.mInput.hasFocus()) {
            InputMethodManager imm = (InputMethodManager) this.mActivity.getSystemService("input_method");
            if (imm != null) {
                imm.showSoftInput(this.mInput, 1);
            }
        }
    }

    // While typing, shrink the history so strip + input stay in the top half of the screen (above the keyboard).
    private void setStripVisible(boolean show) {
        if (this.mChannelStrip != null) {
            this.mChannelStrip.setVisibility(show ? 0 : 8);
        }
        if (this.mRecyclerView != null) {
            android.view.ViewGroup.LayoutParams lp = this.mRecyclerView.getLayoutParams();
            if (lp != null) {
                if (this.mRecyclerOrigHeight < 0) {
                    this.mRecyclerOrigHeight = lp.height;
                }
                int want = show ? (int) (56 * this.mActivity.getResources().getDisplayMetrics().density) : this.mRecyclerOrigHeight;
                if (lp.height != want) {
                    lp.height = want;
                    this.mRecyclerView.setLayoutParams(lp);
                }
            }
        }
    }

    private void setupQuickChannelTabs(View view) {
        this.mGrandCard = view.findViewById(R.id.grand_chat_card);
        this.mChannelDrawer = (LinearLayout) view.findViewById(R.id.chat_channel_drawer);
        TextView textView = (TextView) view.findViewById(R.id.chat_btn_channel_selector);
        this.mChannelSelectorBtn = textView;
        if (textView != null) {
            textView.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.ChatView.32
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    ChatView.this.setStripVisible(true);
                }
            });
        }
        bindChannelTab(view, R.id.chat_drawer_rp, "RP ▾", "");
        bindChannelTab(view, R.id.chat_drawer_nrp, "NRP ▾", "/n ");
        bindChannelTab(view, R.id.chat_drawer_faction, "Faction ▾", "/r ");
        bindChannelTab(view, R.id.chat_drawer_dep, "Department ▾", "/d ");
        bindChannelTab(view, R.id.chat_drawer_fam, "Family ▾", "/f ");
        bindChannelTab(view, R.id.chat_drawer_me, "Action ▾", "/me ");
        bindChannelTab(view, R.id.chat_drawer_do, "Event ▾", "/do ");
        bindChannelTab(view, R.id.chat_drawer_try, "Attempt ▾", "/try ");
        bindChannelTab(view, R.id.chat_drawer_scream, "Scream ▾", "/s ");
        bindChannelTab(view, R.id.chat_drawer_mega, "Megaphone ▾", "/m ");
        TextView textView2 = this.mChannelSelectorBtn;
        if (textView2 != null) {
            textView2.setTextColor(-1);
        }
        resetIdleTimer();
    }

    private void bindChannelTab(View view, int i, final String str, final String str2) {
        View viewFindViewById = view.findViewById(i);
        if (viewFindViewById != null) {
            viewFindViewById.setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.ChatView.33
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    ChatView.this.mCurrentChannelPrefix = str2;
                    if (ChatView.this.mChannelSelectorBtn != null) {
                        ChatView.this.mChannelSelectorBtn.setText(str);
                        ChatView.this.mChannelSelectorBtn.setTextColor(-1);
                    }
                    if (ChatView.this.mChannelDrawer != null) {
                        ChatView.this.mChannelDrawer.setVisibility(8);
                    }
                    if (ChatView.this.mInput != null) {
                        ChatView.this.mInput.setText("");
                        ChatView.this.mInput.setTextColor(-1);
                        ChatView.this.mInput.setHintTextColor(-2130706433);
                    }
                    ChatView.this.showInput();
                }
            });
        }
    }
}
