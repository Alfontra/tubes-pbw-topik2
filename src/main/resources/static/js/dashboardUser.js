/*Dashboard User*/
const  searchInput = document.getElementById('searchInput');
const cardRecipe = document.querySelectorAll('.cardRecipe');


/*cari resep */
searchInput.addEventListener('input',(event)=>{
    const kataKunci = event.target.value.toLowerCase().trim();
    
     cardRecipe.forEach((card)=>{
        const hasilCarian = card.querySelector('.judulResep').textContent.toLowerCase();
        const hasilCarianKat = card.querySelector('.daftarKategoriCard').textContent.toLowerCase();
        const hasilCarianDes = card.querySelector('.deskripsiResep').textContent.toLowerCase();
        card.style.display = hasilCarian.includes(kataKunci) || hasilCarianKat.includes(kataKunci)|| hasilCarianDes.includes(kataKunci) ? '' : 'none';
    });
});
