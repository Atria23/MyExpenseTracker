package com.informatika.myexpensetrackerdanu;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView; // --- PERUBAHAN: Import AutoCompleteTextView ---
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.SearchView;
// import android.widget.Spinner; // Dihapus karena sudah tidak dipakai di dialog
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements FilterDialogFragment.FilterDialogListener {

    // --- VARIABEL UTAMA ---
    private ArrayList<Transaction> transactionList; // Master list
    private ArrayList<Transaction> filteredTransactionList; // List yang ditampilkan
    private RecyclerView recyclerView;
    private TransactionAdapter adapter;
    private TextView tvTotalExpenses;
    private FloatingActionButton fabAdd;
    private SearchView searchView;
    private SimpleDateFormat dateFormatter;
    private ImageButton btnOpenFilter;

    // --- Variabel untuk menyimpan kondisi filter saat ini ---
    private String currentCategory = "Semua Kategori";
    private Calendar currentStartDate = null;
    private Calendar currentEndDate = null;

    private static final String SHARED_PREFS = "sharedPrefs";
    private static final String TRANSACTION_LIST = "transactionList";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        loadData();

        // Inisialisasi UI
        tvTotalExpenses = findViewById(R.id.tvTotalExpenses);
        fabAdd = findViewById(R.id.fabAdd);
        recyclerView = findViewById(R.id.recyclerView);
        searchView = findViewById(R.id.searchView);
        btnOpenFilter = findViewById(R.id.btnOpenFilter);

        dateFormatter = new SimpleDateFormat("d/M/yyyy", Locale.US);

        filteredTransactionList = new ArrayList<>(transactionList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionAdapter(filteredTransactionList);
        recyclerView.setAdapter(adapter);

        // Setup Listener
        setupSearchView();
        setupFilterButton();
        filter(); // Panggil filter saat pertama kali dibuka untuk menampilkan data

        fabAdd.setOnClickListener(v -> showAddEditDialog(null));

        adapter.setOnItemClickListener(position -> {
            Transaction clickedTransaction = filteredTransactionList.get(position);
            showAddEditDialog(clickedTransaction);
        });
    }

    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter();
                return true;
            }
        });
    }

    private void setupFilterButton() {
        btnOpenFilter.setOnClickListener(v -> {
            FilterDialogFragment dialog = new FilterDialogFragment();
            dialog.setFilterDialogListener(this);
            dialog.show(getSupportFragmentManager(), "FilterDialog");
        });
    }

    private void filter() {
        String query = searchView.getQuery().toString();
        String category = currentCategory;

        filteredTransactionList.clear();

        for (Transaction transaction : transactionList) {
            boolean categoryMatch = category.equals("Semua Kategori") || transaction.getCategory().equalsIgnoreCase(category);
            boolean queryMatch = transaction.getName().toLowerCase().contains(query.toLowerCase());
            boolean dateMatch = true;

            if (currentStartDate != null && currentEndDate != null) {
                try {
                    Calendar transactionDate = Calendar.getInstance();
                    transactionDate.setTime(dateFormatter.parse(transaction.getDate()));
                    transactionDate.set(Calendar.HOUR_OF_DAY, 0);
                    transactionDate.set(Calendar.MINUTE, 0);
                    transactionDate.set(Calendar.SECOND, 0);
                    transactionDate.set(Calendar.MILLISECOND, 0);

                    Calendar startDateComp = (Calendar) currentStartDate.clone();
                    startDateComp.set(Calendar.HOUR_OF_DAY, 0);
                    startDateComp.set(Calendar.MINUTE, 0);
                    startDateComp.set(Calendar.SECOND, 0);
                    startDateComp.set(Calendar.MILLISECOND, 0);

                    Calendar endDateComp = (Calendar) currentEndDate.clone();
                    endDateComp.set(Calendar.HOUR_OF_DAY, 23);
                    endDateComp.set(Calendar.MINUTE, 59);
                    endDateComp.set(Calendar.SECOND, 59);

                    dateMatch = !transactionDate.before(startDateComp) && !transactionDate.after(endDateComp);
                } catch (ParseException e) {
                    Log.e("FilterDate", "Error parsing date: " + transaction.getDate(), e);
                    dateMatch = false;
                }
            }

            if (categoryMatch && queryMatch && dateMatch) {
                filteredTransactionList.add(transaction);
            }
        }

        adapter.notifyDataSetChanged();
        updateTotalExpenses();
    }

    @Override
    public void onFilterApplied(String category, Calendar startDate, Calendar endDate) {
        this.currentCategory = category;
        this.currentStartDate = startDate;
        this.currentEndDate = endDate;
        filter();
    }

    // --- METHOD INI YANG DIPERBAIKI SECARA TOTAL ---
    private void showAddEditDialog(final Transaction transaction) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_edit_transaction, null);
        builder.setView(dialogView);

        final EditText etTransactionName = dialogView.findViewById(R.id.etTransactionName);
        final EditText etNominal = dialogView.findViewById(R.id.etNominal);
        // --- PERUBAHAN 1: Gunakan AutoCompleteTextView, bukan Spinner ---
        final AutoCompleteTextView autoCompleteCategory = dialogView.findViewById(R.id.autoCompleteCategory);
        final EditText etDate = dialogView.findViewById(R.id.etDate);

        // --- PERUBAHAN 2: Setup adapter untuk AutoCompleteTextView ---
        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(this,
                R.array.categories_array, android.R.layout.simple_spinner_item);
        autoCompleteCategory.setAdapter(categoryAdapter);

        etDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            new DatePickerDialog(MainActivity.this,
                    (view, year1, monthOfYear, dayOfMonth) -> {
                        Calendar selected = Calendar.getInstance();
                        selected.set(year1, monthOfYear, dayOfMonth);
                        etDate.setText(dateFormatter.format(selected.getTime()));
                    }, year, month, day).show();
        });

        final boolean isEditMode = transaction != null;
        builder.setTitle(isEditMode ? "Edit Transaksi" : "Tambah Transaksi");

        if (isEditMode) {
            etTransactionName.setText(transaction.getName());
            etNominal.setText(String.valueOf(transaction.getNominal()));
            etDate.setText(transaction.getDate());
            // --- PERUBAHAN 3: Gunakan setText untuk mengisi nilai AutoCompleteTextView ---
            autoCompleteCategory.setText(transaction.getCategory(), false);
        }

        builder.setPositiveButton("Simpan", (dialog, which) -> {/* Override below */});
        builder.setNegativeButton("Batal", (dialog, which) -> dialog.dismiss());

        if (isEditMode) {
            builder.setNeutralButton("Hapus", (dialog, which) -> {
                transactionList.remove(transaction);
                saveData();
                filter();
                Toast.makeText(MainActivity.this, "Transaksi dihapus", Toast.LENGTH_SHORT).show();
            });
        }

        AlertDialog alertDialog = builder.create();
        alertDialog.show();

        alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etTransactionName.getText().toString().trim();
            String nominalStr = etNominal.getText().toString().trim();
            // --- PERUBAHAN 4: Gunakan getText untuk mengambil nilai dari AutoCompleteTextView ---
            String category = autoCompleteCategory.getText().toString();
            String date = etDate.getText().toString().trim();

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(nominalStr) || TextUtils.isEmpty(date) || TextUtils.isEmpty(category)) {
                Toast.makeText(MainActivity.this, "Semua kolom harus diisi", Toast.LENGTH_SHORT).show();
                return;
            }

            double nominal = Double.parseDouble(nominalStr);

            if (isEditMode) {
                for(Transaction t : transactionList){
                    if(t.getId() == transaction.getId()){
                        t.setName(name);
                        t.setNominal(nominal);
                        t.setCategory(category);
                        t.setDate(date);
                        break;
                    }
                }
                Toast.makeText(MainActivity.this, "Transaksi diperbarui", Toast.LENGTH_SHORT).show();
            } else {
                long id = System.currentTimeMillis();
                transactionList.add(new Transaction(id, name, nominal, category, date));
                Toast.makeText(MainActivity.this, "Transaksi ditambahkan", Toast.LENGTH_SHORT).show();
            }

            saveData();
            filter();
            alertDialog.dismiss();
        });
    }

    private void updateTotalExpenses() {
        double total = 0;
        for (Transaction t : filteredTransactionList) {
            total += t.getNominal();
        }
        tvTotalExpenses.setText(formatRupiah(total));
    }

    private void saveData() {
        SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        Gson gson = new Gson();
        String json = gson.toJson(transactionList);
        editor.putString(TRANSACTION_LIST, json);
        editor.apply();
    }

    private void loadData() {
        SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);
        Gson gson = new Gson();
        String json = sharedPreferences.getString(TRANSACTION_LIST, null);
        Type type = new TypeToken<ArrayList<Transaction>>() {}.getType();
        transactionList = gson.fromJson(json, type);

        if (transactionList == null) {
            transactionList = new ArrayList<>();
        }
    }

    private String formatRupiah(double number) {
        Locale localeID = new Locale("in", "ID");
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(localeID);
        return formatRupiah.format(number);
    }
}