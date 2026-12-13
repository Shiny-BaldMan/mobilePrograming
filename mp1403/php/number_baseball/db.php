<?php
// 공용 DB 연결 설정 (환경에 맞게 비밀번호를 바꿔서 사용)
$conn = new mysqli("localhost", "root", "12345", "number_baseball");
if ($conn->connect_error) {
    http_response_code(500);
    die("DB 연결 실패: " . $conn->connect_error);
}
$conn->set_charset("utf8mb4");
