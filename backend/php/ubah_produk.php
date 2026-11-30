<?php
header('Content-Type: application/json; charset=UTF-8');
require_once 'koneksi.php';

$id       = trim($_POST['id'] ?? '');
$kode     = trim($_POST['kode'] ?? '');
$nama     = trim($_POST['nama'] ?? '');
$kategori = trim($_POST['kategori'] ?? '');
$harga    = trim($_POST['harga'] ?? '');

if ($id === '' || $kode === '' || $nama === '' || $kategori === '' || $harga === '') {
    echo json_encode(["success" => false, "message" => "Semua field wajib diisi"]);
    exit;
}

try {
    $stmt = $pdo->prepare("UPDATE tbl_produk SET kode = ?, nm = ?, ktg = ?, hrg = ? WHERE id = ?");
    $stmt->execute([$kode, $nama, $kategori, $harga, $id]);

    echo json_encode(["success" => true, "message" => "Data produk berhasil diubah"]);
} catch (PDOException $e) {
    echo json_encode(["success" => false, "message" => "Gagal mengubah data: " . $e->getMessage()]);
}
?>
