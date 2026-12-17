package com.bkuzn.game.ui.dialog;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.bkuzn.launcher.util.Util;
import com.shadow.play.R;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class DialogAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    public final Animation buttonHide;
    public final Animation buttonScale;
    public final Animation buttonShow;
    private Activity mContext;
    public View mCurrentSelectedView;
    public OnClickListener mOnClickListener;
    public OnDoubleClickListener mOnDoubleClickListener;
    private final ArrayList<String> mRowsList;
    boolean mTablist;
    public int mCurrentSelectedPosition = 0;
    int mFieldsCount = 1;
    boolean mNeedMatchParent = false;
    int[] mTabSizes = {0, 0, 0, 0};
    boolean mbSkip = false;

    public interface OnClickListener {
        void onClick(int i, String str);
    }

    public interface OnDoubleClickListener {
        void onDoubleClick();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView[] mFields;
        public ImageView mRowBg;
        private final View mView;

        public ViewHolder(View view) {
            super(view);
            this.mFields = new TextView[4];
            this.mView = view;
            this.mRowBg = (ImageView) view.findViewById(R.id.sd_dialog_item_bg);
            this.mFields[0] = (TextView) view.findViewById(R.id.sd_dialog_item_field1);
            this.mFields[1] = (TextView) view.findViewById(R.id.sd_dialog_item_field2);
            this.mFields[2] = (TextView) view.findViewById(R.id.sd_dialog_item_field3);
            this.mFields[3] = (TextView) view.findViewById(R.id.sd_dialog_item_field4);
        }

        public View getMView() {
            return this.mView;
        }
    }

    public DialogAdapter(ArrayList<String> arrayList, Activity activity, Animation animation, Animation animation2, Animation animation3, boolean z) {
        this.mRowsList = arrayList;
        this.mContext = activity;
        this.buttonShow = animation;
        this.buttonHide = animation2;
        this.buttonScale = animation3;
        this.mTablist = z;
    }

    public void setOnDoubleClickListener(OnDoubleClickListener onDoubleClickListener) {
        this.mOnDoubleClickListener = onDoubleClickListener;
    }

    public void setOnClickListener(OnClickListener onClickListener) {
        this.mOnClickListener = onClickListener;
    }

    public void setMatchParent(boolean z) {
        if (this.mNeedMatchParent != z) {
            this.mNeedMatchParent = z;
            notifyDataSetChanged();
        }
    }

    public int[] mergeTabSizes(int[] iArr) {
        for (int i = 0; i < 4; i++) {
            int i2 = iArr[i];
            int[] iArr2 = this.mTabSizes;
            if (i2 > iArr2[i]) {
                iArr2[i] = iArr[i];
            }
        }
        this.mbSkip = true;
        notifyDataSetChanged();
        return this.mTabSizes;
    }

    public void updateSizes(TextView textView) {
        int[] iArr = this.mTabSizes;
        iArr[0] = 0;
        iArr[1] = 0;
        iArr[2] = 0;
        iArr[3] = 0;
        this.mFieldsCount = 1;
        for (int i = 0; i < this.mRowsList.size(); i++) {
            String str = this.mRowsList.get(i);
            if (!this.mTablist) {
                float textWidth = Util.getTextWidth(Util.getColoredString(str).toString(), textView.getPaint()) + Util.scale(this.mContext, 32.0f);
                int[] iArr2 = this.mTabSizes;
                if (iArr2[0] < textWidth) {
                    iArr2[0] = (int) textWidth;
                }
            } else {
                String[] strArrSplit = str.split("\t");
                int length = strArrSplit.length;
                if (length > 4) {
                    length = 4;
                }
                if (this.mFieldsCount < length) {
                    this.mFieldsCount = length;
                }
                for (int i2 = 0; i2 < length; i2++) {
                    float textWidth2 = Util.getTextWidth(Util.getColoredString(strArrSplit[i2]).toString(), textView.getPaint()) + Util.scale(this.mContext, 32.0f);
                    int[] iArr3 = this.mTabSizes;
                    if (iArr3[i2] < textWidth2) {
                        iArr3[i2] = (int) textWidth2;
                    }
                }
            }
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.sd_dialog_item, viewGroup, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int i) {
        onBindViewHolder((ViewHolder) viewHolder);
    }

    public void onBindViewHolder(final ViewHolder viewHolder) {
        String string;
        int adapterPosition = viewHolder.getAdapterPosition();
        if (adapterPosition < 0 || adapterPosition >= this.mRowsList.size()) {
            return;
        }
        if (adapterPosition == 0 && !this.mbSkip) {
            updateSizes(viewHolder.mFields[0]);
        }
        int i = 0;
        while (true) {
            string = "";
            if (i >= 4) {
                break;
            }
            if (this.mFieldsCount <= i) {
                viewHolder.mFields[i].setVisibility(8);
            } else {
                viewHolder.mFields[i].setVisibility(0);
                ViewGroup.LayoutParams layoutParams = viewHolder.mFields[i].getLayoutParams();
                layoutParams.width = this.mTabSizes[i];
                viewHolder.mFields[i].setLayoutParams(layoutParams);
                viewHolder.mFields[i].setText("");
            }
            i++;
        }
        String str = this.mRowsList.get(adapterPosition);
        if (!this.mTablist) {
            TextView textView = viewHolder.mFields[0];
            if (str == null) {
                str = "";
            }
            textView.setText(Util.getColoredString(str));
        } else {
            if (str == null) {
                str = "";
            }
            String[] strArrSplit = str.split("\t");
            int length = strArrSplit.length;
            if (length > 4) {
                length = 4;
            }
            for (int i2 = 0; i2 < 4; i2++) {
                if (length > i2) {
                    viewHolder.mFields[i2].setText(Util.getColoredString(strArrSplit[i2]));
                }
            }
        }
        if (this.mCurrentSelectedPosition == adapterPosition) {
            this.mCurrentSelectedView = viewHolder.mRowBg;
            viewHolder.mRowBg.setVisibility(0);
            OnClickListener onClickListener = this.mOnClickListener;
            if (onClickListener != null) {
                if (viewHolder.mFields != null && viewHolder.mFields[0] != null && viewHolder.mFields[0].getText() != null) {
                    string = viewHolder.mFields[0].getText().toString();
                }
                onClickListener.onClick(adapterPosition, string);
            }
        } else {
            viewHolder.mRowBg.setVisibility(8);
        }
        ViewGroup.LayoutParams layoutParams2 = viewHolder.getMView().getLayoutParams();
        layoutParams2.width = this.mNeedMatchParent ? -1 : -2;
        viewHolder.getMView().setLayoutParams(layoutParams2);
        viewHolder.getMView().setOnClickListener(new View.OnClickListener() { // from class: com.bkuzn.game.ui.dialog.DialogAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                int adapterPosition2 = viewHolder.getAdapterPosition();
                if (adapterPosition2 < 0 || adapterPosition2 >= DialogAdapter.this.mRowsList.size()) {
                    return;
                }
                if (adapterPosition2 != DialogAdapter.this.mCurrentSelectedPosition) {
                    if (DialogAdapter.this.mCurrentSelectedView != null) {
                        DialogAdapter.this.mCurrentSelectedView.startAnimation(DialogAdapter.this.buttonHide);
                        DialogAdapter.this.mCurrentSelectedView.setVisibility(8);
                    }
                    DialogAdapter.this.mCurrentSelectedPosition = adapterPosition2;
                    DialogAdapter.this.mCurrentSelectedView = viewHolder.mRowBg;
                    viewHolder.mRowBg.startAnimation(DialogAdapter.this.buttonShow);
                    viewHolder.mRowBg.setVisibility(0);
                    if (DialogAdapter.this.mOnClickListener != null) {
                        DialogAdapter.this.mOnClickListener.onClick(adapterPosition2, (viewHolder.mFields == null || viewHolder.mFields[0] == null || viewHolder.mFields[0].getText() == null) ? "" : viewHolder.mFields[0].getText().toString());
                        return;
                    }
                    return;
                }
                if (DialogAdapter.this.mOnDoubleClickListener != null) {
                    view.startAnimation(DialogAdapter.this.buttonScale);
                    DialogAdapter.this.mOnDoubleClickListener.onDoubleClick();
                }
            }
        });
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.mRowsList.size();
    }
}
