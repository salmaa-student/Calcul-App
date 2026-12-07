package com.example.calcul;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class CalculStandard extends Fragment {

    private TextView tvDisplay;
    private TextView tvOperation;
    private String expression = "";
    private boolean isResultDisplayed = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.calcul_standard, container, false);

        tvDisplay = view.findViewById(R.id.tvDisplay);
        tvOperation = view.findViewById(R.id.tvOperation); // Zidna had
        tvDisplay.setMovementMethod(new android.text.method.ScrollingMovementMethod());

        int[] numberButtons = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9};
        for (int id : numberButtons) {
            Button btn = view.findViewById(id);
            btn.setOnClickListener(v -> {
                if (isResultDisplayed) {
                    expression = "";
                    isResultDisplayed = false;
                    tvOperation.setText("");
                }
                expression += ((Button) v).getText().toString();
                updateDisplay();
            });
        }

        view.findViewById(R.id.btnDot).setOnClickListener(v -> {
            if (isResultDisplayed) {
                expression = "0.";
                isResultDisplayed = false;
                tvOperation.setText("");
            } else {
                String[] parts = expression.split("[+\\-×÷]");
                String lastNumber = parts.length > 0 ? parts[parts.length - 1] : "";
                if (!lastNumber.contains(".")) {
                    if (lastNumber.isEmpty()) expression += "0."; else expression += ".";
                }
            }
            updateDisplay();
        });

        view.findViewById(R.id.btnAdd).setOnClickListener(v -> addOperator("+"));
        view.findViewById(R.id.btnSub).setOnClickListener(v -> addOperator("-"));
        view.findViewById(R.id.btnMul).setOnClickListener(v -> addOperator("×"));
        view.findViewById(R.id.btnDiv).setOnClickListener(v -> addOperator("÷"));
        view.findViewById(R.id.btnEquals).setOnClickListener(v -> calculateResult());

        view.findViewById(R.id.btnC).setOnClickListener(v -> {
            expression = "";
            isResultDisplayed = false;
            tvOperation.setText("");
            updateDisplay();
        });

        view.findViewById(R.id.btnDel).setOnClickListener(v -> {
            if (isResultDisplayed) {
                expression = "";
                isResultDisplayed = false;
                tvOperation.setText("");
            } else if (!expression.isEmpty()) {
                expression = expression.substring(0, expression.length() - 1);
            }
            updateDisplay();
        });

        view.findViewById(R.id.btnPercent).setOnClickListener(v -> {
            if (!expression.isEmpty()) {
                String[] parts = expression.split("(?<=[+\\-×÷])|(?=[+\\-×÷])");
                if (parts.length > 0) {
                    try {
                        double lastNum = Double.parseDouble(parts[parts.length - 1]);
                        parts[parts.length - 1] = String.valueOf(lastNum / 100);
                        expression = String.join("", parts);
                        updateDisplay();
                    } catch (Exception e) { }
                }
            }
        });

        return view;
    }

    private void updateDisplay() {
        tvDisplay.setText(expression.isEmpty() ? "0" : expression);
        tvDisplay.post(() -> {
            if (tvDisplay.getLayout() != null) {
                int scrollAmount = tvDisplay.getLayout().getLineTop(tvDisplay.getLineCount()) - tvDisplay.getHeight();
                if (scrollAmount > 0) tvDisplay.scrollTo(0, scrollAmount); else tvDisplay.scrollTo(0, 0);
            }
        });
    }

    private void addOperator(String op) {
        if (expression.isEmpty()) {
            if (op.equals("-")) { expression = "-"; updateDisplay(); }
            return;
        }
        isResultDisplayed = false;
        char lastChar = expression.charAt(expression.length() - 1);
        if (lastChar == '+' || lastChar == '-' || lastChar == '×' || lastChar == '÷') {
            expression = expression.substring(0, expression.length() - 1) + op;
        } else { expression += op; }
        updateDisplay();
    }

    private void calculateResult() {
        if (expression.isEmpty()) return;
        while (!expression.isEmpty() && !Character.isDigit(expression.charAt(expression.length() - 1)) && expression.charAt(expression.length() - 1) != '.') {
            expression = expression.substring(0, expression.length() - 1);
        }
        try {
            double result = evaluateExpression(expression);
            String resultStr = String.valueOf(result);
            if (resultStr.endsWith(".0")) resultStr = resultStr.replace(".0", "");

              String operationText = expression + " =";
            tvOperation.setText(operationText);

            expression = resultStr;
            isResultDisplayed = true;
            updateDisplay();
        } catch (Exception e) {
            tvDisplay.setText("Erreur");
            expression = "";
        }
    }

    private double evaluateExpression(String expr) {
        String[] mulDivParts = expr.split("(?=[+\\-])|(?<=[+\\-])");
        double currentTotal = 0; String currentSign = "+";
        for (String part : mulDivParts) {
            part = part.trim(); if (part.isEmpty()) continue;
            if (part.equals("+") || part.equals("-")) { currentSign = part; }
            else {
                double partValue = evaluateMulDiv(part);
                if (currentSign.equals("+")) currentTotal += partValue;
                else if (currentSign.equals("-")) currentTotal -= partValue;
            }
        }
        return currentTotal;
    }

    private double evaluateMulDiv(String part) {
        String[] parts = part.split("(?=[×÷])|(?<=[×÷])");
        double total = 0; String currentOp = "×"; boolean isFirst = true;
        for (String p : parts) {
            if (p.equals("×") || p.equals("÷")) { currentOp = p; }
            else {
                double num = Double.parseDouble(p);
                if (isFirst) { total = num; isFirst = false; }
                else {
                    if (currentOp.equals("×")) total *= num;
                    else if (currentOp.equals("÷")) {
                        if (num == 0) throw new ArithmeticException("Div par zéro");
                        total /= num;
                    }
                }
            }
        }
        return total;
    }
}