package com.example.translate_play;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton; // ★ 이미지 버튼 도구
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.robotemi.sdk.Robot;
import com.robotemi.sdk.UserInfo;

import java.util.HashMap;
import java.util.List;

public class SecondActivity extends AppCompatActivity {

    private EditText inputAscii;
    private Button btnAddChar, btnDeleteChar, btnClearAll;
    private TextView tvCurrentWord;
    private Button btnTranslate;
    private TextView tvResult;
    private LinearLayout layoutCallButtons;
    private Button btnCallMom, btnCallDad;

    private HashMap<String, String> dictionary;
    private Robot robot;
    private WordManager wordManager;
    private MediaPlayer mediaPlayer;

    // ★★★ [NEW] 음악 버튼 변수 ★★★
    private ImageButton btnMusicToggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);

        robot = Robot.getInstance();

        inputAscii = findViewById(R.id.inputAscii);
        btnAddChar = findViewById(R.id.btnAddChar);
        btnDeleteChar = findViewById(R.id.btnDeleteChar);
        btnClearAll = findViewById(R.id.btnClearAll);
        tvCurrentWord = findViewById(R.id.tvCurrentWord);
        btnTranslate = findViewById(R.id.btnTranslate);
        tvResult = findViewById(R.id.tvResult);
        layoutCallButtons = findViewById(R.id.layoutCallButtons);
        btnCallMom = findViewById(R.id.btnCallMom);
        btnCallDad = findViewById(R.id.btnCallDad);

        // ★★★ [NEW] 음악 버튼 연결 ★★★
        btnMusicToggle = findViewById(R.id.btnMusicToggle);

        dictionary = DictionaryData.getWords();
        wordManager = new WordManager();

        // --- 아스키 코드 버튼들 ---
        btnAddChar.setOnClickListener(v -> {
            String input = inputAscii.getText().toString().trim();
            if (wordManager.addAsciiNumber(input)) {
                updateWordDisplay();
                inputAscii.setText("");
            } else {
                Toast.makeText(SecondActivity.this, "숫자만 입력하세요", Toast.LENGTH_SHORT).show();
            }
        });

        btnDeleteChar.setOnClickListener(v -> {
            wordManager.deleteLastChar();
            updateWordDisplay();
        });

        btnClearAll.setOnClickListener(v -> {
            wordManager.clear();
            updateWordDisplay();
            tvResult.setText("결과 화면");
            layoutCallButtons.setVisibility(View.GONE);
            stopMusic();
        });

        // --- 실행 버튼 ---
        btnTranslate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String word = wordManager.getCurrentWord().trim().toLowerCase();
                layoutCallButtons.setVisibility(View.GONE);

                if (word.equals("game")) {
                    stopMusic();
                    startActivity(new Intent(SecondActivity.this, MainActivity.class));
                    finish();
                } else if (word.equals("dance")) {
                    tvResult.setText("테미가 춤을 춥니다! 💃");
                    runDance();
                } else if (word.equals("bed")) {
                    stopMusic();
                    tvResult.setText("충전하러 갑니다! 🏠");
                    robot.goTo("home base");
                } else if (word.equals("call")) {
                    layoutCallButtons.setVisibility(View.VISIBLE);
                    tvResult.setText("누구에게 전화를 걸까요?");
                }
                // 아스키 코드로 play/stop을 입력했을 때도 작동하게 유지
                else if (word.equals("play")) {
                    playMusic();
                } else if (word.equals("stop")) {
                    stopMusic();
                }
                // 일반 번역
                else if (word.isEmpty()) {
                    tvResult.setText("먼저 단어를 조립해주세요.");
                } else if (dictionary.containsKey(word)) {
                    tvResult.setText(dictionary.get(word));
                } else {
                    tvResult.setText("단어장에 없는 단어입니다.");
                }
            }
        });

        // ★★★ [NEW] 음악 버튼 클릭 이벤트 (토글 기능) ★★★
        btnMusicToggle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 음악이 켜져 있으면 -> 끈다
                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    stopMusic();
                    Toast.makeText(SecondActivity.this, "음악 정지 ⏹", Toast.LENGTH_SHORT).show();
                }
                // 음악이 꺼져 있으면 -> 켠다
                else {
                    playMusic();
                    Toast.makeText(SecondActivity.this, "음악 재생 🎵", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnCallMom.setOnClickListener(v -> callPerson("5조"));
        btnCallDad.setOnClickListener(v -> callPerson("Dad"));
    }

    // --- 유틸리티 함수들 ---

    private void playMusic() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        mediaPlayer = MediaPlayer.create(this, R.raw.babyshark);
        mediaPlayer.start();

        // ★ 음악이 켜지면 아이콘을 '일시정지(II)' 모양으로 변경
        btnMusicToggle.setImageResource(android.R.drawable.ic_media_pause);

        mediaPlayer.setOnCompletionListener(mp -> stopMusic());
    }

    private void stopMusic() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
        // ★ 음악이 꺼지면 아이콘을 다시 '재생(▶)' 모양으로 변경
        btnMusicToggle.setImageResource(android.R.drawable.ic_media_play);
    }

    private void updateWordDisplay() {
        tvCurrentWord.setText(wordManager.getCurrentWord());
    }

    private void callPerson(String name) {
        List<UserInfo> contacts = robot.getAllContact();
        for (UserInfo contact : contacts) {
            if (contact.getName().equalsIgnoreCase(name)) {
                robot.startTelepresence(contact.getName(), contact.getUserId());
                return;
            }
        }
        tvResult.setText("연락처에 " + name + "가 없습니다.");
    }

    private void runDance() {
        new Thread(() -> {
            try {
                robot.tiltBy(-20, 1.5f); Thread.sleep(500);
                robot.tiltBy(20, 1.5f);  Thread.sleep(1000);
                robot.turnBy(50, 1.0f);  Thread.sleep(4000);
                robot.turnBy(-50, 1.0f); Thread.sleep(4000);
                robot.turnBy(-50, 1.0f); Thread.sleep(4000);
                robot.tiltBy(-20, 1.5f); Thread.sleep(500);
                robot.tiltBy(20, 1.5f);
            } catch (InterruptedException e) { e.printStackTrace(); }
        }).start();
    }


}