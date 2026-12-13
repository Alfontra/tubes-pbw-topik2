const daftarKategori = document.getElementById("daftarKategori");
const pilihKategori = document.getElementById("pilihKategori");

const tombolHapusLama = document.querySelectorAll(".hapusTag");
tombolHapusLama.forEach(function (tombol) {
    tombol.addEventListener("click", function () {
        tombol.parentElement.remove();
    });
});

pilihKategori.addEventListener("change", function () {
    const idKategori = pilihKategori.value;

    const sudahAda = daftarKategori.querySelector('input[value="' + idKategori + '"]');
    if (!idKategori || sudahAda) {
        pilihKategori.value = "";
        return;
    }

    const namaKategori = pilihKategori.options[pilihKategori.selectedIndex].text;

    const likategori = document.createElement("li");
    likategori.className = "tagKategori";

    const spanKategori = document.createElement("span");
    spanKategori.textContent = namaKategori;

    const inputKategori = document.createElement("input");
    inputKategori.type = "hidden";
    inputKategori.name = "categoryIds";
    inputKategori.value = idKategori;

    const buttonHapus = document.createElement("button");
    buttonHapus.type = "button";
    buttonHapus.className = "hapusTag";
    buttonHapus.setAttribute("aria-label", "Hapus kategori");

    buttonHapus.addEventListener("click", function () {
        likategori.remove();
    });

    likategori.appendChild(spanKategori);
    likategori.appendChild(inputKategori);
    likategori.appendChild(buttonHapus);
    daftarKategori.appendChild(likategori);

    pilihKategori.value = "";
});

