<?php
header('Content-Type: application/json; charset=UTF-8');
require_once 'koneksi.php';

$id           = trim($_POST['id'] ?? '');
$kodeKategori = trim($_POST['kode_kategori'] ?? '');
$namaKategori = trim($_POST['nama_kategori'] ?? '');
$keterangan   = trim($_POST['keterangan'] ?? '');

if ($id === '' || $kodeKategori === '' || $namaKategori === '') {
    echo json_encode(["success" => false, "message" => "ID, kode, dan nama kategori wajib diisi"]);
    exit;
}

try {
    $stmt = $pdo->prepare("UPDATE tbl_kategori SET kode_kategori = ?, nama_kategori = ?, keterangan = ? WHERE id = ?");
    $stmt->execute([$kodeKategori, $namaKategori, $keterangan, $id]);

    echo json_encode(["success" => true, "message" => "Data kategori berhasil diubah"]);
} catch (PDOException $e) {
    echo json_encode(["success" => false, "message" => "Gagal mengubah kategori: " . $e->getMessage()]);
}
?>
