<?php
header('Content-Type: application/json; charset=UTF-8');
require_once 'koneksi.php';

$kode     = trim($_POST['kode'] ?? '');
$nama     = trim($_POST['nama'] ?? '');
$kategori = trim($_POST['kategori'] ?? '');
$harga    = trim($_POST['harga'] ?? '');

if ($kode === '' || $nama === '' || $kategori === '' || $harga === '') {
    echo json_encode(["success" => false, "message" => "Semua field wajib diisi"]);
    exit;
}

try {
    $stmt = $pdo->prepare("INSERT INTO tbl_produk (kode, nm, ktg, hrg) VALUES (?, ?, ?, ?)");
    $stmt->execute([$kode, $nama, $kategori, $harga]);

    echo json_encode(["success" => true, "message" => "Data produk berhasil ditambahkan"]);
} catch (PDOException $e) {
    echo json_encode(["success" => false, "message" => "Gagal menambah data: " . $e->getMessage()]);
}
?>
