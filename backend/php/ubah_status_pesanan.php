<?php
header('Content-Type: application/json; charset=UTF-8');
require_once 'koneksi.php';

$id      = trim($_POST['id'] ?? '');
$status  = trim($_POST['status'] ?? '');
$allowed = ['Diproses', 'Selesai', 'Dibatalkan'];

if ($id === '' || !in_array($status, $allowed, true)) {
    echo json_encode([
        "success" => false,
        "message" => "ID atau status pesanan tidak valid"
    ]);
    exit;
}

try {
    $stmt = $pdo->prepare("UPDATE tbl_pesanan SET status = ? WHERE id = ?");
    $stmt->execute([$status, $id]);

    echo json_encode([
        "success" => true,
        "message" => "Status pesanan berhasil diperbarui"
    ]);
} catch (PDOException $e) {
    echo json_encode([
        "success" => false,
        "message" => "Gagal memperbarui status: " . $e->getMessage()
    ]);
}
?>
