package com.example.fcolle1d308.UI;

import android.app.Application;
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
import com.example.fcolle1d308.database.Repository;
import com.example.fcolle1d308.entities.Excursion;
import com.example.fcolle1d308.entities.Vacation;

import java.util.List;

public class ExcursionAdapter extends RecyclerView.Adapter<ExcursionAdapter.ExcursionViewHolder> {
    private List<Excursion> eExcursions;
    private final Context eContext;
    private final LayoutInflater eInflater;
    private final Repository repository;

    public ExcursionAdapter(Context eContext){
        eInflater= LayoutInflater.from(eContext);
        this.eContext=eContext;
        Application app = (Application) eContext.getApplicationContext();
        repository = new Repository(app);
    }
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

                    Vacation associatedVacation = null;
                    for (Vacation v : repository.getAllVacations()){
                        if (v.getVacationID() == current.getVacationID()){
                            associatedVacation = v;
                            break;
                        }
                    }

                    Intent intent = new Intent(eContext, ExcursionDetails.class);
                    intent.putExtra("excursionID", current.getExcursionID());
                    intent.putExtra("title", current.getExcursionTitle());
                    intent.putExtra("vacaID", current.getVacationID());

                    if (associatedVacation != null) {
                        intent.putExtra("startDate", associatedVacation.getStartDate());
                        intent.putExtra("endDate", associatedVacation.getEndDate());
                    }
                    intent.putExtra("excursionDate", current.getExcursionDate());
                    eContext.startActivity(intent);
            });
        }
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
            String excursionDate= current.getExcursionDate();
            holder.excursionItemView.setText(excursionTitle);
            holder.excursionItemView2.setText(excursionDate);
        }
        else{
            holder.excursionItemView.setText("No excursion name");
            holder.excursionItemView2.setText("No excursion date");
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
