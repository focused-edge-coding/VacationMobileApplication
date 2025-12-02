package com.example.fcolle1d308.UI;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fcolle1d308.R;
import com.example.fcolle1d308.database.Repository;
import com.example.fcolle1d308.entities.Excursion;
import com.example.fcolle1d308.entities.Vacation;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class VacationDetails extends AppCompatActivity {
    int vacationID;
    String vacationTitle;
    String vacationLodging;
    EditText editVTitle;
    EditText editVLodging;
    Repository repository;
    Vacation currentVacation;
    int numExcursions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        vacationTitle = getIntent().getStringExtra("title");
        vacationLodging = getIntent().getStringExtra("Lodging");
        editVTitle=findViewById(R.id.editVTitle);
        editVLodging=findViewById(R.id.editVLodging);
        editVTitle.setText(vacationTitle);
        editVLodging.setText(vacationLodging);
        vacationID = getIntent().getIntExtra("id", -1);
        RecyclerView recyclerView=findViewById(R.id.excursionRecyclerView);
        repository = new Repository(getApplication());
        final ExcursionAdapter excursionAdapter = new ExcursionAdapter(this);
        recyclerView.setAdapter(excursionAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        List<Excursion> filteredExcursions = new ArrayList<>();
        for (Excursion e : repository.getAllExcursions()) {
            if (e.getVacationID() == vacationID) filteredExcursions.add(e);
        }
        excursionAdapter.setExcursions(filteredExcursions);

        FloatingActionButton fab = findViewById(R.id.floatingActionButton2);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(VacationDetails.this, ExcursionDetails.class);
                intent.putExtra("vacaID", vacationID);
                startActivity(intent);
            }
        });
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vacation_details, menu);
        return true;
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        if(item.getItemId()== android.R.id.home){
            this.finish();
            return true;
        }
        if(item.getItemId()== R.id.vacationsave){
            Vacation vacation;
            if(vacationID == -1) {
                if (repository.getAllVacations().isEmpty()) vacationID = 1;
                else
                    vacationID = repository.getAllVacations().get(repository.getAllVacations().size() - 1).getVacationID() + 1;
                vacation = new Vacation(vacationID, editVTitle.getText().toString(), editVLodging.getText().toString());
                repository.insert(vacation);
            } else {
                try{
                    vacation=new Vacation(vacationID, editVTitle.getText().toString(), editVLodging.getText().toString());
                    repository.update(vacation);
                }
                catch (Exception exception) {}
            }
            return true;
        }
        if(item.getItemId()==R.id.vacationdelete) {
            for(Vacation vaca : repository.getAllVacations()){
                if(vaca.getVacationID()== vacationID)
                    currentVacation = vaca;
            }
            numExcursions = 0;
            for (Excursion excursion : repository.getAllExcursions()){
                if(excursion.getVacationID() == vacationID)
                    ++numExcursions;
            }
            if(currentVacation != null) {
                if (numExcursions == 0) {
                    repository.delete(currentVacation);
                    Toast.makeText(VacationDetails.this, currentVacation.getVacationTitle() + " was deleted", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(VacationDetails.this, "Can not delete vacation with excursions", Toast.LENGTH_LONG).show();
                }
                return true;
            }
        }
        return super.onOptionsItemSelected(item);
    }
    @Override
    protected void onResume(){
        super.onResume();
        RecyclerView recyclerView = findViewById(R.id.excursionRecyclerView);
        final ExcursionAdapter excursionAdapter = new ExcursionAdapter(this);
        recyclerView.setAdapter(excursionAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        List<Excursion> filteredExcursions = new ArrayList<>();
        for(Excursion e : repository.getAllExcursions()){
            if(e.getVacationID() == vacationID)
                filteredExcursions.add(e);
        }
        excursionAdapter.setExcursions(filteredExcursions);

    }
}