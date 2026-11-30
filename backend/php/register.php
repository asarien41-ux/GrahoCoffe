<?php
header('Content-Type: application/json; charset=UTF-8');
require_once 'koneksi.php';

$namaLengkap = trim($_POST['nama_lengkap'] ?? '');
$username    = trim($_POST['username'] ?? '');
$password    = $_POST['password'] ?? '';

if ($namaLengkap === '' || $username === '' || $password === '') {
    echo json_encode([
        "success" => false,
        "message" => "Nama lengkap, username, dan password wajib diisi"
    ]);
    exit;
}

try {
    $cek = $pdo->prepare("SELECT id FROM tbl_user WHERE un = ? LIMIT 1");
    $cek->execute([$username]);
    if ($cek->fetch()) {
        echo json_encode([
            "success" => false,
            "message" => "Username sudah terdaftar, silakan gunakan username lain"
        ]);
        exit;
    }

    $hashedPassword = password_hash($password, PASSWORD_DEFAULT);
    $stmt = $pdo->prepare("INSERT INTO tbl_user (un, pw, nm, role) VALUES (?, ?, ?, 'pelanggan')");
    $stmt->execute([$username, $hashedPassword, $namaLengkap]);

    echo json_encode([
        "success" => true,
        "message" => "Registrasi berhasil, silakan login"
    ]);
} catch (PDOException $e) {
    echo json_encode([
        "success" => false,
        "message" => "Registrasi gagal: " . $e->getMessage()
    ]);
}
?>
