<?php
header('Content-Type: application/json; charset=UTF-8');
require_once 'koneksi.php';

$usernamePemesan = trim($_POST['username_pemesan'] ?? '');
$namaProduk      = trim($_POST['nama_produk'] ?? '');
$hargaSatuan     = (int)($_POST['harga_satuan'] ?? 0);
$jumlah          = (int)($_POST['jumlah'] ?? 0);
$totalHarga      = (int)($_POST['total_harga'] ?? 0);

if ($usernamePemesan === '' || $namaProduk === '' || $hargaSatuan <= 0 || $jumlah <= 0) {
    echo json_encode([
        "success" => false,
        "message" => "Data pesanan tidak valid"
    ]);
    exit;
}

if ($totalHarga <= 0) {
    $totalHarga = $hargaSatuan * $jumlah;
}

try {
    $kodePesanan = "ORD-" . date("YmdHis") . "-" . rand(100, 999);
    $stmt = $pdo->prepare(
        "INSERT INTO tbl_pesanan (kode_pesanan, username_pemesan, nama_produk, harga_satuan, jumlah, total_harga, status) VALUES (?, ?, ?, ?, ?, ?, 'Diproses')"
    );
    $stmt->execute([$kodePesanan, $usernamePemesan, $namaProduk, $hargaSatuan, $jumlah, $totalHarga]);

    echo json_encode([
        "success" => true,
        "message" => "Pesanan berhasil disimpan dengan kode $kodePesanan"
    ]);
} catch (PDOException $e) {
    echo json_encode([
        "success" => false,
        "message" => "Gagal menyimpan pesanan: " . $e->getMessage()
    ]);
}
?>
