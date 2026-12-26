package com.example.data.ibadah

data class SholawatItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val recommendedCount: Int,
    val fadhilah: String,
    val arabic: String,
    val latin: String,
    val translation: String
)

object SholawatData {

    val categories = listOf("Semua", "Populer", "Hajat & Syifa", "Majelis & Qasidah", "Favorit")

    val items: List<SholawatItem> = listOf(
        SholawatItem(
            id = "nariyah",
            title = "Sholawat Nariyah",
            subtitle = "Sholawat Tafrijiyah (Karya Syaikh Ibrahim At-Tazi)",
            category = "Hajat & Syifa",
            recommendedCount = 11,
            fadhilah = "Diamalkan 11x setiap selesai sholat fardhu atau 41x/100x saat memohon kelapangan urusan, terkabulnya hajat, dan kemudahan rezeki.",
            arabic = "اَللّٰهُمَّ صَلِّ صَلَاةً كَامِلَةً وَسَلِّمْ سَلَامًا تَامًّا عَلَى سَيِّدِنَا مُحَمَّدٍ الَّذِيْ تَنْحَلُّ بِهِ الْعُقَدُ وَتَنْفَرِجُ بِهِ الْكُرَبُ وَتُقْضَى بِهِ الْحَوَائِجُ وَتُنَالُ بِهِ الرَّغَائِبُ وَحُسْنُ الْخَوَاتِمِ وَيُسْتَسْقَى الْغَمَامُ بِوَجْهِهِ الْكَرِيْمِ وَعَلَى آلِهِ وَصَحْبِهِ فِيْ كُلِّ لَمْحَةٍ وَنَفَسٍ بِعَدَدِ كُلِّ مَعْلُوْمٍ لَكَ.",
            latin = "Allaahumma shalli shalaatan kaamilatan wa sallim salaaman taamman 'alaa sayyidinaa Muhammadinil ladzii tanhallu bihil 'uqadu wa tanfariju bihil kurabu wa tuqdhaa bihil hawaa'iju wa tunaalu bihir raghaa'ibu wa husnul khawaatimi wa yustasqal ghamaamu biwajhihil kariim, wa 'alaa aalihi wa shahbihi fii kulli lamhatin wa nafasin bi'adadi kulli ma'luumin lak.",
            translation = "Ya Allah, limpahkanlah sholawat yang sempurna dan kesejahteraan yang menyeluruh kepada junjungan kami Nabi Muhammad, yang dengan perantara beliau terurai segala ikatan, sirna segala kesedihan, terpenuhi segala kebutuhan, tercapai segala cita-cita dan akhir yang baik, serta diturunkan hujan rahmat melalui wajah beliau yang mulia. Juga kepada keluarga dan sahabat beliau di setiap kedipan mata dan embusan napas sebanyak segala yang Engkau ketahui."
        ),
        SholawatItem(
            id = "tibbil_qulub",
            title = "Sholawat Tibbil Qulub",
            subtitle = "Sholawat Syifa (Penyembuh Hati & Raga)",
            category = "Hajat & Syifa",
            recommendedCount = 7,
            fadhilah = "Dianjurkan dibaca ketika memohon ketenangan hati, kesehatan lahir batin, serta kesembuhan dari penyakit.",
            arabic = "اَللّٰهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ طِبِّ الْقُلُوْبِ وَدَوَائِهَا، وَعَافِيَةِ الْأَبْدَانِ وَشِفَائِهَا، وَنُوْرِ الْأَبْصَارِ وَضِيَائِهَا، وَعَلَى آلِهِ وَصَحْبِهِ وَسَلِّمْ.",
            latin = "Allaahumma shalli 'alaa sayyidinaa Muhammadin thibbil quluubi wa dawaa'ihaa, wa 'aafiyatil abdaani wa syifaa'ihaa, wa nuuril abshaari wa dhiyaa'ihaa, wa 'alaa aalihi wa shahbihi wa sallim.",
            translation = "Ya Allah, limpahkanlah rahmat kepada junjungan kami Nabi Muhammad sebagai penyembuh dan obat bagi hati, kesehatan dan kesembuhan bagi badan, cahaya dan sinar bagi penglihatan, serta kepada keluarga dan sahabat beliau, dan limpahkanlah keselamatan."
        ),
        SholawatItem(
            id = "munjiyat",
            title = "Sholawat Munjiyat",
            subtitle = "Sholawat Penyelamat dari Kesulitan",
            category = "Hajat & Syifa",
            recommendedCount = 11,
            fadhilah = "Sering dibaca sebelum doa tahlil dan istighotsah di lingkungan Nahdlatul Ulama untuk memohon keselamatan dunia dan akhirat.",
            arabic = "اَللّٰهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ صَلَاةً تُنْجِيْنَا بِهَا مِنْ جَمِيْعِ الْأَهْوَالِ وَالْآفَاتِ، وَتَقْضِيْ لَنَا بِهَا جَمِيْعَ الْحَاجَاتِ، وَتُطَهِّرُنَا بِهَا مِنْ جَمِيْعِ السَّيِّئَاتِ، وَتَرْفَعُنَا بِهَا عِنْدَكَ أَعْلَى الدَّرَجَاتِ، وَتُبَلِّغُنَا بِهَا أَقْصَى الْغَايَاتِ مِنْ جَمِيْعِ الْخَيْرَاتِ فِي الْحَيَاةِ وَبَعْدَ الْمَمَاتِ.",
            latin = "Allaahumma shalli 'alaa sayyidinaa Muhammadin shalaatan tunjiinaa bihaa min jamii'il ahwaali wal aafaat, wa taqdhii lanaa bihaa jamii'al haajaat, wa tuthahhirunaa bihaa min jamii'is sayyi'aat, wa tarfa'unaa bihaa 'indaka a'lad darajaat, wa tuballighunaa bihaa aqshal ghaayaati min jamii'il khairaati fil hayaati wa ba'dal mamaat.",
            translation = "Ya Allah, limpahkanlah sholawat kepada junjungan kami Nabi Muhammad dengan sholawat yang menyelamatkan kami dari segala marabahaya dan bencana, memenuhi segala hajat kami, menyucikan kami dari segala keburukan, mengangkat derajat kami di sisi-Mu setinggi-tingginya, dan menyampaikan kami pada puncak tujuan dari segala kebaikan selama hidup dan sesudah mati."
        ),
        SholawatItem(
            id = "badar",
            title = "Sholawat Badar",
            subtitle = "Karya KH. M. Ali Manshur (Banyuwangi)",
            category = "Majelis & Qasidah",
            recommendedCount = 1,
            fadhilah = "Syi'ir perjuangan dan doa yang sangat akrab di majelis taklim, pesantren, dan kegiatan Nahdlatul Ulama di seluruh Indonesia.",
            arabic = "صَلَاةُ اللهِ سَلَامُ اللهِ عَلَى طٰهَ رَسُوْلِ اللهِ.\nصَلَاةُ اللهِ سَلَامُ اللهِ عَلَى يٰسٓ حَبِيْبِ اللهِ.\nتَوَسَّلْنَا بِبِسْمِ اللهِ وَبِالْهَادِيْ رَسُوْلِ اللهِ.\nوَكُلِّ مُجَاهِدٍ لِلّٰهِ بِأَهْلِ الْبَدْرِ يَا اَللهُ.",
            latin = "Shalaatullaahi salaamullaahi 'alaa Thaaha rasuulillaah.\nShalaatullaahi salaamullaahi 'alaa Yaasiin habiibillaah.\nTawassalnaa bibismillaahi wa bil haadii rasuulillaah.\nWa kulli mujaahidin lillaahi bi ahlil badri yaa Allaah.",
            translation = "Rahmat dan keselamatan Allah semoga tetap atas Nabi Muhammad utusan Allah.\nRahmat dan keselamatan Allah semoga tetap atas Yasin kekasih Allah.\nKami bertawasul dengan nama Allah dan dengan Sang Pemberi Petunjuk utusan Allah.\nDan dengan seluruh pejuang di jalan Allah, berkah ahli Badar ya Allah."
        ),
        SholawatItem(
            id = "ibrahimiyah",
            title = "Sholawat Ibrahimiyah",
            subtitle = "Sholawat Ma'tsur (Bacaan Tasyahud Akhir)",
            category = "Populer",
            recommendedCount = 3,
            fadhilah = "Sholawat paling utama yang diajarkan langsung oleh Rasulullah SAW dalam bacaan tasyahud akhir sholat.",
            arabic = "اَللّٰهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِ سَيِّدِنَا مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى سَيِّدِنَا إِبْرَاهِيْمَ وَعَلَى آلِ سَيِّدِنَا إِبْرَاهِيْمَ وَبَارِكْ عَلَى سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِ سَيِّدِنَا مُحَمَّدٍ كَمَا بَارَكْتَ عَلَى سَيِّدِنَا إِبْرَاهِيْمَ وَعَلَى آلِ سَيِّدِنَا إِبْرَاهِيْمَ فِي الْعَالَمِيْنَ إِنَّكَ حَمِيْدٌ مَجِيْدٌ.",
            latin = "Allaahumma shalli 'alaa sayyidinaa Muhammadin wa 'alaa aali sayyidinaa Muhammad, kamaa shallaita 'alaa sayyidinaa Ibraahiima wa 'alaa aali sayyidinaa Ibraahiim, wa baarik 'alaa sayyidinaa Muhammadin wa 'alaa aali sayyidinaa Muhammad, kamaa baarakta 'alaa sayyidinaa Ibraahiima wa 'alaa aali sayyidinaa Ibraahiim, fil 'aalamiina innaka hamiidum majiid.",
            translation = "Ya Allah, limpahkanlah rahmat kepada Nabi Muhammad dan keluarga Nabi Muhammad sebagaimana Engkau telah melimpahkan rahmat kepada Nabi Ibrahim dan keluarga Nabi Ibrahim. Dan limpahkanlah keberkahan kepada Nabi Muhammad dan keluarga Nabi Muhammad sebagaimana Engkau telah memberkahi Nabi Ibrahim dan keluarga Nabi Ibrahim. Di seluruh alam semesta, sesungguhnya Engkau Maha Terpuji lagi Maha Mulia."
        ),
        SholawatItem(
            id = "jibril",
            title = "Sholawat Jibril",
            subtitle = "Sholawat Ringkas Pembuka Pintu Rahmat",
            category = "Populer",
            recommendedCount = 100,
            fadhilah = "Ringan di lisan, sangat baik diamalkan 100x atau 1000x setiap hari untuk mendatangkan ketenangan batin dan keberkahan.",
            arabic = "صَلَّى اللهُ عَلَى مُحَمَّدٍ.",
            latin = "Shallallaahu 'alaa Muhammad.",
            translation = "Semoga Allah senantiasa melimpahkan rahmat kepada Nabi Muhammad.",
        ),
        SholawatItem(
            id = "al_fatih",
            title = "Sholawat Al-Fatih",
            subtitle = "Pembuka Segala yang Tertutup",
            category = "Hajat & Syifa",
            recommendedCount = 3,
            fadhilah = "Diamalkan untuk memohon terbukanya ilmu, hikmah, hidayah, dan jalan keluar dari berbagai kesulitan hidup.",
            arabic = "اَللّٰهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى سَيِّدِنَا مُحَمَّدٍ الْفَاتِحِ لِمَا أُغْلِقَ، وَالْخَاتِمِ لِمَا سَبَقَ، وَالنَّاصِرِ الْحَقَّ بِالْحَقِّ، وَالْهَادِيْ إِلَى صِرَاطِكَ الْمُسْتَقِيْمِ، وَعَلَى آلِهِ حَقَّ قَدْرِهِ وَمِقْدَارِهِ الْعَظِيْمِ.",
            latin = "Allaahumma shalli wa sallim wa baarik 'alaa sayyidinaa Muhammadinil faatihi limaa ughliqa, wal khaatimi limaa sabaqa, wan naashiril haqqa bil haqqi, wal haadii ilaa shiraathikal mustaqiim, wa 'alaa aalihi haqqa qadrihi wa miqdaarihil 'azhiim.",
            translation = "Ya Allah, limpahkanlah rahmat, keselamatan, dan keberkahan kepada junjungan kami Nabi Muhammad, pembuka apa yang tertutup, penutup para nabi terdahulu, penolong kebenaran dengan kebenaran, dan penunjuk menuju jalan-Mu yang lurus. Juga kepada keluarga beliau sesuai kadar dan kedudukan beliau yang agung."
        ),
        SholawatItem(
            id = "asyghil",
            title = "Sholawat Asyghil",
            subtitle = "Sholawat Perlindungan dari Kezaliman",
            category = "Majelis & Qasidah",
            recommendedCount = 3,
            fadhilah = "Sering dilantunkan di pesantren dan majelis NU sebagai doa memohon perlindungan dari kezaliman serta keselamatan umat.",
            arabic = "اَللّٰهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ، وَأَشْغِلِ الظَّالِمِيْنَ بِالظَّالِمِيْنَ، وَأَخْرِجْنَا مِنْ بَيْنِهِمْ سَالِمِيْنَ، وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِيْنَ.",
            latin = "Allaahumma shalli 'alaa sayyidinaa Muhammad, wa asyghilizh zhaalimiina bizh zhaalimiin, wa akhrijnaa min bainihim saalimiin, wa 'alaa aalihi wa shahbihi ajma'iin.",
            translation = "Ya Allah, limpahkanlah rahmat kepada junjungan kami Nabi Muhammad. Sibukkanlah orang-orang zalim dengan sesama orang zalim, dan keluarkanlah kami dari tengah-tengah mereka dalam keadaan selamat. Juga kepada keluarga dan seluruh sahabat beliau."
        ),
        SholawatItem(
            id = "busyro",
            title = "Sholawat Busyro",
            subtitle = "Ijazah Al-Habib Segaf bin Mahdi bin Syaikh Abu Bakar",
            category = "Populer",
            recommendedCount = 41,
            fadhilah = "Dianjurkan dibaca 41x setelah sholat Subuh untuk memohon kabar gembira, kelapangan hati, dan kemudahan urusan.",
            arabic = "اَللّٰهُمَّ صَلِّ وَسَلِّمْ عَلَى سَيِّدِنَا مُحَمَّدٍ صَاحِبِ الْبُشْرَى صَلَاةً تُبَشِّرُنَا بِهَا وَأَهْلَنَا وَأَوْلَادَنَا وَجَمِيْعَ مَشَايِخِنَا وَمُعَلِّمِيْنَا وَطَلَبَتَنَا وَطَالِبَاتِنَا مِنْ يَوْمِنَا هٰذَا إِلَى يَوْمِ الْآخِرَةِ.",
            latin = "Allaahumma shalli wa sallim 'alaa sayyidinaa Muhammadin shaahibil busyraa shalaatan tubasysyirunaa bihaa wa ahlanaa wa aulaadanaa wa jamii'a masyaayikhinaa wa mu'allimiinaa wa thalabatanaa wa thaalibaatinaa min yauminaa haadzaa ilaa yaumil aakhirah.",
            translation = "Ya Allah, limpahkanlah rahmat dan keselamatan kepada junjungan kami Nabi Muhammad sang pembawa kabar gembira, dengan sholawat yang menggembirakan kami, keluarga kami, anak-anak kami, para masyayikh kami, guru-guru kami, dan para santri putra maupun putri kami dari hari ini hingga hari akhirat."
        ),
        SholawatItem(
            id = "mahallul_qiyam",
            title = "Ya Nabi Salam 'Alaika",
            subtitle = "Mahallul Qiyam (Maulid Barzanji / Simthud Duror)",
            category = "Majelis & Qasidah",
            recommendedCount = 1,
            fadhilah = "Bait utama penghormatan kepada Rasulullah SAW yang biasa dilantunkan sambil berdiri pada acara Maulid Nabi dan pengajian pesantren.",
            arabic = "يَا نَبِيْ سَلَامٌ عَلَيْكَ، يَا رَسُوْلْ سَلَامٌ عَلَيْكَ.\nيَا حَبِيْبْ سَلَامٌ عَلَيْكَ، صَلَوَاتُ اللهِ عَلَيْكَ.",
            latin = "Yaa nabiy salaam 'alaika, yaa rasuul salaam 'alaika.\nYaa habiib salaam 'alaika, shalawaatullaah 'alaika.",
            translation = "Wahai Nabi, salam sejahtera untukmu. Wahai Rasul, salam sejahtera untukmu.\nWahai Kekasih, salam sejahtera untukmu. Rahmat Allah semoga tercurah atasmu."
        )
    )
}
