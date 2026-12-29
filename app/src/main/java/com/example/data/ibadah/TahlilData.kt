package com.example.data.ibadah

data class IbadahVerse(
    val id: String,
    val title: String,
    val instruction: String = "",
    val arabic: String,
    val latin: String,
    val translation: String,
    val targetCount: Int = 1,
    val sectionLabel: String = "Bacaan Tahlil"
)

object TahlilData {

    val doaTahlil: List<IbadahVerse> = listOf(
        IbadahVerse(
            id = "doa_1",
            title = "Pembuka Doa Tahlil",
            instruction = "Dibaca setelah selesai susunan tahlil",
            arabic = "أَعُوْذُ بِاللهِ مِنَ الشَّيْطَانِ الرَّجِيْمِ. بِسْمِ اللهِ الرَّحْمٰنِ الرَّحِيْمِ. اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ حَمْدَ الشَّاكِرِيْنَ حَمْدَ النَّاعِمِيْنَ حَمْدًا يُوَافِيْ نِعَمَهُ وَيُكَافِئُ مَزِيْدَهُ، يَا رَبَّنَا لَكَ الْحَمْدُ كَمَا يَنْبَغِيْ لِجَلَالِ وَجْهِكَ وَعَظِيْمِ سُلْطَانِكَ.",
            latin = "A'uudzu billaahi minasy syaithaanir rajiim. Bismillaahir rahmaanir rahiim. Alhamdu lillaahi rabbil 'aalamiin hamdasy syaakiriin hamdan naa'imiin hamdan yuwaafii ni'amahu wa yukaafi'u maziidah. Yaa rabbanaa lakal hamdu kamaa yanbaghii lijalaali wajhika wa 'azhiimi sulthaanik.",
            translation = "Aku berlindung kepada Allah dari godaan setan yang terkutuk. Dengan menyebut nama Allah Yang Maha Pengasih lagi Maha Penyayang. Segala puji bagi Allah Tuhan semesta alam, pujian orang-orang yang bersyukur dan memperoleh nikmat, pujian yang menyamai nikmat-Nya dan sebanding dengan tambahan-Nya. Wahai Tuhan kami, hanya bagi-Mu segala puji sebagaimana layak bagi keagungan Dzat-Mu dan kebesaran kekuasaan-Mu.",
            sectionLabel = "Doa Tahlil"
        ),
        IbadahVerse(
            id = "doa_2",
            title = "Sholawat Pembuka Doa",
            arabic = "اَللّٰهُمَّ صَلِّ وَسَلِّمْ عَلَى سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِ سَيِّدِنَا مُحَمَّدٍ.",
            latin = "Allaahumma shalli wa sallim 'alaa sayyidinaa Muhammadin wa 'alaa aali sayyidinaa Muhammad.",
            translation = "Ya Allah, limpahkanlah rahmat dan keselamatan kepada junjungan kami Nabi Muhammad dan kepada keluarga junjungan kami Nabi Muhammad.",
            sectionLabel = "Doa Tahlil"
        ),
        IbadahVerse(
            id = "doa_3",
            title = "Penyampaian Pahala Bacaan",
            arabic = "اَللّٰهُمَّ تَقَبَّلْ وَأَوْصِلْ ثَوَابَ مَا قَرَأْنَاهُ مِنَ الْقُرْآنِ الْعَظِيْمِ، وَمَا هَلَّلْنَا وَمَا سَبَّحْنَا وَمَا اسْتَغْفَرْنَا وَمَا صَلَّيْنَا عَلَى سَيِّدِنَا مُحَمَّدٍ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ هَدِيَّةً وَاصِلَةً وَرَحْمَةً نَازِلَةً وَبَرَكَةً شَامِلَةً إِلَى حَضْرَةِ حَبِيْبِنَا وَشَفِيْعِنَا وَقُرَّةِ أَعْيُنِنَا سَيِّدِنَا وَمَوْلَانَا مُحَمَّدٍ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ.",
            latin = "Allaahumma taqabbal wa aushil tsawaaba maa qara'naahu minal qur'aanil 'azhiim, wa maa hallalnaa wa maa sabbahnaa wamas taghfarnaa wa maa shallainaa 'alaa sayyidinaa Muhammadin shallallaahu 'alaihi wa sallam hadiyyatan waashilatan wa rahmatan naazilatan wa barakatan syaamilatan ilaa hadhrati habiibinaa wa syafii'inaa wa qurrati a'yuninaa sayyidinaa wa maulaanaa Muhammadin shallallaahu 'alaihi wa sallam.",
            translation = "Ya Allah, terimalah dan sampaikanlah pahala bacaan Al-Qur'an yang agung yang kami baca, tahlil kami, tasbih kami, istighfar kami, dan sholawat kami atas junjungan kami Nabi Muhammad SAW sebagai hadiah yang sampai, rahmat yang turun, dan keberkahan yang merata ke hadapan kekasih kami, pemberi syafaat kami, dan penyejuk mata kami Nabi Muhammad SAW.",
            sectionLabel = "Doa Tahlil"
        ),
        IbadahVerse(
            id = "doa_4",
            title = "Doa untuk Ahli Kubur",
            arabic = "اَللّٰهُمَّ اغْفِرْ لَهُمْ وَارْحَمْهُمْ وَعَافِهِمْ وَاعْفُ عَنْهُمْ، اَللّٰهُمَّ أَنْزِلِ الرَّحْمَةَ وَالْمَغْفِرَةَ عَلَى أَهْلِ الْقُبُوْرِ مِنْ أَهْلِ لَا إِلٰهَ إِلَّا اللهُ مُحَمَّدٌ رَسُوْلُ اللهِ.",
            latin = "Allaahummaghfir lahum warhamhum wa 'aafihim wa'fu 'anhum. Allaahumma anzilir rahmata wal maghfirata 'alaa ahlil qubuuri min ahli laa ilaaha illallaahu Muhammadur rasuulullaah.",
            translation = "Ya Allah, ampunilah mereka, sayangilah mereka, sejahterakanlah mereka, dan maafkanlah kesalahan mereka. Ya Allah, turunkanlah rahmat dan ampunan kepada para ahli kubur dari golongan ahli Laa ilaaha illallaah Muhammadur rasuulullaah.",
            sectionLabel = "Doa Tahlil"
        ),
        IbadahVerse(
            id = "doa_5",
            title = "Doa Kebaikan Dunia Akhirat & Penutup",
            arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ. سُبْحَانَ رَبِّكَ رَبِّ الْعِزَّةِ عَمَّا يَصِفُوْنَ وَسَلَامٌ عَلَى الْمُرْسَلِيْنَ وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ. الْفَاتِحَة.",
            latin = "Rabbanaa aatinaa fid dunyaa hasanatan wa fil aakhirati hasanatan wa qinaa 'adzaaban naar. Subhaana rabbika rabbil 'izzati 'ammaa yashifuun, wa salaamun 'alal mursaliin, wal hamdu lillaahi rabbil 'aalamiin. Al-Faatihah.",
            translation = "Ya Tuhan kami, berikanlah kepada kami kebaikan di dunia dan kebaikan di akhirat, serta peliharalah kami dari siksa api neraka. Maha Suci Tuhanmu Yang mempunyai keperkasaan dari apa yang mereka sifatkan. Dan kesejahteraan dilimpahkan atas para rasul. Dan segala puji bagi Allah Tuhan semesta alam. Al-Fatihah.",
            sectionLabel = "Doa Tahlil"
        )
    )

    val tahlilLengkap: List<IbadahVerse> = listOf(
        IbadahVerse(
            id = "th_1",
            title = "1. Ilaa Hadhratin Nabiyyil Musthafa",
            instruction = "Dilanjutkan membaca Surat Al-Fatihah",
            arabic = "إِلَى حَضْرَةِ النَّبِيِّ الْمُصْطَفَى سَيِّدِنَا مُحَمَّدٍ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ وَآلِهِ وَأَزْوَاجِهِ وَأَوْلَادِهِ وَذُرِّيَّاتِهِ، الْفَاتِحَةُ.",
            latin = "Ilaa hadhratin nabiyyil musthafaa sayyidinaa Muhammadin shallallaahu 'alaihi wa sallam, wa aalihi wa azwaajihi wa aulaadihi wa dzurriyyaatihi. Al-Faatihah.",
            translation = "Kepada yang terhormat Nabi Muhammad SAW yang terpilih, keluarga, istri-istri, putra-putri, dan seluruh keturunannya. Al-Fatihah.",
            sectionLabel = "Tawassul"
        ),
        IbadahVerse(
            id = "th_2",
            title = "2. Hadiah untuk Para Wali, Ulama & Ahlul Qubur",
            instruction = "Sebutkan nama almarhum/almarhumah bila diniatkan khusus, lalu Al-Fatihah",
            arabic = "ثُمَّ إِلَى جَمِيْعِ أَهْلِ الْقُبُوْرِ مِنَ الْمُسْلِمِيْنَ وَالْمُسْلِمَاتِ وَالْمُؤْمِنِيْنَ وَالْمُؤْمِنَاتِ مِنْ مَشَارِقِ الْأَرْضِ وَمَغَارِبِهَا بَرِّهَا وَبَحْرِهَا خُصُوْصًا إِلَى آبَائِنَا وَأُمَّهَاتِنَا وَأَجْدَادِنَا وَجَدَّاتِنَا وَمَشَايِخِنَا، لَهُمُ الْفَاتِحَةُ.",
            latin = "Tsumma ilaa jamii'i ahlil qubuuri minal muslimiina wal muslimaat, wal mu'miniina wal mu'minaat, min masyaariqil ardhi wa maghaaribihaa barrihaa wa bahrihaa, khushuushan ilaa aabaa'inaa wa ummahaatinaa wa ajdaadinaa wa jaddaatinaa wa masyaayikhinaa. Lahumul Faatihah.",
            translation = "Kemudian kepada seluruh ahli kubur dari kalangan kaum muslimin dan muslimat, mukminin dan mukminat, dari timur hingga barat bumi, di darat maupun di laut, terkhusus kepada bapak, ibu, kakek, nenek, dan guru-guru kami. Al-Fatihah.",
            sectionLabel = "Tawassul"
        ),
        IbadahVerse(
            id = "th_3",
            title = "3. Surat Al-Ikhlas",
            instruction = "Dibaca 3 kali",
            arabic = "بِسْمِ اللهِ الرَّحْمٰنِ الرَّحِيْمِ. قُلْ هُوَ اللّٰهُ أَحَدٌ، اَللّٰهُ الصَّمَدُ، لَمْ يَلِدْ وَلَمْ يُوْلَدْ، وَلَمْ يَكُنْ لَّهُ كُفُوًا أَحَدٌ.",
            latin = "Bismillaahir rahmaanir rahiim. Qul huwallaahu ahad. Allaahush shamad. Lam yalid wa lam yuulad. Wa lam yakul lahuu kufuwan ahad.",
            translation = "Katakanlah: Dialah Allah Yang Maha Esa. Allah tempat meminta segala sesuatu. Dia tidak beranak dan tidak pula diperanakkan. Dan tidak ada sesuatu yang setara dengan Dia.",
            targetCount = 3,
            sectionLabel = "Surat Pendek"
        ),
        IbadahVerse(
            id = "th_4",
            title = "4. Tahlil & Takbir",
            arabic = "لَا إِلٰهَ إِلَّا اللهُ وَاللهُ أَكْبَرُ.",
            latin = "Laa ilaaha illallaahu wallaahu akbar.",
            translation = "Tiada Tuhan selain Allah dan Allah Maha Besar.",
            sectionLabel = "Surat Pendek"
        ),
        IbadahVerse(
            id = "th_5",
            title = "5. Surat Al-Falaq",
            arabic = "بِسْمِ اللهِ الرَّحْمٰنِ الرَّحِيْمِ. قُلْ أَعُوْذُ بِرَبِّ الْفَلَقِ، مِنْ شَرِّ مَا خَلَقَ، وَمِنْ شَرِّ غَاسِقٍ إِذَا وَقَبَ، وَمِنْ شَرِّ النَّفّٰثٰتِ فِي الْعُقَدِ، وَمِنْ شَرِّ حَاسِدٍ إِذَا حَسَدَ.",
            latin = "Qul a'uudzu birabbil falaq. Min syarri maa khalaq. Wa min syarri ghaasiqin idzaa waqab. Wa min syarrin naffaatsaati fil 'uqad. Wa min syarri haasidin idzaa hasad.",
            translation = "Katakanlah: Aku berlindung kepada Tuhan yang menguasai waktu subuh, dari kejahatan makhluk-Nya, dari kejahatan malam apabila telah gelap gulita, dari kejahatan perempuan-perempuan penyihir, dan dari kejahatan orang yang dengki apabila ia dengki.",
            sectionLabel = "Surat Pendek"
        ),
        IbadahVerse(
            id = "th_6",
            title = "6. Tahlil & Takbir",
            arabic = "لَا إِلٰهَ إِلَّا اللهُ وَاللهُ أَكْبَرُ.",
            latin = "Laa ilaaha illallaahu wallaahu akbar.",
            translation = "Tiada Tuhan selain Allah dan Allah Maha Besar.",
            sectionLabel = "Surat Pendek"
        ),
        IbadahVerse(
            id = "th_7",
            title = "7. Surat An-Nas",
            arabic = "بِسْمِ اللهِ الرَّحْمٰنِ الرَّحِيْمِ. قُلْ أَعُوْذُ بِرَبِّ النَّاسِ، مَلِكِ النَّاسِ، إِلٰهِ النَّاسِ، مِنْ شَرِّ الْوَسْوَاسِ الْخَنَّاسِ، الَّذِيْ يُوَسْوِسُ فِيْ صُدُوْرِ النَّاسِ، مِنَ الْجِنَّةِ وَالنَّاسِ.",
            latin = "Qul a'uudzu birabbin naas. Malikin naas. Ilaahin naas. Min syarril waswaasil khannaas. Alladzii yuwaswisu fii shuduurin naas. Minal jinnati wan naas.",
            translation = "Katakanlah: Aku berlindung kepada Tuhannya manusia, Raja manusia, Sembahan manusia, dari kejahatan bisikan setan yang bersembunyi, yang membisikkan kejahatan ke dalam dada manusia, dari golongan jin dan manusia.",
            sectionLabel = "Surat Pendek"
        ),
        IbadahVerse(
            id = "th_8",
            title = "8. Tahlil & Takbir",
            arabic = "لَا إِلٰهَ إِلَّا اللهُ وَاللهُ أَكْبَرُ.",
            latin = "Laa ilaaha illallaahu wallaahu akbar.",
            translation = "Tiada Tuhan selain Allah dan Allah Maha Besar.",
            sectionLabel = "Surat Pendek"
        ),
        IbadahVerse(
            id = "th_9",
            title = "9. Surat Al-Fatihah",
            arabic = "بِسْمِ اللهِ الرَّحْمٰنِ الرَّحِيْمِ. اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِيْنَ. اَلرَّحْمٰنِ الرَّحِيْمِ. مَالِكِ يَوْمِ الدِّيْنِ. إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِيْنُ. اِهْدِنَا الصِّرَاطَ الْمُسْتَقِيْمَ. صِرَاطَ الَّذِيْنَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوْبِ عَلَيْهِمْ وَلَا الضَّالِّيْنَ. آمِيْنَ.",
            latin = "Bismillaahir rahmaanir rahiim. Alhamdu lillaahi rabbil 'aalamiin. Arrahmaanir rahiim. Maaliki yaumid diin. Iyyaaka na'budu wa iyyaaka nasta'iin. Ihdinash shiraathal mustaqiim. Shiraathal ladziina an'amta 'alaihim ghairil maghdhuubi 'alaihim wa ladh dhaalliin. Aamiin.",
            translation = "Dengan menyebut nama Allah Yang Maha Pengasih lagi Maha Penyayang. Segala puji bagi Allah Tuhan semesta alam. Yang Maha Pengasih lagi Maha Penyayang. Pemilik hari pembalasan. Hanya kepada-Mu kami menyembah dan memohon pertolongan. Tunjukilah kami jalan yang lurus, yaitu jalan orang-orang yang Engkau beri nikmat, bukan jalan mereka yang dimurkai dan bukan pula jalan mereka yang sesat. Amin.",
            sectionLabel = "Ayat Al-Qur'an"
        ),
        IbadahVerse(
            id = "th_10",
            title = "10. Awal Surat Al-Baqarah (Ayat 1–5)",
            arabic = "بِسْمِ اللهِ الرَّحْمٰنِ الرَّحِيْمِ. الۤمّۤ. ذٰلِكَ الْكِتٰبُ لَا رَيْبَ فِيْهِ هُدًى لِّلْمُتَّقِيْنَ. الَّذِيْنَ يُؤْمِنُوْنَ بِالْغَيْبِ وَيُقِيْمُوْنَ الصَّلٰوةَ وَمِمَّا رَزَقْنٰهُمْ يُنْفِقُوْنَ. وَالَّذِيْنَ يُؤْمِنُوْنَ بِمَآ أُنْزِلَ إِلَيْكَ وَمَآ أُنْزِلَ مِنْ قَبْلِكَ وَبِالْآخِرَةِ هُمْ يُوْقِنُوْنَ. أُولٰۤئِكَ عَلٰى هُدًى مِّنْ رَّبِّهِمْ وَأُولٰۤئِكَ هُمُ الْمُفْلِحُوْنَ.",
            latin = "Alif laam miim. Dzaalikal kitaabu laa raiba fiihi hudal lil muttaqiin. Alladziina yu'minuuna bil ghaibi wa yuqiimuunash shalaata wa mimmaa razaqnaahum yunfiquun. Walladziina yu'minuuna bimaa unzila ilaika wa maa unzila min qablika wa bil aakhirati hum yuuqinuun. Ulaa'ika 'alaa hudam mir rabbihim wa ulaa'ika humul muflihuun.",
            translation = "Alif Lam Mim. Kitab (Al-Qur'an) ini tidak ada keraguan padanya, petunjuk bagi mereka yang bertakwa. Mereka yang beriman kepada yang gaib, mendirikan sholat, dan menginfakkan sebagian rezeki yang Kami berikan. Dan mereka yang beriman kepada kitab yang diturunkan kepadamu dan sebelummu serta yakin akan adanya akhirat. Mereka itulah yang tetap mendapat petunjuk dari Tuhan mereka, dan mereka itulah orang-orang yang beruntung.",
            sectionLabel = "Ayat Al-Qur'an"
        ),
        IbadahVerse(
            id = "th_11",
            title = "11. Al-Baqarah Ayat 163 & Ayat Kursi (255)",
            arabic = "وَإِلٰهُكُمْ إِلٰهٌ وَّاحِدٌ لَآ إِلٰهَ إِلَّا هُوَ الرَّحْمٰنُ الرَّحِيْمُ. اَللّٰهُ لَآ إِلٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّوْمُ، لَا تَأْخُذُهُ سِنَةٌ وَّلَا نَوْمٌ، لَهُ مَا فِي السَّمٰوٰتِ وَمَا فِي الْأَرْضِ، مَنْ ذَا الَّذِيْ يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ، يَعْلَمُ مَا بَيْنَ أَيْدِيْهِمْ وَمَا خَلْفَهُمْ، وَلَا يُحِيْطُوْنَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَآءَ، وَسِعَ كُرْسِيُّهُ السَّمٰوٰتِ وَالْأَرْضَ، وَلَا يَئُوْدُهُ حِفْظُهُمَا وَهُوَ الْعَلِيُّ الْعَظِيْمُ.",
            latin = "Wa ilaahukum ilaahuw waahidun laa ilaaha illaa huwar rahmaanur rahiim. Allaahu laa ilaaha illaa huwal hayyul qayyuum. Laa ta'khudzuhu sinatuw wa laa nauum. Lahuu maa fis samaawaati wa maa fil ardh. Man dzal ladzii yasyfa'u 'indahu illaa bi'idznih. Ya'lamu maa baina aidiihim wa maa khalfahum wa laa yuhiithuuna bisyai'im min 'ilmihii illaa bimaa syaa'. Wasi'a kursiyyuhus samaawaati wal ardh. Wa laa ya'uuduhu hifzhuhumaa wa huwal 'aliyyul 'azhiim.",
            translation = "Dan Tuhan kamu adalah Tuhan Yang Maha Esa, tidak ada tuhan selain Dia Yang Maha Pengasih lagi Maha Penyayang. Allah, tidak ada tuhan selain Dia, Yang Mahahidup lagi terus-menerus mengurus makhluk-Nya. Tidak mengantuk dan tidak tidur. Milik-Nya apa yang ada di langit dan di bumi. Kursi-Nya meliputi langit dan bumi, dan Dia tidak merasa berat memelihara keduanya. Dan Dia Mahatinggi lagi Mahabesar.",
            sectionLabel = "Ayat Al-Qur'an"
        ),
        IbadahVerse(
            id = "th_12",
            title = "12. Istighfar",
            instruction = "Dibaca 3 kali",
            arabic = "أَسْتَغْفِرُ اللهَ الْعَظِيْمَ.",
            latin = "Astaghfirullaahal 'azhiim.",
            translation = "Aku memohon ampun kepada Allah Yang Maha Agung.",
            targetCount = 3,
            sectionLabel = "Dzikir Utama"
        ),
        IbadahVerse(
            id = "th_13",
            title = "13. Pengantar Tahlil (Afdhaludz Dzikri)",
            arabic = "أَفْضَلُ الذِّكْرِ فَاعْلَمْ أَنَّهُ لَا إِلٰهَ إِلَّا اللهُ، حَيٌّ مَوْجُوْدٌ. لَا إِلٰهَ إِلَّا اللهُ، حَيٌّ مَعْبُوْدٌ. لَا إِلٰهَ إِلَّا اللهُ، حَيٌّ بَاقٍ.",
            latin = "Afdhaludz dzikri fa'lam annahu laa ilaaha illallaah, hayyum maujuud. Laa ilaaha illallaah, hayyum ma'buud. Laa ilaaha illallaah, hayyum baaq.",
            translation = "Dzikir yang paling utama, ketahuilah bahwa tidak ada tuhan selain Allah, Yang Maha Hidup lagi Maha Ada. Tiada tuhan selain Allah, Yang Maha Hidup lagi Maha Disembah. Tiada tuhan selain Allah, Yang Maha Hidup lagi Maha Kekal.",
            sectionLabel = "Dzikir Utama"
        ),
        IbadahVerse(
            id = "th_14",
            title = "14. Bacaan Tahlil",
            instruction = "Dibaca 33 kali (atau 100 kali sesuai majelis)",
            arabic = "لَا إِلٰهَ إِلَّا اللهُ.",
            latin = "Laa ilaaha illallaah.",
            translation = "Tiada Tuhan selain Allah.",
            targetCount = 33,
            sectionLabel = "Dzikir Utama"
        ),
        IbadahVerse(
            id = "th_15",
            title = "15. Penutup Kalimat Tauhid",
            arabic = "لَا إِلٰهَ إِلَّا اللهُ مُحَمَّدٌ رَسُوْلُ اللهِ، صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ.",
            latin = "Laa ilaaha illallaahu Muhammadur rasuulullaah, shallallaahu 'alaihi wa sallam.",
            translation = "Tiada Tuhan selain Allah, Nabi Muhammad adalah utusan Allah. Semoga Allah melimpahkan rahmat dan keselamatan kepada beliau.",
            sectionLabel = "Dzikir Utama"
        ),
        IbadahVerse(
            id = "th_16",
            title = "16. Sholawat Nabi",
            instruction = "Dibaca 3 kali",
            arabic = "اَللّٰهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ، اَللّٰهُمَّ صَلِّ عَلَيْهِ وَسَلِّمْ.",
            latin = "Allaahumma shalli 'alaa sayyidinaa Muhammad. Allaahumma shalli 'alaihi wa sallim.",
            translation = "Ya Allah, limpahkanlah rahmat atas junjungan kami Nabi Muhammad. Ya Allah, limpahkanlah rahmat dan keselamatan atasnya.",
            targetCount = 3,
            sectionLabel = "Sholawat & Tasbih"
        ),
        IbadahVerse(
            id = "th_17",
            title = "17. Tasbih",
            instruction = "Dibaca 33 kali",
            arabic = "سُبْحَانَ اللهِ وَبِحَمْدِهِ، سُبْحَانَ اللهِ الْعَظِيْمِ.",
            latin = "Subhaanallaahi wa bihamdihi, subhaanallaahil 'azhiim.",
            translation = "Maha Suci Allah dengan segala pujian-Nya, Maha Suci Allah Yang Maha Agung.",
            targetCount = 33,
            sectionLabel = "Sholawat & Tasbih"
        ),
        IbadahVerse(
            id = "th_18",
            title = "18. Sholawat Penutup Tahlil",
            instruction = "Dibaca 3 kali, lalu ditutup dengan Doa Tahlil & Al-Fatihah",
            arabic = "اَللّٰهُمَّ صَلِّ عَلَى حَبِيْبِكَ سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ وَبَارِكْ وَسَلِّمْ أَجْمَعِيْنَ.",
            latin = "Allaahumma shalli 'alaa habiibika sayyidinaa Muhammadin wa 'alaa aalihi wa shahbihi wa baarik wa sallim ajma'iin.",
            translation = "Ya Allah, limpahkanlah rahmat, keberkahan, dan keselamatan kepada kekasih-Mu junjungan kami Nabi Muhammad, serta seluruh keluarga dan sahabat beliau.",
            targetCount = 3,
            sectionLabel = "Sholawat & Tasbih"
        )
    )

    val tawassulLengkap: List<IbadahVerse> = listOf(
        IbadahVerse(
            id = "tw_1",
            title = "1. Hadhorot Nabi Muhammad SAW",
            instruction = "Dibaca sebagai pembuka tawassul, lalu baca Surat Al-Fatihah 1×",
            arabic = "بِسْمِ اللهِ الرَّحْمٰنِ الرَّحِيْمِ. إِلَى حَضْرَةِ النَّبِيِّ الْمُصْطَفَى سَيِّدِنَا وَمَوْلَانَا مُحَمَّدٍ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ، وَعَلَى آلِهِ وَأَزْوَاجِهِ وَأَوْلَادِهِ وَذُرِّيَّاتِهِ وَأَهْلِ بَيْتِهِ الْكِرَامِ، شَيْءٌ لِلّٰهِ لَهُمُ الْفَاتِحَةُ.",
            latin = "Bismillaahir rahmaanir rahiim. Ilaa hadhratin nabiyyil musthafaa sayyidinaa wa maulaanaa Muhammadin shallallaahu 'alaihi wa sallam, wa 'alaa aalihi wa azwaajihi wa aulaadihi wa dzurriyyaatihi wa ahli baitihil kiraam. Syai'un lillaahi lahumul Faatihah.",
            translation = "Dengan menyebut nama Allah Yang Maha Pengasih lagi Maha Penyayang. Ke hadapan Nabi yang terpilih, junjungan dan pemimpin kami Nabi Muhammad SAW, serta seluruh keluarga, istri-istri, putra-putri, keturunan, dan ahlul bait beliau yang mulia. Segala sesuatu karena Allah, untuk mereka Al-Fatihah.",
            sectionLabel = "Hadhorot Utama"
        ),
        IbadahVerse(
            id = "tw_2",
            title = "2. Para Nabi dan Rasul",
            instruction = "Dilanjutkan membaca Surat Al-Fatihah 1×",
            arabic = "ثُمَّ إِلَى حَضَرَاتِ إِخْوَانِهِ مِنَ الْأَنْبِيَاءِ وَالْمُرْسَلِيْنَ عَلَيْهِمُ الصَّلَاةُ وَالسَّلَامُ، خُصُوْصًا سَيِّدِنَا آدَمَ وَنُوْحٍ وَإِبْرَاهِيْمَ وَمُوْسَى وَعِيْسَى وَسَائِرِ الْأَنْبِيَاءِ وَالْمُرْسَلِيْنَ، وَآلِ كُلٍّ وَأَصْحَابِ كُلٍّ أَجْمَعِيْنَ، الْفَاتِحَةُ.",
            latin = "Tsumma ilaa hadharaati ikhwaanihii minal anbiyaa'i wal mursaliin 'alaihimush shalaatu was salaam, khushuushan sayyidinaa Aadama wa Nuuhin wa Ibraahiima wa Muusaa wa 'Iisaa wa saa'iril anbiyaa'i wal mursaliin, wa aali kullin wa ashhaabi kullin ajma'iin. Al-Faatihah.",
            translation = "Kemudian ke hadapan saudara-saudara beliau dari kalangan para nabi dan rasul — semoga sholawat dan salam tercurah atas mereka — khususnya Nabi Adam, Nuh, Ibrahim, Musa, Isa, serta seluruh nabi dan rasul beserta keluarga dan sahabat mereka semua. Al-Fatihah.",
            sectionLabel = "Hadhorot Utama"
        ),
        IbadahVerse(
            id = "tw_3",
            title = "3. Para Malaikat Muqarrabin",
            instruction = "Dilanjutkan membaca Surat Al-Fatihah 1×",
            arabic = "ثُمَّ إِلَى حَضَرَاتِ الْمَلَائِكَةِ الْمُقَرَّبِيْنَ وَالْكَرُوْبِيِّيْنَ، سَيِّدِنَا جِبْرِيْلَ وَمِيْكَائِيْلَ وَإِسْرَافِيْلَ وَعِزْرَائِيْلَ وَمُنْكَرٍ وَنَكِيْرٍ وَرَقِيْبٍ وَعَتِيْدٍ وَمَالِكٍ وَرِضْوَانَ وَحَمَلَةِ الْعَرْشِ أَجْمَعِيْنَ، الْفَاتِحَةُ.",
            latin = "Tsumma ilaa hadharaatil malaa'ikatil muqarrabiin wal karuubiyyiin, sayyidinaa Jibriila wa Miikaa'iila wa Israafiila wa 'Izraa'iila wa Munkarin wa Nakiirin wa Raqiibin wa 'Atiidin wa Maalikin wa Ridhwaana wa hamalatil 'arsyi ajma'iin. Al-Faatihah.",
            translation = "Kemudian ke hadapan para malaikat yang dekat kepada Allah dan malaikat Karubiyyun: Malaikat Jibril, Mikail, Israfil, Izrail, Munkar, Nakir, Raqib, Atid, Malik, Ridwan, dan seluruh malaikat pemikul 'Arsy. Al-Fatihah.",
            sectionLabel = "Hadhorot Utama"
        ),
        IbadahVerse(
            id = "tw_4",
            title = "4. Khulafaur Rasyidin & Seluruh Sahabat",
            instruction = "Dilanjutkan membaca Surat Al-Fatihah 1×",
            arabic = "ثُمَّ إِلَى حَضَرَاتِ سَادَاتِنَا الْخُلَفَاءِ الرَّاشِدِيْنَ، أَبِيْ بَكْرٍ وَعُمَرَ وَعُثْمَانَ وَعَلِيٍّ رَضِيَ اللهُ عَنْهُمْ، وَإِلَى بَقِيَّةِ الصَّحَابَةِ الْكِرَامِ وَأَهْلِ بَدْرٍ وَأُحُدٍ وَبَيْعَةِ الرِّضْوَانِ أَجْمَعِيْنَ، الْفَاتِحَةُ.",
            latin = "Tsumma ilaa hadharaati saadaatinal khulafaa'ir raasyidiin, Abii Bakrin wa 'Umara wa 'Utsmaana wa 'Aliyyin radhiyallaahu 'anhum, wa ilaa baqiyyatish shahaabatil kiraami wa ahli Badrin wa Uhudin wa bai'atir ridhwaani ajma'iin. Al-Faatihah.",
            translation = "Kemudian ke hadapan para pemimpin kami Khulafaur Rasyidin: Abu Bakar, Umar, Utsman, dan Ali radhiyallahu 'anhum, serta seluruh sahabat Nabi yang mulia, Ahli Badar, Ahli Uhud, dan peserta Bai'at Ridhwan. Al-Fatihah.",
            sectionLabel = "Sahabat & Tabi'in"
        ),
        IbadahVerse(
            id = "tw_5",
            title = "5. Tabi'in & Imam Empat Madzhab",
            instruction = "Dilanjutkan membaca Surat Al-Fatihah 1×",
            arabic = "ثُمَّ إِلَى أَرْوَاحِ التَّابِعِيْنَ وَتَابِعِ التَّابِعِيْنَ لَهُمْ بِإِحْسَانٍ إِلَى يَوْمِ الدِّيْنِ، وَخُصُوْصًا الْأَئِمَّةِ الْمُجْتَهِدِيْنَ: الْإِمَامِ أَبِيْ حَنِيْفَةَ، وَالْإِمَامِ مَالِكٍ، وَالْإِمَامِ الشَّافِعِيِّ، وَالْإِمَامِ أَحْمَدَ بْنِ حَنْبَلٍ رَحِمَهُمُ اللهُ تَعَالَى، الْفَاتِحَةُ.",
            latin = "Tsumma ilaa arwaahit taabi'iina wa taabi'it taabi'iina lahum bi'ihsaanin ilaa yaumid diin, wa khushuushanil a'immatil mujtahidiin: al-Imaami Abii Haniifah, wal Imaami Maalik, wal Imaamisy Syaafi'ii, wal Imaami Ahmada bin Hanbal rahimahumullaahu ta'aalaa. Al-Faatihah.",
            translation = "Kemudian kepada arwah para tabi'in dan tabi'ut tabi'in yang mengikuti dengan kebaikan hingga hari kiamat, terkhusus empat imam mujtahid: Imam Abu Hanifah, Imam Malik, Imam Syafi'i, dan Imam Ahmad bin Hanbal rahimahumullah. Al-Fatihah.",
            sectionLabel = "Ulama Salaf"
        ),
        IbadahVerse(
            id = "tw_6",
            title = "6. Imam Ahlussunnah wal Jama'ah & Ahli Hadits",
            instruction = "Dilanjutkan membaca Surat Al-Fatihah 1×",
            arabic = "ثُمَّ إِلَى أَرْوَاحِ أَئِمَّةِ أَهْلِ السُّنَّةِ وَالْجَمَاعَةِ الْإِمَامِ أَبِي الْحَسَنِ الْأَشْعَرِيِّ وَالْإِمَامِ أَبِيْ مَنْصُوْرٍ الْمَاتُرِيْدِيِّ، وَحُجَّةِ الْإِسْلَامِ الْإِمَامِ الْغَزَالِيِّ وَالْإِمَامِ النَّوَوِيِّ، وَالْأَئِمَّةِ الْمُحَدِّثِيْنَ الْبُخَارِيِّ وَمُسْلِمٍ وَأَصْحَابِ السُّنَنِ، الْفَاتِحَةُ.",
            latin = "Tsumma ilaa arwaahi a'immati ahlis sunnati wal jamaa'atil Imaami Abil Hasanil Asy'arii wal Imaami Abii Manshuuril Maaturiidi, wa Hujjatil Islaamil Imaamil Ghazaalii wal Imaamin Nawawii, wal a'immatil muhadditsiinal Bukhaarii wa Muslimin wa ashhaabis sunan. Al-Faatihah.",
            translation = "Kemudian kepada arwah imam Ahlussunnah wal Jama'ah: Imam Abul Hasan al-Asy'ari dan Imam Abu Manshur al-Maturidi, Hujjatul Islam Imam al-Ghazali, Imam an-Nawawi, serta para imam ahli hadits Imam Bukhari, Muslim, dan para penulis kitab Sunan. Al-Fatihah.",
            sectionLabel = "Ulama Salaf"
        ),
        IbadahVerse(
            id = "tw_7",
            title = "7. Syekh Abdul Qadir al-Jailani & Para Quthub",
            instruction = "Dilanjutkan membaca Surat Al-Fatihah 1×",
            arabic = "ثُمَّ إِلَى حَضْرَةِ سُلْطَانِ الْأَوْلِيَاءِ سَيِّدِنَا الشَّيْخِ عَبْدِ الْقَادِرِ الْجَيْلَانِيِّ، وَالشَّيْخِ أَحْمَدَ الرِّفَاعِيِّ، وَالشَّيْخِ أَحْمَدَ الْبَدَوِيِّ، وَالشَّيْخِ إِبْرَاهِيْمَ الدُّسُوْقِيِّ، وَالشَّيْخِ أَبِي الْحَسَنِ الشَّاذِلِيِّ، وَالشَّيْخِ بَهَاءِ الدِّيْنِ النَّقْشَبَنْدِيِّ، وَجَمِيْعِ الْأَقْطَابِ وَالْأَوْتَادِ وَالْأَبْدَالِ، الْفَاتِحَةُ.",
            latin = "Tsumma ilaa hadhrati sulthaanil auliyaa'i sayyidinasy Syaikhi 'Abdil Qaadiril Jailaanii, wasy Syaikhi Ahmadar Rifaa'ii, wasy Syaikhi Ahmadal Badawii, wasy Syaikhi Ibraahiimad Dusuuqii, wasy Syaikhi Abil Hasanisy Syaadzilii, wasy Syaikhi Bahaa'id diinin Naqsyabandii, wa jamii'il aqthaabi wal autaad wal abdaal. Al-Faatihah.",
            translation = "Kemudian ke hadapan raja para wali, Syekh Abdul Qadir al-Jailani, Syekh Ahmad ar-Rifa'i, Syekh Ahmad al-Badawi, Syekh Ibrahim ad-Dusuqi, Syekh Abul Hasan asy-Syadzili, Syekh Baha'uddin an-Naqsyabandi, serta seluruh wali Quthub, Autad, dan Abdal. Al-Fatihah.",
            sectionLabel = "Auliya' & Thariqah"
        ),
        IbadahVerse(
            id = "tw_8",
            title = "8. Wali Songo & Auliya' Nusantara",
            instruction = "Dilanjutkan membaca Surat Al-Fatihah 1×",
            arabic = "ثُمَّ إِلَى أَرْوَاحِ الْأَوْلِيَاءِ التِّسْعَةِ (وَالِيْ سَوْنَغَوْ) وَسَائِرِ أَوْلِيَاءِ اللهِ فِيْ أَرْضِ إِنْدُوْنِيْسِيَا وَجَاوَا وَمَا حَوْلَهَا، خُصُوْصًا الشَّيْخِ مَوْلَانَا مَالِكِ إِبْرَاهِيْمَ وَسُنَنْ أَمْبِيْلَ وَسُنَنْ بَوْنَغَ وَسُنَنْ دَرَاجَتْ وَسُنَنْ قُدُسَ وَسُنَنْ غِيْرِيْ وَسُنَنْ كَالِيْ جَاغَا وَسُنَنْ مُوْرِيَا وَسُنَنْ غُوْنُوْغْ جَاتِيْ، الْفَاتِحَةُ.",
            latin = "Tsumma ilaa arwaahil auliyaa'it tis'ati (Wali Songo) wa saa'iri auliyaa'illaahi fii ardhi Induunisiyaa wa Jaawaa wa maa haulahaa, khushuushanisy Syaikhi Maulaanaa Maaliki Ibraahiima wa Sunan Ampel wa Sunan Bonang wa Sunan Drajat wa Sunan Kudus wa Sunan Giri wa Sunan Kalijaga wa Sunan Muria wa Sunan Gunung Jati. Al-Faatihah.",
            translation = "Kemudian kepada arwah Wali Songo dan seluruh wali Allah di bumi Indonesia, Jawa, dan sekitarnya, terkhusus Syekh Maulana Malik Ibrahim, Sunan Ampel, Sunan Bonang, Sunan Drajat, Sunan Kudus, Sunan Giri, Sunan Kalijaga, Sunan Muria, dan Sunan Gunung Jati. Al-Fatihah.",
            sectionLabel = "Auliya' Nusantara"
        ),
        IbadahVerse(
            id = "tw_9",
            title = "9. Para Ulama, Musannif Kitab & Masyayikh Pesantren",
            instruction = "Dilanjutkan membaca Surat Al-Fatihah 1×",
            arabic = "ثُمَّ إِلَى أَرْوَاحِ جَمِيْعِ الْعُلَمَاءِ الْعَامِلِيْنَ وَالْفُقَهَاءِ وَالْمُفَسِّرِيْنَ وَالْمُصَنِّفِيْنَ لِلْكُتُبِ الْمُعْتَبَرَةِ، وَخُصُوْصًا مُؤَسِّسِيْ وَمَشَايِخِ الْمَعْهَدِ الْإِسْلَامِيِّ رِيَاضِ الْمُتَّقِيْنَ وَأَسَاتِذِنَا وَمُعَلِّمِيْنَا وَمَنْ لَهُ حَقٌّ عَلَيْنَا، الْفَاتِحَةُ.",
            latin = "Tsumma ilaa arwaahi jamii'il 'ulamaa'il 'aamiliina wal fuqahaa'i wal mufassiriina wal mushannifiina lil kutubil mu'tabarah, wa khushuushan mu'assisii wa masyaayikhil ma'hadil islaamiyyi Riyaadhil Muttaqiin wa asaatidzinaa wa mu'allimiinaa wa man lahuu haqqun 'alainaa. Al-Faatihah.",
            translation = "Kemudian kepada arwah seluruh ulama yang mengamalkan ilmunya, ahli fikih, ahli tafsir, para penyusun kitab mu'tabarah, terkhusus para pendiri dan masyayikh Pondok Pesantren Riyadlul Muttaqien, para ustaz, guru-guru kami, dan siapa saja yang memiliki hak kebaikan atas kami. Al-Fatihah.",
            sectionLabel = "Masyayikh & Guru"
        ),
        IbadahVerse(
            id = "tw_10",
            title = "10. Orang Tua & Seluruh Ahli Kubur Kaum Muslimin",
            instruction = "Dilanjutkan membaca Surat Al-Fatihah 1×",
            arabic = "ثُمَّ إِلَى جَمِيْعِ أَهْلِ الْقُبُوْرِ مِنَ الْمُسْلِمِيْنَ وَالْمُسْلِمَاتِ وَالْمُؤْمِنِيْنَ وَالْمُؤْمِنَاتِ مِنْ مَشَارِقِ الْأَرْضِ وَمَغَارِبِهَا بَرِّهَا وَبَحْرِهَا، خُصُوْصًا إِلَى آبَائِنَا وَأُمَّهَاتِنَا وَأَجْدَادِنَا وَجَدَّاتِنَا وَأَقْرِبَائِنَا وَجِيْرَانِنَا، لَهُمُ الْفَاتِحَةُ.",
            latin = "Tsumma ilaa jamii'i ahlil qubuuri minal muslimiina wal muslimaat, wal mu'miniina wal mu'minaat, min masyaariqil ardhi wa maghaaribihaa barrihaa wa bahrihaa, khushuushan ilaa aabaa'inaa wa ummahaatinaa wa ajdaadinaa wa jaddaatinaa wa aqribaa'inaa wa jiiraaninaa. Lahumul Faatihah.",
            translation = "Kemudian kepada seluruh ahli kubur dari kalangan muslimin dan muslimat, mukminin dan mukminat, dari timur hingga barat bumi, di daratan maupun di lautan, terkhusus bapak, ibu, kakek, nenek, kerabat, dan tetangga kami. Untuk mereka Al-Fatihah.",
            sectionLabel = "Keluarga & Ahli Kubur"
        ),
        IbadahVerse(
            id = "tw_11",
            title = "11. Khushushan (Hajat / Arwah yang Diniatkan Khusus)",
            instruction = "Isi nama almarhum/almarhumah atau hajat pada kolom di atas bila perlu, lalu Al-Fatihah",
            arabic = "خُصُوْصًا إِلَى رُوْحِ (...) أَللهُمَّ اغْفِرْ لَهُ/لَهَا وَارْحَمْهُ/وَارْحَمْهَا وَعَافِهِ/وَعَافِهَا وَاعْفُ عَنْهُ/عَنْهَا، وَإِلَى مَنْ كَانَ سَبَبًا لِهٰذَا الْجَمْعِ، لَهُمْ وَلَناَ الْفَاتِحَةُ.",
            latin = "Khushuushan ilaa ruuhi (...) Allaahummaghfir lahu/lahaa warhamhu/warhamhaa wa 'aafihi/wa 'aafihaa wa'fu 'anhu/'anhaa, wa ilaa man kaana sababan lihaadzal jam'i. Lahum wa lanal Faatihah.",
            translation = "Terkhusus kepada ruh (...), ya Allah ampunilah dia, rahmatilah dia, sejahterakanlah dia, dan maafkanlah kesalahannya; serta bagi siapa saja yang menjadi sebab terselenggaranya majelis ini. Untuk mereka dan kami Al-Fatihah.",
            sectionLabel = "Khushushan"
        ),
        IbadahVerse(
            id = "tw_12",
            title = "12. Doa Penutup Tawassul",
            instruction = "Ditutup dengan doa memohon kabulnya hajat, kemudian lanjut ke Tahlil atau Doa",
            arabic = "اَللّٰهُمَّ بِحَقِّ نَبِيِّكَ مُحَمَّدٍ صَلَّى اللهُ عَلَيْهِ وَسَلَّمَ وَبِحَقِّ آلِهِ وَأَصْحَابِهِ وَأَوْلِيَائِكَ الصَّالِحِيْنَ، اِقْضِ حَاجَاتِنَا وَاشْفِ مَرْضَانَا وَارْحَمْ مَوْتَانَا وَاغْفِرْ ذُنُوْبَنَا وَاخْتِمْ لَنَا بِحُسْنِ الْخَاتِمَةِ. بِسِرِّ الْفَاتِحَةِ.",
            latin = "Allaahumma bihaqqin nabiyyika Muhammadin shallallaahu 'alaihi wa sallam wa bihaqqin aalihi wa ashhaabihi wa auliyaa'ikash shaalihiin, iqdhi haajaatinaa wasyfi mardhaanaa warham mautaanaa waghfir dzunuubanaa wakhtim lanaa bihusnil khaatimah. Bisirril Faatihah.",
            translation = "Ya Allah, dengan keberkahan Nabi-Mu Muhammad SAW, keluarga, sahabat, serta para wali-Mu yang shalih, tunaikanlah hajat-hajat kami, sembuhkanlah yang sakit di antara kami, rahmatilah yang telah wafat dari kami, ampunilah dosa-dosa kami, dan akhirilah hidup kami dalam husnul khatimah. Dengan rahasia Al-Fatihah.",
            sectionLabel = "Penutup Tawassul"
        )
    )

    val tahlilRingkas: List<IbadahVerse> = listOf(
        tahlilLengkap[0],
        tahlilLengkap[1],
        tahlilLengkap[2],
        tahlilLengkap[10],
        tahlilLengkap[11],
        tahlilLengkap[13],
        tahlilLengkap[14],
        tahlilLengkap[16],
        tahlilLengkap[17],
        doaTahlil[3],
        doaTahlil[4]
    )
}
