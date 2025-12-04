package com.example.fcolle1d308.UI;

import android.content.Context;
import android.content.Intent;
import android.text.Layout;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fcolle1d308.R;
import com.example.fcolle1d308.entities.Excursion;

import java.util.List;

public class ExcursionAdapter extends RecyclerView.Adapter<ExcursionAdapter.ExcursionViewHolder> {

    public class ExcursionViewHolder extends RecyclerView.ViewHolder {

        private final TextView excursionItemView;
        private final TextView excursionItemView2;
        public ExcursionViewHolder(View itemView) {
            super(itemView);
            excursionItemView = itemView.findViewById(R.id.textView3);
            excursionItemView2 = itemView.findViewById(R.id.textView4);
            itemView.setOnClickListener(view -> {
                    int position = getBindingAdapterPosition();
                    if(position == RecyclerView.NO_POSITION) return;
                    final Excursion current = eExcursions.get(position);
                    Intent intent = new Intent(eContext, ExcursionDetails.class);
                    intent.putExtra("id", current.getExcursionID());
                    intent.putExtra("title", current.getExcursionTitle());
                    intent.putExtra("vacationID", current.getVacationID());
                    eContext.startActivity(intent);
            });
        }
    }
    private List<Excursion> eExcursions;
    private final Context eContext;
    private final LayoutInflater eInflater;

    public ExcursionAdapter(Context eContext){
        eInflater= LayoutInflater.from(eContext);
        this.eContext=eContext;
    }
    @NonNull
    @Override
    public ExcursionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView=eInflater.inflate(R.layout.exursion_list_item,parent,false);
        return new ExcursionViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ExcursionViewHolder holder, int position) {
        if(eExcursions!=null){
            Excursion current=eExcursions.get(position);
            String excursionTitle= current.getExcursionTitle();
            int vacationID= current.getVacationID();
            holder.excursionItemView.setText(excursionTitle);
            holder.excursionItemView2.setText(Integer.toString(vacationID));
        }
        else{
            holder.excursionItemView.setText("No excursion name");
            holder.excursionItemView2.setText("No vacation ID");
        }
    }

    public void setExcursions(List<Excursion> excursions){
        eExcursions=excursions;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount(){
        return (eExcursions == null) ? 0 : eExcursions.size();
    }

}
