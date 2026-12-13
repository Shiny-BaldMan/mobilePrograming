<?php
// 가장 적은 시도 횟수로 맞힌 기록 1건을 JSON 으로 돌려준다
require __DIR__ . "/db.php";
header("Content-Type: application/json; charset=utf-8");

$result = $conn->query("SELECT player_name, attempts FROM scores ORDER BY attempts ASC, created_at ASC LIMIT 1");
$row = $result ? $result->fetch_assoc() : null;
echo json_encode($row ?: new stdClass(), JSON_UNESCAPED_UNICODE);
$conn->close();
