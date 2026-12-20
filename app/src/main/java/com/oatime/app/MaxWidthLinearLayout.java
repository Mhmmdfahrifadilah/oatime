package com.oatime.app;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.widget.LinearLayout;

/** LinearLayout yang lebarnya dibatasi (mis. 600dp) agar formulir tidak melebar di tablet. */
public class MaxWidthLinearLayout extends LinearLayout {

    private int maxWidth = 0;

    public MaxWidthLinearLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        TypedArray t = context.obtainStyledAttributes(attrs, R.styleable.MaxWidthLinearLayout);
        maxWidth = t.getDimensionPixelSize(R.styleable.MaxWidthLinearLayout_contentMaxWidth, 0);
        t.recycle();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (maxWidth > 0) {
            int size = MeasureSpec.getSize(widthMeasureSpec);
            int mode = MeasureSpec.getMode(widthMeasureSpec);
            if (mode != MeasureSpec.UNSPECIFIED && size > maxWidth) {
                widthMeasureSpec = MeasureSpec.makeMeasureSpec(maxWidth, mode);
            }
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }
}
