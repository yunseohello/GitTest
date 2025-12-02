package com.example.translate_play;

public class WordManager {

    // 현재 조립 중인 단어를 저장하는 변수
    private String currentWord = "";

    // 1. 아스키 코드를 받아서 글자로 추가하는 함수
    // 성공하면 true, 숫자가 아니면 false를 반환해서 알려줌
    public boolean addAsciiNumber(String numberString) {
        try {
            int code = Integer.parseInt(numberString); // 숫자 변환
            char character = (char) code;              // 문자 변환
            currentWord = currentWord + character;     // 이어 붙이기
            return true; // 성공!
        } catch (NumberFormatException e) {
            return false; // 실패(숫자가 아님)!
        }
    }

    // 2. 뒤에서 한 글자 지우는 함수
    public void deleteLastChar() {
        if (currentWord.length() > 0) {
            currentWord = currentWord.substring(0, currentWord.length() - 1);
        }
    }

    // 3. 싹 다 지우는 함수
    public void clear() {
        currentWord = "";
    }

    // 4. 현재 완성된 단어를 내놓는 함수 (MainActivity가 가져갈 수 있게)
    public String getCurrentWord() {
        return currentWord;
    }
}