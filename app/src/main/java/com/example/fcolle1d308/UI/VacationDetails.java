package com.example.fcolle1d308.UI;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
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

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class VacationDetails extends AppCompatActivity {
    int vacationID;
    String vacationTitle;
    String vacationLodging;

    String vStartStr;
    String vEndStr;
    EditText editVTitle;
    EditText editVLodging;
    Repository repository;
    Vacation currentVacation;
    int numExcursions;
    TextView editVStartDate;
    TextView editVEndDate;
    final Calendar startCal = Calendar.getInstance();
    final Calendar endCal = Calendar.getInstance();
    DatePickerDialog.OnDateSetListener startListener;
    DatePickerDialog.OnDateSetListener endListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        vacationID = getIntent().getIntExtra("id", -1);
        vacationTitle = getIntent().getStringExtra("title");
        vacationLodging = getIntent().getStringExtra("Lodging");
        vStartStr = getIntent().getStringExtra("startDate");
        vEndStr = getIntent().getStringExtra("endDate");
        editVTitle=findViewById(R.id.editVTitle);
        editVLodging=findViewById(R.id.editVLodging);
        editVStartDate = findViewById(R.id.editVStartDate);
        editVEndDate = findViewById(R.id.editVEndDate);
        if (vStartStr != null) editVStartDate.setText(vStartStr);
        if (vEndStr != null) editVEndDate.setText(vEndStr);
        editVStartDate.setClickable(true);
        editVEndDate.setClickable(true);
        editVTitle.setText(vacationTitle);
        editVLodging.setText(vacationLodging);
        vacationID = getIntent().getIntExtra("vacaID", -1);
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
        fab.setOnClickListener(view -> {
                Intent intent = new Intent(VacationDetails.this, ExcursionDetails.class);
                intent.putExtra("vacaID", vacationID);
                intent.putExtra("startDate", editVStartDate.getText().toString());
                intent.putExtra("endDate", editVEndDate.getText().toString());
                startActivity(intent);
        });

        String dateFormat = "MM/dd/yyyy";
        SimpleDateFormat sdf = new SimpleDateFormat(dateFormat, Locale.US);

        startListener = (view, yr, mon, day) -> {
            startCal.set(Calendar.YEAR, yr);
            startCal.set(Calendar.MONTH, mon);
            startCal.set(Calendar.DAY_OF_MONTH, day);
            editVStartDate.setText(sdf.format(startCal.getTime()));

            if(endVHasDate() && endCal.before(startCal)) {
                endCal.setTime(startCal.getTime());
                editVEndDate.setText(sdf.format(endCal.getTime()));
            }
            };
        endListener = (view, yr, mon, day) -> {
            endCal.set(Calendar.YEAR, yr);
            endCal.set(Calendar.MONTH, mon);
            endCal.set(Calendar.DAY_OF_MONTH, day);

            if(endCal.before(startCal)){
                Toast.makeText(this, "End date can not be before start date", Toast.LENGTH_LONG).show();
            } else {
                editVEndDate.setText(sdf.format(endCal.getTime()));
            }
        };

        editVStartDate.setOnClickListener(v -> {
            new DatePickerDialog(VacationDetails.this, startListener, startCal.get(Calendar.YEAR), startCal.get(Calendar.MONTH), startCal.get(Calendar.DAY_OF_MONTH)).show();
        });
        editVEndDate.setOnClickListener(v -> {
            new DatePickerDialog(VacationDetails.this, endListener, endCal.get(Calendar.YEAR), endCal.get(Calendar.MONTH), endCal.get(Calendar.DAY_OF_MONTH)).show();
    });
    }

    public boolean endVHasDate(){
        return editVEndDate.getText() != null && !editVEndDate.getText().toString().isEmpty();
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
            String title = editVTitle.getText().toString();
            String lodging = editVLodging.getText().toString();
            String startString=editVStartDate.getText().toString();
            String endString=editVEndDate.getText().toString();

            Vacation vacation;
            if(editVTitle.getText().toString().trim().isEmpty()){
                Toast.makeText(this, "Vacation Title is required", Toast.LENGTH_LONG).show();
                return true;
            }

            String dateFormat = "MM/dd/yyyy";
            SimpleDateFormat sdf = new SimpleDateFormat(dateFormat, Locale.US);

            try {
                Date startDate = sdf.parse(startString);
                Date endDate = sdf.parse(endString);
                if(startDate == null || endDate == null || endDate.before(startDate)){
                    Toast.makeText(this, "End date must be on or after start date", Toast.LENGTH_LONG).show();
                    return true;
                }
                } catch (ParseException e){
                    Toast.makeText(this, "Invalid dates. Please try again.", Toast.LENGTH_LONG).show();
                    return true;
            }
            if(vacationID == -1) {
                vacation = new Vacation(title, lodging, startString, endString);
                repository.insert(vacation);
            } else {
                vacation = new Vacation(title, lodging, startString, endString);
                vacation.setVacationID(vacationID);
                repository.update(vacation);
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
        repository = new Repository(getApplication());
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