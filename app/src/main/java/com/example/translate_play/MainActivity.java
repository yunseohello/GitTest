package com.example.translate_play;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // UI 변수
    private EditText inputAscii;
    private Button btnAddChar, btnDeleteChar, btnClearAll;
    private TextView tvCurrentWord;
    private Button btnTranslate, btnSpeakWord, btnSpeakSentence, btnBackToStart;
    private TextView tvResult, tvExample;

    // 데이터 및 도구
    private HashMap<String, String> dictionary;
    private HashMap<String, String> exampleDictionary;
    private TextToSpeech tts;

    // ★★★ [NEW] 단어 조립 관리자 선언 ★★★
    private WordManager wordManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. UI 연결
        inputAscii = findViewById(R.id.inputAscii);
        btnAddChar = findViewById(R.id.btnAddChar);
        btnDeleteChar = findViewById(R.id.btnDeleteChar);
        btnClearAll = findViewById(R.id.btnClearAll);
        tvCurrentWord = findViewById(R.id.tvCurrentWord);
        btnTranslate = findViewById(R.id.btnTranslate);
        tvResult = findViewById(R.id.tvResult);
        tvExample = findViewById(R.id.tvExample);
        btnSpeakWord = findViewById(R.id.btnSpeakWord);
        btnSpeakSentence = findViewById(R.id.btnSpeakSentence);
        btnBackToStart = findViewById(R.id.btnBackToStart);

        // 2. 데이터 및 관리자 초기화
        dictionary = DictionaryData.getWords();
        exampleDictionary = DictionaryData.getExamples();

        // ★★★ [NEW] 관리자 채용 (생성) ★★★
        wordManager = new WordManager();

        // 3. TTS 초기화
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) tts.setLanguage(Locale.US);
        });

        // ---------------------------------------------------------
        // 이제부터는 직접 계산 안 하고 manager에게 시킵니다!
        // ---------------------------------------------------------

        // [기능 1] 추가 버튼
        btnAddChar.setOnClickListener(v -> {
            String input = inputAscii.getText().toString().trim();

            // 매니저에게 "이 숫자 좀 처리해줘" 라고 시킴
            boolean isSuccess = wordManager.addAsciiNumber(input);

            if (isSuccess) {
                // 성공했으면 화면 업데이트
                updateWordDisplay();
                inputAscii.setText(""); // 입력창 비우기
            } else {
                Toast.makeText(MainActivity.this, "숫자만 입력하세요", Toast.LENGTH_SHORT).show();
            }
        });

        // [기능 2] 지우기 버튼
        btnDeleteChar.setOnClickListener(v -> {
            wordManager.deleteLastChar(); // 매니저야 하나 지워라
            updateWordDisplay();          // 화면 갱신
        });

        // [기능 3] 초기화 버튼
        btnClearAll.setOnClickListener(v -> {
            wordManager.clear();          // 매니저야 다 비워라
            updateWordDisplay();          // 화면 갱신
            tvResult.setText("번역 결과");
            tvExample.setText("");
            inputAscii.setText("");
        });

        // [기능 4] 번역 버튼
        btnTranslate.setOnClickListener(v -> {
            hideKeyboard();

            // 매니저한테 "지금 완성된 단어 줘봐" 라고 함
            String word = wordManager.getCurrentWord().trim().toLowerCase();

            if (word.isEmpty()) {
                tvResult.setText("단어를 먼저 조립해주세요.");
            } else if (dictionary.containsKey(word)) {
                tvResult.setText(dictionary.get(word));
                tvExample.setText("Ex) " + exampleDictionary.get(word));
            } else {
                tvResult.setText("단어장에 없는 단어입니다.");
            }
        });

        // 듣기 버튼들
        btnSpeakWord.setOnClickListener(v -> {
            String word = wordManager.getCurrentWord(); // 매니저한테 단어 받아오기
            if (!word.isEmpty()) speakText(word);
        });

        btnSpeakSentence.setOnClickListener(v -> {
            String word = wordManager.getCurrentWord();
            if (exampleDictionary.containsKey(word)) {
                speakText(exampleDictionary.get(word));
            }
        });

        // 화면 이동
        btnBackToStart.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, SecondActivity.class));
            finish();
        });
    }

    // ★★★ [NEW] 화면에 글씨 띄우는 코드가 중복돼서 함수로 따로 뺐습니다 (깔끔!)
    private void updateWordDisplay() {
        tvCurrentWord.setText(wordManager.getCurrentWord());
    }

    private void speakText(String text) {
        if (tts != null) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
    }

    private void hideKeyboard() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}