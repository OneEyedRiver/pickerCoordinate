package com.example.picker;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ScaleGestureDetector;

import com.example.picker.R;

import java.util.ArrayList;

public class TraceView extends View {
    ScaleGestureDetector scaleDetector;

    float userScale = 1f;
    float offsetX = 0f;
    float offsetY = 0f;

    float lastTouchX;
    float lastTouchY;

    boolean isPanning = false;

    Bitmap image;
    Paint paint = new Paint();

    ArrayList<Integer> xPoints = new ArrayList<>();
    ArrayList<Integer> yPoints = new ArrayList<>();

    float scaleFactor = 1f;

    public TraceView(Context context, AttributeSet attrs) {
        super(context, attrs);
        scaleDetector = new ScaleGestureDetector(context, new ScaleListener());
        image = BitmapFactory.decodeResource(getResources(), R.drawable.reference);

        paint.setAntiAlias(true);
        paint.setStrokeWidth(8f);
    }
@Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float viewWidth = getWidth();
        float viewHeight = getHeight();

        // Base scale to fit image in view
        scaleFactor = Math.min(viewWidth / 894f, viewHeight / 894f);

        float finalScale = scaleFactor * userScale;
        float drawSize = 894f * finalScale;

        // Apply panning offsets
        float left = offsetX;
        float top = offsetY;
        float right = left + drawSize;
        float bottom = top + drawSize;

        canvas.drawBitmap(image, null,
                new android.graphics.RectF(left, top, right, bottom),
                null);

        // Draw tap points
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFFFFF00);

        for (int i = 0; i < xPoints.size(); i++) {
            float px = xPoints.get(i) * finalScale + offsetX;
            float py = yPoints.get(i) * finalScale + offsetY;
            canvas.drawCircle(px, py, 3, paint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        scaleDetector.onTouchEvent(event);

        switch (event.getActionMasked()) {

            case MotionEvent.ACTION_DOWN:
                lastTouchX = event.getX();
                lastTouchY = event.getY();
                isPanning = true;
                break;

            case MotionEvent.ACTION_MOVE:
                if (!scaleDetector.isInProgress() && isPanning) {

                    float dx = event.getX() - lastTouchX;
                    float dy = event.getY() - lastTouchY;

                    offsetX += dx;
                    offsetY += dy;

                    lastTouchX = event.getX();
                    lastTouchY = event.getY();

                    invalidate();
                }
                break;

            case MotionEvent.ACTION_UP:

                if (!scaleDetector.isInProgress()) {

                    float finalScale = scaleFactor * userScale;

                    int x = (int) ((event.getX() - offsetX) / finalScale);
                    int y = (int) ((event.getY() - offsetY) / finalScale);

                    if (x >= 0 && y >= 0 && x <= 894 && y <= 894) {

                        xPoints.add(x);
                        yPoints.add(y);
                        printCoordinates();

                        invalidate();
                    }
                }

                isPanning = false;
                break;
        }

        return true;
    }

    private void printCoordinates() {

        StringBuilder xBuilder = new StringBuilder("X: ");
        StringBuilder yBuilder = new StringBuilder("Y: ");

        for (int i = 0; i < xPoints.size(); i++) {
            xBuilder.append(xPoints.get(i));
            if (i != xPoints.size() - 1) xBuilder.append(",");
        }

        for (int i = 0; i < yPoints.size(); i++) {
            yBuilder.append(yPoints.get(i));
            if (i != yPoints.size() - 1) yBuilder.append(",");
        }

        Log.d("TRACE", xBuilder.toString());
        Log.d("TRACE", yBuilder.toString());
    }

    public void resetCoordinates() {
        xPoints.clear();
        yPoints.clear();
        invalidate(); // redraw view
    }
    private class ScaleListener extends ScaleGestureDetector.SimpleOnScaleGestureListener {

        @Override
        public boolean onScale(ScaleGestureDetector detector) {

            userScale *= detector.getScaleFactor();

            // Limit zoom
            //userScale = Math.max(0.5f, Math.min(userScale, 5.0f));
            //userScale = Math.max(0.5f, Math.min(userScale, 10.0f));
            userScale = Math.max(0.1f, Math.min(userScale, 20.0f));

            invalidate();
            return true;
        }
    }

}
