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
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fcolle1d308.R;
import com.example.fcolle1d308.database.Repository;
import com.example.fcolle1d308.entities.Excursion;
import com.example.fcolle1d308.entities.Vacation;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

public class ExcursionDetails extends AppCompatActivity {

    int excursionID;
    String excursionTitle;
    int vacationID;
    EditText editETitle;
    EditText editNote;
    TextView editEDate;
    Repository repository;

    Excursion currentExcursion;
    DatePickerDialog.OnDateSetListener excursionListener;
    final Calendar eDate = Calendar.getInstance();



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_excursion_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        excursionTitle = getIntent().getStringExtra("title");
        vacationID = getIntent().getIntExtra("vacaID", -1);
        editETitle=findViewById(R.id.editETitle);
        editEDate=findViewById(R.id.editEDate);
        editEDate.setClickable(true);
        editETitle.setText(excursionTitle);
        excursionID = getIntent().getIntExtra("excursionID", -1);
        repository = new Repository(getApplication());

        ArrayList<Vacation> vacationArrayList = new ArrayList<>();
        vacationArrayList.addAll(repository.getAllVacations());
        ArrayList<Integer> vacationIDList = new ArrayList<>();
        for (Vacation vacation : vacationArrayList) {
            vacationIDList.add(vacation.getVacationID());
        }
        ArrayAdapter<Integer> vacationIDAdapter = new ArrayAdapter<Integer>(this, android.R.layout.simple_spinner_item, vacationIDList);
        Spinner spinner = findViewById(R.id.spinner);
        spinner.setAdapter(vacationIDAdapter);

        String myFormat = "MM/dd/yyyy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);

        excursionListener = (view, yr, mon, day) -> {
            eDate.set(Calendar.YEAR, yr);
            eDate.set(Calendar.MONTH, mon);
            eDate.set(Calendar.DAY_OF_MONTH, day);
            editEDate.setText(sdf.format(eDate.getTime()));
        };

        editEDate.setOnClickListener(view -> {
                new DatePickerDialog(ExcursionDetails.this, excursionListener, eDate.get(Calendar.YEAR), eDate.get(Calendar.MONTH), eDate.get(Calendar.DAY_OF_MONTH)).show();
        });
    }
    private boolean eDateHasDate() {
        return editEDate.getText() != null && !editEDate.getText().toString().isEmpty();
    }
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_excursion_details, menu);
        return true;
    }
    public boolean onOptionsItemSelected(MenuItem item) {
        if(item.getItemId()==android.R.id.home) {
            this.finish();
            return true;
        }
        if(item.getItemId()==R.id.excursionSave) {
            Excursion excursion;

            if (excursionID == -1) {
                excursion = new Excursion(editETitle.getText().toString(), vacationID);
                repository.insert(excursion);
            } else {
                excursion = new Excursion(editETitle.getText().toString(), vacationID);
                excursion.setExcursionID(excursionID);
                repository.update(excursion);
            }
            return true;
        }

        if(item.getItemId()==R.id.edelete) {
            for (Excursion ex : repository.getAllExcursions()){
                if(ex.getExcursionID()==excursionID)
                    currentExcursion=ex;
            }
            if(currentExcursion != null) {
                repository.delete(currentExcursion);
                Toast.makeText(ExcursionDetails.this, currentExcursion.getExcursionTitle() + " was deleted", Toast.LENGTH_LONG).show();
            }
            return true;
        }


        if(item.getItemId()==R.id.share) {
            Intent sendIntent = new Intent();
            sendIntent.setAction(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT, editNote.getText().toString());
            sendIntent.putExtra(Intent.EXTRA_TITLE, "Message Title");
            sendIntent.setType("text/plain");
            Intent shareIntent=Intent.createChooser(sendIntent, null);
            startActivity(shareIntent);
            return true;
        }
        if(item.getItemId()== R.id.notify) {
            String dateFromScreen = editEDate.getText().toString();
            String myFormat = "MM/dd/yyyy";
            SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
            Date myDate = null;
            try {
                myDate = sdf.parse(dateFromScreen);
            } catch (ParseException parseException) {
                parseException.printStackTrace();
            }
            try {
                Long trigger = myDate.getTime();
                Intent intent = new Intent(ExcursionDetails.this, MyReceiver.class);
                intent.putExtra("key", "Message: excursion details");
                PendingIntent sender = PendingIntent.getBroadcast(ExcursionDetails.this, ++MainActivity.numAlert, intent, PendingIntent.FLAG_IMMUTABLE);
                AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
                alarmManager.set(AlarmManager.RTC_WAKEUP, trigger, sender);
            } catch (Exception e) {

            }
            return true;
        }
        return super.onOptionsItemSelected(item);

    }
}