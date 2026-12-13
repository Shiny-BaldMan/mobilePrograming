<?php
// 앱에서 POST 로 보낸 이름(player)과 시도 횟수(attempts)를 저장
require __DIR__ . "/db.php";

$player = trim($_POST['player'] ?? '');
$attempts = intval($_POST['attempts'] ?? 0);

if ($player === '' || $attempts <= 0) {
    http_response_code(400);
    echo "데이터 부족";
    exit;
}
$stmt = $conn->prepare("INSERT INTO scores (player_name, attempts) VALUES (?, ?)");
$stmt->bind_param("si", $player, $attempts);
echo $stmt->execute() ? "점수 저장 성공!" : "오류: " . $stmt->error;
$stmt->close();
$conn->close();
