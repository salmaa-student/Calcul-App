package com.example.calcul;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class CalculScientifique extends Fragment {

    private TextView tvDisplay;
    private TextView tvOperation; // Zidna had l'TextView
    private String expression = "";
    private boolean isResultDisplayed = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.calcul_scientifique, container, false);

        tvDisplay = view.findViewById(R.id.tvDisplayScientifique);
        tvOperation = view.findViewById(R.id.tvOperationScientifique); // Zidna had
        tvDisplay.setMovementMethod(new android.text.method.ScrollingMovementMethod());

        int[] numberIds = {R.id.btn0Sci, R.id.btn1Sci, R.id.btn2Sci, R.id.btn3Sci, R.id.btn4Sci, R.id.btn5Sci, R.id.btn6Sci, R.id.btn7Sci, R.id.btn8Sci, R.id.btn9Sci};
        for (int id : numberIds) {
            Button btn = view.findViewById(id);
            btn.setOnClickListener(v -> {
                if (isResultDisplayed) {
                    expression = "";
                    isResultDisplayed = false;
                    tvOperation.setText(""); // Mni tbda jdid, msi7 l'opération
                }
                expression += ((Button) v).getText().toString();
                updateDisplay();
            });
        }

        view.findViewById(R.id.btnDotSci).setOnClickListener(v -> {
            if (isResultDisplayed) {
                expression = "0.";
                isResultDisplayed = false;
                tvOperation.setText("");
            } else {
                String[] parts = expression.split("[+\\-×÷^()]");
                String lastNumber = parts.length > 0 ? parts[parts.length - 1] : "";
                if (!lastNumber.contains(".")) {
                    if (lastNumber.isEmpty()) expression += "0."; else expression += ".";
                }
            }
            updateDisplay();
        });

        view.findViewById(R.id.btnAddSci).setOnClickListener(v -> addOperator("+"));
        view.findViewById(R.id.btnSubSci).setOnClickListener(v -> addOperator("-"));
        view.findViewById(R.id.btnMulSci).setOnClickListener(v -> addOperator("×"));
        view.findViewById(R.id.btnDivSci).setOnClickListener(v -> addOperator("÷"));

        view.findViewById(R.id.btnLeftParen).setOnClickListener(v -> addText("("));
        view.findViewById(R.id.btnRightParen).setOnClickListener(v -> addText(")"));

        view.findViewById(R.id.btnCSci).setOnClickListener(v -> {
            expression = "";
            isResultDisplayed = false;
            tvOperation.setText("");
            updateDisplay();
        });

        view.findViewById(R.id.btnDelSci).setOnClickListener(v -> {
            if (isResultDisplayed) {
                expression = "";
                isResultDisplayed = false;
                tvOperation.setText("");
            } else if (!expression.isEmpty()) {
                expression = expression.substring(0, expression.length() - 1);
            }
            updateDisplay();
        });

        view.findViewById(R.id.btnSin).setOnClickListener(v -> addText("sin("));
        view.findViewById(R.id.btnCos).setOnClickListener(v -> addText("cos("));
        view.findViewById(R.id.btnTan).setOnClickListener(v -> addText("tan("));
        view.findViewById(R.id.btnLog).setOnClickListener(v -> addText("log("));
        view.findViewById(R.id.btnLn).setOnClickListener(v -> addText("ln("));
        view.findViewById(R.id.btnSqrt).setOnClickListener(v -> addText("√("));
        view.findViewById(R.id.btnSq).setOnClickListener(v -> addText("^2"));
        view.findViewById(R.id.btnPow).setOnClickListener(v -> addOperator("^"));
        view.findViewById(R.id.btnPi).setOnClickListener(v -> addText(String.valueOf(Math.PI)));
        view.findViewById(R.id.btnE).setOnClickListener(v -> addText(String.valueOf(Math.E)));
        view.findViewById(R.id.btnFact).setOnClickListener(v -> addText("!"));

        view.findViewById(R.id.btnEqualsSci).setOnClickListener(v -> calculateResult());
        view.findViewById(R.id.btnMore).setOnClickListener(v -> showAdvancedFunctionsDialog());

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

    private void addText(String text) {
        if (isResultDisplayed) {
            expression = "";
            isResultDisplayed = false;
            tvOperation.setText("");
        }
        expression += text;
        updateDisplay();
    }

    private void addOperator(String op) {
        if (expression.isEmpty()) {
            if (op.equals("-")) { expression = "-"; updateDisplay(); }
            return;
        }
        isResultDisplayed = false;
        char lastChar = expression.charAt(expression.length() - 1);
        if (lastChar == '+' || lastChar == '-' || lastChar == '×' || lastChar == '÷' || lastChar == '^') {
            expression = expression.substring(0, expression.length() - 1) + op;
        } else {
            expression += op;
        }
        updateDisplay();
    }

    private void calculateResult() {
        if (expression.isEmpty()) return;

        try {
            int openParens = 0;
            for (char c : expression.toCharArray()) {
                if (c == '(') openParens++;
                if (c == ')') openParens--;
            }
            for (int i = 0; i < openParens; i++) {
                expression += ")";
            }

            double result = eval(expression);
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
                    if      (eat('*') || eat('×')) x *= parseFactor();
                    else if (eat('/') || eat('÷')) x /= parseFactor();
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
                }
                else if (ch == '√') {
                    nextChar();
                    x = parseFactor();
                    if (x < 0) throw new RuntimeException("Erreur: racine négative");
                    x = Math.sqrt(x);
                }
                else if (ch >= 'a' && ch <= 'z') {
                    while (ch >= 'a' && ch <= 'z') nextChar();
                    String func = str.substring(startPos, this.pos);
                    x = parseFactor();

                    if (func.equals("sin")) x = Math.sin(Math.toRadians(x));
                    else if (func.equals("cos")) x = Math.cos(Math.toRadians(x));
                    else if (func.equals("tan")) x = Math.tan(Math.toRadians(x));
                    else if (func.equals("log")) x = Math.log10(x);
                    else if (func.equals("ln")) x = Math.log(x);
                    else if (func.equals("sinh")) x = Math.sinh(x);
                    else if (func.equals("cosh")) x = Math.cosh(x);
                    else if (func.equals("tanh")) x = Math.tanh(x);
                    else if (func.equals("cbrt")) x = Math.cbrt(x);
                    else if (func.equals("abs")) x = Math.abs(x);
                    else if (func.equals("exp")) x = Math.exp(x);
                    else throw new RuntimeException("Unknown function: " + func);
                } else {
                    throw new RuntimeException("Unexpected: " + (char)ch);
                }

                if (eat('^')) x = Math.pow(x, parseFactor());

                while (eat('!')) {
                    long fact = 1;
                    int n = (int) x;
                    if (n < 0) throw new RuntimeException("Erreur: factorielle négative");
                    for (int i = 2; i <= n; i++) fact *= i;
                    x = fact;
                }

                return x;
            }
        }.parse();
    }

    private void showAdvancedFunctionsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = getLayoutInflater().inflate(R.layout.advanced_operations, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        dialogView.findViewById(R.id.btnSinh).setOnClickListener(v -> { addText("sinh("); dialog.dismiss(); });
        dialogView.findViewById(R.id.btnCosh).setOnClickListener(v -> { addText("cosh("); dialog.dismiss(); });
        dialogView.findViewById(R.id.btnTanh).setOnClickListener(v -> { addText("tanh("); dialog.dismiss(); });
        dialogView.findViewById(R.id.btnCbrt).setOnClickListener(v -> { addText("cbrt("); dialog.dismiss(); });
        dialogView.findViewById(R.id.btnAbs).setOnClickListener(v -> { addText("abs("); dialog.dismiss(); });
        dialogView.findViewById(R.id.btnExp).setOnClickListener(v -> { addText("exp("); dialog.dismiss(); });

        dialogView.findViewById(R.id.btnDialogClose).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}