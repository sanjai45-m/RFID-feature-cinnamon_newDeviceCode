//package com.UHF.scanlable.Login;
//
//import android.app.AlertDialog;
//import android.content.DialogInterface;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.EditText;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.annotation.NonNull;
//import androidx.core.content.ContextCompat;
//import androidx.recyclerview.widget.RecyclerView;
//
//
//import com.UHF.scanlable.Allvalues;
//import com.UHF.scanlable.api.area.AreaResponse;
//
//import java.util.List;
//
//public class AreaAdapter extends RecyclerView.Adapter<AreaAdapter.ViewHolder> {
//
//    private List<AreaResponse.Area> areaList; // Changed from List<String>
//    private RapidReadFragment context;
//    private static final int VIEW_TYPE_EMPTY = 0;
//    private static final int VIEW_TYPE_ITEM = 1;
//
//    public AreaAdapter(List<AreaResponse.Area> areaList, RapidReadFragment context) {
//        this.areaList = areaList;
//        this.context = context;
//    }
//
//    @Override
//    public int getItemViewType(int position) {
//        if (areaList.isEmpty()) {
//            return VIEW_TYPE_EMPTY;
//        } else {
//            return VIEW_TYPE_ITEM;
//        }
//    }
//
//    @NonNull
//    @Override
//    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        View view;
//        if (viewType == VIEW_TYPE_EMPTY) {
//            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.empty_list_item, parent, false);
//        } else {
//            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.floorvalues, parent, false);
//        }
//        return new ViewHolder(view);
//    }
//
//    @Override
//    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
//        if (getItemViewType(position) == VIEW_TYPE_EMPTY) {
//            holder.textView.setText("No areas available");
//            holder.circleAvatar.setVisibility(View.GONE); // Hide count when empty
//            holder.textView.setOnClickListener(null);
//        } else {
//            AreaResponse.Area area = areaList.get(position); // Get the Area object
//            holder.textView.setText(area.getAreaName());
//            // Check if the area is "Floor" and hide the circle avatar if true
//            if (area.getAreaName().equals("Floor") || area.getAreaName().contains("Floor")) {
//                holder.circleAvatar.setVisibility(View.GONE);
//            } else {
//                holder.circleAvatar.setText(String.valueOf(area.getAssetCount()));
//                holder.circleAvatar.setVisibility(View.VISIBLE);
//            }
//
////            holder.circleAvatar.setText(String.valueOf(area.getAssetCount())); // Set asset count
////            holder.circleAvatar.setVisibility(View.VISIBLE); // Make sure it's visible
//
//            holder.textView.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View view) {
//                    if (holder.textView.getText().toString().equals("Floor")) {
//                        Allvalues.area = "area";
//                        context.floor();
//                    } else {
//                        if (holder.textView.getText().toString().contains("Floor")) {
//                            Allvalues.area = "area";
//                            showAlertDialog(area.getAreaName());
//                        } else {
//                            Allvalues.Areanumber = area.getAreaName();
//                            Allvalues.area = "item";
//                            // Allow if assetCount is 0 or greater
//                            Allvalues.Areanumber = area.getAreaName();
//                            Allvalues.area = "item";
//                            Allvalues.assetCount = String.valueOf(area.getAssetCount()); // Store assetCount glob
//                            context.areaset("item");
//                        }
//                    }
//                }
//            });
//        }
//    }
//
//    @Override
//    public int getItemCount() {
//        if (areaList.isEmpty()) {
//            return 1;
//        } else {
//            return areaList.size();
//        }
//    }
//
//    private void showAlertDialog(String position) {
//        // Create an EditText for user input
//        final EditText input = new EditText(context.getActivity());
//        input.setHint("Enter Room Number");
//        input.setPadding(20, 20, 20, 20);
//        input.setBackgroundResource(R.drawable.edit_text_background);
//
//        // Create LayoutParams for EditText
//        ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(
//                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
//        input.setLayoutParams(layoutParams);
//
//        AlertDialog.Builder builder = new AlertDialog.Builder(context.getActivity());
//        builder.setTitle(position)
//                .setMessage("Please Enter the Room NO")
//                .setView(input)
//                .setPositiveButton("Submit", new DialogInterface.OnClickListener() {
//                    @Override
//                    public void onClick(DialogInterface dialog, int which) {
//                        String roomNumber = input.getText().toString().trim();
//                        if (!roomNumber.isEmpty()) {
//                            Allvalues.no = roomNumber;
//                            Allvalues.roomnumber = roomNumber;
//                            boolean isValid = context.validateRoom(roomNumber);
//                            if (isValid) {
//                                dialog.dismiss();
//                                context.areaset("area");
//                            } else {
//                                dialog.dismiss();
//                                Toast.makeText(context.getActivity(), "Invalid Room No", Toast.LENGTH_SHORT).show();
//                            }
//                        } else {
//                            Toast.makeText(context.getActivity(), "Room number cannot be empty", Toast.LENGTH_SHORT).show();
//                        }
//                    }
//                })
//                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
//                    @Override
//                    public void onClick(DialogInterface dialog, int which) {
//                        dialog.cancel();
//                    }
//                });
//
//        AlertDialog alertDialog = builder.create();
//        alertDialog.show();
//
//        // Customize the positive button
//        alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(ContextCompat.getColor(context.getActivity(), R.color.colorAccent));
//        // Customize the negative button
//        alertDialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(ContextCompat.getColor(context.getActivity(), R.color.colorAccent));
//
//        // Optionally, set a custom background for the dialog
//        if (alertDialog.getWindow() != null) {
//            alertDialog.getWindow().setBackgroundDrawableResource(R.drawable.dialog_background);
//        }
//    }
//
//    public static class ViewHolder extends RecyclerView.ViewHolder {
//        TextView textView;
//        TextView circleAvatar;
//
//        public ViewHolder(@NonNull View itemView) {
//            super(itemView);
//            textView = itemView.findViewById(R.id.textView);
//            circleAvatar = itemView.findViewById(R.id.circleAvatar);
//        }
//    }
//}
