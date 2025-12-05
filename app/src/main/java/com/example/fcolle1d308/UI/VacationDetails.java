package com.example.fcolle1d308.UI;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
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
        int id = item.getItemId();
        if (item.getItemId() == android.R.id.home) {
            this.finish();
            return true;
        }
        if (repository == null) {
            repository = new Repository(getApplication());
        }

        if (currentVacation == null) {
            for (Vacation vaca : repository.getAllVacations()) {
                if (vaca.getVacationID() == vacationID) {
                    currentVacation = vaca;
                    break;
                }
            }
        }
        if (id == R.id.vacationsave) {
            String title = editVTitle.getText().toString();
            String lodging = editVLodging.getText().toString();
            String startString = editVStartDate.getText().toString();
            String endString = editVEndDate.getText().toString();

            if (title.isEmpty()) {
                Toast.makeText(this, "Vacation Title is required", Toast.LENGTH_LONG).show();
                return true;
            }

            String dateFormat = "MM/dd/yyyy";
            SimpleDateFormat sdf = new SimpleDateFormat(dateFormat, Locale.US);

            try {
                Date startDate = sdf.parse(startString);
                Date endDate = sdf.parse(endString);
                if (startDate == null || endDate == null || endDate.before(startDate)) {
                    Toast.makeText(this, "End date must be on or after start date", Toast.LENGTH_LONG).show();
                    return true;
                }
            } catch (ParseException e) {
                Toast.makeText(this, "Invalid dates. Please try again.", Toast.LENGTH_LONG).show();
                return true;
            }

            Vacation vacation = new Vacation(title, lodging, startString, endString);
            if (vacationID == -1) {
                repository.insert(vacation);
                vacationID=vacation.getVacationID();
                Toast.makeText(this, title + " was saved", Toast.LENGTH_LONG).show();
            } else {
                vacation.setVacationID(vacationID);
                repository.update(vacation);
                Toast.makeText(this, title + " was updated", Toast.LENGTH_LONG).show();
            }
            currentVacation = vacation;
            return true;
        }
        if (id == R.id.vacationdelete) {
            numExcursions = 0;
            for (Excursion excursion : repository.getAllExcursions()) {
                if (excursion.getVacationID() == vacationID)
                    ++numExcursions;
            }
            if (currentVacation != null) {
                if (numExcursions == 0) {
                    repository.delete(currentVacation);
                    Toast.makeText(this, currentVacation.getVacationTitle() + " was deleted", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "Can not delete vacation with excursions", Toast.LENGTH_LONG).show();
                }
            }
                return true;
            }

            if (id == R.id.vShare) {
                shareVacationWithExcursions();
                return true;
            }
            if (id == R.id.vNotify) {
                scheduleVacationAlerts();
                return true;
            }
            return super.onOptionsItemSelected(item);
        }

        private void scheduleVacationAlerts() {
        String startStr = editVStartDate.getText().toString().trim();
        String endStr = editVEndDate.getText().toString().trim();
        if (startStr.isEmpty() || endStr.isEmpty()) {
            Toast.makeText(this, "Both start and end dates are required", Toast.LENGTH_LONG).show();
            return;
        }

        String myFormat = "MM/dd/yyyy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        Date myStartDate;
        Date myEndDate;
        try {
            myStartDate = sdf.parse(startStr);
            myEndDate = sdf.parse(endStr);
        } catch (ParseException e) {
            Toast.makeText(this, "Invalid dates", Toast.LENGTH_LONG).show();
            return;
            }
        if (myStartDate == null || myEndDate == null) {
            Toast.makeText(this, "Invalid dates. Please try again", Toast.LENGTH_LONG).show();
            return;
        }

        long startTrigger = myStartDate.getTime();
        long endTrigger = myEndDate.getTime();

        String title = editVTitle.getText().toString().trim();

        Intent startIntent = new Intent(VacationDetails.this, MyReceiver.class);
        startIntent.putExtra("key", "Vacation \"" + title + "\" is starting today");
        startIntent.putExtra("title", "Vacation Starting: " + title);
        PendingIntent startSender = PendingIntent.getBroadcast(this, ++MainActivity.numAlert, startIntent, PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        alarmManager.set(AlarmManager.RTC_WAKEUP, startTrigger,startSender);

        Intent endIntent = new Intent(VacationDetails.this, MyReceiver.class);
        endIntent.putExtra("key", "Vacation \"" + title + "\" is ending today");
        endIntent.putExtra("title", "Vacation Ending: " + title);
        PendingIntent endSender = PendingIntent.getBroadcast(this, ++MainActivity.numAlert, endIntent, PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarmManager2 = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        alarmManager2.set(AlarmManager.RTC_WAKEUP, endTrigger, endSender);

        Toast.makeText(this, "Alerts set for start and end dates", Toast.LENGTH_LONG).show();
    }

    private void shareVacationWithExcursions() {
        if (repository == null) {
            repository = new Repository(getApplication());
        }
        if (currentVacation == null) {
            for (Vacation vaca : repository.getAllVacations()) {
                if (vaca.getVacationID() == vacationID) {
                    currentVacation = vaca;
                    break;
                }
            }
        }
        if (currentVacation == null) {
            Toast.makeText(this, "No vacations available", Toast.LENGTH_LONG).show();
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Vacation: ").append(currentVacation.getVacationTitle()).append("\n")
                .append("Lodging: ").append(currentVacation.getVacationLodging()).append("\n")
                .append("Start Date: ").append(currentVacation.getStartDate()).append("\n")
                .append("End Date: ").append(currentVacation.getEndDate()).append("\n")
                .append("Excursions:\n");
        List<Excursion> excursionsForVacation = new ArrayList<>();
        for (Excursion e : repository.getAllExcursions()){
            if (e.getVacationID() == vacationID) {
                excursionsForVacation.add(e);
            }
        }

        if (excursionsForVacation.isEmpty()) {
            sb.append("No excursions added for this vacation.\n");
        } else {
            for (Excursion e : excursionsForVacation) {
                sb.append(e.getExcursionTitle()).append(" (")
                        .append(e.getExcursionDate()).append(")\n");
            }
        }
        String shareText = sb.toString();

        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        sendIntent.setType("text/plain");

        Intent shareIntent = Intent.createChooser(sendIntent, "Share vacation via");
        startActivity(shareIntent);

    }

        @Override
        protected void onResume () {
            super.onResume();
            RecyclerView recyclerView = findViewById(R.id.excursionRecyclerView);
            repository = new Repository(getApplication());
            final ExcursionAdapter excursionAdapter = new ExcursionAdapter(this);
            recyclerView.setAdapter(excursionAdapter);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            List<Excursion> filteredExcursions = new ArrayList<>();
            for (Excursion e : repository.getAllExcursions()) {
                if (e.getVacationID() == vacationID)
                    filteredExcursions.add(e);
            }
            excursionAdapter.setExcursions(filteredExcursions);

        }
    }