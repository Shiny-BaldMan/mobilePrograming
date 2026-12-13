package com.example.demo;

/**
 * 한 번 추측한 결과.
 * message  : "Up!", "Down!", "정답입니다!" 같은 안내
 * attempts : 지금까지 시도한 횟수
 * correct  : 정답 여부
 */
public record GameResult(String message, int attempts, boolean correct) {
}
