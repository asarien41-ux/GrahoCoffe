<?php
header('Content-Type: application/json; charset=UTF-8');
require_once 'koneksi.php';

$kodeKategori = trim($_POST['kode_kategori'] ?? '');
$namaKategori = trim($_POST['nama_kategori'] ?? '');
$keterangan   = trim($_POST['keterangan'] ?? '');

if ($kodeKategori === '' || $namaKategori === '') {
    echo json_encode(["success" => false, "message" => "Kode dan nama kategori wajib diisi"]);
    exit;
}

try {
    $stmt = $pdo->prepare("INSERT INTO tbl_kategori (kode_kategori, nama_kategori, keterangan) VALUES (?, ?, ?)");
    $stmt->execute([$kodeKategori, $namaKategori, $keterangan]);

    echo json_encode(["success" => true, "message" => "Data kategori berhasil ditambahkan"]);
} catch (PDOException $e) {
    echo json_encode(["success" => false, "message" => "Gagal menambah kategori: " . $e->getMessage()]);
}
?>
