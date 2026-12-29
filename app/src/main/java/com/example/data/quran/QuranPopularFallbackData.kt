package com.example.data.quran

/**
 * Bundled offline baseline metadata for all 114 surahs plus full Arabic/Latin/Indonesian
 * text for key daily surahs so the reader works instantly even before the first API sync.
 */
object QuranPopularFallbackData {

    val allSurahMetadata: List<QuranSurahSummary> by lazy {
        listOf(
            s(1, "الفاتحة", "Al-Fatihah", 7, "Mekah", "Pembukaan"),
            s(2, "البقرة", "Al-Baqarah", 286, "Madinah", "Sapi Betina"),
            s(3, "آل عمران", "Ali 'Imran", 200, "Madinah", "Keluarga Imran"),
            s(4, "النساء", "An-Nisa'", 176, "Madinah", "Wanita"),
            s(5, "المائدة", "Al-Ma'idah", 120, "Madinah", "Hidangan"),
            s(6, "الانعام", "Al-An'am", 165, "Mekah", "Binatang Ternak"),
            s(7, "الأعراف", "Al-A'raf", 206, "Mekah", "Tempat Tertinggi"),
            s(8, "الأنفال", "Al-Anfal", 75, "Madinah", "Rampasan Perang"),
            s(9, "التوبة", "At-Taubah", 129, "Madinah", "Pengampunan"),
            s(10, "يونس", "Yunus", 109, "Mekah", "Yunus"),
            s(11, "هود", "Hud", 123, "Mekah", "Hud"),
            s(12, "يوسف", "Yusuf", 111, "Mekah", "Yusuf"),
            s(13, "الرعد", "Ar-Ra'd", 43, "Madinah", "Guruh"),
            s(14, "ابراهيم", "Ibrahim", 52, "Mekah", "Ibrahim"),
            s(15, "الحجر", "Al-Hijr", 99, "Mekah", "Hijr"),
            s(16, "النحل", "An-Nahl", 128, "Mekah", "Lebah"),
            s(17, "الإسراء", "Al-Isra'", 111, "Mekah", "Memperjalankan Malam Hari"),
            s(18, "الكهف", "Al-Kahf", 110, "Mekah", "Goa"),
            s(19, "مريم", "Maryam", 98, "Mekah", "Maryam"),
            s(20, "طه", "Taha", 135, "Mekah", "Taha"),
            s(21, "الأنبياء", "Al-Anbiya'", 112, "Mekah", "Para Nabi"),
            s(22, "الحج", "Al-Hajj", 78, "Madinah", "Haji"),
            s(23, "المؤمنون", "Al-Mu'minun", 118, "Mekah", "Orang-Orang Mukmin"),
            s(24, "النور", "An-Nur", 64, "Madinah", "Cahaya"),
            s(25, "الفرقان", "Al-Furqan", 77, "Mekah", "Pembeda"),
            s(26, "الشعراء", "Asy-Syu'ara'", 227, "Mekah", "Para Penyair"),
            s(27, "النمل", "An-Naml", 93, "Mekah", "Semut"),
            s(28, "القصص", "Al-Qashash", 88, "Mekah", "Kisah-Kisah"),
            s(29, "العنكبوت", "Al-'Ankabut", 69, "Mekah", "Laba-Laba"),
            s(30, "الروم", "Ar-Rum", 60, "Mekah", "Romawi"),
            s(31, "لقمان", "Luqman", 34, "Mekah", "Luqman"),
            s(32, "السجدة", "As-Sajdah", 30, "Mekah", "Sajdah"),
            s(33, "الأحزاب", "Al-Ahzab", 73, "Madinah", "Golongan yang Bersekutu"),
            s(34, "سبإ", "Saba'", 54, "Mekah", "Saba'"),
            s(35, "فاطر", "Fathir", 45, "Mekah", "Pencipta"),
            s(36, "يس", "Yasin", 83, "Mekah", "Yasin"),
            s(37, "الصافات", "Ash-Shaffat", 182, "Mekah", "Barisan-Barisan"),
            s(38, "ص", "Shad", 88, "Mekah", "Shad"),
            s(39, "الزمر", "Az-Zumar", 75, "Mekah", "Rombongan"),
            s(40, "غافر", "Ghafir", 85, "Mekah", "Yang Mengampuni"),
            s(41, "فصلت", "Fushshilat", 54, "Mekah", "Yang Dijelaskan"),
            s(42, "الشورى", "Asy-Syura", 53, "Mekah", "Musyawarah"),
            s(43, "الزخرف", "Az-Zukhruf", 89, "Mekah", "Perhiasan"),
            s(44, "الدخان", "Ad-Dukhan", 59, "Mekah", "Kabut"),
            s(45, "الجاثية", "Al-Jatsiyah", 37, "Mekah", "Yang Bertekuk Lutut"),
            s(46, "الأحقاف", "Al-Ahqaf", 35, "Mekah", "Bukit Pasir"),
            s(47, "محمد", "Muhammad", 38, "Madinah", "Muhammad"),
            s(48, "الفتح", "Al-Fath", 29, "Madinah", "Kemenangan"),
            s(49, "الحجرات", "Al-Hujurat", 18, "Madinah", "Kamar-Kamar"),
            s(50, "ق", "Qaf", 45, "Mekah", "Qaf"),
            s(51, "الذاريات", "Adz-Dzariyat", 60, "Mekah", "Angin yang Menerbangkan"),
            s(52, "الطور", "Ath-Thur", 49, "Mekah", "Bukit Tursina"),
            s(53, "النجم", "An-Najm", 62, "Mekah", "Bintang"),
            s(54, "القمر", "Al-Qamar", 55, "Mekah", "Bulan"),
            s(55, "الرحمن", "Ar-Rahman", 78, "Madinah", "Yang Maha Pengasih"),
            s(56, "الواقعة", "Al-Waqi'ah", 96, "Mekah", "Hari Kiamat"),
            s(57, "الحديد", "Al-Hadid", 29, "Madinah", "Besi"),
            s(58, "المجادلة", "Al-Mujadilah", 22, "Madinah", "Gugatan"),
            s(59, "الحشر", "Al-Hasyr", 24, "Madinah", "Pengusiran"),
            s(60, "الممتحنة", "Al-Mumtahanah", 13, "Madinah", "Wanita yang Diuji"),
            s(61, "الصف", "Ash-Shaff", 14, "Madinah", "Barisan"),
            s(62, "الجمعة", "Al-Jumu'ah", 11, "Madinah", "Jumat"),
            s(63, "المنافقون", "Al-Munafiqun", 11, "Madinah", "Orang-Orang Munafik"),
            s(64, "التغابن", "At-Taghabun", 18, "Madinah", "Pengungkapan Kesalahan"),
            s(65, "الطلاق", "Ath-Thalaq", 12, "Madinah", "Talak"),
            s(66, "التحريم", "At-Tahrim", 12, "Madinah", "Pengharaman"),
            s(67, "الملك", "Al-Mulk", 30, "Mekah", "Kerajaan"),
            s(68, "القلم", "Al-Qalam", 52, "Mekah", "Pena"),
            s(69, "الحاقة", "Al-Haqqah", 52, "Mekah", "Hari Kiamat"),
            s(70, "المعارج", "Al-Ma'arij", 44, "Mekah", "Tempat Naik"),
            s(71, "نوح", "Nuh", 28, "Mekah", "Nuh"),
            s(72, "الجن", "Al-Jinn", 28, "Mekah", "Jin"),
            s(73, "المزمل", "Al-Muzzammil", 20, "Mekah", "Orang yang Berselimut"),
            s(74, "المدثر", "Al-Muddatstsir", 56, "Mekah", "Orang yang Berkemul"),
            s(75, "القيامة", "Al-Qiyamah", 40, "Mekah", "Hari Kiamat"),
            s(76, "الانسان", "Al-Insan", 31, "Madinah", "Manusia"),
            s(77, "المرسلات", "Al-Mursalat", 50, "Mekah", "Malaikat yang Diutus"),
            s(78, "النبإ", "An-Naba'", 40, "Mekah", "Berita Besar"),
            s(79, "النازعات", "An-Nazi'at", 46, "Mekah", "Malaikat yang Mencabut"),
            s(80, "عبس", "'Abasa", 42, "Mekah", "Bermuka Masam"),
            s(81, "التكوير", "At-Takwir", 29, "Mekah", "Penggulungan"),
            s(82, "الإنفطار", "Al-Infithar", 19, "Mekah", "Terbelah"),
            s(83, "المطففين", "Al-Muthaffifin", 36, "Mekah", "Orang-Orang Curang"),
            s(84, "الإنشقاق", "Al-Insyiqaq", 25, "Mekah", "Terbelah"),
            s(85, "البروج", "Al-Buruj", 22, "Mekah", "Gugusan Bintang"),
            s(86, "الطارق", "Ath-Thariq", 17, "Mekah", "Yang Datang di Malam Hari"),
            s(87, "الأعلى", "Al-A'la", 19, "Mekah", "Yang Paling Tinggi"),
            s(88, "الغاشية", "Al-Ghasyiyah", 26, "Mekah", "Hari Kiamat"),
            s(89, "الفجر", "Al-Fajr", 30, "Mekah", "Fajar"),
            s(90, "البلد", "Al-Balad", 20, "Mekah", "Negeri"),
            s(91, "الشمس", "Asy-Syams", 15, "Mekah", "Matahari"),
            s(92, "الليل", "Al-Lail", 21, "Mekah", "Malam"),
            s(93, "الضحى", "Adh-Dhuha", 11, "Mekah", "Duha"),
            s(94, "الشرح", "Asy-Syarh", 8, "Mekah", "Lapang"),
            s(95, "التين", "At-Tin", 8, "Mekah", "Buah Tin"),
            s(96, "العلق", "Al-'Alaq", 19, "Mekah", "Segumpal Darah"),
            s(97, "القدر", "Al-Qadr", 5, "Mekah", "Kemuliaan"),
            s(98, "البينة", "Al-Bayyinah", 8, "Madinah", "Bukti Nyata"),
            s(99, "الزلزلة", "Az-Zalzalah", 8, "Madinah", "Guncangan"),
            s(100, "العاديات", "Al-'Adiyat", 11, "Mekah", "Kuda Perang"),
            s(101, "القارعة", "Al-Qari'ah", 11, "Mekah", "Hari Kiamat"),
            s(102, "التكاثر", "At-Takatsur", 8, "Mekah", "Bermegah-Megahan"),
            s(103, "العصر", "Al-'Ashr", 3, "Mekah", "Masa"),
            s(104, "الهمزة", "Al-Humazah", 9, "Mekah", "Pengumpat"),
            s(105, "الفيل", "Al-Fil", 5, "Mekah", "Gajah"),
            s(106, "قريش", "Quraisy", 4, "Mekah", "Suku Quraisy"),
            s(107, "الماعون", "Al-Ma'un", 7, "Mekah", "Barang yang Berguna"),
            s(108, "الكوثر", "Al-Kautsar", 3, "Mekah", "Nikmat yang Banyak"),
            s(109, "الكافرون", "Al-Kafirun", 6, "Mekah", "Orang-Orang Kafir"),
            s(110, "النصر", "An-Nashr", 3, "Madinah", "Pertolongan"),
            s(111, "المسد", "Al-Lahab", 5, "Mekah", "Gejolak Api"),
            s(112, "الإخلاص", "Al-Ikhlas", 4, "Mekah", "Ikhlas"),
            s(113, "الفلق", "Al-Falaq", 5, "Mekah", "Subuh"),
            s(114, "الناس", "An-Nas", 6, "Mekah", "Manusia")
        )
    }

    val offlineBundledDetails: Map<Int, QuranSurahDetail> by lazy {
        mapOf(
            1 to QuranSurahDetail(
                nomor = 1, nama = "الفاتحة", namaLatin = "Al-Fatihah", jumlahAyat = 7,
                tempatTurun = "Mekah", arti = "Pembukaan", isFromOfflineCache = true,
                ayat = listOf(
                    QuranAyat(1, "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ", "Bismillāhir-raḥmānir-raḥīm(i).", "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang."),
                    QuranAyat(2, "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعٰلَمِيْنَۙ", "Al-ḥamdu lillāhi rabbil-'ālamīn(a).", "Segala puji bagi Allah, Tuhan seluruh alam,"),
                    QuranAyat(3, "الرَّحْمٰنِ الرَّحِيْمِۙ", "Ar-raḥmānir-raḥīm(i).", "Yang Maha Pengasih, Maha Penyayang,"),
                    QuranAyat(4, "مٰلِكِ يَوْمِ الدِّيْنِۗ", "Māliki yaumid-dīn(i).", "Pemilik hari pembalasan."),
                    QuranAyat(5, "اِيَّاكَ نَعْبُدُ وَاِيَّاكَ نَسْتَعِيْنُۗ", "Iyyāka na'budu wa iyyāka nasta'īn(u).", "Hanya kepada Engkaulah kami menyembah dan hanya kepada Engkaulah kami mohon pertolongan."),
                    QuranAyat(6, "اِهْدِنَا الصِّرَاطَ الْمُسْتَقِيْمَۙ", "Ihdinaṣ-ṣirāṭal-mustaqīm(a).", "Tunjukilah kami jalan yang lurus,"),
                    QuranAyat(7, "صِرَاطَ الَّذِيْنَ اَنْعَمْتَ عَلَيْهِمْ ەۙ غَيْرِ الْمَغْضُوْبِ عَلَيْهِمْ وَلَا الضَّاۤلِّيْنَ", "Ṣirāṭal-lażīna an'amta 'alaihim, gairil-magḍūbi 'alaihim wa laḍ-ḍāllīn(a).", "(yaitu) jalan orang-orang yang telah Engkau beri nikmat kepadanya; bukan (jalan) mereka yang dimurkai, dan bukan (pula jalan) mereka yang sesat.")
                )
            ),
            103 to QuranSurahDetail(
                nomor = 103, nama = "العصر", namaLatin = "Al-'Ashr", jumlahAyat = 3,
                tempatTurun = "Mekah", arti = "Masa", isFromOfflineCache = true,
                ayat = listOf(
                    QuranAyat(1, "وَالْعَصْرِۙ", "Wal-'aṣr(i).", "Demi masa,"),
                    QuranAyat(2, "اِنَّ الْاِنْسَانَ لَفِيْ خُسْرٍۙ", "Innal-insāna lafī khusr(in).", "sungguh, manusia berada dalam kerugian,"),
                    QuranAyat(3, "اِلَّا الَّذِيْنَ اٰمَنُوْا وَعَمِلُوا الصّٰلِحٰتِ وَتَوَاصَوْا بِالْحَقِّ ەۙ وَتَوَاصَوْا بِالصَّبْرِ", "Illal-lażīna āmanū wa 'amiluṣ-ṣāliḥāti wa tawāṣau bil-ḥaqqi wa tawāṣau biṣ-ṣabr(i).", "kecuali orang-orang yang beriman dan mengerjakan kebajikan serta saling menasihati untuk kebenaran dan saling menasihati untuk kesabaran.")
                )
            ),
            108 to QuranSurahDetail(
                nomor = 108, nama = "الكوثر", namaLatin = "Al-Kautsar", jumlahAyat = 3,
                tempatTurun = "Mekah", arti = "Nikmat yang Banyak", isFromOfflineCache = true,
                ayat = listOf(
                    QuranAyat(1, "اِنَّآ اَعْطَيْنٰكَ الْكَوْثَرَۗ", "Innā a'ṭainākal-kauṡar(a).", "Sungguh, Kami telah memberimu (Muhammad) nikmat yang banyak."),
                    QuranAyat(2, "فَصَلِّ لِرَبِّكَ وَانْحَرْۗ", "Faṣalli lirabbika wanḥar.", "Maka laksanakanlah salat karena Tuhanmu, dan berkurbanlah."),
                    QuranAyat(3, "اِنَّ شَانِئَكَ هُوَ الْاَبْتَرُ", "Inna syāni'aka huwal-abtar(u).", "Sungguh, orang-orang yang membencimu dialah yang terputus.")
                )
            ),
            109 to QuranSurahDetail(
                nomor = 109, nama = "الكافرون", namaLatin = "Al-Kafirun", jumlahAyat = 6,
                tempatTurun = "Mekah", arti = "Orang-Orang Kafir", isFromOfflineCache = true,
                ayat = listOf(
                    QuranAyat(1, "قُلْ يٰٓاَيُّهَا الْكٰفِرُوْنَۙ", "Qul yā ayyuhal-kāfirūn(a).", "Katakanlah (Muhammad), \"Wahai orang-orang kafir!\""),
                    QuranAyat(2, "لَآ اَعْبُدُ مَا تَعْبُدُوْنَۙ", "Lā a'budu mā ta'budūn(a).", "Aku tidak akan menyembah apa yang kamu sembah,"),
                    QuranAyat(3, "وَلَآ اَنْتُمْ عٰبِدُوْنَ مَآ اَعْبُدُۚ", "Wa lā antum 'ābidūna mā a'bud(u).", "dan kamu bukan penyembah apa yang aku sembah,"),
                    QuranAyat(4, "وَلَآ اَنَا۠ عَابِدٌ مَّا عَبَدْتُّمْۙ", "Wa lā ana 'ābidum mā 'abattum.", "dan aku tidak pernah menjadi penyembah apa yang kamu sembah,"),
                    QuranAyat(5, "وَلَآ اَنْتُمْ عٰبِدُوْنَ مَآ اَعْبُدُۗ", "Wa lā antum 'ābidūna mā a'bud(u).", "dan kamu tidak pernah (pula) menjadi penyembah apa yang aku sembah."),
                    QuranAyat(6, "لَكُمْ دِيْنُكُمْ وَلِيَ دِيْنِ", "Lakum dīnukum wa liya dīn(i).", "Untukmu agamamu, dan untukku agamaku.")
                )
            ),
            110 to QuranSurahDetail(
                nomor = 110, nama = "النصر", namaLatin = "An-Nashr", jumlahAyat = 3,
                tempatTurun = "Madinah", arti = "Pertolongan", isFromOfflineCache = true,
                ayat = listOf(
                    QuranAyat(1, "اِذَا جَاۤءَ نَصْرُ اللّٰهِ وَالْفَتْحُۙ", "Iżā jā'a naṣrullāhi wal-fatḥ(u).", "Apabila telah datang pertolongan Allah dan kemenangan,"),
                    QuranAyat(2, "وَرَاَيْتَ النَّاسَ يَدْخُلُوْنَ فِيْ دِيْنِ اللّٰهِ اَفْوَاجًاۙ", "Wa ra'aitan-nāsa yadkhulūna fī dīnillāhi afwājā(n).", "dan engkau melihat manusia berbondong-bondong masuk agama Allah,"),
                    QuranAyat(3, "فَسَبِّحْ بِحَمْدِ رَبِّكَ وَاسْتَغْفِرْهُۗ اِنَّهٗ كَانَ تَوَّابًا", "Fasabbiḥ biḥamdi rabbika wastagfirh(u), innahū kāna tawwābā(n).", "maka bertasbihlah dengan memuji Tuhanmu dan mohonlah ampunan kepada-Nya. Sungguh, Dia Maha Penerima tobat.")
                )
            ),
            112 to QuranSurahDetail(
                nomor = 112, nama = "الإخلاص", namaLatin = "Al-Ikhlas", jumlahAyat = 4,
                tempatTurun = "Mekah", arti = "Ikhlas", isFromOfflineCache = true,
                ayat = listOf(
                    QuranAyat(1, "قُلْ هُوَ اللّٰهُ اَحَدٌۚ", "Qul huwallāhu aḥad(un).", "Katakanlah (Muhammad), \"Dialah Allah, Yang Maha Esa.\""),
                    QuranAyat(2, "اَللّٰهُ الصَّمَدُۚ", "Allāhuṣ-ṣamad(u).", "Allah tempat meminta segala sesuatu."),
                    QuranAyat(3, "لَمْ يَلِدْ وَلَمْ يُوْلَدْۙ", "Lam yalid wa lam yūlad.", "(Allah) tidak beranak dan tidak pula diperanakkan."),
                    QuranAyat(4, "وَلَمْ يَكُنْ لَّهٗ كُفُوًا اَحَدٌ", "Wa lam yakul lahū kufuwan aḥad(un).", "Dan tidak ada sesuatu yang setara dengan Dia.")
                )
            ),
            113 to QuranSurahDetail(
                nomor = 113, nama = "الفلق", namaLatin = "Al-Falaq", jumlahAyat = 5,
                tempatTurun = "Mekah", arti = "Subuh", isFromOfflineCache = true,
                ayat = listOf(
                    QuranAyat(1, "قُلْ اَعُوْذُ بِرَبِّ الْفَلَقِۙ", "Qul a'ūżu birabbil-falaq(i).", "Katakanlah, \"Aku berlindung kepada Tuhan yang menguasai subuh (fajar),"),
                    QuranAyat(2, "مِنْ شَرِّ مَا خَلَقَۙ", "Min syarri mā khalaq(a).", "dari kejahatan (makhluk yang) Dia ciptakan,"),
                    QuranAyat(3, "وَمِنْ شَرِّ غَاسِقٍ اِذَا وَقَبَۙ", "Wa min syarri gāsiqin iżā waqab(a).", "dan dari kejahatan malam apabila telah gelap gulita,"),
                    QuranAyat(4, "وَمِنْ شَرِّ النَّفّٰثٰتِ فِي الْعُقَدِۙ", "Wa min syarrin-naffāṡāti fil-'uqad(i).", "dan dari kejahatan (perempuan-perempuan) penyihir yang meniup pada buhul-buhul (talinya),"),
                    QuranAyat(5, "وَمِنْ شَرِّ حَاسِدٍ اِذَا حَسَدَ", "Wa min syarri ḥāsidin iżā ḥasad(a).", "dan dari kejahatan orang yang dengki apabila dia dengki.\"")
                )
            ),
            114 to QuranSurahDetail(
                nomor = 114, nama = "الناس", namaLatin = "An-Nas", jumlahAyat = 6,
                tempatTurun = "Mekah", arti = "Manusia", isFromOfflineCache = true,
                ayat = listOf(
                    QuranAyat(1, "قُلْ اَعُوْذُ بِرَبِّ النَّاسِۙ", "Qul a'ūżu birabbin-nās(i).", "Katakanlah, \"Aku berlindung kepada Tuhannya manusia,"),
                    QuranAyat(2, "مَلِكِ النَّاسِۙ", "Malikin-nās(i).", "Raja manusia,"),
                    QuranAyat(3, "اِلٰهِ النَّاسِۙ", "Ilāhin-nās(i).", "sembahan manusia,"),
                    QuranAyat(4, "مِنْ شَرِّ الْوَسْوَاسِ ەۙ الْخَنَّاسِۙ", "Min syarril-waswāsil-khannās(i).", "dari kejahatan (bisikan) setan yang bersembunyi,"),
                    QuranAyat(5, "الَّذِيْ يُوَسْوِسُ فِيْ صُدُوْرِ النَّاسِۙ", "Allażī yuwaswisu fī ṣudūrin-nās(i).", "yang membisikkan (kejahatan) ke dalam dada manusia,"),
                    QuranAyat(6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "Minal-jinnati wan-nās(i).", "dari (golongan) jin dan manusia.\"")
                )
            )
        )
    }

    private fun s(nomor: Int, nama: String, namaLatin: String, jumlahAyat: Int, tempatTurun: String, arti: String) =
        QuranSurahSummary(
            nomor = nomor,
            nama = nama,
            namaLatin = namaLatin,
            jumlahAyat = jumlahAyat,
            tempatTurun = tempatTurun,
            arti = arti,
            isCachedOffline = nomor in setOf(1, 103, 108, 109, 110, 112, 113, 114)
        )
}
