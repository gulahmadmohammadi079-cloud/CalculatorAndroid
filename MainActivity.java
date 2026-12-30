package com.example.calculator;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.DecimalFormat;

public class MainActivity extends Activity {
    private TextView display;
    private double first = 0;
    private String operator = "";
    private boolean startNew = true;
    private final int bg = Color.rgb(22, 25, 35);
    private final int numberColor = Color.rgb(48, 54, 70);
    private final int opColor = Color.rgb(0, 125, 170);
    private final int actionColor = Color.rgb(170, 65, 75);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14), dp(24), dp(14), dp(14));
        root.setBackgroundColor(bg);

        TextView heading = new TextView(this);
        heading.setText("ماشین حساب");
        heading.setTextColor(Color.LTGRAY);
        heading.setTextSize(18);
        heading.setGravity(Gravity.CENTER);
        root.addView(heading, new LinearLayout.LayoutParams(-1, dp(42)));

        display = new TextView(this);
        display.setText("0");
        display.setTextColor(Color.WHITE);
        display.setTextSize(38);
        display.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        display.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        display.setSingleLine(true);
        display.setPadding(dp(12), 0, dp(12), 0);
        display.setBackgroundColor(Color.rgb(34, 39, 53));
        LinearLayout.LayoutParams displayParams = new LinearLayout.LayoutParams(-1, 0, 1.2f);
        displayParams.setMargins(0, dp(8), 0, dp(18));
        root.addView(display, displayParams);

        String[][] keys = {
            {"C", "DEL", "%", "÷"},
            {"7", "8", "9", "×"},
            {"4", "5", "6", "-"},
            {"1", "2", "3", "+"},
            {"±", "0", ".", "="}
        };
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        grid.setRowCount(5);
        for (int r = 0; r < keys.length; r++) {
            for (int c = 0; c < keys[r].length; c++) {
                final String key = keys[r][c];
                Button b = new Button(this);
                b.setText(key);
                b.setTextSize(20);
                b.setTextColor(Color.WHITE);
                b.setAllCaps(false);
                int color = isOperator(key) ? opColor :
                    ((key.equals("C") || key.equals("DEL")) ? actionColor : numberColor);
                b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
                GridLayout.LayoutParams p = new GridLayout.LayoutParams();
                p.width = 0; p.height = 0;
                p.columnSpec = GridLayout.spec(c, 1f);
                p.rowSpec = GridLayout.spec(r, 1f);
                p.setMargins(dp(4), dp(4), dp(4), dp(4));
                grid.addView(b, p);
                b.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) { press(key); }
                });
            }
        }
        root.addView(grid, new LinearLayout.LayoutParams(-1, 0, 4f));
        setContentView(root);
    }

    private boolean isOperator(String s) {
        return s.equals("+") || s.equals("-") || s.equals("×") || s.equals("÷") || s.equals("=");
    }

    private void press(String key) {
        String current = display.getText().toString();
        try {
            if (key.matches("[0-9]")) {
                if (startNew || current.equals("0") || current.equals("Error")) {
                    display.setText(key); startNew = false;
                } else display.setText(current + key);
            } else if (key.equals(".")) {
                if (startNew) { display.setText("0."); startNew = false; }
                else if (!current.contains(".")) display.setText(current + ".");
            } else if (key.equals("C")) {
                first = 0; operator = ""; display.setText("0"); startNew = true;
            } else if (key.equals("DEL")) {
                if (current.length() > 1) display.setText(current.substring(0, current.length() - 1));
                else display.setText("0");
            } else if (key.equals("±")) {
                display.setText(format(-Double.parseDouble(current)));
            } else if (key.equals("%")) {
                display.setText(format(Double.parseDouble(current) / 100.0));
            } else if (key.equals("=")) {
                if (!operator.isEmpty()) {
                    double second = Double.parseDouble(current);
                    double result;
                    if (operator.equals("+")) result = first + second;
                    else if (operator.equals("-")) result = first - second;
                    else if (operator.equals("×")) result = first * second;
                    else {
                        if (second == 0) {
                            display.setText("تقسیم بر صفر ممکن نیست"); operator = ""; startNew = true; return;
                        }
                        result = first / second;
                    }
                    display.setText(format(result)); operator = ""; startNew = true;
                }
            } else {
                first = Double.parseDouble(current); operator = key; startNew = true;
            }
        } catch (Exception e) {
            display.setText("Error"); operator = ""; startNew = true;
        }
    }

    private String format(double n) {
        if (Double.isNaN(n) || Double.isInfinite(n)) return "Error";
        return new DecimalFormat("0.##########").format(n);
    }
    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
