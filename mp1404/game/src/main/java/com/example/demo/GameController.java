package com.example.demo;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/game")
@CrossOrigin(origins = "*")   // 안드로이드 앱이나 다른 웹 페이지에서도 호출 가능
public class GameController {
    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    /** GET /game/start : 새 게임 시작 */
    @GetMapping("/start")
    public String startGame() {
        gameService.generateAnswer();
        return "게임이 시작되었습니다!\n1~100 사이의 숫자를 맞혀 보세요.";
    }

    /** GET /game/guess?number=50 : 숫자 하나 추측 */
    @GetMapping("/guess")
    public GameResult guess(@RequestParam("number") int number) {
        return gameService.checkGuess(number);
    }
}
