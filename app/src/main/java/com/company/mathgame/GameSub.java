package com.company.mathgame;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;
import java.util.Random;

public class GameSub extends AppCompatActivity {
    TextView score;
    TextView life;
    TextView time;
    TextView question;
    EditText answer;
    Button ok;
    Button next;
    Button exit;
    Random random = new Random();
    int num1;
    int num2;
    int userAns;
    int realAns;
    int userScore = 0;
    int userLife = 3;
    CountDownTimer timer;
    private static final long START_TIMER_IN_MILIS = 60000;
    Boolean timer_running;
    long time_left_in_milis = START_TIMER_IN_MILIS;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        score = findViewById(R.id.textViewScore);
        life = findViewById(R.id.textViewLife);
        time = findViewById(R.id.textViewTime);
        question = findViewById(R.id.textViewQuest);
        answer = findViewById(R.id.editTextAns);
        ok = findViewById(R.id.buttonOk);
        next = findViewById(R.id.buttonNext);
        exit = findViewById(R.id.buttonQuickExit);

        gameContinue();

        exit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(GameSub.this,Result.class);
                intent.putExtra("score",userScore);
                startActivity(intent);
                finish();
            }
        });

        ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                userAns = Integer.valueOf(answer.getText().toString());
                pauseTimer();
                if(userAns==realAns){
                    userScore+=10;
                    score.setText(""+userScore);
                    question.setText("Congratulations! Your answer is correct");
                }
                else {
                    userLife-=1;
                    life.setText(""+userLife);
                    question.setText("Oops!! Wrong Answer!");
                }
            }
        });
        next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                answer.setText("");

                resetTimer();

                if(userLife<=0){
                    Toast.makeText(getApplicationContext(),"Game Over",Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(GameSub.this,Result.class);
                    intent.putExtra("score",userScore);
                    startActivity(intent);
                    finish();
                }
                else{
                    gameContinue();
                }
            }
        });
    }
    public void gameContinue(){
        num1 = random.nextInt(100);
        num2 = random.nextInt(100);
        realAns=num1-num2;
        if(num2 > num1){
            int temp = num1;
            num1 = num2;
            num2 = temp;
        }

        realAns = num1 - num2;
        question.setText(num1+" - "+num2);
        startTimer();
    }
    public void startTimer(){
        timer = new CountDownTimer(time_left_in_milis,1000) {
            @Override
            public void onFinish() {
                timer_running=false;
                pauseTimer();
                resetTimer();
                updateText();
                userLife-=1;
                life.setText(""+userLife);
                question.setText("Sorry! Time's Up!");
            }

            @Override
            public void onTick(long millisUntilFinished) {
                time_left_in_milis = millisUntilFinished;
                updateText();
            }
        }.start();
        timer_running=true;
    }
    public void updateText(){
        int second = (int)(time_left_in_milis/1000)%60;
        String time_left = String.format(Locale.getDefault(),"%02d",second);
        time.setText(time_left);
    }
    public void pauseTimer(){
        timer.cancel();
        timer_running=false;
    }
    public void resetTimer(){
        time_left_in_milis = START_TIMER_IN_MILIS;
        updateText();
    }
}
