package rule.breaker.rto;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.StrictMode;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import rule.breaker.GMailSender;
import rule.breaker.ImageLoadTask;
import rule.breaker.LoginActivity;
import rule.breaker.R;


public class PendingOrderTransactionAdapter extends RecyclerView.Adapter<PendingOrderTransactionAdapter.ItemViewHolder> {

    private ArrayList<Map> mItemList;
    private Context mcontext;
    private String user;


    public PendingOrderTransactionAdapter(@NonNull ArrayList<Map> ItemList, Context context, String user) {
        this.mItemList = ItemList;
        this.user = user;
        this.mcontext = context;

        if (mItemList.isEmpty()) {
            Toast.makeText(mcontext, "No Data Found", Toast.LENGTH_LONG).show();
        }
    }


    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.pending_order_transaction_items, parent, false);
        return new ItemViewHolder(view);
    }


    @RequiresApi(api = Build.VERSION_CODES.N)
    @Override
    public void onBindViewHolder(@NonNull final ItemViewHolder holder, int position) {

        try {

//            if (user.equalsIgnoreCase("crdAcceptRequest") || user.equalsIgnoreCase("crdViewRequests")) {
//                holder.img.setBackground(null);
//                holder.img.setBackgroundResource(0);
//                holder.img.setBackgroundResource(R.drawable.request);
//                holder.img.setImageDrawable(ContextCompat.getDrawable(mcontext, R.drawable.request));
//            }


            final Map item = mItemList.get(position);
            setProductImage(holder.img, item.get("img").toString());

            holder.pickup_location.setText(item.get("address").toString());
            holder.txt_date.setText(item.get("date").toString().split("GMT")[0].toString());
            holder.fir_status.setText(item.get("status").toString());
            holder.fir_type.setText(item.get("complaint").toString());

            if (item.get("complaint").toString().equalsIgnoreCase("Traffic Complaint")) {
                holder.txt_description.setText(item.get("description").toString() + "\nRule Break: " + item.get("rule"));
            } else {
                holder.txt_description.setText(item.get("description").toString() + "\nEmergency: " + item.get("emergency"));
            }

            if (item.get("status").equals("In Progress")) {
                holder.itemView.findViewById(R.id.buttons).setVisibility(View.VISIBLE);
            }


            if (item.get("status").equals("In Progress") == false) {
                holder.itemView.findViewById(R.id.completed_status).setVisibility(View.VISIBLE);

                ((TextView) holder.itemView.findViewById(R.id.completed_status)).setText(
                        "Status: " + item.get("status") + "\nReward: " + item.get("reward") + " Rs."
                );
            }


            holder.crdApprove.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showRewardDialog(item);
                }
            });

            holder.view_map.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Uri mapUri = Uri.parse("geo:0,0?q=" + Uri.encode(item.get("address").toString()));
                    Intent mapIntent = new Intent(Intent.ACTION_VIEW, mapUri);
                    mapIntent.setPackage("com.google.android.apps.maps");
                    mapIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    mcontext.startActivity(mapIntent);
                }
            });


            holder.btnReject.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    HashMap<String, Object> update = new HashMap<>();
                    update.put("status", "Rejected");
                    update.put("reward", "0");
                    FirebaseDatabase.getInstance().getReference().child("complaint").child(String.valueOf(item.get("key"))).updateChildren(update);
                    Toast.makeText(mcontext.getApplicationContext(), "Updated Successfully", Toast.LENGTH_LONG).show();


                }
            });

//            if (user.equalsIgnoreCase("crdViewRequests") || user.equalsIgnoreCase("crdViewRation")) {
//                holder.crdApprove.setVisibility(View.GONE);
//                holder.view_map.setText(View.GONE);
//            }


            if (user.equalsIgnoreCase("user")) {
                holder.itemView.findViewById(R.id.buttons).setVisibility(View.GONE);
            }

        } catch (
                Exception e) {
            Log.e("Error", e.toString());
        }


    }

    public void setProductImage(ImageView product_img, String imageName) {


        if (imageName.contains("htt")) {
            new ImageLoadTask(imageName, product_img).execute();
        } else if (imageName.contains(".jpg")) {
            product_img.setImageResource(mcontext.getResources().getIdentifier((String) imageName.toLowerCase().replace(" ", "_").replace(".jpg", ""), "raw", mcontext.getPackageName()));
        } else if (imageName.contains(".jpeg")) {
            product_img.setImageResource(mcontext.getResources().getIdentifier((String) imageName.toLowerCase().replace(" ", "_").replace(".jpeg", ""), "raw", mcontext.getPackageName()));
        } else if (imageName.contains(".png")) {
            product_img.setImageResource(mcontext.getResources().getIdentifier((String) imageName.toLowerCase().replace(" ", "_").replace(".png", ""), "raw", mcontext.getPackageName()));
        }

    }

    @Override
    public int getItemCount() {
        return mItemList.size();
    }


    public class ItemViewHolder extends RecyclerView.ViewHolder {

        private TextView txt_date, fir_type, fir_status, txt_description, pickup_location;
        private Button crdApprove, btnReject;
        private Button view_map;
        private ImageView img;


        public ItemViewHolder(View itemView) {
            super(itemView);
            txt_date = itemView.findViewById(R.id.fir_date);
            fir_type = itemView.findViewById(R.id.fir_type);
            fir_status = itemView.findViewById(R.id.fir_status);
            txt_description = itemView.findViewById(R.id.fir_description);
            pickup_location = itemView.findViewById(R.id.pickup_location);
            crdApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
            view_map = itemView.findViewById(R.id.view_map);
            img = itemView.findViewById(R.id.fir_img);


        }

    }

    private void showRewardDialog(Map item) {

        final Dialog dialog = new Dialog(this.mcontext);
        dialog.setContentView(R.layout.dialog_reward_amount);
        dialog.setCancelable(false);
        dialog.show();

        EditText address_edt = dialog.findViewById(R.id.addres);
        address_edt.setText(item.get("reward")+"");
        dialog.findViewById(R.id.submit1).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (address_edt.getText().toString().isEmpty()) {
                    Toast.makeText(mcontext.getApplicationContext(), "Invalid amount number", Toast.LENGTH_LONG).show();
                } else {

                    String amount = address_edt.getText().toString();

                    if (Integer.parseInt(amount) >= 5000) {
                        Toast.makeText(mcontext, "Please enter valid amount max reward is 5000 only", Toast.LENGTH_LONG).show();
                    } else {

                        HashMap<String, Object> update = new HashMap<>();
                        update.put("status", "Completed");
                        update.put("reward", amount);
                        FirebaseDatabase.getInstance().getReference().child("complaint").child(String.valueOf(item.get("key"))).updateChildren(update);
                        dialog.dismiss();
                        Toast.makeText(mcontext.getApplicationContext(), "Updated Successfully", Toast.LENGTH_LONG).show();


                        if (item.get("complaint").equals("Traffic Complaint")) {
                            sendMail("Your Traffic Chalan of " + item.get("date").toString(),
                                    "On " + item.get("date") + " you have break the traffic " + item.get("rule") + " due you that you have to pay 500 Rs as a penalty Please check the below picture " + item.get("img").toString());
                        }


                    }

                }
            }
        });


        dialog.findViewById(R.id.btn_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                dialog.cancel();
            }
        });

    }


    public void sendMail(String subject, String body) {


        // Show Loading Dialog
        final ProgressDialog progressDialog = new ProgressDialog(mcontext);
        progressDialog.setMessage("Pls wait ....... Sending Chalan to victim");
        progressDialog.setCancelable(false);
        progressDialog.show();

        GMailSender sender = new GMailSender("YOUR_EMAIL@gmail.com", "YOUR_APP_PASSWORD");

        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.

                Builder().permitAll().build();

        StrictMode.setThreadPolicy(policy);


        try {
            String otp = String.format("%04d", 0300);
            sender.sendMail(subject, body, "YOUR_EMAIL@gmail.com", "RECIPIENT_EMAIL@gmail.com");
            Toast.makeText(mcontext, "Chalan has send successfully", Toast.LENGTH_SHORT).show();
            progressDialog.dismiss();
            progressDialog.cancel();
        } catch (Exception e) {
            Toast.makeText(mcontext, "Chalan send failed try again", Toast.LENGTH_SHORT).show();
            progressDialog.dismiss();
            progressDialog.cancel();
            Log.e("Error ", e.toString());
        }


    }


}
