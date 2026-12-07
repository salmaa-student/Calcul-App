package com.example.calcul;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class CalGraph extends Fragment {

    private GraphView graphView;
    private EditText etFunction;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.cal_graph, container, false);

        graphView = view.findViewById(R.id.graphView);
        etFunction = view.findViewById(R.id.etFunction);
        Button btnPlot = view.findViewById(R.id.btnPlot);

        btnPlot.setOnClickListener(v -> {
             InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(etFunction.getWindowToken(), 0);

            String function = etFunction.getText().toString().trim();

            if (function.isEmpty()) {
                Toast.makeText(getContext(), "Écrivez une fonction", Toast.LENGTH_SHORT).show();
                graphView.setFunction("");
            } else {
                 graphView.setFunction(function);
            }
        });

        return view;
    }
}