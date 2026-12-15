package com.example.doctorapp_ttjs;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.ArrayList;

public class FamilyMemberAdapter extends ArrayAdapter<FamilyMember> {

    private final Context context;
    private final ArrayList<FamilyMember> familyMembers;

    public FamilyMemberAdapter(@NonNull Context context, @NonNull ArrayList<FamilyMember> familyMembers) {
        super(context, -1, familyMembers);
        this.context = context;
        this.familyMembers = familyMembers;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View rowView = inflater.inflate(R.layout.family_member_row, parent, false);

        TextView tvUserInitials = rowView.findViewById(R.id.tvUserInitials);
        TextView tvUserName = rowView.findViewById(R.id.tvUserName);
        TextView tvUserFamily = rowView.findViewById(R.id.tvUserFamily);
        TextView tvUserWeight = rowView.findViewById(R.id.tvUserWeight);
        TextView tvUserHeight = rowView.findViewById(R.id.tvUserHeight);
        TextView tvUserPhone = rowView.findViewById(R.id.tvUserPhone);
        TextView tvUserDOB = rowView.findViewById(R.id.tvUserDOB);

        FamilyMember member = familyMembers.get(position);

        String[] nameParts = member.getName().split(" ");
        String initials = "";
        for (String part : nameParts) {
            if (!part.isEmpty()) {
                initials += part.charAt(0);
            }
        }

        tvUserInitials.setText(initials.toUpperCase());
        tvUserName.setText(member.getName());
        tvUserFamily.setText(member.getRelation());
        tvUserWeight.setText("⚖️ " + (member.getWeight().isEmpty() ? "N/A" : member.getWeight() + " kg"));
        tvUserHeight.setText("📏 " + (member.getHeight().isEmpty() ? "N/A" : member.getHeight()));
        tvUserPhone.setText("📞 " + member.getPhone());
        tvUserDOB.setText("🎂 " + member.getDateOfBirth());


        return rowView;
    }


}
