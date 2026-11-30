<?php
header('Content-Type: application/json; charset=UTF-8');
require_once 'koneksi.php';

$id = trim($_POST['id'] ?? '');

if ($id === '') {
    echo json_encode([
        "success" => false,
        "message" => "ID pesanan tidak ditemukan"
    ]);
    exit;
}

try {
    $stmt = $pdo->prepare("DELETE FROM tbl_pesanan WHERE id = ?");
    $stmt->execute([$id]);

    echo json_encode([
        "success" => true,
        "message" => "Data pesanan berhasil dihapus"
    ]);
} catch (PDOException $e) {
    echo json_encode([
        "success" => false,
        "message" => "Gagal menghapus pesanan: " . $e->getMessage()
    ]);
}
?>
