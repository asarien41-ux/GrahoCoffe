<?php
header('Content-Type: application/json; charset=UTF-8');
require_once 'koneksi.php';

$username = trim($_POST['username'] ?? '');
$role     = strtolower(trim($_POST['role'] ?? ''));
$isAdmin  = in_array($role, ['admin', 'administrator', 'superadmin'], true);

try {
    if ($isAdmin || $username === '') {
        $stmt = $pdo->query(
            "SELECT id, kode_pesanan, username_pemesan, nama_produk, harga_satuan, jumlah, total_harga, status, DATE_FORMAT(tanggal_pesan, '%Y-%m-%d %H:%i') AS tanggal_pesan FROM tbl_pesanan ORDER BY id DESC"
        );
    } else {
        $stmt = $pdo->prepare(
            "SELECT id, kode_pesanan, username_pemesan, nama_produk, harga_satuan, jumlah, total_harga, status, DATE_FORMAT(tanggal_pesan, '%Y-%m-%d %H:%i') AS tanggal_pesan FROM tbl_pesanan WHERE username_pemesan = ? ORDER BY id DESC"
        );
        $stmt->execute([$username]);
    }

    $rows = $stmt->fetchAll();
    $data = [];
    foreach ($rows as $row) {
        $data[] = [
            "id"               => (string)$row['id'],
            "kode_pesanan"     => $row['kode_pesanan'],
            "username_pemesan" => $row['username_pemesan'],
            "nama_produk"      => $row['nama_produk'],
            "harga_satuan"     => (string)$row['harga_satuan'],
            "jumlah"           => (string)$row['jumlah'],
            "total_harga"      => (string)$row['total_harga'],
            "status"           => $row['status'],
            "tanggal_pesan"    => $row['tanggal_pesan']
        ];
    }

    echo json_encode([
        "success" => true,
        "message" => "Data pesanan berhasil dimuat",
        "data"    => $data
    ]);
} catch (PDOException $e) {
    echo json_encode([
        "success" => false,
        "message" => "Gagal mengambil pesanan: " . $e->getMessage(),
        "data"    => []
    ]);
}
?>
