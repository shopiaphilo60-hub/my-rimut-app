package com.example.data.ibadah

enum class BarzanjiCategory(val label: String) {
    RAWI("Rawi 1–19"),
    QIYAM("Mahallul Qiyam"),
    DOA("Doa Penutup")
}

data class BarzanjiSection(
    val id: String,
    val numberLabel: String,
    val title: String,
    val subtitle: String,
    val category: BarzanjiCategory,
    val arabic: String,
    val latin: String,
    val translation: String,
    val isQiyam: Boolean = false,
    val hasChorusAfter: Boolean = true
)

/**
 * Kitab Maulid Al-Barzanji (Sayyid Ja'far bin Hasan bin Abdul Karim al-Barzanji).
 * Memuat Rawi 1–19 (inti bacaan tiap rawi), Mahallul Qiyam, dan Doa Penutup Maulid,
 * lengkap dengan harakat Arab, transliterasi Latin, dan terjemahan bahasa Indonesia.
 */
object BarzanjiData {

    val chorusArabic = "عَطِّرِ اللّٰهُمَّ قَبْرَهُ الْكَرِيْمَ بِعَرْفٍ شَذِيٍّ مِنْ صَلَاةٍ وَتَسْلِيْمٍ، اَللّٰهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَيْهِ."
    val chorusLatin = "'Aththirillaahumma qabrahul kariima bi 'arfin syadziyyin min shalaatin wa tasliim. Allaahumma shalli wa sallim wa baarik 'alaiih."
    val chorusTranslation = "Ya Allah, harumkalah makam beliau yang mulia dengan semerbak wewangian sholawat dan salam. Ya Allah, limpahkanlah sholawat, salam, dan keberkahan kepada beliau."

    val sections: List<BarzanjiSection> = listOf(
        BarzanjiSection(
            id = "brz_1",
            numberLabel = "Rawi 1",
            title = "Pembukaan Maulid (Ibtida')",
            subtitle = "Memulai dengan nama Allah, pujian & sholawat atas Rasulullah SAW",
            category = BarzanjiCategory.RAWI,
            arabic = "بِسْمِ اللهِ الرَّحْمٰنِ الرَّحِيْمِ. أَبْتَدِئُ الْإِمْلَاءَ بِاسْمِ الذَّاتِ الْعَلِيَّةِ، مُسْتَدِرًّا فَيْضَ الْبَرَكَاتِ عَلَى مَا أَنَالَهُ وَأَوْلَاهُ. وَأُثَنِّيْ بِحَمْدٍ مَوَارِدُهُ سَائِغَةٌ هَنِيَّةٌ، مُمْتَطِيًا مِنَ الشُّكْرِ الْجَمِيْلِ مَطَايَاهُ. وَأُصَلِّيْ وَأُسَلِّمُ عَلَى النُّوْرِ الْمَوْصُوْفِ بِالتَّقَدُّمِ وَالْأَوَّلِيَّةِ، اَلْمُنْتَقِلِ فِي الْغُرَرِ الْكَرِيْمَةِ وَالْجِبَاهِ.",
            latin = "Bismillaahir rahmaanir rahiim. Abtadi'ul imlaa'a bismidz dzaatil 'aliyyah, mustadirran faidhal barakaati 'alaa maa anaalahu wa aulaah. Wa utsannii bihamdin mawaariduhu saa'ighatun haniyyah, mumtathiyan minasy syukril jamiili mathaayaah. Wa ushallii wa usallimu 'alan nuuril maushuufi bit taqaddumi wal awwaliyyah, al-muntaqili fil ghuraril kariimati wal jibaah.",
            translation = "Dengan menyebut nama Allah Yang Maha Pengasih lagi Maha Penyayang. Aku memulai penulisan kisah mulia ini dengan menyebut nama Dzat Yang Maha Tinggi, seraya mengharap limpahan keberkahan atas karunia yang telah diberikan-Nya. Aku memanjatkan puji yang menyejukkan jiwa dengan syukur yang indah, serta melimpahkan sholawat dan salam atas cahaya yang disifati dengan keutamaan dan keawalan, yang berpindah-pindah dalam dahi-dahi orang mulia."
        ),
        BarzanjiSection(
            id = "brz_2",
            numberLabel = "Rawi 2",
            title = "Nasab Mulia Nabi Muhammad SAW",
            subtitle = "Silsilah suci hingga Adnan dan Nabi Ibrahim AS",
            category = BarzanjiCategory.RAWI,
            arabic = "وَبَعْدُ فَأَقُوْلُ هُوَ سَيِّدُنَا مُحَمَّدُ بْنُ عَبْدِ اللهِ بْنِ عَبْدِ الْمُطَّلِبِ، وَاسْمُهُ شَيْبَةُ الْحَمْدِ حُمِدَتْ خِصَالُهُ السَّنِيَّةُ، اِبْنُ هَاشِمٍ وَاسْمُهُ عَمْرُو بْنُ عَبْدِ مَنَافٍ وَاسْمُهُ الْمُغِيْرَةُ، اِبْنُ قُصَيٍّ وَاسْمُهُ مُجَمِّعٌ، اِبْنُ كِلَابٍ، اِبْنُ مُرَّةَ، اِبْنُ كَعْبٍ، اِبْنُ لُؤَيٍّ، اِبْنُ غَالِبٍ، اِبْنُ فِهْرٍ، اِبْنُ مَالِكٍ، اِبْنُ النَّضْرِ، اِبْنُ كِنَانَةَ، اِبْنُ خُزَيْمَةَ، اِبْنُ مُدْرِكَةَ، اِبْنُ إِلْيَاسَ، اِبْنُ مُضَرَ، اِبْنُ نِزَارٍ، اِبْنُ مَعَدٍّ، اِبْنُ عَدْنَانَ.",
            latin = "Wa ba'du fa aquulu huwa sayyidunaa Muhammadubnu 'Abdillaahibni 'Abdil Muththalib — wasmuhu Syaibatul Hamdi humidat khishaaluhus saniyyah — ibni Haasyimin, ibni 'Abdi Manaafin, ibni Qushayyin, ibni Kilaabin, ibni Murrata, ibni Ka'bin, ibni Lu'ayyin, ibni Ghaalibin, ibni Fihrin, ibni Maalikin, ibnin Nadhri, ibni Kinaanata, ibni Khuzaimata, ibni Mudrikata, ibni Ilyaasa, ibni Mudhara, ibni Nizaarin, ibni Ma'addin, ibni 'Adnaan.",
            translation = "Adapun setelah itu, beliau adalah junjungan kami Muhammad bin Abdullah bin Abdul Muthalib (Syaibatul Hamd), bin Hasyim, bin Abdu Manaf, bin Qushay, bin Kilab, bin Murrah, bin Ka'ab, bin Lu'ay, bin Ghalib, bin Fihr, bin Malik, bin Nadhr, bin Kinanah, bin Khuzaimah, bin Mudrikah, bin Ilyas, bin Mudhar, bin Nizar, bin Ma'ad, bin Adnan. Nasab suci yang terpelihara dari keburukan jahiliyah."
        ),
        BarzanjiSection(
            id = "brz_3",
            numberLabel = "Rawi 3",
            title = "Pengangkatan Nur Muhammad & Masa Kandungan",
            subtitle = "Sayyidah Aminah tidak merasakan beban berat saat mengandung",
            category = BarzanjiCategory.RAWI,
            arabic = "وَلَمَّا أَرَادَ اللهُ تَعَالَى إِبْرَازَ حَقِيْقَتِهِ الْمُحَمَّدِيَّةِ، وَإِظْهَارَهُ جِسْمًا وَرُوْحًا بِصُوْرَتِهِ وَمَعْنَاهُ، نَقَلَهُ إِلَى مَقَرِّهِ مِنْ صَدَفَةِ آمِنَةَ الزُّهْرِيَّةِ. وَخَصَّهَا الْقَرِيْبُ الْمُجِيْبُ بِأَنْ تَكُوْنَ أُمًّا لِمُصْطَفَاهُ. وَنُوْدِيَ فِي السَّمٰوٰتِ وَالْأَرْضِ بِحَمْلِهَا لِأَنْوَارِهِ الذَّاتِيَّةِ، وَصَبَا كُلُّ صَبٍّ لِهُبُوْبِ نَسِيْمِ صَبَاهُ.",
            latin = "Wa lammaa araadallaahu ta'aalaa ibraaza haqiiqatihul Muhammadiyyah, wa izhhaarahuu jisman wa ruuhan bishuuratihii wa ma'naah, naqalahuu ilaa maqarrihii min shadafati Aaminataz Zuhriyyah. Wa khashshahal qariibul mujiibu bi an takuuna umman limushthafaah. Wa nuudiya fis samaawaati wal ardhi bihamlihaa li'anwaarihidz dzaatiyyah, wa shabaa kullu shabbin lihubuubi nasiimi shabaah.",
            translation = "Ketika Allah SWT berkehendak menampakkan hakikat Muhammadiyyah serta melahirkan jasad dan ruh beliau, Dia memindahkan cahaya itu ke rahim Sayyidah Aminah az-Zuhriyyah. Allah memuliakannya menjadi ibunda Nabi pilihan-Nya. Diserukan di langit dan di bumi bahwa Aminah sedang mengandung cahaya agung itu, dan setiap hati yang merindu pun bergetar menyambut semilir angin kedatangannya."
        ),
        BarzanjiSection(
            id = "brz_4",
            numberLabel = "Rawi 4",
            title = "Kelahiran Rasulullah SAW (Lailatul Milad)",
            subtitle = "Lahir pada Senin fajar 12 Rabi'ul Awwal disertai cahaya menerangi istana Syam",
            category = BarzanjiCategory.RAWI,
            arabic = "وَلَمَّا تَمَّ مِنْ حَمْلِهِ شَهْرَانِ عَلَى مَشْهُوْرِ الْأَقْوَالِ الْمَرْوِيَّةِ، تُوُفِّيَ بِالْمَدِيْنَةِ الْمُنَوَّرَةِ أَبُوْهُ عَبْدُ اللهِ. وَلَمَّا تَمَّ مِنْ حَمْلِهِ تِسْعَةُ أَشْهُرٍ قَمَرِيَّةٍ، وَآنَ لِلزَّمَانِ أَنْ يَنْجَلِيَ عَنْهُ صَدَاهُ، حَضَرَ أُمَّهُ لَيْلَةَ مَوْلِدِهِ آسِيَةُ وَمَرْيَمُ فِيْ نِسْوَةٍ مِنَ الْحَظِيْرَةِ الْقُدْسِيَّةِ. فَوَلَدَتْهُ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ نُوْرًا يَتَلَأْلَأُ سَنَاهُ.",
            latin = "Wa lammaa tamma min hamlihii syahraani 'alaa masyhuuril aqwaalil marwiyyah, tuwuffiya bil Madiinatil Munawwarati abuuhu 'Abdullaah. Wa lammaa tamma min hamlihii tis'atu asyhurin qamariyyah, wa aana liz zamaani an yanjaliya 'anhu shadaah, hadhara ummahuu lailata maulidihii Aasiyatu wa Maryamu fii niswatin minal hazhiiratil qudsiyyah. Fa waladathu shallallaahu 'alaihi wa sallama nuuran yatala'la'u sanaah.",
            translation = "Saat kandungan genap dua bulan menurut riwayat masyhur, ayah beliau Abdullah wafat di Madinah. Ketika genap sembilan bulan qamariyah dan tiba masanya zaman dibersihkan dari kegelapan, Asiyah dan Maryam bersama wanita-wanita suci hadir menemani Sayyidah Aminah pada malam kelahiran beliau. Maka lahirlah Rasulullah SAW bagaikan cahaya yang berkilau gemilang."
        ),
        BarzanjiSection(
            id = "brz_qiyam",
            numberLabel = "Mahallul Qiyam",
            title = "Mahallul Qiyam — Yaa Nabii Salaam 'Alaika",
            subtitle = "Berdiri menghormati kelahiran Rasulullah SAW dengan penuh mahabbah & ta'zhim",
            category = BarzanjiCategory.QIYAM,
            isQiyam = true,
            hasChorusAfter = false,
            arabic = "يَا نَبِيْ سَلَامٌ عَلَيْكَ ۞ يَا رَسُوْلُ سَلَامٌ عَلَيْكَ\nيَا حَبِيْبُ سَلَامٌ عَلَيْكَ ۞ صَلَوَاتُ اللهِ عَلَيْكَ\n\nأَشْرَقَ الْبَدْرُ عَلَيْنَا ۞ فَاخْتَفَتْ مِنْهُ الْبُدُوْرُ\nمِثْلَ حُسْنِكَ مَا رَأَيْنَا ۞ قَطُّ يَا وَجْهَ السُّرُوْرِ\n\nأَنْتَ شَمْسٌ أَنْتَ بَدْرٌ ۞ أَنْتَ نُوْرٌ فَوْقَ نُوْرٍ\nأَنْتَ إِكْسِيْرٌ وَغَالِيْ ۞ أَنْتَ مِصْبَاحُ الصُّدُوْرِ\n\nيَا حَبِيْبِيْ يَا مُحَمَّدُ ۞ يَا عَرُوْسَ الْخَافِقَيْنِ\nيَا مُؤَيَّدُ يَا مُمَجَّدُ ۞ يَا إِمَامَ الْقِبْلَتَيْنِ\n\nمَنْ رَأَى وَجْهَكَ يَسْعَدْ ۞ يَا كَرِيْمَ الْوَالِدَيْنِ\nحَوْضُكَ الصَّافِي الْمُبَرَّدُ ۞ وِرْدُنَا يَوْمَ النُّشُوْرِ\n\nطَلَعَ الْبَدْرُ عَلَيْنَا ۞ مِنْ ثَنِيَّاتِ الْوَدَاعِ\nوَجَبَ الشُّكْرُ عَلَيْنَا ۞ مَا دَعَا لِلّٰهِ دَاعٍ\n\nرَبِّ فَاغْفِرْ لِيْ ذُنُوْبِيْ ۞ بِبَرْكَةِ الْهَادِيْ مُحَمَّدٍ\nرَبِّ صَلِّ عَلَى مُحَمَّدٍ ۞ مَا لَاحَ نُوْرُ الْكَوْكَبِ.",
            latin = "Yaa Nabii salaam 'alaika * Yaa Rasuulu salaam 'alaika\nYaa Habiibu salaam 'alaika * Shalawaatullaahi 'alaika.\n\nAsyraqal badru 'alainaa * Fakhtafat minhul buduur\nMitsla husnika maa ra'ainaa * Qaththu yaa wajhas suruur.\n\nAnta syamsun anta badrun * Anta nuurun fauqa nuur\nAnta iksiirun wa ghaalii * Anta mishbaahush shuduur.\n\nYaa habiibii yaa Muhammad * Yaa 'aruusal khaafiqain\nYaa mu'ayyadu yaa mumajjad * Yaa imaamal qiblatain.\n\nMan ra'aa wajhaka yas'ad * Yaa kariimal waalidain\nHaudhukash shaafil mubarrad * Wirdunaa yauman nusyuur.\n\nThala'al badru 'alainaa * Min tsaniyyaatil wadaa'\nWajabasy syukru 'alainaa * Maa da'aa lillaahi daa'.\n\nRabbi faghfir lii dzunuubii * Bibarkatil Haadii Muhammad\nRabbi shalli 'alaa Muhammad * Maa laaha nuurul kaukab.",
            translation = "Wahai Nabi, salam sejahtera untukmu. Wahai Rasul, salam sejahtera untukmu. Wahai Kekasih, salam sejahtera untukmu. Rahmat Allah tercurah atasmu.\n\nBulan purnama telah terbit menyinari kami, maka pudarlah cahaya purnama lainnya. Tak pernah kami melihat keindahan sepertimu, wahai wajah yang penuh kebahagiaan.\n\nEngkau laksana matahari, engkau laksana purnama, engkau cahaya di atas cahaya. Engkau permata yang sangat berharga, engkau pelita di dalam dada.\n\nWahai kekasihku Nabi Muhammad, wahai pengantin timur dan barat. Wahai yang dikuatkan dan dimuliakan, wahai imam dua kiblat.\n\nSiapa memandang wajahmu pasti bahagia, wahai putra dua orang tua mulia. Telagamu yang jernih lagi sejuk menjadi minuman kami pada hari kebangkitan.\n\nYa Tuhanku, ampunilah dosaku dengan keberkahan sang pemberi petunjuk Muhammad. Ya Tuhanku, limpahkan sholawat atas Muhammad selama bintang-bintang masih bersinar."
        ),
        BarzanjiSection(
            id = "brz_5",
            numberLabel = "Rawi 5",
            title = "Isyarat Alam & Runtuhnya Berhala",
            subtitle = "Sujudnya Nabi, padamnya api Majusi & retaknya singgasana Kisra",
            category = BarzanjiCategory.RAWI,
            arabic = "وَبَرَزَ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ وَاضِعًا يَدَيْهِ عَلَى الْأَرْضِ، رَافِعًا رَأْسَهُ إِلَى السَّمَاءِ الْعَلِيَّةِ، مُوْمِيًا بِذٰلِكَ إِلَى سُؤْدَدِهِ وَعُلُوِّ مَقَامِهِ. وَنُكِّسَتِ الْأَصْنَامُ عَلَى وُجُوْهِهَا، وَارْتَجَّ إِيْوَانُ كِسْرَى وَسَقَطَتْ مِنْهُ أَرْبَعَ عَشْرَةَ شُرْفَةً، وَخَمَدَتْ نَارُ فَارِسَ بَعْدَ أَلْفِ عَامٍ.",
            latin = "Wa baraza shallallaahu 'alaihi wa sallama waadhi'an yadaihi 'alal ardh, raafi'an ra'sahuu ilas samaa'il 'aliyyah, muumiyan bidzaalika ilaa su'dadihii wa 'uluwwi maqaamih. Wa nukkisatil ashnaamu 'alaa wujuuhihaa, wartajja iiwaanu kisraa wa saqathat minhu arba'a 'asyrata syurfah, wa khamadat naaru faarisa ba'da alfi 'aam.",
            translation = "Beliau lahir dalam keadaan meletakkan kedua tangan ke bumi dan mengangkat kepala ke langit yang tinggi, mengisyaratkan keagungan dan ketinggian derajat beliau. Berhala-berhala tersungkur jatuh, istana Kisra berguncang dan runtuh empat belas serambinya, serta padamlah api sesembahan Persia yang menyala selama seribu tahun."
        ),
        BarzanjiSection(
            id = "brz_6",
            numberLabel = "Rawi 6",
            title = "Penyusuan oleh Tsuwaibah & Halimah as-Sa'diyah",
            subtitle = "Keberkahan melimpah di rumah Bani Sa'ad",
            category = BarzanjiCategory.RAWI,
            arabic = "وَأَرْضَعَتْهُ أُمُّهُ أَيَّامًا، ثُمَّ أَرْضَعَتْهُ ثُوَيْبَةُ الْأَسْلَمِيَّةُ. ثُمَّ اسْتُؤْجِرَ لِرَضَاعِهِ حَلِيْمَةُ السَّعْدِيَّةُ، فَدَرَّ ثَدْيُهَا بِالْخَيْرِ وَالْبَرَكَةِ وَالنَّمَاءِ، وَاخْضَرَّتْ مَرَاعِيْ بَنِيْ سَعْدٍ بَعْدَ الْجَدْبِ وَالْبَلَاءِ.",
            latin = "Wa ardha'athu ummuhu ayyaaman, tsumma ardha'athu Tsuwaibatul Aslamiyyah. Tsummas tu'jira liradhaa'ihii Haliimatus Sa'diyyah, fa darra tsadyuhaa bil khairi wal barakati wan namaa', wakhdharrat maraa'ii Banii Sa'din ba'dal jadbi wal balaa'.",
            translation = "Ibunda beliau menyusuinya beberapa hari, lalu disusui Tsuwaibah al-Aslamiyah, kemudian diasuh dan disusui oleh Halimah as-Sa'diyah. Sejak itu susu Halimah mengalir penuh berkah dan padang gembalaan Bani Sa'ad menghijau subur setelah sebelumnya gersang."
        ),
        BarzanjiSection(
            id = "brz_7",
            numberLabel = "Rawi 7",
            title = "Pertumbuhan Cepat & Peristiwa Pembelahan Dada",
            subtitle = "Malaikat Jibril menyucikan hati Nabi di masa kecil",
            category = BarzanjiCategory.RAWI,
            arabic = "وَكَانَ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ يَشِبُّ فِي الْيَوْمِ شَبَابَ الصَّبِيِّ فِي الشَّهْرِ بِعِنَايَةٍ رَبَّانِيَّةٍ. وَبَيْنَمَا هُوَ ذَاتَ يَوْمٍ مَعَ إِخْوَانِهِ مِنَ الرَّضَاعِ، أَتَاهُ مَلَكَانِ فَشَقَّا صَدْرَهُ الشَّرِيْفَ، وَأَخْرَجَا مِنْهُ حَظَّ الشَّيْطَانِ، وَمَلَآهُ حِلْمًا وَعِلْمًا وَيَقِيْنًا وَرِضْوَانًا.",
            latin = "Wa kaana shallallaahu 'alaihi wa sallama yasyibbu fil yaumi syabaabash shabiyyi fisy syahri bi'inaayatin rabbaaniyyah. Wa bainamaa huwa dzaata yaumin ma'a ikhwaanihii minar radhaa', ataahu malakaani fa syaqqaa shadrahusy syariif, wa akhrajaa minhu hazhzhasy syaithaan, wa mala'aahu hilman wa 'ilman wa yaqiinan wa ridhwaanaa.",
            translation = "Beliau tumbuh dalam satu hari seperti pertumbuhan anak lain dalam satu bulan dengan penjagaan Allah. Ketika suatu hari bersama saudara susunya, dua malaikat datang membelah dada beliau yang mulia, mengeluarkan bagian setan darinya, dan mengisinya dengan kelembutan, ilmu, keyakinan, dan keridhaan."
        ),
        BarzanjiSection(
            id = "brz_8",
            numberLabel = "Rawi 8",
            title = "Wafatnya Ibunda Aminah & Pengasuhan Kakek-Paman",
            subtitle = "Diasuh Abdul Muthalib lalu Abu Thalib dengan penuh kasih sayang",
            category = BarzanjiCategory.RAWI,
            arabic = "وَلَمَّا بَلَغَ سِتَّ سِنِيْنَ تُوُفِّيَتْ أُمُّهُ بِالْأَبْوَاءِ، فَكَفَلَهُ جَدُّهُ عَبْدُ الْمُطَّلِبِ وَحَنَا عَلَيْهِ حُنُوًّا لَا يَخْفَى. ثُمَّ لَمَّا بَلَغَ ثَمَانِ سِنِيْنَ تُوُفِّيَ جَدُّهُ، فَكَفَلَهُ عَمُّهُ أَبُوْ طَالِبٍ وَقَامَ بِرِعَايَتِهِ أَتَمَّ قِيَامٍ.",
            latin = "Wa lammaa balagha sitta siniina tuwuffiyat ummuhu bil Abwaa', fa kafalahu jadduhu 'Abdul Muththalibi wa hanaa 'alaihi hunuwwan laa yakhfaa. Tsumma lammaa balagha tsamaani siniina tuwuffiya jadduhu, fa kafalahu 'ammuhu Abuu Thaalibin wa qaama biri'aayatihii atamma qiyaam.",
            translation = "Saat berusia enam tahun, ibunda beliau wafat di Abwa', maka kakeknya Abdul Muthalib mengasuh beliau dengan kasih sayang luar biasa. Ketika berusia delapan tahun kakeknya wafat, lalu paman beliau Abu Thalib mengasuh dan melindungi beliau dengan sempurna."
        ),
        BarzanjiSection(
            id = "brz_9",
            numberLabel = "Rawi 9",
            title = "Safar ke Syam & Pertemuan Pendeta Bahira",
            subtitle = "Tanda kenabian terlihat pada naungan awan & pepohonan",
            category = BarzanjiCategory.RAWI,
            arabic = "وَلَمَّا بَلَغَ اثْنَتَيْ عَشْرَةَ سَنَةً رَحَلَ مَعَ عَمِّهِ إِلَى الشَّامِ، فَرَآهُ الرَّاهِبُ بَحِيْرَى وَعَرَفَ فِيْهِ عَلَامَاتِ النُّبُوَّةِ الْجَلِيَّةِ، وَأَوْصَى عَمَّهُ بِأَنْ يَحْفَظَهُ مِنْ شَرِّ الْأَعْدَاءِ وَيَعُوْدَ بِهِ إِلَى مَكَّةَ الْمَحْمِيَّةِ.",
            latin = "Wa lammaa balaghatsnatai 'asyrata sanatan rahala ma'a 'ammihii ilasy Syaam, fara'aahur raahibu Bahiiraa wa 'arafa fiihi 'alaamaatin nubuwwatil jaliyyah, wa aushaa 'ammahuu bi an yahfazhahu min syarril a'daa'i wa ya'uuda bihii ilaa Makkatal mahmiyyah.",
            translation = "Saat berusia dua belas tahun, beliau bepergian ke negeri Syam bersama pamannya. Pendeta Bahira melihat tanda-tanda kenabian yang nyata pada diri beliau, lalu berpesan agar Abu Thalib menjaga beliau dari makar musuh dan segera membawanya kembali ke Makkah."
        ),
        BarzanjiSection(
            id = "brz_10",
            numberLabel = "Rawi 10",
            title = "Pernikahan dengan Sayyidah Khadijah al-Kubra",
            subtitle = "Perjalanan dagang penuh kejujuran sebagai Al-Amin",
            category = BarzanjiCategory.RAWI,
            arabic = "وَلَمَّا بَلَغَ خَمْسًا وَعِشْرِيْنَ سَنَةً سَافَرَ بِمَالِ خَدِيْجَةَ بِنْتِ خُوَيْلِدٍ إِلَى الشَّامِ، وَرَأَتْ مِنْ أَمَانَتِهِ وَصِدْقِهِ مَا أَطَارَ فُؤَادَهَا بِالْإِكْرَامِ، فَتَزَوَّجَهَا صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ وَكَانَتْ نِعْمَ الزَّوْجَةُ وَالنَّاصِرَةُ.",
            latin = "Wa lammaa balagha khamsan wa 'isyriina sanatan saafara bimaali Khadiijata binti Khuwailidin ilasy Syaam, wa ra'at min amaanatihii wa shidqihii maa athaara fu'aadahaa bil ikraam, fa tazawwajahaa shallallaahu 'alaihi wa sallama wa kaanat ni'maz zaujatu wan naashirah.",
            translation = "Ketika berusia dua puluh lima tahun, beliau berdagang membawa harta Sayyidah Khadijah binti Khuwailid ke Syam. Melihat kejujuran dan amanah beliau yang agung, Sayyidah Khadijah jatuh hati pada kemuliaan akhlaknya, lalu keduanya menikah dan Khadijah menjadi istri serta penolong terbaik bagi dakwah beliau."
        ),
        BarzanjiSection(
            id = "brz_11",
            numberLabel = "Rawi 11",
            title = "Peletakan Hajar Aswad & Gelar Al-Amin",
            subtitle = "Kebijaksanaan Rasulullah mendamaikan kabilah Quraisy",
            category = BarzanjiCategory.RAWI,
            arabic = "وَلَمَّا بَلَغَ خَمْسًا وَثَلَاثِيْنَ سَنَةً حَضَرَ بُنْيَانَ الْكَعْبَةِ، فَتَنَازَعَتْ قُرَيْشٌ فِيْ وَضْعِ الْحَجَرِ الْأَسْوَدِ، فَرَضُوْا بِحُكْمِ الْأَمِيْنِ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ، فَوَضَعَهُ فِيْ ثَوْبٍ وَأَمَرَ أَنْ تَرْفَعَهُ الْقَبَائِلُ جَمِيْعًا، ثُمَّ وَضَعَهُ بِيَدِهِ الشَّرِيْفَةِ.",
            latin = "Wa lammaa balagha khamsan wa tsalaatsiina sanatan hadhara bunyaanal Ka'bah, fa tanaaza'at Quraisyin fii wadh'il Hajaril Aswad, fa radhuu bihukmil Amiini shallallaahu 'alaihi wa sallam, fa wadha'ahu fii tsaubin wa amara an tarfa'ahul qabaa'ilu jamii'aa, tsumma wadha'ahu biyadihisy syariifah.",
            translation = "Pada usia tiga puluh lima tahun ketika pemugaran Ka'bah, kaum Quraisy berselisih siapa yang berhak meletakkan Hajar Aswad. Mereka sepakat menjadikan Al-Amin sebagai hakim. Beliau membentangkan kain, meminta perwakilan setiap kabilah memegang tepinya bersama-sama, lalu beliau meletakkannya sendiri dengan tangan mulianya."
        ),
        BarzanjiSection(
            id = "brz_12",
            numberLabel = "Rawi 12",
            title = "Turunnya Wahyu Pertama di Gua Hira",
            subtitle = "Iqra' bismi rabbikalladzii khalaq pada usia 40 tahun",
            category = BarzanjiCategory.RAWI,
            arabic = "وَلَمَّا كَمُلَ لَهُ أَرْبَعُوْنَ سَنَةً بَعَثَهُ اللهُ بَشِيْرًا وَنَذِيْرًا لِلْعَالَمِيْنَ. وَبُدِئَ بِالرُّؤْيَا الصَّادِقَةِ، ثُمَّ حُبِّبَ إِلَيْهِ الْخُلُوُّ بِغَارِ حِرَاءَ، فَجَاءَهُ جِبْرِيْلُ وَقَالَ: اِقْرَأْ بِاسْمِ رَبِّكَ الَّذِيْ خَلَقَ، فَأَشْرَقَتِ الْأَرْضُ بِنُوْرِ الْوَحْيِ الْمُبِيْنِ.",
            latin = "Wa lammaa kamula lahuu arba'uuna sanatan ba'atsahullaahu basyiiran wa nadziiran lil 'aalamiin. Wa budi'a bir ru'yash shaadiqah, tsumma hubbiba ilaihil khuluwwu bighaari Hiraa', fa jaa'ahu Jibriilu wa qaala: Iqra' bismi rabbikal ladzii khalaq, fa asyraqatil ardhu binuuril wahwil mubiin.",
            translation = "Saat genap berusia empat puluh tahun, Allah mengutus beliau sebagai pembawa kabar gembira dan pemberi peringatan bagi semesta alam. Diawali mimpi yang benar, beliau gemar berkhalwat di Gua Hira hingga Malaikat Jibril datang membawa wahyu pertama: 'Bacalah dengan nama Tuhanmu yang menciptakan', lalu bumi pun terang oleh cahaya wahyu."
        ),
        BarzanjiSection(
            id = "brz_13",
            numberLabel = "Rawi 13",
            title = "Awal Dakwah & Para Sahabat Pertama",
            subtitle = "As-Sabiqunal Awwalun beriman dengan keteguhan hati",
            category = BarzanjiCategory.RAWI,
            arabic = "فَأَوَّلُ مَنْ آمَنَ بِهِ مِنَ الرِّجَالِ أَبُوْ بَكْرٍ الصِّدِّيْقُ، وَمِنَ النِّسَاءِ خَدِيْجَةُ بِنْتُ خُوَيْلِدٍ، وَمِنَ الصِّبْيَانِ عَلِيُّ بْنُ أَبِيْ طَالِبٍ، وَمِنَ الْمَوَالِيْ زَيْدُ بْنُ حَارِثَةَ. ثُمَّ تَتَابَعَ الدَّاخِلُوْنَ فِيْ دِيْنِ الْإِسْلَامِ أَفْوَاجًا.",
            latin = "Fa awwalu man aamana bihii minar rijaali Abuu Bakrinish Shiddiiq, wa minan nisaa'i Khadiijatu bintu Khuwailid, wa minash shibyaani 'Aliyyubnu Abii Thaalib, wa minal mawaalii Zaidubnu Haaritsah. Tsumma tataaba'ad daakhiluuna fii diinil Islaami afwaajaa.",
            translation = "Orang pertama beriman dari laki-laki dewasa adalah Abu Bakar ash-Shiddiq, dari wanita Sayyidah Khadijah, dari anak-anak Ali bin Abi Thalib, dan dari kalangan hamba sahaya Zaid bin Haritsah. Kemudian kaum muslimin pun terus bertambah memasuki agama Islam."
        ),
        BarzanjiSection(
            id = "brz_14",
            numberLabel = "Rawi 14",
            title = "Isra' dan Mi'raj & Perintah Sholat Lima Waktu",
            subtitle = "Perjalanan agung menembus Sidratul Muntaha",
            category = BarzanjiCategory.RAWI,
            arabic = "وَلَمَّا بَلَغَ إِحْدَى وَخَمْسِيْنَ سَنَةً أُسْرِيَ بِهِ لَيْلًا مِنَ الْمَسْجِدِ الْحَرَامِ إِلَى الْمَسْجِدِ الْأَقْصَى، وَعُرِجَ بِهِ إِلَى السَّمٰوٰتِ الْعُلَا حَتَّى بَلَغَ سِدْرَةَ الْمُنْتَهَى، وَأَوْحَى اللهُ إِلَيْهِ مَا أَوْحَى، وَفَرَضَ عَلَيْهِ وَعَلَى أُمَّتِهِ الصَّلَوَاتِ الْخَمْسَ.",
            latin = "Wa lammaa balagha ihdaa wa khamsiina sanatan usriya bihii lailan minal Masjidil Haraami ilal Masjidil Aqshaa, wa 'urija bihii ilas samaawaatil 'ulaa hattaa balagha Sidratal Muntahaa, wa auhallaahu ilaihi maa auhaa, wa faradha 'alaihi wa 'alaa ummatihish shalawaatil khams.",
            translation = "Pada usia lima puluh satu tahun, beliau diperjalankan malam hari (Isra') dari Masjidil Haram ke Masjidil Aqsha, lalu dinaikkan (Mi'raj) ke langit tertinggi hingga Sidratul Muntaha. Di sana Allah mewajibkan sholat lima waktu bagi beliau dan seluruh umatnya."
        ),
        BarzanjiSection(
            id = "brz_15",
            numberLabel = "Rawi 15",
            title = "Hijrah ke Madinah al-Munawwarah",
            subtitle = "Perlindungan Allah di Gua Tsur & sambutan penuh suka cita Anshar",
            category = BarzanjiCategory.RAWI,
            arabic = "ثُمَّ هَاجَرَ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ إِلَى طَيْبَةَ الطَّيِّبَةِ، وَآوَى إِلَى غَارِ ثَوْرٍ مَعَ صَاحِبِهِ الصِّدِّيْقِ، وَحَمَاهُ اللهُ بِالْعَنْكَبُوْتِ وَالْحَمَامَتَيْنِ. فَدَخَلَ الْمَدِيْنَةَ فَاسْتَقْبَلَهُ الْأَنْصَارُ بِالْفَرَحِ وَالسُّرُوْرِ، وَبَنَى مَسْجِدَهُ الشَّرِيْفَ عَلَى التَّقْوَى.",
            latin = "Tsumma haajara shallallaahu 'alaihi wa sallama ilaa Thaibatath thayyibah, wa aawaa ilaa ghaari Tsaurin ma'a shaahibihish Shiddiiq, wa hamaahullaahu bil 'ankabuuti wal hamaamatain. Fa dakhalal Madiinata fastaqbalahul anshaaru bil farahi was suruur, wa banaa masjidahusy syariifa 'alat taqwaa.",
            translation = "Kemudian beliau berhijrah ke Madinah bersama Abu Bakar ash-Shiddiq. Di Gua Tsur Allah melindungi keduanya dengan sarang laba-laba dan sepasang merpati. Setibanya di Madinah, kaum Anshar menyambut penuh kegembiraan dan beliau membangun Masjid Nabawi atas dasar takwa."
        ),
        BarzanjiSection(
            id = "brz_16",
            numberLabel = "Rawi 16",
            title = "Sifat Fisik & Ketampanan Rasulullah SAW",
            subtitle = "Wajah bercahaya bagaikan bulan purnama di malam keempat belas",
            category = BarzanjiCategory.RAWI,
            arabic = "وَكَانَ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ أَكْمَلَ النَّاسِ خَلْقًا وَخُلُقًا، ذَا جَمَالٍ وَجَلَالٍ، رَبْعَةَ الْقَامَةِ، أَبْيَضَ اللَّوْنِ مُشْرَبًا بِحُمْرَةٍ، أَدْعَجَ الْعَيْنَيْنِ، سَهْلَ الْخَدَّيْنِ، كَأَنَّ وَجْهَهُ الْقَمَرُ لَيْلَةَ الْبَدْرِ، وَكَانَ عَرَقُهُ أَطْيَبَ مِنَ الْمِسْكِ الْأَذْفَرِ.",
            latin = "Wa kaana shallallaahu 'alaihi wa sallama akmalan naasi khalqan wa khuluqaa, dzaa jamaalin wa jalaal, rab'atal qaamah, abyadhal launi musyraban bihumrah, ad'ajal 'ainain, sahlal khaddain, ka'anna wajhahul qamaru lailatal badr, wa kaana 'araquhuu athyaba minal miskil adzfar.",
            translation = "Rasulullah SAW adalah manusia paling sempurna rupa dan akhlaknya. Bertubuh proporsional, berkulit putih kemerahan, bermata jeli indah, berpipi halus, wajahnya bersinar bagaikan bulan purnama, dan aroma keringatnya lebih harum daripada minyak kesturi terbaik."
        ),
        BarzanjiSection(
            id = "brz_17",
            numberLabel = "Rawi 17",
            title = "Akhlak Agung, Kasih Sayang & Tawadhu' Nabi",
            subtitle = "Al-Qur'an adalah akhlak beliau, pemaaf & pengasih seluruh makhluk",
            category = BarzanjiCategory.RAWI,
            arabic = "وَكَانَ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ شَدِيْدَ الْحَيَاءِ وَالتَّوَاضُعِ، يَخْصِفُ نَعْلَهُ، وَيَرْقَعُ ثَوْبَهُ، وَيَحْلُبُ شَاتَهُ، وَيُسَلِّمُ عَلَى الصِّبْيَانِ، وَيَعُوْدُ الْمَرِيْضَ، وَيَصْفَحُ عَمَّنْ ظَلَمَهُ، وَيَرْحَمُ الضَّعِيْفَ وَالْيَتِيْمَ وَالْمِسْكِيْنَ، وَإِنَّهُ لَعَلَى خُلُقٍ عَظِيْمٍ.",
            latin = "Wa kaana shallallaahu 'alaihi wa sallama syadiidal hayaa'i wat tawaadhu', yakhshifu na'lahu, wa yarqa'u tsaubahu, wa yahlubu syaatahu, wa yusallimu 'alash shibyaan, wa ya'uudul mariidh, wa yashfahu 'amman zhalamahu, wa yarhamudh dha'iifa wal yatiima wal miskiin, wa innahu la'alaa khuluqin 'azhiim.",
            translation = "Beliau sangat pemalu dan rendah hati: memperbaiki sandalnya sendiri, menambal pakaiannya, memerah susu kambing, mengucapkan salam kepada anak-anak, menjenguk orang sakit, memaafkan orang yang menzaliminya, serta menyayangi kaum lemah, yatim, dan miskin. Sungguh beliau berada di atas akhlak yang agung."
        ),
        BarzanjiSection(
            id = "brz_18",
            numberLabel = "Rawi 18",
            title = "Mu'jizat & Keteguhan Penyebaran Islam",
            subtitle = "Puncak rahmat bagi seluruh alam semesta",
            category = BarzanjiCategory.RAWI,
            arabic = "وَلَمْ تَزَلْ آيَاتُ صِدْقِهِ وَمُعْجِزَاتُهُ تَظْهَرُ ظُهُوْرًا لَا يَخْفَى، كَانْشِقَاقِ الْقَمَرِ، وَنَبْعِ الْمَاءِ مِنْ بَيْنِ أَصَابِعِهِ الشَّرِيْفَةِ، وَتَكْثِيْرِ الطَّعَامِ الْقَلِيْلِ، وَحَنِيْنِ الْجِذْعِ إِلَيْهِ شَوْقًا، وَتَسْلِيْمِ الْحَجَرِ وَالشَّجَرِ عَلَيْهِ، صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ.",
            latin = "Wa lam tazal aayaatu shidqihii wa mu'jizaatuhu tazhharu zhuhuuran laa yakhfaa, kansyiqaaqil qamar, wa nab'il maa'i min baini ashaabi'ihisy syariifah, wa taktsiirith tha'aamil qaliil, wa haniinil jidz'i ilaihi syauqaa, wa tasliimil hajar wasy syajari 'alaiih, shallallaahu 'alaihi wa sallam.",
            translation = "Tanda kebenaran dan mukjizat beliau terus tampak nyata: terbelahnya bulan, memancarnya air dari sela jari mulianya, melimpahnya makanan yang sedikit, tangisan batang kurma karena rindu padanya, serta ucapan salam batu dan pepohonan kepada beliau SAW."
        ),
        BarzanjiSection(
            id = "brz_19",
            numberLabel = "Rawi 19",
            title = "Kesempurnaan Risalah & Penutup Kisah",
            subtitle = "Salam & sholawat abadi untuk penutup para nabi",
            category = BarzanjiCategory.RAWI,
            arabic = "وَمِنْ هٰذَا يُعْلَمُ عَظِيْمُ قَدْرِهِ وَسُمُوُّ مَكَانَتِهِ عِنْدَ رَبِّ الْبَرِيَّةِ، وَأَنَّهُ رَحْمَةٌ لِلْعَالَمِيْنَ وَخَاتَمُ النَّبِيِّيْنَ. فَقَدْ وَفَّقَنَا اللهُ لِإِتْمَامِ هٰذَا الْمَوْلِدِ الشَّرِيْفِ، نَرْجُوْ بِهِ شَفَاعَتَهُ الْعُظْمَى وَوُرُوْدَ حَوْضِهِ الْمَوْرُوْدِ يَوْمَ الْقِيَامَةِ.",
            latin = "Wa min haadzaa yu'lamu 'azhiimu qadrihii wa sumuwwu makaanatihii 'inda rabbil bariyyah, wa annahu rahmatun lil 'aalamiina wa khaatamun nabiyyiin. Faqad waffaqanallaahu li'itmaami haadzal maulidisy syariif, narjuu bihii syafaa'atahul 'uzhmaa wa wuruuda haudhihil mauruudi yaumal qiyaamah.",
            translation = "Dari seluruh kisah ini nyatalah betapa agung kedudukan beliau di sisi Allah, sebagai rahmat bagi seluruh alam dan penutup para nabi. Semoga Allah menerima pembacaan maulid mulia ini serta menganugerahkan syafaat agung beliau dan minuman dari telaga beliau di hari kiamat kelak."
        ),
        BarzanjiSection(
            id = "brz_doa_1",
            numberLabel = "Doa 1",
            title = "Doa Penutup Maulid Al-Barzanji — Pembuka",
            subtitle = "Mengangkat kedua tangan memohon rahmat & keberkahan majelis",
            category = BarzanjiCategory.DOA,
            hasChorusAfter = false,
            arabic = "بِسْمِ اللهِ الرَّحْمٰنِ الرَّحِيْمِ. اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ، حَمْدًا يُوَافِيْ نِعَمَهُ وَيُكَافِئُ مَزِيْدَهُ. اَللّٰهُمَّ صَلِّ وَسَلِّمْ عَلَى سَيِّدِنَا مُحَمَّدٍ صَلَاةً تُنْجِيْنَا بِهَا مِنْ جَمِيْعِ الْأَهْوَالِ وَالْآفَاتِ. اَللّٰهُمَّ يَا بَاسِطَ الْيَدَيْنِ بِالْعَطِيَّةِ، يَا مَنْ إِذَا رُفِعَتْ إِلَيْهِ أَكُفُّ الْعَبْدِ كَفَاهُ، اِغْفِرْ لَنَا ذُنُوْبَنَا وَتَقَبَّلْ تِلَاوَتَنَا وَاجْعَلْ جَمْعَنَا هٰذَا جَمْعًا مَرْحُوْمًا.",
            latin = "Bismillaahir rahmaanir rahiim. Alhamdu lillaahi rabbil 'aalamiin hamdan yuwaafii ni'amahu wa yukaafi'u maziidah. Allaahumma shalli wa sallim 'alaa sayyidinaa Muhammadin shalaatan tunjiinaa bihaa min jamii'il ahwaali wal aafaat. Allaahumma yaa baasithal yadaini bil 'athiyyah, yaa man idzaa rufi'at ilaihi akufful 'abdi kafaah, ighfir lanaa dzunuubanaa wa taqabbal tilaawatanaa waj'al jam'anaa haadzaa jam'an marhuumaa.",
            translation = "Dengan nama Allah Yang Maha Pengasih lagi Maha Penyayang. Segala puji bagi Allah Tuhan semesta alam. Ya Allah, limpahkan sholawat dan salam atas Nabi Muhammad SAW. Wahai Dzat yang membentangkan tangan memberi karunia, ampunilah dosa-dosa kami, terimalah bacaan maulid kami, dan jadikanlah perkumpulan ini sebagai majelis yang penuh rahmat."
        ),
        BarzanjiSection(
            id = "brz_doa_2",
            numberLabel = "Doa 2",
            title = "Doa Penutup — Keberkahan Pesantren, Keluarga & Umat",
            subtitle = "Mohon keamanan negeri, kemudahan ilmu & husnul khatimah",
            category = BarzanjiCategory.DOA,
            hasChorusAfter = false,
            arabic = "اَللّٰهُمَّ أَدِمْ لَنَا الْأَمْنَ وَالْإِيْمَانَ وَالسَّلَامَةَ وَالْإِسْلَامَ، وَانْفَعْنَا بِبَرَكَةِ صَاحِبِ الْمَوْلِدِ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ، وَارْزُقْنَا عِلْمًا نَافِعًا وَقَلْبًا خَاشِعًا وَرِزْقًا حَلَالًا وَاسِعًا وَتَوْبَةً نَصُوْحًا. اَللّٰهُمَّ اجْعَلْ أَوْلَادَنَا وَطَلَبَتَنَا عُلَمَاءَ عَامِلِيْنَ صَالِحِيْنَ.",
            latin = "Allaahumma adim lanal amna wal iimaana was salaamata wal Islaam, wanfa'naa bibarakati shaahibil maulidi shallallaahu 'alaihi wa sallam, warzuqnaa 'ilman naafi'an wa qalban khaasyi'an wa rizqan halaalan waasi'an wa taubatan nashuuhaa. Allaahummaj'al aulaadanaa wa thalabatanaa 'ulamaa'a 'aamiliina shaalihiin.",
            translation = "Ya Allah, kekalkanlah keamanan, keimanan, keselamatan, dan keislaman bagi kami. Berikanlah manfaat kepada kami dengan keberkahan Nabi Muhammad SAW, karuniakan ilmu yang bermanfaat, hati yang khusyuk, rezeki halal yang luas, serta taubat nashuha. Jadikanlah putra-putri dan para santri kami ulama yang mengamalkan ilmunya dan shalih."
        ),
        BarzanjiSection(
            id = "brz_doa_3",
            numberLabel = "Doa 3",
            title = "Penutup Doa Maulid & Al-Fatihah",
            subtitle = "Ditutup dengan shalawat, hamdalah & Surat Al-Fatihah",
            category = BarzanjiCategory.DOA,
            hasChorusAfter = false,
            arabic = "اَللّٰهُمَّ اخْتِمْ لَنَا بِحُسْنِ الْخَاتِمَةِ، وَارْزُقْنَا شَفَاعَةَ نَبِيِّنَا مُحَمَّدٍ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ يَوْمَ الْآخِرَةِ. رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ. وَصَلَّى اللهُ عَلَى سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ وَسَلَّمَ، سُبْحَانَ رَبِّكَ رَبِّ الْعِزَّةِ عَمَّا يَصِفُوْنَ، وَسَلَامٌ عَلَى الْمُرْسَلِيْنَ، وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ. الْفَاتِحَةُ.",
            latin = "Allaahummakhtim lanaa bihusnil khaatimah, warzuqnaa syafaa'ata nabiyyinaa Muhammadin shallallaahu 'alaihi wa sallama yaumal aakhirah. Rabbanaa aatinaa fid dunyaa hasanatan wa fil aakhirati hasanatan wa qinaa 'adzaaban naar. Wa shallallaahu 'alaa sayyidinaa Muhammadin wa 'alaa aalihi wa shahbihi wa sallam. Subhaana rabbika rabbil 'izzati 'ammaa yashifuun, wa salaamun 'alal mursaliin, wal hamdu lillaahi rabbil 'aalamiin. Al-Faatihah.",
            translation = "Ya Allah, akhirilah hidup kami dengan husnul khatimah dan anugerahkan syafaat Nabi Muhammad SAW di hari akhir. Ya Tuhan kami, berikanlah kebaikan di dunia dan di akhirat serta peliharalah kami dari siksa neraka. Semoga sholawat dan salam tercurah atas Nabi Muhammad, keluarga, dan sahabatnya. Segala puji bagi Allah Tuhan semesta alam. Al-Fatihah."
        )
    )
}
