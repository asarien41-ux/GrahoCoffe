<?php
header('Content-Type: application/json; charset=UTF-8');
require_once 'koneksi.php';

try {
    $stmt = $pdo->query("SELECT * FROM tbl_kategori ORDER BY id DESC");
    $rows = $stmt->fetchAll();

    $data = [];
    foreach ($rows as $row) {
        $data[] = [
            "id"            => (string)$row['id'],
            "kode_kategori" => $row['kode_kategori'],
            "nama_kategori" => $row['nama_kategori'],
            "keterangan"    => $row['keterangan']
        ];
    }

    echo json_encode([
        "success" => true,
        "message" => "Data kategori berhasil dimuat",
        "data"    => $data
    ]);
} catch (PDOException $e) {
    echo json_encode([
        "success" => false,
        "message" => "Gagal mengambil kategori: " . $e->getMessage(),
        "data"    => []
    ]);
}
?>
