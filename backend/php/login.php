<?php
header('Content-Type: application/json; charset=UTF-8');
require_once 'koneksi.php';

$username = trim($_POST['username'] ?? '');
$password = $_POST['password'] ?? '';

if ($username === '' || $password === '') {
    echo json_encode([
        "success" => false,
        "message" => "Username dan Password tidak boleh kosong",
        "nama_lengkap" => null,
        "role" => null
    ]);
    exit;
}

try {
    $stmt = $pdo->prepare("SELECT * FROM tbl_user WHERE un = ? LIMIT 1");
    $stmt->execute([$username]);
    $user = $stmt->fetch();

    if ($user && (password_verify($password, $user['pw']) || $password === $user['pw'])) {
        echo json_encode([
            "success" => true,
            "message" => "Login Berhasil",
            "nama_lengkap" => $user['nm'],
            "role" => $user['role'] ?? 'pelanggan'
        ]);
    } else {
        echo json_encode([
            "success" => false,
            "message" => "Username atau Password salah",
            "nama_lengkap" => null,
            "role" => null
        ]);
    }
} catch (PDOException $e) {
    echo json_encode([
        "success" => false,
        "message" => "Terjadi kesalahan pada server: " . $e->getMessage()
    ]);
}
?>
