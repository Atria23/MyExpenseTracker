package com.informatika.myexpensetrackerdanu;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class FilterDialogFragment extends DialogFragment {

    private Spinner spinnerCategory;
    private EditText etStartDate, etEndDate;
    private Button btnApply, btnClear;

    private Calendar startDateCalendar, endDateCalendar;
    private SimpleDateFormat dateFormatter;

    // Interface untuk mengirim data kembali ke MainActivity
    public interface FilterDialogListener {
        void onFilterApplied(String category, Calendar startDate, Calendar endDate);
    }

    private FilterDialogListener listener;

    public void setFilterDialogListener(FilterDialogListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_filter, null);

        spinnerCategory = view.findViewById(R.id.spinnerDialogCategory);
        etStartDate = view.findViewById(R.id.etDialogStartDate);
        etEndDate = view.findViewById(R.id.etDialogEndDate);
        btnApply = view.findViewById(R.id.btnDialogApply);
        btnClear = view.findViewById(R.id.btnDialogClear);

        dateFormatter = new SimpleDateFormat("d/M/yyyy", Locale.US);

        setupSpinner();
        setupDatePickers();
        setupButtons();

        builder.setView(view).setTitle("Filter Transaksi");
        return builder.create();
    }

    private void setupSpinner() {
        List<String> categories = new ArrayList<>();
        categories.add("Semua Kategori");
        categories.addAll(List.of(getResources().getStringArray(R.array.categories_array)));
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void setupDatePickers() {
        etStartDate.setOnClickListener(v -> showDatePickerDialog(true));
        etEndDate.setOnClickListener(v -> showDatePickerDialog(false));
    }

    private void showDatePickerDialog(boolean isStartDate) {
        Calendar newCalendar = Calendar.getInstance();
        new DatePickerDialog(getContext(), (view, year, month, dayOfMonth) -> {
            Calendar selectedDate = Calendar.getInstance();
            selectedDate.set(year, month, dayOfMonth);
            if (isStartDate) {
                startDateCalendar = selectedDate;
                etStartDate.setText(dateFormatter.format(startDateCalendar.getTime()));
            } else {
                endDateCalendar = selectedDate;
                etEndDate.setText(dateFormatter.format(endDateCalendar.getTime()));
            }
        }, newCalendar.get(Calendar.YEAR), newCalendar.get(Calendar.MONTH), newCalendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void setupButtons() {
        btnApply.setOnClickListener(v -> {
            if (listener != null) {
                String category = spinnerCategory.getSelectedItem().toString();
                listener.onFilterApplied(category, startDateCalendar, endDateCalendar);
            }
            dismiss();
        });

        btnClear.setOnClickListener(v -> {
            if (listener != null) {
                // Kirim nilai default untuk menghapus filter
                listener.onFilterApplied("Semua Kategori", null, null);
            }
            dismiss();
        });
    }
}