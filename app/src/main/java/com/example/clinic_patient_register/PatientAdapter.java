package com.example.clinic_patient_register;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PatientAdapter extends RecyclerView.Adapter<PatientAdapter.PatientViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Patient patient);
    }

    private final List<Patient> patientList;
    private OnItemClickListener listener;

    public PatientAdapter(List<Patient> patientList) {
        this.patientList = patientList;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public PatientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);

        return new PatientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PatientViewHolder holder, int position) {
        Patient patient = patientList.get(position);
        Context context = holder.itemView.getContext();

        String titleText = context.getString(
                R.string.patient_title_format,
                patient.getPatientId(),
                patient.getFullName()
        );
        holder.title.setText(titleText);

        String statusText = context.getString(
                patient.isAdmitted() ? R.string.status_admitted : R.string.status_not_admitted
        );
        String detailsText = context.getString(
                R.string.patient_details_format,
                patient.getGender(),
                patient.getAge(),
                patient.getWard(),
                statusText
        );
        holder.details.setText(detailsText);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(patient);
            }
        });
    }

    @Override
    public int getItemCount() {
        return patientList.size();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void updatePatients(List<Patient> newPatients) {
        patientList.clear();
        patientList.addAll(newPatients);
        notifyDataSetChanged();
    }

    public static class PatientViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView details;

        public PatientViewHolder(@NonNull View itemView) {
            super(itemView);

            title = itemView.findViewById(android.R.id.text1);
            details = itemView.findViewById(android.R.id.text2);
        }
    }
}
