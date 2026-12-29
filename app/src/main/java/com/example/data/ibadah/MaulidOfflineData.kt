package com.example.data.ibadah

/**
 * Antologi Maulid & Qosidah selaras daftar NU Online Super App:
 * 7 kitab Maulid utama + Qasidah populer.
 * Seluruh kitab memiliki teks cadangan offline bawaan (menggunakan ulang BarzanjiData
 * untuk Al-Barzanji agar tidak duplikasi) dan dapat diperkaya online melalui
 * repositori JSON terbuka berbasis rujukan NU Online (sholawat-json).
 */
object MaulidOfflineData {

    val catalog: List<MaulidBook> = listOf(
        MaulidBook(
            id = "barzanji",
            title = "Maulid Al-Barzanji",
            author = "Sayyid Ja'far bin Hasan al-Barzanji",
            category = MaulidBookCategory.MAULID,
            description = "Rawi 1–19, Mahallul Qiyam (Ya Nabi Salam 'Alaika), dan Doa Penutup.",
            nuOnlineSlug = "barzanji",
            expectedFaslCount = 19
        ),
        MaulidBook(
            id = "diba",
            title = "Maulid Ad-Diba'i",
            author = "Imam Abdurrahman ad-Diba'i",
            category = MaulidBookCategory.MAULID,
            description = "Ya Rabbi Sholli 'ala Muhammad, rawi kelahiran, Mahallul Qiyam, dan doa.",
            nuOnlineSlug = "diba",
            expectedFaslCount = 26
        ),
        MaulidBook(
            id = "simthudduror",
            title = "Simthudduror",
            author = "Habib Ali bin Muhammad al-Habsyi",
            category = MaulidBookCategory.MAULID,
            description = "Untaian mutiara kisah agung Maulid Nabi SAW beserta Mahallul Qiyam & doa.",
            nuOnlineSlug = "simtudduror",
            expectedFaslCount = 16
        ),
        MaulidBook(
            id = "burdah",
            title = "Qasidah Burdah",
            author = "Imam Syarafuddin al-Bushiri",
            category = MaulidBookCategory.MAULID,
            description = "Fasal 1–10 pujian & mahabbah kepada Rasulullah SAW dengan jawab Maulaya Sholli.",
            nuOnlineSlug = "burdah",
            expectedFaslCount = 10
        ),
        MaulidBook(
            id = "dhiyaul_lami",
            title = "Adh-Dhiya'ul Lami'",
            author = "Al-Habib Umar bin Hafiz",
            category = MaulidBookCategory.MAULID,
            description = "Cahaya yang berkilau — Maulid kontemporer karya guru besar Tarim, Hadramaut.",
            nuOnlineSlug = "dhiyaul_lami",
            expectedFaslCount = 12
        ),
        MaulidBook(
            id = "syaraful_anam",
            title = "Maulid Syaraful Anam",
            author = "Imam Syihabuddin al-Hariri",
            category = MaulidBookCategory.MAULID,
            description = "Pembukaan As-Salamu 'Alaik, kelahiran Nabi SAW, Mahallul Qiyam & doa.",
            nuOnlineSlug = null
        ),
        MaulidBook(
            id = "al_azab",
            title = "Maulid Al-Azab",
            author = "Syekh Muhammad al-Azab",
            category = MaulidBookCategory.MAULID,
            description = "Sastra maulid indah bernuansa syair Arab klasik dan doa keberkahan.",
            nuOnlineSlug = null
        ),
        MaulidBook(
            id = "qasidah_pilihan",
            title = "Qasidah & Sholawat Populer",
            author = "Khazanah Ahlussunnah wal Jama'ah",
            category = MaulidBookCategory.QASIDAH,
            description = "Kumpulan qasidah majelis: Sholawat Badar, Qasidah Muhammadiyyah, Ya Hanana, Busyro Lana, Qod Kafani, dll.",
            nuOnlineSlug = null
        )
    )

    fun offlineChapters(bookId: String): List<MaulidChapter> = when (bookId) {
        "barzanji" -> BarzanjiData.sections.map { s ->
            MaulidChapter(
                id = s.id,
                numberLabel = s.numberLabel,
                title = s.title,
                subtitle = s.subtitle,
                arabic = s.arabic,
                latin = s.latin,
                translation = s.translation,
                isQiyam = s.isQiyam,
                chorusArabic = if (s.hasChorusAfter) BarzanjiData.chorusArabic else "",
                chorusLatin = if (s.hasChorusAfter) BarzanjiData.chorusLatin else ""
            )
        }
        "diba" -> dibaChapters
        "simthudduror" -> simthuddurorChapters
        "burdah" -> burdahChapters
        "dhiyaul_lami" -> dhiyaulLamiChapters
        "syaraful_anam" -> syarafulAnamChapters
        "al_azab" -> alAzabChapters
        "qasidah_pilihan" -> qasidahPilihanChapters
        else -> emptyList()
    }

    private val dibaChapters: List<MaulidChapter> = listOf(
        MaulidChapter(
            id = "db_1",
            numberLabel = "Pembuka",
            title = "Yaa Rabbi Shalli 'Alaa Muhammad",
            subtitle = "Pembukaan maulid dengan sholawat & munajat",
            arabic = "يَا رَبِّ صَلِّ عَلَى مُحَمَّدٍ ۞ يَا رَبِّ صَلِّ عَلَيْهِ وَسَلِّمْ\nيَا رَبِّ بَلِّغْهُ الْوَسِيْلَةَ ۞ يَا رَبِّ خُصَّهُ بِالْفَضِيْلَةِ\nيَا رَبِّ وَارْضَ عَنِ الصَّحَابَةِ ۞ يَا رَبِّ وَارْضَ عَنِ السُّلَالَةِ\nيَا رَبِّ وَارْضَ عَنِ الْمَشَايِخِ ۞ يَا رَبِّ فَارْحَمْ وَالِدِيْنَا\nيَا رَبِّ وَارْحَمْنَا جَمِيْعًا ۞ يَا رَبِّ وَاغْفِرْ لِكُلِّ مُذْنِبٍ.",
            latin = "Yaa rabbi shalli 'alaa Muhammad * Yaa rabbi shalli 'alaihi wa sallim.\nYaa rabbi ballighhul wasiilah * Yaa rabbi khushshahu bil fadhiilah.\nYaa rabbi wardha 'anish shahaabah * Yaa rabbi wardha 'anis sulaalah.\nYaa rabbi wardha 'anil masyaayikh * Yaa rabbi farham waalidiinaa.\nYaa rabbi warhamnaa jamii'aa * Yaa rabbi waghfir likulli mudznib.",
            translation = "Ya Tuhanku, limpahkanlah sholawat kepada Nabi Muhammad SAW dan salam sejahtera atasnya. Sampaikanlah beliau kepada derajat wasilah dan keutamaan. Ridhailah para sahabat, keturunan, dan guru-guru kami. Rahmatilah orang tua kami, kami semua, dan ampunilah setiap pendosa."
        ),
        MaulidChapter(
            id = "db_2",
            numberLabel = "Fasal 1",
            title = "Innaa Fatahnaa & Laqad Jaa'akum",
            subtitle = "Ayat pembuka kemuliaan Rasulullah SAW",
            arabic = "إِنَّا فَتَحْنَا لَكَ فَتْحًا مُبِيْنًا، لِيَغْفِرَ لَكَ اللهُ مَا تَقَدَّمَ مِنْ ذَنْبِكَ وَمَا تَأَخَّرَ وَيُتِمَّ نِعْمَتَهُ عَلَيْكَ وَيَهْدِيَكَ صِرَاطًا مُسْتَقِيْمًا.\nلَقَدْ جَاءَكُمْ رَسُوْلٌ مِنْ أَنْفُسِكُمْ عَزِيْزٌ عَلَيْهِ مَا عَنِتُّمْ حَرِيْصٌ عَلَيْكُمْ بِالْمُؤْمِنِيْنَ رَءُوْفٌ رَحِيْمٌ.",
            latin = "Innaa fatahnaa laka fathan mubiinaa, liyaghfira lakallaahu maa taqaddama min dzanbika wa maa ta'akhkhara wa yutimma ni'matahuu 'alaika wa yahdiyaka shiraathan mustaqiimaa.\nLaqad jaa'akum rasuulum min anfusikum 'aziizun 'alaihi maa 'anittum hariishun 'alaikum bil mu'miniina ra'uufur rahiim.",
            translation = "Sungguh Kami telah memberikan kepadamu kemenangan yang nyata. Sungguh telah datang kepadamu seorang Rasul dari kaummu sendiri, berat terasa olehnya penderitaanmu, sangat menginginkan keimanan bagi kamu, amat belas kasihan lagi penyayang terhadap orang-orang mukmin."
        ),
        MaulidChapter(
            id = "db_3",
            numberLabel = "Fasal 2",
            title = "Pembukaan Kisah — Alhamdu Lillaahil Qawiyyi",
            subtitle = "Pujian keagungan Allah & pemuliaan Nur Muhammad SAW",
            arabic = "اَلْحَمْدُ لِلّٰهِ الْقَوِيِّ سُلْطَانُهُ، اَلْوَاضِحِ بُرْهَانُهُ، اَلْمَبْسُوْطِ فِي الْوُجُوْدِ كَرَمُهُ وَإِحْسَانُهُ، تَعَالَى مَجْدُهُ وَعَظُمَ شَانُهُ. خَلَقَ الْخَلْقَ لِحِكْمَةٍ وَطَوَى عَلَيْهَا عِلْمَهُ، وَبَسَطَ لَهُمْ مِنْ فَائِضِ الْمِنَّةِ مَا جَرَتْ بِهِ فِي أَقْدَارِهِ الْقِسْمَةُ.",
            latin = "Alhamdu lillaahil qawiyyi sulthaanuh, al-waadhihi burhaanuh, al-mabsuuthi fil wujuudi karamuhu wa ihsaanuh, ta'aalaa majduhu wa 'azhuma syaanuh. Khalaqal khalqa lihikmatin wa thawaa 'alaihaa 'ilmah, wa basatha lahum min faa'idhil minnati maa jarat bihii fii aqdaarihil qismah.",
            translation = "Segala puji bagi Allah yang Maha Kuat kekuasaan-Nya, jelas bukti-Nya, terbentang luas kemurahan dan kebaikan-Nya di seluruh alam. Dia menciptakan makhluk dengan hikmah dan melimpahkan anugerah-Nya sesuai ketetapan-Nya.",
            chorusArabic = "اَللّٰهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَيْهِ.",
            chorusLatin = "Allaahumma shalli wa sallim wa baarik 'alaiih."
        ),
        MaulidChapter(
            id = "db_4",
            numberLabel = "Fasal 3",
            title = "Kelahiran Rasulullah SAW & Gembira Alam Semesta",
            subtitle = "Qila huwa Adam — Keutamaan Nabi melebihi seluruh alam",
            arabic = "فَاهْتَزَّ الْعَرْشُ طَرَبًا وَاسْتِبْشَارًا، وَازْدَادَ الْكُرْسِيُّ هَيْبَةً وَوَقَارًا، وَامْتَلَأَتِ السَّمٰوٰتُ أَنْوَارًا، وَضَجَّتِ الْمَلَائِكَةُ تَهْلِيْلًا وَتَمْجِيْدًا وَاسْتِغْفَارًا. سُبْحَانَ اللهِ وَالْحَمْدُ لِلّٰهِ وَلَا إِلٰهَ إِلَّا اللهُ وَاللهُ أَكْبَرُ.",
            latin = "Fahtazzal 'arsyu tharaban was tibsyaaraa, wazdaadal kursiyyu haibatan wa waqaaraa, wamtala'atis samaawaatu anwaaraa, wa dhajjatil malaa'ikatu tahliilan wa tamjiidan was tighfaaraa. Subhaanallaahi wal hamdu lillaahi wa laa ilaaha illallaahu wallaahu akbar.",
            translation = "Maka bergetarlah 'Arsy karena gembira dan penuh kabar baik, bertambahlah wibawa Kursi, penuhlah langit dengan cahaya, serta bergemalah para malaikat membaca tahlil, tamjid, dan istighfar."
        ),
        MaulidChapter(
            id = "db_qiyam",
            numberLabel = "Mahallul Qiyam",
            title = "Yaa Nabii Salaam 'Alaika (Diba'i)",
            subtitle = "Berdiri menghormati kelahiran Rasulullah SAW",
            isQiyam = true,
            arabic = "يَا نَبِيْ سَلَامٌ عَلَيْكَ ۞ يَا رَسُوْلُ سَلَامٌ عَلَيْكَ\nيَا حَبِيْبُ سَلَامٌ عَلَيْكَ ۞ صَلَوَاتُ اللهِ عَلَيْكَ\n\nأَشْرَقَ الْبَدْرُ عَلَيْنَا ۞ فَاخْتَفَتْ مِنْهُ الْبُدُوْرُ\nمِثْلَ حُسْنِكَ مَا رَأَيْنَا ۞ قَطُّ يَا وَجْهَ السُّرُوْرِ\n\nمَرْحَبًا يَا نُوْرَ الْعَيْنِ ۞ مَرْحَبًا جَدَّ الْحُسَيْنِ\nمَرْحَبًا أَهْلًا وَسَهْلًا ۞ مَرْحَبًا يَا خَيْرَ دَاعٍ.",
            latin = "Yaa Nabii salaam 'alaika * Yaa Rasuulu salaam 'alaika\nYaa Habiibu salaam 'alaika * Shalawaatullaahi 'alaika.\n\nAsyraqal badru 'alainaa * Fakhtafat minhul buduur\nMitsla husnika maa ra'ainaa * Qaththu yaa wajhas suruur.\n\nMarhaban yaa nuural 'ain * Marhaban jaddal Husain\nMarhaban ahlan wa sahlan * Marhaban yaa khaira daa'.",
            translation = "Wahai Nabi, salam atasmu. Wahai Rasul, salam atasmu. Wahai Kekasih, salam atasmu. Selamat datang wahai cahaya mata, kakek Sayyidina Husain, sebaik-baik penyeru menuju Allah."
        ),
        MaulidChapter(
            id = "db_doa",
            numberLabel = "Doa Penutup",
            title = "Doa Maulid Ad-Diba'i",
            subtitle = "Memohon ampunan, rahmat & syafaat Rasulullah SAW",
            arabic = "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ. اَللّٰهُمَّ صَلِّ وَسَلِّمْ عَلَى سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِيْنَ. اَللّٰهُمَّ يَا مَنْ بِحَبِيْبِكَ تَشَرَّفَ الْوُجُوْدُ، اجْمَعْنَا بِهِ فِيْ دَارِ الْخُلُوْدِ، وَاغْفِرْ ذُنُوْبَنَا وَاسْتُرْ عُيُوْبَنَا وَاقْضِ حَاجَاتِنَا وَاجْعَلْ خِتَامَنَا حُسْنَ الْخَاتِمَةِ.",
            latin = "Alhamdu lillaahi rabbil 'aalamiin. Allaahumma shalli wa sallim 'alaa sayyidinaa Muhammadin wa 'alaa aalihi wa shahbihi ajma'iin. Allaahumma yaa man bihabiibika tasyarrafal wujuud, ijma'naa bihii fii daaril khuluud, waghfir dzunuubanaa wastur 'uyuubanaa waqdhi haajaatinaa waj'al khitaamanaa husnal khaatimah.",
            translation = "Segala puji bagi Allah Tuhan semesta alam. Ya Allah limpahkan sholawat atas Nabi Muhammad, keluarga, dan sahabatnya. Kumpulkanlah kami bersama kekasih-Mu di surga keabadian, ampunilah dosa kami, tutuplah aib kami, tunaikan hajat kami, dan akhirilah hidup kami dalam husnul khatimah."
        )
    )

    private val simthuddurorChapters: List<MaulidChapter> = listOf(
        MaulidChapter(
            id = "sd_1",
            numberLabel = "Fasal 1",
            title = "Yaa Rabbi Shalli 'Alaa Muhammad (Simthudduror)",
            subtitle = "Pembukaan Maulid Habsyi",
            arabic = "يَا رَبِّ صَلِّ عَلَى مُحَمَّدٍ ۞ مَا لَاحَ فِي الْأُفْقِ نُوْرُ كَوْكَبٍ\nيَا رَبِّ صَلِّ عَلَى مُحَمَّدٍ ۞ اَلْفَاتِحِ الْخَاتِمِ الْمُقَرَّبِ\nيَا رَبِّ صَلِّ عَلَى مُحَمَّدٍ ۞ اَلْمُصْطَفَى الْمُجْتَبَى الْمُحَبَّبِ.",
            latin = "Yaa rabbi shalli 'alaa Muhammad * Maa laaha fil ufqi nuuru kaukab.\nYaa rabbi shalli 'alaa Muhammad * Al-faatihil khaatimil muqarrab.\nYaa rabbi shalli 'alaa Muhammad * Al-mushthafal mujtabal muhabbab.",
            translation = "Ya Tuhanku, limpahkan sholawat kepada Nabi Muhammad selama bintang masih bersinar di ufuk; Sang Pembuka, Sang Penutup, hamba yang didekatkan, yang terpilih lagi dicintai."
        ),
        MaulidChapter(
            id = "sd_2",
            numberLabel = "Fasal 2",
            title = "Alhamdu Lillaahil Qawiyyi & Kemuliaan Sifat Nabi",
            subtitle = "Syi'ar pembuka untaian mutiara Habib Ali al-Habsyi",
            arabic = "اَلْحَمْدُ لِلّٰهِ الَّذِيْ أَنَارَ الْوُجُوْدَ بِطَلْعَةِ خَيْرِ الْبَرِيَّةِ، سَيِّدِنَا مُحَمَّدٍ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ ذِي السِّيْرَةِ الْمَرْضِيَّةِ وَالْأَخْلَاقِ الرَّضِيَّةِ. أَسْتَحْضِرُ فَيْضَ الْجُوْدِ بِذِكْرِ أَوْصَافِهِ الشَّرِيْفَةِ، مُرَتِّلًا مِنْ سِيْرَتِهِ أَزْهَرَ الصُّفُوْفِ.",
            latin = "Alhamdu lillaahil ladzii anaaral wujuuda bithal'ati khairil bariyyah, sayyidinaa Muhammadin shallallaahu 'alaihi wa sallama dzis siiratil mardhiyyati wal akhlaaqir radhiyyah.",
            translation = "Segala puji bagi Allah yang menerangi alam semesta dengan terbitnya sebaik-baik makhluk, junjungan kami Nabi Muhammad SAW yang berakhlak luhur dan perjalanan hidupnya diridhai.",
            chorusArabic = "اَللّٰهُمَّ صَلِّ وَسَلِّمْ أَشْرَفَ الصَّلَاةِ وَالتَّسْلِيْمِ عَلَى سَيِّدِنَا وَنَبِيِّنَا مُحَمَّدٍ الرَّؤُوْفِ الرَّحِيْمِ.",
            chorusLatin = "Allaahumma shalli wa sallim asyrafash shalaati wat tasliimi 'alaa sayyidinaa wa nabiyyinaa Muhammadinir ra'uufir rahiim."
        ),
        MaulidChapter(
            id = "sd_qiyam",
            numberLabel = "Mahallul Qiyam",
            title = "Asyraqal Kaunubtihaajan",
            subtitle = "Alam semesta bersinar gembira menyambut kelahiran Nabi SAW",
            isQiyam = true,
            arabic = "أَشْرَقَ الْكَوْنُ ابْتِهَاجًا ۞ بِوُجُوْدِ الْمُصْطَفَى أَحْمَدْ\nوَلِأَهْلِ الْكَوْنِ أُنْسٌ ۞ وَسُرُوْرٌ قَدْ تَجَدَّدْ\n\nفَاطْرَبُوْا يَا أَهْلَ الْمَثَانِيْ ۞ فَهَزَارُ الْيُمْنِ غَرَّدْ\nوَاسْتَضِيْئُوْا بِجَمَالٍ ۞ فَاقَ فِي الْحُسْنِ تَفَرَّدْ.",
            latin = "Asyraqal kaunubtihaajan * Biwujuudil mushthafaa Ahmad\nWa li'ahlil kauni unsun * Wa suruurun qad tajaddad.\n\nFathrabuu yaa ahlal matsaanii * Fahazaarul yumni gharrad\nWastadhii'uu bijamaalin * Faaqa fil husni tafarrad.",
            translation = "Alam semesta bersinar penuh suka cita dengan hadirnya Nabi pilihan Ahmad. Bagi penghuni semesta tercipta keakraban dan kebahagiaan yang selalu baru. Bergembiralah wahai ahli Al-Qur'an karena burung kebahagiaan telah berkicau, dan berteduhlah dalam cahaya keindahan beliau yang tiada tanding."
        ),
        MaulidChapter(
            id = "sd_doa",
            numberLabel = "Doa Penutup",
            title = "Doa Simthudduror",
            subtitle = "Mohon keberkahan majelis & kedekatan dengan Rasulullah SAW",
            arabic = "اَللّٰهُمَّ يَا مَنْ إِذَا رُفِعَتِ الْأَكُفُّ إِلَيْهِ لَمْ يَرُدَّهَا خَائِبَةً، اِجْعَلْ جَمْعَنَا هٰذَا جَمْعًا مَرْحُوْمًا، وَتَفَرُّقَنَا مِنْ بَعْدِهِ تَفَرُّقًا مَعْصُوْمًا، وَلَا تَجْعَلْ فِيْنَا وَلَا مَعَنَا شَقِيًّا وَلَا مَحْرُوْمًا، بِجَاهِ سَيِّدِنَا مُحَمَّدٍ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ.",
            latin = "Allaahumma yaa man idzaa rufi'atil akuffu ilaihi lam yaruddahaa khaa'ibah, ij'al jam'anaa haadzaa jam'an marhuumaa, wa tafarqunaa min ba'dihii tafaruqan ma'shuumaa, wa laa taj'al fiinaa wa laa ma'anaa syaqiyyan wa laa mahruumaa, bijaahi sayyidinaa Muhammadin shallallaahu 'alaihi wa sallam.",
            translation = "Ya Allah, Dzat yang tak pernah menolak tangan yang diangkat memohon kepada-Nya, jadikan perkumpulan ini penuh rahmat dan perpisahan sesudahnya terjaga dari keburukan, serta jangan Engkau jadikan seorang pun di antara kami celaka atau terhalang dari rahmat-Mu."
        )
    )

    private val burdahChapters: List<MaulidChapter> = listOf(
        MaulidChapter(
            id = "bd_1",
            numberLabel = "Fasal 1",
            title = "Al-Ghazal wa Syakwal Gharam (Kerinduan kepada Madinah)",
            subtitle = "Bait pembuka Qasidah Burdah Imam al-Bushiri",
            arabic = "مَوْلَايَ صَلِّ وَسَلِّمْ دَائِمًا أَبَدًا ۞ عَلَى حَبِيْبِكَ خَيْرِ الْخَلْقِ كُلِّهِمِ\n\nأَمِنْ تَذَكُّرِ جِيْرَانٍ بِذِيْ سَلَمِ ۞ مَزَجْتَ دَمْعًا جَرَى مِنْ مُقْلَةٍ بِدَمِ\nأَمْ هَبَّتِ الرِّيْحُ مِنْ تِلْقَاءِ كَاظِمَةٍ ۞ وَأَوْمَضَ الْبَرْقُ فِي الظَّلْمَاءِ مِنْ إِضَمِ.",
            latin = "Maulaaya shalli wa sallim daa'iman abadaa * 'Alaa habiibika khairil khalqi kullihimi.\nAmin tadzakkuri jiiraanin bidzii salami * Mazajta dam'an jaraa min muqlatin bidami.\nAm habbatir riihu min tilqaa'i kaazhimatin * Wa aumadhal barqu fizh zhalmaa'i min idhami.",
            translation = "Wahai Tuhanku, limpahkan sholawat dan salam selamanya atas kekasih-Mu sebaik-baik seluruh makhluk. Apakah karena mengingat sahabat di Dzi Salam engkau mencampur air mata dengan darah, ataukah angin berembus dari arah Kazhimah dan kilat menyambar di malam gelap dari Idham?",
            chorusArabic = "مَوْلَايَ صَلِّ وَسَلِّمْ دَائِمًا أَبَدًا ۞ عَلَى حَبِيْبِكَ خَيْرِ الْخَلْقِ كُلِّهِمِ",
            chorusLatin = "Maulaaya shalli wa sallim daa'iman abadaa * 'Alaa habiibika khairil khalqi kullihimi."
        ),
        MaulidChapter(
            id = "bd_2",
            numberLabel = "Fasal 3",
            title = "Madhun Nabi SAW (Pujian kepada Rasulullah SAW)",
            subtitle = "Bait masyhur Muhammadun Sayyidul Kaunain",
            arabic = "مُحَمَّدٌ سَيِّدُ الْكَوْنَيْنِ وَالثَّقَلَيْـ ۞ ـنِ وَالْفَرِيْقَيْنِ مِنْ عُرْبٍ وَمِنْ عَجَمِ\nنَبِيُّنَا الْآمِرُ النَّاهِيْ فَلَا أَحَدٌ ۞ أَبَرُّ فِيْ قَوْلِ لَا مِنْهُ وَلَا نَعَمِ\nهُوَ الْحَبِيْبُ الَّذِيْ تُرْجَى شَفَاعَتُهُ ۞ لِكُلِّ هَوْلٍ مِنَ الْأَهْوَالِ مُقْتَحَمِ.",
            latin = "Muhammadun sayyidul kaunaini wats tsaqalain * Wal fariiqaini min 'urbin wa min 'ajami.\nNabiyyunal aamirun naahii falaa ahadun * Abarru fii qauli laa minhu wa laa na'ami.\nHuwal habiibul ladzii turjaa syafaa'atuhu * Likulli haulin minal ahwaali muqtahami.",
            translation = "Nabi Muhammad adalah pemimpin dua alam, jin dan manusia, serta bangsa Arab dan non-Arab. Dialah kekasih Allah yang diharapkan syafaatnya di setiap kengerian hari kiamat yang menerjang.",
            chorusArabic = "مَوْلَايَ صَلِّ وَسَلِّمْ دَائِمًا أَبَدًا ۞ عَلَى حَبِيْبِكَ خَيْرِ الْخَلْقِ كُلِّهِمِ",
            chorusLatin = "Maulaaya shalli wa sallim daa'iman abadaa * 'Alaa habiibika khairil khalqi kullihimi."
        ),
        MaulidChapter(
            id = "bd_3",
            numberLabel = "Fasal 10",
            title = "Al-Munajat wa 'Ardhul Hajat (Doa Penutup Burdah)",
            subtitle = "Bait munajat memohon ampunan dan perlindungan",
            arabic = "يَا رَبِّ بِالْمُصْطَفَى بَلِّغْ مَقَاصِدَنَا ۞ وَاغْفِرْ لَنَا مَا مَضَى يَا وَاسِعَ الْكَرَمِ\nوَاغْفِرْ إِلٰهِيْ لِكُلِّ الْمُسْلِمِيْنَ بِمَا ۞ يَتْلُوْهُ فِي الْمَسْجِدِ الْأَقْصَى وَفِي الْحَرَمِ.",
            latin = "Yaa rabbi bil mushthafaa balligh maqaashidanaa * Waghfir lanaa maa madhaa yaa waasi'al karami.\nWaghfir ilaahii likullil muslimiina bimaa * Yatluuhu fil masjidil aqshaa wa fil harami.",
            translation = "Ya Tuhanku, dengan keberkahan Nabi pilihan sampaikanlah segala cita-cita kami dan ampunilah dosa-dosa kami yang telah lalu, wahai Dzat Yang Maha Luas kemurahan-Nya. Ampunilah pula seluruh kaum muslimin di seluruh penjuru bumi."
        )
    )

    private val dhiyaulLamiChapters: List<MaulidChapter> = listOf(
        MaulidChapter(
            id = "dl_1",
            numberLabel = "Pembuka",
            title = "Yaa Rabbi Shalli 'Alaa Muhammad (Habib Umar)",
            subtitle = "Pembukaan Maulid Adh-Dhiya'ul Lami'",
            arabic = "يَا رَبِّ صَلِّ عَلَى مُحَمَّدٍ ۞ حَبِيْبِكَ الشَّافِعِ الْمُشَفَّعِ\nيَا رَبِّ صَلِّ عَلَى مُحَمَّدٍ ۞ أَعْلَى الْوَرَى رُتْبَةً وَأَرْفَعِ\nيَا رَبِّ صَلِّ عَلَى مُحَمَّدٍ ۞ أَسْمَى الْبَرَايَا جَاهًا وَأَوْسَعِ.",
            latin = "Yaa rabbi shalli 'alaa Muhammad * Habiibikasy syaafi'il musyaffa'.\nYaa rabbi shalli 'alaa Muhammad * A'lal waraa rutbatan wa arfa'.\nYaa rabbi shalli 'alaa Muhammad * Asmal baraayaa jaahan wa ausa'.",
            translation = "Ya Tuhanku, limpahkan sholawat atas Nabi Muhammad kekasih-Mu, pemberi syafaat yang diterima syafaatnya, yang paling tinggi derajat dan kedudukannya di antara seluruh makhluk."
        ),
        MaulidChapter(
            id = "dl_qiyam",
            numberLabel = "Mahallul Qiyam",
            title = "Shalawaatullaahi Taghsyaa",
            subtitle = "Mahallul Qiyam Maulid Adh-Dhiya'ul Lami'",
            isQiyam = true,
            arabic = "يَا نَبِيْ سَلَامٌ عَلَيْكَ ۞ يَا رَسُوْلُ سَلَامٌ عَلَيْكَ\nيَا حَبِيْبُ سَلَامٌ عَلَيْكَ ۞ صَلَوَاتُ اللهِ عَلَيْكَ\n\nقَدْ كَفَانِيْ عِلْمُ رَبِّيْ ۞ مِنْ سُؤَالِيْ وَاخْتِيَارِيْ\nأَنْتَ نُوْرٌ فَوْقَ نُوْرٍ ۞ أَنْتَ مِصْبَاحُ الصُّدُوْرِ.",
            latin = "Yaa Nabii salaam 'alaika * Yaa Rasuulu salaam 'alaika\nYaa Habiibu salaam 'alaika * Shalawaatullaahi 'alaika.\nAnta nuurun fauqa nuur * Anta mishbaahush shuduur.",
            translation = "Wahai Nabi, salam sejahtera untukmu. Wahai Rasul, salam sejahtera untukmu. Engkau cahaya di atas cahaya, engkau pelita bagi hati manusia."
        ),
        MaulidChapter(
            id = "dl_doa",
            numberLabel = "Doa Penutup",
            title = "Doa Adh-Dhiya'ul Lami'",
            subtitle = "Memohon istiqamah meneladani sunnah Rasulullah SAW",
            arabic = "اَللّٰهُمَّ ارْزُقْنَا مُتَابَعَةَ نَبِيِّكَ سَيِّدِنَا مُحَمَّدٍ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ ظَاهِرًا وَبَاطِنًا، وَتَوَفَّنَا عَلَى مِلَّتِهِ، وَاحْشُرْنَا فِيْ زُمْرَتِهِ، وَاجْعَلْنَا مِنْ أَهْلِ شَفَاعَتِهِ وَمَحَبَّتِهِ.",
            latin = "Allaahummar zuqnaa mutaaba'ata nabiyyika sayyidinaa Muhammadin shallallaahu 'alaihi wa sallama zhaahiran wa baathinaa, wa tawaffanaa 'alaa millatihii, wahsyurnaa fii zumratihii, waj'alnaa min ahli syafaa'atihii wa mahabbatihii.",
            translation = "Ya Allah, karuniakan kami kemampuan mengikuti Nabi Muhammad SAW lahir dan batin, wafatkan kami di atas agamanya, kumpulkan kami dalam golongannya, dan jadikan kami termasuk orang-orang yang memperoleh syafaat dan cintanya."
        )
    )

    private val syarafulAnamChapters: List<MaulidChapter> = listOf(
        MaulidChapter(
            id = "sa_1",
            numberLabel = "Pembuka",
            title = "As-Salamu 'Alaik Zainal Anbiya'",
            subtitle = "Salam agung pembuka Maulid Syaraful Anam",
            arabic = "اَلسَّلَامُ عَلَيْكَ زَيْنَ الْأَنْبِيَاءِ ۞ اَلسَّلَامُ عَلَيْكَ أَتْقَى الْأَتْقِيَاءِ\nاَلسَّلَامُ عَلَيْكَ أَصْفَى الْأَصْفِيَاءِ ۞ اَلسَّلَامُ عَلَيْكَ أَزْكَى الْأَزْكِيَاءِ.",
            latin = "As-salaamu 'alaika zainal anbiyaa' * As-salaamu 'alaika atqal atqiyaa'.\nAs-salaamu 'alaika ashfal ashfiyaa' * As-salaamu 'alaika azkal azkiyaa'.",
            translation = "Salam sejahtera atasmu wahai hiasan para nabi, yang paling bertakwa, yang paling suci, dan yang paling bersih di antara manusia pilihan."
        ),
        MaulidChapter(
            id = "sa_qiyam",
            numberLabel = "Mahallul Qiyam",
            title = "Yaa Nabii Salaam 'Alaika (Syaraful Anam)",
            subtitle = "Berdiri menghormati kelahiran Baginda Nabi SAW",
            isQiyam = true,
            arabic = "يَا نَبِيْ سَلَامٌ عَلَيْكَ ۞ يَا رَسُوْلُ سَلَامٌ عَلَيْكَ\nيَا حَبِيْبُ سَلَامٌ عَلَيْكَ ۞ صَلَوَاتُ اللهِ عَلَيْكَ\n\nبُشْرَى لَنَا نِلْنَا الْمُنَى ۞ زَالَ الْعَنَا وَافَى الْهَنَا.",
            latin = "Yaa Nabii salaam 'alaika * Yaa Rasuulu salaam 'alaika\nYaa Habiibu salaam 'alaika * Shalawaatullaahi 'alaika.\nBusyraa lanaa nilnal munaa * Zaalal 'anaa waafal hanaa.",
            translation = "Wahai Nabi salam sejahtera untukmu. Kabar gembira bagi kami, telah tercapai cita-cita, sirna duka lara, datang kebahagiaan."
        )
    )

    private val alAzabChapters: List<MaulidChapter> = listOf(
        MaulidChapter(
            id = "az_1",
            numberLabel = "Pembuka",
            title = "Pembukaan Maulid Al-Azab",
            subtitle = "Pujian indah kepada Nabi Muhammad SAW",
            arabic = "أَنْتَ نُوْرُ اللهِ فَجْرًا ۞ جِئْتَ بَعْدَ الْعُسْرِ يُسْرًا\nرَبُّنَا أَعْلَاكَ قَدْرًا ۞ يَا إِمَامَ الْأَنْبِيَاءِ.\nاَللّٰهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى سَيِّدِنَا مُحَمَّدٍ النُّوْرِ الذَّاتِيِّ وَالسِّرِّ السَّارِيْ فِيْ سَائِرِ الْأَسْمَاءِ وَالصِّفَاتِ.",
            latin = "Allaahumma shalli wa sallim wa baarik 'alaa sayyidinaa Muhammadinin nuuridz dzaatiyyi was sirris saarii fii saa'iril asmaa'i wash shifaat.",
            translation = "Ya Allah, limpahkan sholawat, salam, dan keberkahan atas junjungan kami Nabi Muhammad, cahaya mulia yang membawa petunjuk bagi semesta alam."
        )
    )

    private val qasidahPilihanChapters: List<MaulidChapter> = listOf(
        MaulidChapter(
            id = "qs_1",
            numberLabel = "Qasidah 1",
            title = "Sholawat Badar",
            subtitle = "KH. Ali Manshur — Sholawat khas Nahdliyin",
            arabic = "صَلَاةُ اللهِ سَلَامُ اللهِ ۞ عَلَى طٰهَ رَسُوْلِ اللهِ\nصَلَاةُ اللهِ سَلَامُ اللهِ ۞ عَلَى يٰسٓ حَبِيْبِ اللهِ\n\nتَوَسَّلْنَا بِبِسْمِ اللهِ ۞ وَبِالْهَادِيْ رَسُوْلِ اللهِ\nوَكُلِّ مُجَاهِدٍ لِلّٰهِ ۞ بِأَهْلِ الْبَدْرِ يَا اللهُ.",
            latin = "Shalaatullaahi salaamullaahi * 'Alaa Thaahaa rasuulillaah\nShalaatullaahi salaamullaahi * 'Alaa Yaasiin habiibillaah.\nTawassalnaa bibismillaahi * Wa bil haadii rasuulillaah\nWa kulli mujaahidin lillaahi * Bi'ahlil badri yaa Allaah.",
            translation = "Rahmat dan salam Allah semoga tercurah atas Thaha Rasul Allah dan Yasin kekasih Allah. Kami bertawassul dengan nama Allah, Sang Pemberi Petunjuk Rasul Allah, seluruh pejuang di jalan Allah, dan Ahli Badar."
        ),
        MaulidChapter(
            id = "qs_2",
            numberLabel = "Qasidah 2",
            title = "Qasidah Muhammadiyyah",
            subtitle = "Imam al-Bushiri",
            arabic = "مُحَمَّدٌ أَشْرَفُ الْأَعْرَابِ وَالْعَجَمِ ۞ مُحَمَّدٌ خَيْرُ مَنْ يَمْشِيْ عَلَى قَدَمِ\nمُحَمَّدٌ بَاسِطُ الْمَعْرُوْفِ جَامِعُهُ ۞ مُحَمَّدٌ صَاحِبُ الْإِحْسَانِ وَالْكَرَمِ.",
            latin = "Muhammadun asyraful a'raabi wal 'ajami * Muhammadun khairu man yamsyii 'alaa qadami.\nMuhammadun baasithul ma'ruufi jaami'uhu * Muhammadun shaahibul ihsaani wal karami.",
            translation = "Muhammad adalah manusia paling mulia dari bangsa Arab maupun non-Arab, sebaik-baik insan yang berjalan di atas bumi, penyebar kebaikan, dan pemilik kedermawanan."
        ),
        MaulidChapter(
            id = "qs_3",
            numberLabel = "Qasidah 3",
            title = "Yaa Hanaanaa",
            subtitle = "Al-Habib Syech / Majelis Rasulullah",
            arabic = "ظَهَرَ الدِّيْنُ الْمُؤَيَّدْ ۞ بِظُهُوْرِ النَّبِيْ أَحْمَدْ\nيَا هَنَانَا بِمُحَمَّدْ ۞ ذٰلِكَ الْفَضْلُ مِنَ اللهِ\nيَا هَنَانَا، يَا هَنَانَا، يَا هَنَانَا.",
            latin = "Zhaharad diinul mu'ayyad * Bizhuhuurin nabii Ahmad.\nYaa hanaanaa bi Muhammad * Dzaalikal fadhlu minallaah.\nYaa hanaanaa, yaa hanaanaa, yaa hanaanaa.",
            translation = "Telah tampak agama yang dikuatkan dengan munculnya Nabi Ahmad. Betapa bahagianya kami dengan kehadiran Nabi Muhammad, itulah karunia terbesar dari Allah."
        ),
        MaulidChapter(
            id = "qs_4",
            numberLabel = "Qasidah 4",
            title = "Busyraa Lanaa",
            subtitle = "Qasidah syukur & kebahagiaan majelis",
            arabic = "بُشْرَى لَنَا نِلْنَا الْمُنَى ۞ زَالَ الْعَنَا وَافَى الْهَنَا\nوَالدَّهْرُ أَنْجَزَ وَعْدَهُ ۞ وَالْبِشْرُ أَضْحَى مُعْلَنَا.",
            latin = "Busyraa lanaa nilnal munaa * Zaalal 'anaa waafal hanaa.\nWad dahru anjaza wa'dahu * Wal bisyru adhhaa mu'lanaa.",
            translation = "Kabar gembira bagi kami, telah kami peroleh harapan. Sirna sudah kesusahan, datanglah kebahagiaan. Masa telah menepati janjinya dan kegembiraan tampak nyata."
        ),
        MaulidChapter(
            id = "qs_5",
            numberLabel = "Qasidah 5",
            title = "Qad Kafaanii 'Ilmu Rabbii",
            subtitle = "Imam Abdullah bin Alawi al-Haddad",
            arabic = "قَدْ كَفَانِيْ عِلْمُ رَبِّيْ ۞ مِنْ سُؤَالِيْ وَاخْتِيَارِيْ\nفَدُعَائِيْ وَابْتِهَالِيْ ۞ شَاهِدٌ لِيْ بِافْتِقَارِيْ\nفَلِهٰذَا السِّرِّ أَدْعُوْ ۞ فِيْ يَسَارِيْ وَعَسَارِيْ.",
            latin = "Qad kafaanii 'ilmu rabbii * Min su'aalii wakhtiyaarii.\nFadu'aa'ii wabtihaalii * Syaahidun lii biftiqaarii.\nFalihaadzas sirri ad'uu * Fii yasaarii wa 'asaarii.",
            translation = "Cukuplah bagiku ilmu Tuhanku daripada permintaan dan pilihanku sendiri. Doa dan munajatku adalah saksi akan kebutuhanku kepada-Nya dalam keadaan lapang maupun sempit."
        ),
        MaulidChapter(
            id = "qs_6",
            numberLabel = "Qasidah 6",
            title = "Yaa 'Aasyiqal Musthafaa",
            subtitle = "Pujian bagi para perindu Rasulullah SAW",
            arabic = "يَا عَاشِقَ الْمُصْطَفَى ۞ أَبْشِرْ بِنَيْلِ الْمُنَى\nقَدْ رَاقَ كَأْسُ الصَّفَا ۞ وَطَابَ وَفْدُ الْهَنَا.",
            latin = "Yaa 'aasyiqal mushthafaa * Absyir binailil munaa.\nQad raaqa ka'sush shafaa * Wa thaaba wafdul hanaa.",
            translation = "Wahai pecinta Nabi pilihan, bergembiralah karena akan meraih harapan. Telah jernih cawan kejernihan dan telah hadir rombongan kebahagiaan."
        )
    )
}
