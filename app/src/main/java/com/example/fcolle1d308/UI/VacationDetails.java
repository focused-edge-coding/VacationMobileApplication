package com.example.fcolle1d308.UI;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fcolle1d308.R;
import com.example.fcolle1d308.database.Repository;
import com.example.fcolle1d308.entities.Vacation;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class VacationDetails extends AppCompatActivity {
    int vacationID;
    String vacationTitle;
    String vacationLodging;
    String vacationStartDate;
    String vacationEndDate;
    EditText editVTitle;
    EditText editVLodging;
    EditText editVStartDate;
    EditText editVEndDate;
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
        FloatingActionButton fab = findViewById(R.id.floatingActionButton2);
        editVTitle=findViewById(R.id.editVTitle);
        editVLodging=findViewById(R.id.editVLodging);
        editVStartDate=findViewById(R.id.editVStartDate);
        editVEndDate=findViewById(R.id.editVEndDate);
        vacationTitle = getIntent().getStringExtra("title");
        vacationLodging = getIntent().getStringExtra("Lodging");
        vacationStartDate = getIntent().getStringExtra("Start date");
        vacationEndDate = getIntent().getStringExtra("End date");
        editVTitle.setText(vacationTitle);
        editVLodging.setText(vacationLodging);
        editVStartDate.setText(vacationStartDate);
        editVEndDate.setText(vacationEndDate);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(VacationDetails.this, ExcursionDetails.class);
                startActivity(intent);
            }
        });
        RecyclerView recyclerView=findViewById(R.id.excursionRecyclerView);
        repository = new Repository(getApplication());
        final ExcursionAdapter excursionAdapter = new ExcursionAdapter(this);
        recyclerView.setAdapter(excursionAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        excursionAdapter.setExcursions(repository.getmAllExcursions());
    }
}