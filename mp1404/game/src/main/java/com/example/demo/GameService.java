package com.example.demo;

import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Service;

@Service
public class GameService {
    private int answer = 0;     // 0 이면 아직 시작 전
    private int attempts = 0;

    /** 1~100 사이 새 정답을 정하고 시도 횟수를 초기화한다. */
    public synchronized void generateAnswer() {
        answer = ThreadLocalRandom.current().nextInt(1, 101);
        attempts = 0;
    }

    public synchronized GameResult checkGuess(int number) {
        if (answer == 0) generateAnswer();   // 시작 버튼 없이 바로 추측해도 게임이 시작된다
        if (number < 1 || number > 100) {
            return new GameResult("1~100 사이의 숫자를 입력하세요.", attempts, false);
        }
        attempts++;
        if (number == answer) {
            GameResult win = new GameResult("정답입니다!", attempts, true);
            answer = 0;                      // 맞히면 다음 추측부터 새 게임
            return win;
        }
        return new GameResult(number < answer ? "Up!" : "Down!", attempts, false);
    }
}
