/* Pocket You, GNU AGPL v3 or later. */
package org.catrobat.catroid.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatImageView;

/** ImageView clipped to one of six wavy "expressive" shapes. */
public class PocketShapeImageView extends AppCompatImageView {

	private static final int[] WAVES = {10, 9, 4, 6, 12, 8};
	private static final float[] DEPTH = {0.09f, 0.05f, 0.09f, 0.06f, 0.045f, 0.08f};

	private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
	private final Path outside = new Path();
	private int shape;

	public PocketShapeImageView(Context context, AttributeSet attrs) {
		super(context, attrs);
		paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
	}

	public void setShape(int position) {
		shape = position % WAVES.length;
		buildPath(getWidth(), getHeight());
		invalidate();
	}

	@Override
	protected void onSizeChanged(int w, int h, int oldW, int oldH) {
		super.onSizeChanged(w, h, oldW, oldH);
		buildPath(w, h);
	}

	private void buildPath(int w, int h) {
		outside.reset();
		outside.setFillType(Path.FillType.EVEN_ODD);
		outside.addRect(0, 0, w, h, Path.Direction.CW);
		float radius = Math.min(w, h) / 2f;
		for (int degree = 0; degree < 360; degree++) {
			double angle = Math.toRadians(degree);
			double r = radius * (1 - DEPTH[shape] * (1 - Math.cos(WAVES[shape] * angle)));
			float x = (float) (w / 2f + r * Math.sin(angle));
			float y = (float) (h / 2f - r * Math.cos(angle));
			if (degree == 0) {
				outside.moveTo(x, y);
			} else {
				outside.lineTo(x, y);
			}
		}
		outside.close();
	}

	@Override
	public void draw(Canvas canvas) {
		int save = canvas.saveLayer(0, 0, getWidth(), getHeight(), null);
		super.draw(canvas);
		canvas.drawPath(outside, paint);
		canvas.restoreToCount(save);
	}
}
