package com.example.translate_play;

import java.util.HashMap;

public class DictionaryData {

    // 1. 단어(영한) 데이터를 내어주는 함수
    public static HashMap<String, String> getWords() {
        HashMap<String, String> words = new HashMap<>();

        words.put("man", "남자");
        words.put("camp", "캠프 / 야영하다");
        words.put("candy", "사탕");
        words.put("land", "땅, 나라 / 착륙하다");
        words.put("plan", "계획 / 계획하다");
        words.put("dean", "학장");
        words.put("clean", "깨끗한 / 청소하다");
        words.put("angel", "천사");
        words.put("angle", "각도");
        words.put("plane", "비행기");
        words.put("lead", "이끌다 / 지도, 선도");
        words.put("blend", "섞다, 섞이다");
        words.put("meal", "식사");
        words.put("camel", "낙타");
        words.put("legal", "합법적인, 법적인");
        words.put("lamp", "램프, 조명");
        words.put("come", "오다");
        words.put("map", "지도");
        // 여기에 단어를 계속 추가하면 됩니다. 메인 코드는 안 건드려도 돼요!

        return words;
    }

    // 2. 예문 데이터를 내어주는 함수
    public static HashMap<String, String> getExamples() {
        HashMap<String, String> examples = new HashMap<>();

        examples.put("man", "The man is reading a book.");
        examples.put("camp", "We will camp near the lake.");
        examples.put("candy", "She got a candy from her friend.");
        examples.put("land", "The plane will land soon.");
        examples.put("plan", "We plan to go to the park.");
        examples.put("dean", "The dean spoke to the students.");
        examples.put("clean", "I clean my room every day.");
        examples.put("angel", "She drew an angel in her notebook.");
        examples.put("angle", "The angle is 90 degrees.");
        examples.put("plane", "The plane is flying fast.");
        examples.put("lead", "She will lead the team.");
        examples.put("blend", "Blend the juice and milk.");
        examples.put("meal", "We had a big meal.");
        examples.put("camel", "A camel can walk in the desert.");
        examples.put("legal", "It is legal to drive at 19.");
        examples.put("lamp", "Turn on the lamp, please.");
        examples.put("come", "Please come here.");
        examples.put("map", "I looked at the map.");

        return examples;
    }
}
