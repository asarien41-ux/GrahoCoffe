<?php
header('Content-Type: application/json; charset=UTF-8');
require_once 'koneksi.php';

try {
    $stmt = $pdo->query("SELECT * FROM tbl_produk ORDER BY CAST(hrg AS UNSIGNED) ASC, id ASC");
    $produk = $stmt->fetchAll();

    $dataProduk = [];
    foreach ($produk as $row) {
        $dataProduk[] = [
            "id"       => (string)$row['id'],
            "kode"     => $row['kode'],
            "nama"     => $row['nm'],
            "kategori" => $row['ktg'],
            "harga"    => (string)$row['hrg']
        ];
    }

    echo json_encode([
        "success" => true,
        "message" => "Data produk berhasil dimuat",
        "data"    => $dataProduk
    ]);
} catch (PDOException $e) {
    echo json_encode([
        "success" => false,
        "message" => "Gagal mengambil data: " . $e->getMessage(),
        "data"    => []
    ]);
}
?>
