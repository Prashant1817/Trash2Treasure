package rule.breaker;


import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import org.tensorflow.lite.task.vision.detector.Detection;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


// Separate OverlayView class
public class OverlayView extends View {
    private List<MainActivity3.Detection> detections = new ArrayList<>();
    private Paint boxPaint;
    private Paint textPaint;
    private Paint bgPaint;

    public OverlayView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        boxPaint = new Paint();
        boxPaint.setColor(Color.RED);
        boxPaint.setStyle(Paint.Style.STROKE);
        boxPaint.setStrokeWidth(5f);

        textPaint = new Paint();
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(50f);
        textPaint.setStyle(Paint.Style.FILL);

        bgPaint = new Paint();
        bgPaint.setColor(Color.RED);
        bgPaint.setStyle(Paint.Style.FILL);
        bgPaint.setAlpha(180);
    }

    public void setDetections(List<MainActivity3.Detection> detections) {
        this.detections = detections;
        invalidate();
    }



    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (detections == null || detections.isEmpty()) return;

        // Get the actual dimensions of the preview
        float viewWidth = getWidth();
        float viewHeight = getHeight();

        for (MainActivity3.Detection detection : detections) {
            // Scale the normalized coordinates to the view size
            float left = detection.x * viewWidth;
            float top = detection.y * viewHeight;
            float right = left + (detection.width * viewWidth);
            float bottom = top + (detection.height * viewHeight);

            // Draw the box
            canvas.drawRect(left, top, right, bottom, boxPaint);

            // Draw the label
            String label = String.format(Locale.US, "%s: %.1f%%",
                    detection.className, detection.confidence * 100);

            Rect textBounds = new Rect();
            textPaint.getTextBounds(label, 0, label.length(), textBounds);

            // Ensure the label background stays within view bounds
            float textLeft = Math.max(0, left);
            float textTop = Math.max(textBounds.height() + 20, top);

            canvas.drawRect(
                    textLeft,
                    textTop - textBounds.height() - 20,
                    Math.min(viewWidth, textLeft + textBounds.width() + 20),
                    textTop,
                    bgPaint
            );

            canvas.drawText(label, textLeft + 10, textTop - 10, textPaint);
        }
    }

}