package rule.breaker;

import android.content.Context;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.HashMap;
import java.util.List;


public class ComplaintAdapter extends RecyclerView.Adapter<ComplaintAdapter.ItemViewHolder> {

    private List<HashMap> mItemList;
    private Context mcontext;

    public ComplaintAdapter(@NonNull List<HashMap> ItemList, Context context) {
        this.mItemList = ItemList;
        this.mcontext = context;
    }

    @NonNull
    @Override
    public ComplaintAdapter.ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.complaint_item, parent, false);
        return new ComplaintAdapter.ItemViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull final ComplaintAdapter.ItemViewHolder holder, final int position) {

        // Retrieve reach product from cart one by one
        final HashMap item = mItemList.get(position);

        if (item.get("complaint").toString().equals("FIR Complaint")) {
            holder.complaint_type.setText(item.get("complaint").toString());
            holder.date.setText(item.get("date").toString().split("GMT")[0].toString());
            holder.desc.setText(item.get("description").toString());
            holder.reward.setText(" " + item.get("reward").toString() + " Rs.");
            ((TextView) holder.itemView.findViewById(R.id.txt_status)).setText(item.get("status").toString());
        } else {
            holder.complaint_type.setText(item.get("complaint").toString());
            holder.date.setText(item.get("date").toString().split("GMT")[0].toString());
            holder.desc.setText(item.get("description").toString());
            holder.reward.setText(" " + item.get("reward").toString() + " Rs.");
            ((TextView) holder.itemView.findViewById(R.id.txt_status)).setText(item.get("status").toString());
        }


    }// End of binder function

    @Override
    public int getItemCount() {
        return mItemList.size();
    }


    public class ItemViewHolder extends RecyclerView.ViewHolder {

        private TextView complaint_type, date, desc, reward;

        public ItemViewHolder(@NonNull View itemView) {

            super(itemView);
            complaint_type = itemView.findViewById(R.id.complainr_type);
            date = itemView.findViewById(R.id.date);
            desc = itemView.findViewById(R.id.txt_desc);
            reward = itemView.findViewById(R.id.txt_reward);
        }

    }
}
