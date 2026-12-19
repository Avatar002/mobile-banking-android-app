package com.example.banque_du_caire_mobile_application;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying transactions in a RecyclerView.
 */
public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {
    private static final int CARD_MARGIN = 32; // 8dp
    private static final int CARD_RADIUS = 48; // 12dp
    private static final int CARD_ELEVATION = 8; // 2dp
    private static final int CONTENT_PADDING = 64; // 16dp
    private static final int ROW_MARGIN = 32; // 8dp
    private static final int TEXT_SIZE = 16;
    private static final int LABEL_MARGIN = 32; // 8dp
    
    private final List<TransactionRecord> transactions;
    private final Context context;

    public TransactionAdapter(List<TransactionRecord> transactions) {
        this.transactions = transactions;
        this.context = null; // Will be set in onCreateViewHolder
    }

    @Override
    public TransactionViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Context context = parent.getContext();
        
        // Create CardView
        CardView cardView = new CardView(context);
        CardView.LayoutParams cardParams = new CardView.LayoutParams(
            CardView.LayoutParams.MATCH_PARENT,
            CardView.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(CARD_MARGIN, CARD_MARGIN, CARD_MARGIN, CARD_MARGIN);
        cardView.setLayoutParams(cardParams);
        cardView.setRadius(CARD_RADIUS);
        cardView.setCardElevation(CARD_ELEVATION);

        // Create main LinearLayout
        LinearLayout mainLayout = new LinearLayout(context);
        LinearLayout.LayoutParams mainParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        mainLayout.setLayoutParams(mainParams);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(CONTENT_PADDING, CONTENT_PADDING, CONTENT_PADDING, CONTENT_PADDING);
        mainLayout.setBackgroundColor(0xFFF37533); // #F37533

        // Add Date Row
        LinearLayout dateRow = createRow(context);
        dateRow.addView(createLabel(context, "Date:"));
        TextView dateValue = createValue(context);
        dateRow.addView(dateValue);
        mainLayout.addView(dateRow);

        // Add Amount Row
        LinearLayout amountRow = createRow(context);
        amountRow.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        ((LinearLayout.LayoutParams) amountRow.getLayoutParams()).topMargin = ROW_MARGIN;
        amountRow.addView(createLabel(context, "Amount:"));
        TextView amountValue = createValue(context);
        amountRow.addView(amountValue);
        mainLayout.addView(amountRow);

        // Add Description Row
        LinearLayout descRow = createRow(context);
        descRow.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        ((LinearLayout.LayoutParams) descRow.getLayoutParams()).topMargin = ROW_MARGIN;
        descRow.addView(createLabel(context, "Description:"));
        TextView descValue = createValue(context);
        descRow.addView(descValue);
        mainLayout.addView(descRow);

        cardView.addView(mainLayout);
        
        return new TransactionViewHolder(cardView, dateValue, amountValue, descValue);
    }

    private LinearLayout createRow(Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        return row;
    }

    private TextView createLabel(Context context, String text) {
        TextView label = new TextView(context);
        label.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        label.setText(text);
        label.setTextColor(0xFFFFFFFF); // White color
        label.setTextSize(TEXT_SIZE);
        label.setTypeface(null, android.graphics.Typeface.BOLD);
        return label;
    }

    private TextView createValue(Context context) {
        TextView value = new TextView(context);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1
        );
        params.setMarginStart(LABEL_MARGIN);
        value.setLayoutParams(params);
        value.setGravity(android.view.Gravity.END);
        value.setTextColor(0xFFFFFFFF); // White color
        value.setTextSize(TEXT_SIZE);
        return value;
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        TransactionRecord transaction = transactions.get(position);
        holder.dateTextView.setText(transaction.getDate());
        holder.descriptionTextView.setText(transaction.getReason());
        holder.amountTextView.setText(String.format(Locale.getDefault(), "%.2f EGP", transaction.getAmount()));
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    public void updateTransactions(List<TransactionRecord> newTransactions) {
        this.transactions.clear();
        this.transactions.addAll(newTransactions);
        notifyDataSetChanged();
    }

    static class TransactionViewHolder extends RecyclerView.ViewHolder {
        final TextView dateTextView;
        final TextView amountTextView;
        final TextView descriptionTextView;

        TransactionViewHolder(View itemView, TextView dateView, TextView amountView, TextView descView) {
            super(itemView);
            dateTextView = dateView;
            amountTextView = amountView;
            descriptionTextView = descView;
        }
    }
} 