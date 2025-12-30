package com.example.vetau.my_adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vetau.R;
import com.example.vetau.model.Seat;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SeatAdapter extends RecyclerView.Adapter<SeatAdapter.SeatViewHolder> {

    private List<Seat> seatList;
    private Context context;
    private Set<Seat> selectedSeats; // Tập hợp để lưu trữ các ghế đã chọn
    private int maxSelection = 5; // Giới hạn số ghế được chọn (ví dụ: tối đa 5 ghế)

    // Interface để giao tiếp ngược lại với Activity
    public interface OnSeatClickListener {
        void onSeatClick(Seat seat, int position);
        void onSelectionChanged(Set<Seat> currentlySelectedSeats);
    }

    private OnSeatClickListener listener;

    public SeatAdapter(Context context, List<Seat> seatList, OnSeatClickListener listener) {
        this.context = context;
        this.seatList = seatList;
        this.selectedSeats = new HashSet<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public SeatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_seat, parent, false);
        return new SeatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SeatViewHolder holder, int position) {
        Seat currentSeat = seatList.get(position);
        holder.textViewSeatId.setText(currentSeat.getSeatId());

        // Cập nhật giao diện của ghế dựa trên trạng thái
        updateSeatView(holder.textViewSeatId, currentSeat.getStatus());

        // Xử lý sự kiện click vào ghế
        holder.textViewSeatId.setOnClickListener(v -> {
            // Không cho phép chọn hoặc bỏ chọn ghế đã bị chiếm
            if (currentSeat.getStatus() == Seat.STATUS_OCCUPIED) {
                Toast.makeText(context, "Ghế " + currentSeat.getSeatId() + " đã có người đặt.", Toast.LENGTH_SHORT).show();
                return; // Thoát khỏi hàm nếu ghế đã bị chiếm
            }

            if (currentSeat.getStatus() == Seat.STATUS_AVAILABLE) {
                // Nếu ghế có sẵn và người dùng chọn, kiểm tra giới hạn
                if (selectedSeats.size() < maxSelection) {
                    currentSeat.setStatus(Seat.STATUS_SELECTED);
                    selectedSeats.add(currentSeat);
                } else {
                    Toast.makeText(context, "Bạn chỉ có thể chọn tối đa " + maxSelection + " ghế.", Toast.LENGTH_SHORT).show();
                }
            } else if (currentSeat.getStatus() == Seat.STATUS_SELECTED) {
                // Nếu ghế đang được chọn, người dùng bấm lại để bỏ chọn
                currentSeat.setStatus(Seat.STATUS_AVAILABLE);
                selectedSeats.remove(currentSeat);
            }

            // Cập nhật lại giao diện của ghế đó
            notifyItemChanged(position); // Chỉ cập nhật item thay đổi để hiệu quả
            // Thông báo cho Activity biết danh sách ghế đã chọn đã thay đổi
            if (listener != null) {
                listener.onSelectionChanged(selectedSeats);
            }
        });
    }

    @Override
    public int getItemCount() {
        return seatList.size();
    }

    // Phương thức để cập nhật giao diện của TextView ghế dựa trên trạng thái
    private void updateSeatView(TextView textView, int status) {
        switch (status) {
            case Seat.STATUS_AVAILABLE:
                textView.setBackgroundResource(R.drawable.seat_available_background);
                textView.setTextColor(context.getResources().getColor(android.R.color.black));
                break;
            case Seat.STATUS_SELECTED:
                textView.setBackgroundResource(R.drawable.seat_selected_background);
                textView.setTextColor(context.getResources().getColor(android.R.color.white));
                break;
            case Seat.STATUS_OCCUPIED:
                textView.setBackgroundResource(R.drawable.seat_occupied_background);
                textView.setTextColor(context.getResources().getColor(android.R.color.black));
                break;
        }
    }

    // Lớp ViewHolder giữ các tham chiếu đến các view trong mỗi item
    public static class SeatViewHolder extends RecyclerView.ViewHolder {
        TextView textViewSeatId;

        public SeatViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewSeatId = itemView.findViewById(R.id.textViewSeatId);
        }
    }

    // Phương thức để lấy danh sách ghế đã chọn từ bên ngoài
    public Set<Seat> getSelectedSeats() {
        return new HashSet<>(selectedSeats); // Trả về một bản sao để tránh sửa đổi trực tiếp
    }
}
