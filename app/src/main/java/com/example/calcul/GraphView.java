package com.example.calcul;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

public class GraphView extends View {

    private Paint axisPaint, gridPaint, curvePaint, textPaint;
    private Path curvePath;
    private String function = "";

    private final int gridSpacing = 50;

    public GraphView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        axisPaint = new Paint();
        axisPaint.setColor(Color.BLACK);
        axisPaint.setStrokeWidth(3f);
        axisPaint.setStyle(Paint.Style.STROKE);

        gridPaint = new Paint();
        gridPaint.setColor(Color.parseColor("#E2E8F0"));
        gridPaint.setStrokeWidth(1f);
        gridPaint.setStyle(Paint.Style.STROKE);

        curvePaint = new Paint();
        curvePaint.setColor(Color.RED);
        curvePaint.setStrokeWidth(5f);
        curvePaint.setStyle(Paint.Style.STROKE);
        curvePaint.setAntiAlias(true);

        textPaint = new Paint();
        textPaint.setColor(Color.BLACK);
        textPaint.setTextSize(30f);
        textPaint.setAntiAlias(true);

        curvePath = new Path();
    }

    public void setFunction(String function) {
        this.function = function;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        int cx = width / 2;
        int cy = height / 2;

        for (int i = 0; i < width; i += gridSpacing) canvas.drawLine(i, 0, i, height, gridPaint);
        for (int i = 0; i < height; i += gridSpacing) canvas.drawLine(0, i, width, i, gridPaint);

        canvas.drawLine(cx, 0, cx, height, axisPaint);
        canvas.drawLine(0, cy, width, cy, axisPaint);

        drawNumbers(canvas, cx, cy);
        drawCurve(canvas, cx, cy);
    }

    private void drawNumbers(Canvas canvas, int cx, int cy) {
        textPaint.setTextAlign(Paint.Align.CENTER);
        for (int i = -20; i <= 20; i++) {
            if (i == 0) continue;
            int x = cx + (i * gridSpacing);
            int y = cy + 40;
            if (x > 0 && x < getWidth()) {
                canvas.drawText(String.valueOf(i), x, y, textPaint);
            }
        }

        textPaint.setTextAlign(Paint.Align.RIGHT);
        for (int i = -20; i <= 20; i++) {
            if (i == 0) continue;
            int x = cx - 10;
            int y = cy - (i * gridSpacing) + 10;
            if (y > 0 && y < getHeight()) {
                canvas.drawText(String.valueOf(i), x, y, textPaint);
            }
        }

        textPaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("0", cx - 10, cy + 40, textPaint);
    }

    private void drawCurve(Canvas canvas, int cx, int cy) {
        curvePath.reset();

        if (function == null || function.trim().isEmpty()) {
            return;
        }

        double scale = gridSpacing;
        boolean firstPoint = true;

        for (int px = 0; px < getWidth(); px++) {
              double x = (px - cx) / (scale / 2.0);

            try {
                double y = evalFunction(x);
                 int py = (int) (cy - (y * 30));

                if (firstPoint) {
                    curvePath.moveTo(px, py);
                    firstPoint = false;
                } else {
                    curvePath.lineTo(px, py);
                }
            } catch (Exception e) {
                firstPoint = true;
            }
        }
        canvas.drawPath(curvePath, curvePaint);
    }

    private double evalFunction(double x) {
        String expr = function.toLowerCase().replace("x", "(" + x + ")");
        return eval(expr);
    }

    private double eval(final String str) {
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < str.length()) ? str.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < str.length()) throw new RuntimeException("Unexpected: " + (char)ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if      (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if      (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();

                double x;
                int startPos = this.pos;
                if (eat('(')) {
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(str.substring(startPos, this.pos));
                } else if (ch >= 'a' && ch <= 'z') {
                    while (ch >= 'a' && ch <= 'z') nextChar();
                    String func = str.substring(startPos, this.pos);
                    x = parseFactor();

                    if (func.equals("sqrt")) x = Math.sqrt(x);
                      else if (func.equals("sin")) x = Math.sin(x);
                    else if (func.equals("cos")) x = Math.cos(x);
                    else if (func.equals("tan")) x = Math.tan(x);
                    else if (func.equals("log")) x = Math.log10(x);
                    else if (func.equals("ln")) x = Math.log(x);
                    else throw new RuntimeException("Unknown function: " + func);
                } else {
                    throw new RuntimeException("Unexpected: " + (char)ch);
                }

                if (eat('^')) x = Math.pow(x, parseFactor());
                return x;
            }
        }.parse();
    }
}