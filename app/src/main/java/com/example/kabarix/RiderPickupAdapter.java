package com.example.kabarix;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class RiderPickupAdapter extends RecyclerView.Adapter<RiderPickupAdapter.VH> {

    public interface OnPickupChangedListener {
        void onPickupChanged();
    }

    private final Context context;
    private final List<KabariXDataStore.PickupRequestModel> items;
    private final boolean showActions;
    private final OnPickupChangedListener listener;
    private final NumberFormat fmt = NumberFormat.getNumberInstance(Locale.US);

    public RiderPickupAdapter(Context context,
                              List<KabariXDataStore.PickupRequestModel> items,
                              boolean showActions,
                              OnPickupChangedListener listener) {
        this.context = context;
        this.items = items;
        this.showActions = showActions;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_rider_pickup, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        KabariXDataStore.PickupRequestModel req = items.get(position);

        h.txtReqId.setText("Pickup #" + req.requestId + " • " + req.status);
        h.txtCustInfo.setText(req.customerName + " (" + req.customerPhone + ")");
        h.txtItems.setText(req.itemsSummary);
        h.txtAddress.setText("📍 " + req.pickupAddress);

        int amount = "Completed".equalsIgnoreCase(req.status) ? req.finalAmount : req.estAmount;
        int commission = (int) Math.round(amount * 0.10);
        String extra = "Completed".equalsIgnoreCase(req.status) && !req.factoryName.isEmpty()
                ? "  •  " + req.factoryName
                : "";
        h.txtAmount.setText("Rs. " + fmt.format(amount) + "  •  10%: Rs. " + fmt.format(commission) + extra);

        if (!showActions) {
            h.btnAccept.setVisibility(View.GONE);
            h.btnComplete.setVisibility(View.GONE);
            return;
        }

        if ("Pending".equalsIgnoreCase(req.status)) {
            h.btnAccept.setVisibility(View.VISIBLE);
            h.btnComplete.setVisibility(View.GONE);
            h.btnAccept.setOnClickListener(v -> {
                KabariXDataStore.UserModel rider = KabariXDataStore.currentUser;
                req.status = "Accepted";
                req.riderName = rider != null ? rider.name : "Ahmed Khan";
                req.riderVehicle = rider != null ? rider.vehicleNo : "Suzuki Loader - KHI-4821";
                KabariXDataStore.db(context).completePickup(req);
                Toast.makeText(context, "Pickup #" + req.requestId + " Accepted!", Toast.LENGTH_SHORT).show();
                if (listener != null) listener.onPickupChanged();
            });
        } else if ("Accepted".equalsIgnoreCase(req.status)) {
            h.btnAccept.setVisibility(View.GONE);
            h.btnComplete.setVisibility(View.VISIBLE);
            h.btnComplete.setOnClickListener(v -> showWeighDialog(req));
        } else {
            h.btnAccept.setVisibility(View.GONE);
            h.btnComplete.setVisibility(View.GONE);
        }
    }

    private void showWeighDialog(KabariXDataStore.PickupRequestModel req) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_weigh_complete, null);
        TextView txtHeader = view.findViewById(R.id.txtWeighHeader);
        EditText etActualWeight = view.findViewById(R.id.etActualWeight);
        EditText etFinalAmount = view.findViewById(R.id.etFinalAmount);
        Spinner spinnerFactory = view.findViewById(R.id.spinnerFactory);

        txtHeader.setText("Pickup #" + req.requestId + " • " + req.customerName);
        etActualWeight.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etFinalAmount.setInputType(InputType.TYPE_CLASS_NUMBER);
        etActualWeight.setText(String.valueOf(req.estWeightKg));
        etFinalAmount.setText(String.valueOf(req.estAmount));
        spinnerFactory.setAdapter(new ArrayAdapter<>(context, android.R.layout.simple_spinner_dropdown_item, KabariXDataStore.factories));

        new AlertDialog.Builder(context)
                .setTitle("Weigh Scrap & Complete Pickup")
                .setView(view)
                .setPositiveButton("Confirm & Save SQLite", (d, w) -> {
                    double actualKg = req.estWeightKg;
                    int finalRs = req.estAmount;
                    try {
                        actualKg = Double.parseDouble(etActualWeight.getText().toString().trim());
                        finalRs = Integer.parseInt(etFinalAmount.getText().toString().trim());
                    } catch (Exception ignored) {
                    }

                    KabariXDataStore.UserModel rider = KabariXDataStore.currentUser;
                    req.actualWeightKg = actualKg;
                    req.finalAmount = finalRs;
                    req.status = "Completed";
                    req.riderName = rider != null ? rider.name : "Ahmed Khan";
                    req.riderVehicle = rider != null ? rider.vehicleNo : "Suzuki Loader - KHI-4821";
                    req.factoryName = spinnerFactory.getSelectedItem().toString();
                    req.txnRef = req.paymentMethod.substring(0, Math.min(2, req.paymentMethod.length())).toUpperCase(Locale.US) + "-" + req.requestId;

                    KabariXDataStore.db(context).completePickup(req);
                    Toast.makeText(context, "Pickup #" + req.requestId + " Completed & Saved!", Toast.LENGTH_LONG).show();
                    if (listener != null) listener.onPickupChanged();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txtReqId, txtCustInfo, txtItems, txtAddress, txtAmount;
        MaterialButton btnAccept, btnComplete;

        VH(@NonNull View v) {
            super(v);
            txtReqId = v.findViewById(R.id.txtRiderReqId);
            txtCustInfo = v.findViewById(R.id.txtRiderCustInfo);
            txtItems = v.findViewById(R.id.txtRiderItems);
            txtAddress = v.findViewById(R.id.txtRiderAddress);
            txtAmount = v.findViewById(R.id.txtRiderAmount);
            btnAccept = v.findViewById(R.id.btnAcceptPickup);
            btnComplete = v.findViewById(R.id.btnCompletePickup);
        }
    }
}