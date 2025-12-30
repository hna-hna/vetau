package com.example.vetau.my_adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vetau.DAO.TripsDAO;
import com.example.vetau.R;
import com.example.vetau.SeatSelectionActivity;
import com.example.vetau.interfaces.UserSearchRVInterface;

import java.util.ArrayList;

public class SearchUserAdapter extends RecyclerView.Adapter<SearchUserAdapter.MyViewHolder> {

    Context context;
    ArrayList<TripsDAO> tripsDAOS;

    UserSearchRVInterface userSearchRVInterface;

    public SearchUserAdapter(Context context, ArrayList<TripsDAO> tripsDAOS, UserSearchRVInterface userSearchRVInterface) {
        this.context = context;
        this.tripsDAOS = tripsDAOS;
        this.userSearchRVInterface = userSearchRVInterface;
    }

    @NonNull
    @Override
    public SearchUserAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.items_trips_user, parent, false);
        return new SearchUserAdapter.MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull SearchUserAdapter.MyViewHolder holder, int position) {
        TripsDAO trip = tripsDAOS.get(position);

        holder.tvStart.setText(trip.getTrips().getStartStation());
        holder.tvEnd.setText(trip.getTrips().getEndStation());
        holder.tvTrain.setText(trip.getTrips().getTrain());

        String dateString = trip.getTrips().getDate() + " - " + trip.getTrips().getTime();
        holder.tvDate.setText(dateString);

        holder.tvPrice.setText(String.valueOf(trip.getTrips().getPrice()));

        holder.btPre.setOnClickListener(v -> {
            // Logic hiện tại của nút PRESERVE (ẩn nút PRESERVE, hiện nút Cancel và gọi interface)
            holder.btCancel.setVisibility(View.VISIBLE);
            holder.btPre.setVisibility(View.GONE);
            userSearchRVInterface.addUserToTrip(position); // Giả định đây là một thao tác đồng bộ hoặc không chặn

            // === BẮT ĐẦU: Logic chuyển sang SeatSelectionActivity ===
            Intent intent = new Intent(context, SeatSelectionActivity.class);

            // Đính kèm dữ liệu của chuyến tàu vào Intent
            // Đảm bảo các phương thức getTrips().get...() trả về dữ liệu đúng
            intent.putExtra("train_id", trip.getDocumentID()); // Giả định Trips object có phương thức getId()
            intent.putExtra("start_location", trip.getTrips().getStartStation());
            intent.putExtra("end_location", trip.getTrips().getEndStation());
            intent.putExtra("train_name", trip.getTrips().getTrain());
            intent.putExtra("date", trip.getTrips().getDate()); // Truyền ngày
            intent.putExtra("time", trip.getTrips().getTime()); // Truyền giờ
            intent.putExtra("price_per_seat", trip.getTrips().getPrice()); // Giá cơ bản/ghế

            Log.e("na - trips adapter", trip.getTrips().getId());

            // SeatSelectionActivity
            context.startActivity(intent);
            // === KẾT THÚC: Logic chuyển sang SeatSelectionActivity ===
        });

        holder.btCancel.setOnClickListener(v -> {
            holder.btCancel.setVisibility(View.GONE);
            holder.btPre.setVisibility(View.VISIBLE);
            userSearchRVInterface.cancelToTrip(position);
        });
    }

    @Override
    public int getItemCount() {
        return tripsDAOS.size();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder{
        TextView tvStart , tvEnd, tvTrain, tvDate, tvPrice;
        Button btPre, btCancel;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStart = itemView.findViewById(R.id.tv_iU_start);
            tvEnd = itemView.findViewById(R.id.tv_iU_end);
            tvTrain = itemView.findViewById(R.id.tv_iU_train);
            tvDate = itemView.findViewById(R.id.tv_iU_date);
            tvPrice = itemView.findViewById(R.id.tv_iU_price);
            btPre = itemView.findViewById(R.id.bt_iU_preserve);
            btCancel = itemView.findViewById(R.id.bt_iU_cancel);
        }
    }
}
