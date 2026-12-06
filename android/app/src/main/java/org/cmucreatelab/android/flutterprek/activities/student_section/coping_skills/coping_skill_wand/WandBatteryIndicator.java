package org.cmucreatelab.android.flutterprek.activities.student_section.coping_skills.coping_skill_wand;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

/** A compact battery icon whose fill is shown in five discrete levels. */
public class WandBatteryIndicator extends View {

    private static final int NUMBER_OF_LEVELS = 5;
    private static final int LOW_BATTERY_THRESHOLD = 20;

    private final Paint outlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int percentage;

    public WandBatteryIndicator(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);

        float density = getResources().getDisplayMetrics().density;
        outlinePaint.setColor(Color.WHITE);
        outlinePaint.setStyle(Paint.Style.STROKE);
        outlinePaint.setStrokeWidth(2 * density);

        fillPaint.setStyle(Paint.Style.FILL);
    }

    public void setBatteryPercentage(int percentage) {
        this.percentage = Math.max(0, Math.min(100, percentage));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float density = getResources().getDisplayMetrics().density;
        float strokeWidth = outlinePaint.getStrokeWidth();
        float terminalWidth = 4 * density;
        float terminalHeight = getHeight() * 0.36f;
        float bodyRight = getWidth() - terminalWidth - strokeWidth;
        float cornerRadius = 4 * density;

        RectF body = new RectF(
                strokeWidth / 2,
                strokeWidth / 2,
                bodyRight,
                getHeight() - strokeWidth / 2);
        canvas.drawRoundRect(body, cornerRadius, cornerRadius, outlinePaint);

        RectF terminal = new RectF(
                bodyRight + strokeWidth,
                (getHeight() - terminalHeight) / 2,
                getWidth(),
                (getHeight() + terminalHeight) / 2);
        canvas.drawRoundRect(terminal, density, density, outlinePaint);

        int filledLevels = percentage == 0
                ? 0
                : Math.min(NUMBER_OF_LEVELS,
                        (percentage + (100 / NUMBER_OF_LEVELS) - 1) / (100 / NUMBER_OF_LEVELS));
        if (filledLevels == 0) {
            return;
        }

        float inset = 4 * density;
        float usableWidth = body.width() - (2 * inset);
        float fillRight = body.left + inset + (usableWidth * filledLevels / NUMBER_OF_LEVELS);
        RectF fill = new RectF(
                body.left + inset,
                body.top + inset,
                fillRight,
                body.bottom - inset);
        fillPaint.setColor(percentage <= LOW_BATTERY_THRESHOLD ? Color.RED : Color.WHITE);
        canvas.drawRoundRect(fill, 2 * density, 2 * density, fillPaint);
    }
}
