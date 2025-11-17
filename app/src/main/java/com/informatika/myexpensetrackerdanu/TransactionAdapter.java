package com.informatika.myexpensetrackerdanu; // Pastikan package ini sesuai dengan proyek Anda

import static com.informatika.myexpensetrackerdanu.R.drawable.ic_restaurant;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private List<Transaction> transactionList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public TransactionAdapter(List<Transaction> transactionList) {
        this.transactionList = transactionList;
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction transaction = transactionList.get(position);
        holder.tvTransactionName.setText(transaction.getName());
        holder.tvNominal.setText(formatRupiah(transaction.getNominal()));
        holder.tvDate.setText(transaction.getDate());

        // Logika BARU untuk mengubah ikon berdasarkan kategori
        String category = transaction.getCategory();
        if (category.equalsIgnoreCase("Makanan")) {
            holder.ivCategoryIcon.setImageResource(ic_restaurant);
        } else if (category.equalsIgnoreCase("Transportasi")) {
            holder.ivCategoryIcon.setImageResource(R.drawable.ic_transport);
        } else if (category.equalsIgnoreCase("Hiburan")) {
            holder.ivCategoryIcon.setImageResource(R.drawable.ic_entertainment);
        } else if (category.equalsIgnoreCase("Kesehatan")) {
            holder.ivCategoryIcon.setImageResource(R.drawable.ic_health);
        } else {
            // Ikon default jika kategori tidak cocok
            holder.ivCategoryIcon.setImageResource(R.drawable.ic_shopping_basket);
        }
    }

    @Override
    public int getItemCount() {
        return transactionList.size();
    }

    public static class TransactionViewHolder extends RecyclerView.ViewHolder {
        // --- PERUBAHAN DI SINI ---
        ImageView ivCategoryIcon; // Menambahkan ImageView
        TextView tvTransactionName, tvNominal, tvDate;
        // TextView tvCategory DIHAPUS

        public TransactionViewHolder(@NonNull View itemView, final OnItemClickListener listener) {
            super(itemView);

            // --- DAN PERUBAHAN DI SINI ---
            ivCategoryIcon = itemView.findViewById(R.id.ivCategoryIcon); // Menambahkan referensi ke ImageView
            tvTransactionName = itemView.findViewById(R.id.tvTransactionName);
            tvNominal = itemView.findViewById(R.id.tvNominal);
            tvDate = itemView.findViewById(R.id.tvDate);
            // baris untuk tvCategory DIHAPUS

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onItemClick(position);
                    }
                }
            });
        }
    }

    private String formatRupiah(double number) {
        Locale localeID = new Locale("in", "ID");
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(localeID);
        // Menambahkan tanda minus untuk pengeluaran
        return "- " + formatRupiah.format(number);
    }
}