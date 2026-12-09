-- DATA DUMMY: 3 user, 9 kategori, 20 resep
-- Aman dijalankan lebih dari sekali untuk user dan kategori (ON CONFLICT),
-- tetapi bagian resep akan terduplikasi kalau dijalankan dua kali.

-- 1. User dummy (password semua: admin123)
INSERT INTO users (username, email, password_hash, role) VALUES
('Admin', 'admin@recipe.com', '$2a$10$Mhy5tTgjIgybYi8oHlQRHOqWdaRfj2YFeUDajdShXHZDgM2HNNFwC', 'admin');
('chef_budi', 'budi@recipe.com', '$2a$10$Mhy5tTgjIgybYi8oHlQRHOqWdaRfj2YFeUDajdShXHZDgM2HNNFwC', 'user'),
('dapur_sari', 'sari@recipe.com', '$2a$10$Mhy5tTgjIgybYi8oHlQRHOqWdaRfj2YFeUDajdShXHZDgM2HNNFwC', 'user'),
('masak_rina', 'rina@recipe.com', '$2a$10$Mhy5tTgjIgybYi8oHlQRHOqWdaRfj2YFeUDajdShXHZDgM2HNNFwC', 'user'),
ON CONFLICT DO NOTHING;

-- 2. Kategori
INSERT INTO categories (name) VALUES
('Makanan Utama'),
('Sarapan'),
('Ayam'),
('Pedas'),
('Sayuran'),
('Seafood'),
('Camilan'),
('Dessert'),
('Minuman')
ON CONFLICT (name) DO NOTHING;

-- 3. Resep (user dicari lewat username, jadi tidak bergantung pada nomor id)
INSERT INTO recipes (user_id, title, description, instructions, photo_path)
SELECT u.id, v.title, v.description, v.instructions, v.photo_path
FROM (VALUES
('chef_budi', 'Nasi Goreng Kampung',
'Nasi goreng sederhana berbumbu bawang dan kecap manis, cocok untuk sarapan.',
'1. Haluskan 3 siung bawang putih, 4 siung bawang merah, dan 2 cabai.
2. Tumis bumbu halus sampai harum, masukkan telur dan orak-arik.
3. Tambahkan 2 piring nasi dingin, 2 sdm kecap manis, garam, dan merica.
4. Aduk rata dengan api besar selama 3 menit.
5. Sajikan dengan kerupuk dan irisan mentimun.',
'/images/recipes/nasi-goreng-kampung.jpg'),

('dapur_sari', 'Soto Ayam Kuning',
'Soto ayam berkuah kuning gurih dengan suwiran ayam dan telur rebus.',
'1. Rebus 500 g ayam bersama serai dan daun jeruk sampai empuk, angkat dan suwir.
2. Tumis bumbu halus (bawang, kunyit, jahe, kemiri) sampai harum.
3. Masukkan bumbu ke kuah kaldu, masak 15 menit, beri garam.
4. Tata soun, kol, dan suwiran ayam di mangkuk.
5. Siram kuah panas, tambahkan telur rebus, seledri, dan bawang goreng.',
'/images/recipes/soto-ayam-kuning.jpg'),

('masak_rina', 'Rendang Daging Sapi',
'Daging sapi dimasak lama dengan santan dan rempah sampai bumbunya meresap.',
'1. Haluskan bawang merah, bawang putih, cabai, jahe, dan lengkuas.
2. Tumis bumbu halus bersama serai dan daun jeruk sampai harum.
3. Masukkan 500 g daging sapi, aduk sampai berubah warna.
4. Tuang 1 liter santan, masak dengan api kecil sambil sesekali diaduk.
5. Masak 2 sampai 3 jam sampai kuah menyusut dan bumbu mengering.',
'/images/recipes/rendang-daging-sapi.jpg'),

('chef_budi', 'Ayam Geprek Sambal Bawang',
'Ayam tepung crispy yang digeprek dengan sambal bawang pedas.',
'1. Lumuri ayam dengan garam dan bawang putih, diamkan 15 menit.
2. Celupkan ke adonan tepung basah, lalu gulingkan ke tepung kering.
3. Goreng sampai kuning keemasan dan renyah.
4. Ulek 5 cabai rawit, 3 siung bawang putih, dan garam secukupnya.
5. Geprek ayam di atas sambal, aduk rata, sajikan dengan nasi hangat.',
'/images/recipes/ayam-geprek-sambal-bawang.jpg'),

('dapur_sari', 'Gado-Gado Betawi',
'Sayuran rebus dengan saus kacang kental, lontong, dan kerupuk.',
'1. Rebus kangkung, tauge, kol, dan kacang panjang sebentar, tiriskan.
2. Goreng kacang tanah, haluskan bersama cabai, bawang putih, dan gula merah.
3. Tambahkan air hangat dan sedikit asam jawa sampai saus kental.
4. Tata sayur, lontong, tahu, tempe, dan telur rebus di piring.
5. Siram saus kacang, taburi bawang goreng dan kerupuk.',
'/images/recipes/gado-gado-betawi.jpg'),

('masak_rina', 'Mie Goreng Jawa',
'Mie goreng manis gurih dengan telur, sawi, dan irisan ayam.',
'1. Rebus mie telur sebentar, tiriskan dan beri sedikit minyak.
2. Tumis bawang merah, bawang putih, dan irisan ayam sampai matang.
3. Masukkan telur, orak-arik, lalu tambahkan sawi hijau.
4. Tambahkan mie, 3 sdm kecap manis, saus tiram, dan garam.
5. Aduk rata sampai bumbu meresap, sajikan dengan acar.',
'/images/recipes/mie-goreng-jawa.jpg'),

('chef_budi', 'Sate Ayam Madura',
'Sate ayam bakar dengan bumbu kacang dan kecap manis.',
'1. Potong dadu 500 g daging ayam, tusuk dengan tusuk sate.
2. Lumuri dengan campuran bawang putih, ketumbar, kecap, dan garam, diamkan 30 menit.
3. Bakar sambil sesekali dioles kecap manis dan minyak.
4. Haluskan kacang goreng, cabai, bawang putih, dan gula merah untuk bumbu.
5. Sajikan sate dengan bumbu kacang, irisan bawang merah, dan lontong.',
'/images/recipes/sate-ayam-madura.jpg'),

('dapur_sari', 'Pisang Goreng Crispy',
'Pisang goreng bertepung renyah di luar dan lembut di dalam.',
'1. Campur 100 g tepung terigu, 2 sdm tepung beras, 1 sdm gula, dan sejumput garam.
2. Tambahkan air sedikit demi sedikit sampai adonan agak kental.
3. Potong pisang kepok, celupkan ke adonan.
4. Goreng dalam minyak panas sampai kuning keemasan.
5. Tiriskan dan sajikan hangat.',
'/images/recipes/pisang-goreng-crispy.jpg'),

('masak_rina', 'Es Cendol',
'Minuman dingin dengan cendol hijau, santan gurih, dan gula merah cair.',
'1. Rebus 100 g gula merah dengan 100 ml air dan 1 lembar daun pandan sampai larut, saring.
2. Panaskan 250 ml santan bersama sejumput garam, lalu dinginkan.
3. Siapkan cendol dan es serut di gelas.
4. Tuang santan dan sirup gula merah.
5. Aduk dan sajikan segera.',
'/images/recipes/es-cendol.jpg'),

('chef_budi', 'Bubur Ayam',
'Bubur nasi lembut dengan suwiran ayam, cakwe, dan kerupuk.',
'1. Masak 1 gelas beras dengan 1,5 liter kaldu ayam sambil diaduk sampai menjadi bubur.
2. Beri garam, merica, dan sedikit kecap asin.
3. Rebus ayam dengan jahe sampai empuk, lalu suwir halus.
4. Sajikan bubur dengan suwiran ayam, potongan cakwe, dan kacang kedelai goreng.
5. Taburi bawang goreng, seledri, dan kerupuk.',
'/images/recipes/bubur-ayam.jpg'),

('dapur_sari', 'Tahu Isi Sayur',
'Gorengan tahu berisi sayuran bertepung, cocok jadi camilan sore.',
'1. Belah tahu putih, keluarkan sedikit bagian dalamnya.
2. Tumis wortel, tauge, dan kol parut dengan bawang putih, garam, dan merica.
3. Isi tahu dengan tumisan sayur.
4. Celupkan ke adonan tepung encer yang diberi garam.
5. Goreng sampai kuning keemasan, sajikan dengan cabai rawit.',
'/images/recipes/tahu-isi-sayur.jpg'),

('masak_rina', 'Ikan Bakar Bumbu Kuning',
'Ikan bakar dengan bumbu kuning kunyit yang harum dan gurih.',
'1. Haluskan kunyit, bawang putih, bawang merah, jahe, ketumbar, dan garam.
2. Lumuri ikan dengan bumbu halus, diamkan 30 menit.
3. Bakar atau panggang ikan sampai matang di kedua sisi.
4. Olesi sisa bumbu yang sudah ditumis sebentar.
5. Sajikan dengan perasan jeruk nipis dan lalapan.',
'/images/recipes/ikan-bakar-bumbu-kuning.jpg'),

('chef_budi', 'Udang Saus Padang',
'Udang goreng dalam saus pedas manis khas Padang dengan irisan bawang bombay.',
'1. Bersihkan 300 g udang, lumuri jeruk nipis dan garam.
2. Goreng udang sebentar sampai berubah warna, angkat.
3. Tumis bawang bombay, bawang putih, dan cabai merah halus.
4. Tambahkan saus tomat, saus sambal, gula, garam, dan sedikit air.
5. Masukkan udang, masak sampai saus mengental dan sajikan dengan nasi.',
'/images/recipes/udang-saus-padang.jpg'),

('dapur_sari', 'Capcay Kuah',
'Tumis aneka sayur berkuah dengan wortel, kol, bakso, dan sawi.',
'1. Iris wortel, kol, sawi hijau, jamur, dan bakso.
2. Tumis bawang putih sampai harum, masukkan bakso dan wortel.
3. Tambahkan 300 ml air, saus tiram, garam, dan merica.
4. Masukkan kol, jamur, dan sawi, masak sebentar agar tetap renyah.
5. Kentalkan dengan larutan maizena, sajikan hangat.',
'/images/recipes/capcay-kuah.jpg'),

('masak_rina', 'Martabak Telur',
'Martabak telur isi daging cincang dan daun bawang dengan kulit tipis renyah.',
'1. Tumis 100 g daging cincang dengan bawang putih dan merica sampai matang.
2. Kocok 3 butir telur, campur dengan daun bawang dan daging.
3. Letakkan adonan di atas kulit lumpia, lipat membentuk persegi.
4. Goreng dengan sedikit minyak sampai kedua sisi kecokelatan.
5. Potong-potong dan sajikan dengan acar cuka.',
'/images/recipes/martabak-telur.jpg'),

('chef_budi', 'Es Teh Lemon Madu',
'Es teh segar dengan perasan lemon dan madu, cocok diminum siang hari.',
'1. Seduh 2 kantong teh dengan 300 ml air panas, diamkan 5 menit.
2. Angkat kantong teh, tambahkan 2 sdm madu, aduk sampai larut.
3. Biarkan dingin.
4. Masukkan es batu ke gelas, tuang teh.
5. Tambahkan perasan setengah buah lemon dan irisan lemon.',
'/images/recipes/es-teh-lemon-madu.jpg'),

('dapur_sari', 'Klepon',
'Bola ketan hijau isi gula merah yang digulung dengan kelapa parut.',
'1. Campur 200 g tepung ketan dengan air pandan sedikit demi sedikit sampai bisa dibentuk.
2. Ambil sedikit adonan, isi dengan gula merah serut, lalu bulatkan.
3. Rebus dalam air mendidih sampai klepon mengapung.
4. Angkat dan tiriskan.
5. Gulingkan di kelapa parut kukus yang diberi sedikit garam.',
'/images/recipes/klepon.jpg'),

('masak_rina', 'Telur Balado',
'Telur rebus goreng yang dimasak dengan sambal balado pedas manis.',
'1. Rebus 6 butir telur, kupas, lalu goreng sebentar sampai kulitnya agak keriput.
2. Haluskan 8 cabai merah, 4 bawang merah, dan 2 bawang putih.
3. Tumis bumbu halus sampai harum dan matang.
4. Tambahkan garam, gula, dan perasan jeruk nipis.
5. Masukkan telur, aduk sampai bumbu merata.',
'/images/recipes/telur-balado.jpg'),

('chef_budi', 'Pancake Pisang',
'Pancake lembut dengan potongan pisang, cocok untuk sarapan manis.',
'1. Campur 150 g tepung terigu, 1 sdt baking powder, 1 sdm gula, dan sejumput garam.
2. Kocok 1 telur dengan 150 ml susu, masukkan ke campuran tepung.
3. Tambahkan 1 pisang yang sudah dilumatkan, aduk rata.
4. Tuang satu sendok sayur adonan ke teflon panas, masak sampai muncul gelembung lalu balik.
5. Sajikan dengan madu dan irisan pisang.',
'/images/recipes/pancake-pisang.jpg'),

('dapur_sari', 'Sayur Asem Jakarta',
'Sayur berkuah asam segar berisi jagung, kacang panjang, labu siam, dan melinjo.',
'1. Didihkan 1 liter air bersama bumbu halus (bawang merah, bawang putih, cabai, terasi).
2. Masukkan jagung manis, melinjo, dan labu siam.
3. Setelah setengah matang, tambahkan kacang panjang dan asam jawa.
4. Beri garam dan gula merah secukupnya.
5. Masak sampai sayuran empuk, sajikan hangat.',
'/images/recipes/sayur-asem-jakarta.jpg')

) AS v(username, title, description, instructions, photo_path)
JOIN users u ON u.username = v.username;

-- 4. Hubungan resep dengan kategori (dicari lewat judul dan nama kategori)
INSERT INTO recipe_categories (recipe_id, category_id)
SELECT r.id, c.id
FROM (VALUES
('Nasi Goreng Kampung', 'Makanan Utama'),
('Nasi Goreng Kampung', 'Sarapan'),
('Soto Ayam Kuning', 'Makanan Utama'),
('Soto Ayam Kuning', 'Ayam'),
('Rendang Daging Sapi', 'Makanan Utama'),
('Ayam Geprek Sambal Bawang', 'Ayam'),
('Ayam Geprek Sambal Bawang', 'Pedas'),
('Gado-Gado Betawi', 'Sayuran'),
('Mie Goreng Jawa', 'Makanan Utama'),
('Sate Ayam Madura', 'Ayam'),
('Pisang Goreng Crispy', 'Camilan'),
('Pisang Goreng Crispy', 'Dessert'),
('Es Cendol', 'Minuman'),
('Es Cendol', 'Dessert'),
('Bubur Ayam', 'Sarapan'),
('Bubur Ayam', 'Ayam'),
('Tahu Isi Sayur', 'Camilan'),
('Tahu Isi Sayur', 'Sayuran'),
('Ikan Bakar Bumbu Kuning', 'Seafood'),
('Udang Saus Padang', 'Seafood'),
('Udang Saus Padang', 'Pedas'),
('Capcay Kuah', 'Sayuran'),
('Capcay Kuah', 'Makanan Utama'),
('Martabak Telur', 'Camilan'),
('Es Teh Lemon Madu', 'Minuman'),
('Klepon', 'Dessert'),
('Klepon', 'Camilan'),
('Telur Balado', 'Pedas'),
('Telur Balado', 'Makanan Utama'),
('Pancake Pisang', 'Sarapan'),
('Pancake Pisang', 'Dessert'),
('Sayur Asem Jakarta', 'Sayuran')
) AS v(title, category)
JOIN recipes r ON r.title = v.title
JOIN categories c ON c.name = v.category
ON CONFLICT DO NOTHING;