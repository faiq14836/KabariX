package com.example.kabarix;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CustomerPickupAdapter extends RecyclerView.Adapter<CustomerPickupAdapter.PickupViewHolder> {

    Context context;
    List<KabariXDataStore.PickupRequestModel> list;
    Runnable onListChanged;
    NumberFormat fmt = NumberFormat.getNumberInstance(Locale.US);

    public CustomerPickupAdapter(Context context, List<KabariXDataStore.PickupRequestModel> list, Runnable onListChanged) {
        this.context = context;
        this.list = list;
        this.onListChanged = onListChanged;
    }

    @NonNull
    @Override
    public PickupViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_customer_pickup, parent, false);
        return new PickupViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull PickupViewHolder holder, int position) {
        KabariXDataStore.PickupRequestModel req = list.get(position);

        holder.txtReqId.setText("Pickup #" + req.requestId);
        holder.txtReqDate.setText(req.dateTime);
        holder.txtReqStatus.setText(req.status);
        holder.txtReqItems.setText(req.itemsSummary);
        holder.txtReqAddress.setText("📍 " + req.pickupAddress + " • " + req.customerPhone);
        holder.txtReqPaymentBadge.setText(req.paymentMethod);

        int displayAmount = req.status.equals("Completed") ? req.finalAmount : req.estAmount;
        holder.txtReqAmount.setText((req.status.equals("Completed") ? "Paid: Rs. " : "Est. Rs. ") + fmt.format(displayAmount));
        String riderLabel = (req.riderName == null || req.riderName.trim().isEmpty()) ? "Searching for Rider..." : req.riderName;
        String factoryLabel = (req.factoryName == null || req.factoryName.trim().isEmpty()) ? "Not Dispatched Yet" : req.factoryName;
        holder.txtReqRiderFactory.setText("🚚 " + riderLabel + "  •  🏭 " + factoryLabel);

        int green = Color.parseColor("#10B981");
        int amber = Color.parseColor("#047857");
        int blue = Color.parseColor("#059669");
        int red = Color.parseColor("#DC2626");
        int gray = Color.parseColor("#CBD5E1");

        if (req.status.equalsIgnoreCase("Completed")) {
            holder.txtReqStatus.setTextColor(Color.parseColor("#065F46"));
            holder.viewStatusDot.setBackgroundTintList(ColorStateList.valueOf(green));
            setTimeline(holder, green, green, green, green, green);

            holder.btnReqAction.setVisibility(View.VISIBLE);
            holder.btnReqAction.setText("🧾 View Verified Receipt");
            holder.btnReqAction.setTextColor(Color.parseColor("#0B6E4F"));
            holder.btnReqAction.setStrokeColor(ColorStateList.valueOf(green));
            holder.btnReqAction.setOnClickListener(v -> showDigitalReceipt(req));

        } else if (req.status.equalsIgnoreCase("Accepted")) {
            holder.txtReqStatus.setTextColor(blue);
            holder.viewStatusDot.setBackgroundTintList(ColorStateList.valueOf(blue));
            setTimeline(holder, green, green, blue, gray, gray);
            holder.btnReqAction.setVisibility(View.GONE);

        } else if (req.status.equalsIgnoreCase("Pending")) {
            holder.txtReqStatus.setTextColor(amber);
            holder.viewStatusDot.setBackgroundTintList(ColorStateList.valueOf(green));
            setTimeline(holder, green, gray, gray, gray, gray);

            holder.btnReqAction.setVisibility(View.VISIBLE);
            holder.btnReqAction.setText("Cancel Request");
            holder.btnReqAction.setTextColor(red);
            holder.btnReqAction.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#FCA5A5")));
            holder.btnReqAction.setOnClickListener(v -> {
                req.status = "Cancelled";
                KabariXDataStore.db(context).updatePickupStatus(req.requestId, "Cancelled");
                Toast.makeText(context, "Pickup #" + req.requestId + " Cancelled", Toast.LENGTH_SHORT).show();
                if (onListChanged != null) onListChanged.run();
            });

        } else {
            holder.txtReqStatus.setTextColor(red);
            holder.viewStatusDot.setBackgroundTintList(ColorStateList.valueOf(red));
            setTimeline(holder, red, gray, gray, gray, gray);
            holder.btnReqAction.setVisibility(View.GONE);
        }
    }

    private void setTimeline(PickupViewHolder h, int d1, int l1, int d2, int l2, int d3) {
        h.stepDot1.setBackgroundTintList(ColorStateList.valueOf(d1));
        h.stepLine1.setBackgroundColor(l1);
        h.stepDot2.setBackgroundTintList(ColorStateList.valueOf(d2));
        h.stepLine2.setBackgroundColor(l2);
        h.stepDot3.setBackgroundTintList(ColorStateList.valueOf(d3));
    }

    private void showDigitalReceipt(KabariXDataStore.PickupRequestModel req) {
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_digital_receipt, null);

        TextView txtRecAmount = dialogView.findViewById(R.id.txtRecAmount);
        TextView txtRecIdDate = dialogView.findViewById(R.id.txtRecIdDate);
        TextView txtRecCustomer = dialogView.findViewById(R.id.txtRecCustomer);
        TextView txtRecAddress = dialogView.findViewById(R.id.txtRecAddress);
        TextView txtRecItems = dialogView.findViewById(R.id.txtRecItems);
        TextView txtRecWeights = dialogView.findViewById(R.id.txtRecWeights);
        TextView txtRecPayment = dialogView.findViewById(R.id.txtRecPayment);
        TextView txtRecRider = dialogView.findViewById(R.id.txtRecRider);
        TextView txtRecFactory = dialogView.findViewById(R.id.txtRecFactory);
        MaterialButton btnCopyReceipt = dialogView.findViewById(R.id.btnCopyReceipt);

        txtRecAmount.setText("Rs. " + fmt.format(req.finalAmount));
        txtRecIdDate.setText("Receipt #KBX-" + req.requestId + " • " + req.dateTime);
        txtRecCustomer.setText("Customer: " + req.customerName + " (" + req.customerPhone + ")");
        txtRecAddress.setText("Pickup Address: " + req.pickupAddress);
        txtRecItems.setText("Scrap Items: " + req.itemsSummary);
        txtRecWeights.setText("Estimated: " + req.estWeightKg + " kg  |  Verified Scale: " + req.actualWeightKg + " kg");
        txtRecPayment.setText("Payment: " + req.paymentMethod + "  •  Txn Ref: " + req.txnRef);
        txtRecRider.setText("Collector Rider: " + req.riderName + " (" + req.riderVehicle + ")");
        txtRecFactory.setText("🏭 Dispatched To: " + req.factoryName);

        String shareText = "KabariX Official Receipt #KBX-" + req.requestId
                + "\nCustomer: " + req.customerName + " (" + req.customerPhone + ")"
                + "\nItems: " + req.itemsSummary
                + "\nVerified Weight: " + req.actualWeightKg + " kg"
                + "\nPaid: Rs. " + fmt.format(req.finalAmount) + " via " + req.paymentMethod + " (" + req.txnRef + ")"
                + "\nFactory: " + req.factoryName;

        btnCopyReceipt.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("KabariX Receipt", shareText);
            if (clipboard != null) clipboard.setPrimaryClip(clip);
            Toast.makeText(context, "Receipt copied!", Toast.LENGTH_SHORT).show();
        });

        new AlertDialog.Builder(context)
                .setView(dialogView)
                .setPositiveButton("Done", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class PickupViewHolder extends RecyclerView.ViewHolder {
        TextView txtReqId, txtReqDate, txtReqStatus, txtReqItems, txtReqAddress, txtReqAmount, txtReqPaymentBadge, txtReqRiderFactory;
        View viewStatusDot, stepDot1, stepLine1, stepDot2, stepLine2, stepDot3;
        MaterialButton btnReqAction;

        public PickupViewHolder(@NonNull View itemView) {
            super(itemView);
            txtReqId = itemView.findViewById(R.id.txtReqId);
            txtReqDate = itemView.findViewById(R.id.txtReqDate);
            txtReqStatus = itemView.findViewById(R.id.txtReqStatus);
            txtReqItems = itemView.findViewById(R.id.txtReqItems);
            txtReqAddress = itemView.findViewById(R.id.txtReqAddress);
            txtReqAmount = itemView.findViewById(R.id.txtReqAmount);
            txtReqPaymentBadge = itemView.findViewById(R.id.txtReqPaymentBadge);
            txtReqRiderFactory = itemView.findViewById(R.id.txtReqRiderFactory);
            viewStatusDot = itemView.findViewById(R.id.viewStatusDot);
            stepDot1 = itemView.findViewById(R.id.stepDot1);
            stepLine1 = itemView.findViewById(R.id.stepLine1);
            stepDot2 = itemView.findViewById(R.id.stepDot2);
            stepLine2 = itemView.findViewById(R.id.stepLine2);
            stepDot3 = itemView.findViewById(R.id.stepDot3);
            btnReqAction = itemView.findViewById(R.id.btnReqAction);
        }
    }
}