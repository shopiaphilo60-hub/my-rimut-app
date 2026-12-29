package com.example.bahtsul.data

/**
 * Additional curated classical pesantren metadata entries expanding Pustaka Kitab
 * from 230 to 320+ authoritative titles across all 12 fan ilmu.
 * Every entry honestly uses [KitabSourceStatus.METADATA_ONLY] (no unverified links).
 */
object BahtsulExtendedCatalogPart2 {

    val extraClassicMetadataEntries: List<KitabEntry> by lazy {
        listOf(
            // FIQH (16 tambahan: Syafi'iyah, Hanafiyah, Malikiyah, Hanabilah, Faraid)
            meta("Al-Majmu' Syarh al-Muhadzdzab", "المجموع شرح المهذب", "Imam Yahya bin Syaraf an-Nawawi", "Fiqh", MazhabOption.SYAFIYYAH, 20, "Ensiklopedia fiqh muqaran dan mazhab Syafi'i terbesar."),
            meta("Raudhatuth Thalibin wa 'Umdatul Muftin", "روضة الطالبين وعمدة المفتين", "Imam Yahya bin Syaraf an-Nawawi", "Fiqh", MazhabOption.SYAFIYYAH, 12, "Rujukan utama mufti dan mushohih mazhab Syafi'i."),
            meta("Hasyiyah I'anatuth Thalibin", "إعانة الطالبين على حل ألفاظ فتح المعين", "Sayyid Abu Bakr Syatha ad-Dimyathi", "Fiqh", MazhabOption.SYAFIYYAH, 4, "Hasyiyah populer pesantren atas Fathul Mu'in."),
            meta("Fathul Mu'in bi Syarh Qurratil 'Ain", "فتح المعين بشرح قرة العين بمهمات الدين", "Syaikh Zainuddin bin Abdul Aziz al-Malibari", "Fiqh", MazhabOption.SYAFIYYAH, 1, "Kitab fiqh wajib pesantren Salafiyah tingkat menengah."),
            meta("Kifayatul Akhyar", "كفاية الأخيار في حل غاية الاختصار", "Imam Taqiyuddin al-Hishni", "Fiqh", MazhabOption.SYAFIYYAH, 1, "Syarah Matan Abi Syuja' lengkap dengan dalil Al-Qur'an dan Hadis."),
            meta("Busyral Karim bi Syarh Masa'ilit Ta'lim", "بشرى الكريم بشرح مسائل التعليم", "Syaikh Sa'id bin Muhammad Ba'isyn", "Fiqh", MazhabOption.SYAFIYYAH, 1, "Syarah al-Muqaddimah al-Hadhramiyah bidang ibadah."),
            meta("Hasyiyah al-Jamal 'ala Syarh al-Manhaj", "حاشية الجمل على شرح المنهج", "Syaikh Sulaiman bin Umar al-Jamal", "Fiqh", MazhabOption.SYAFIYYAH, 5, "Hasyiyah komprehensif atas Fathul Wahhab."),
            meta("Al-Iqna' fi Halli Alfazh Abi Syuja'", "الإقناع في حل ألفاظ أبي شجاع", "Imam Syamsuddin al-Khatib asy-Syarbini", "Fiqh", MazhabOption.SYAFIYYAH, 2, "Syarah luas Matan Ghayah wat Taqrib."),
            meta("Sullamut Taufiq ila Mahabbatillahi 'alat Tahqiq", "سلم التوفيق إلى محبة الله على التحقيق", "Habib Abdullah bin Husain bin Thahir", "Fiqh", MazhabOption.SYAFIYYAH, 1, "Kitab dasar akidah, fiqh ibadah, dan tasawuf santri."),
            meta("Mirqatus Shu'udit Tashdiq (Syarah Sullamut Taufiq)", "مرقاة صعود التصديق", "Syaikh Muhammad Nawawi al-Bantani", "Fiqh", MazhabOption.SYAFIYYAH, 1, "Syarah Sullamut Taufiq karya ulama besar Banten."),
            meta("Ar-Rahbiyah fi 'Ilmil Fara'idh", "متن الرحبية في علم الفرائض", "Imam Muwaffaquddin ar-Rahbi", "Fiqh", MazhabOption.SYAFIYYAH, 1, "Nazham induk ilmu waris (faraid) di pesantren."),
            meta("Al-Fawa'idul Jinaniyah (Fara'id Syafi'iyah)", "الفوائد الشنشورية في شرح المنظومة الرحبية", "Syaikh Abdullah asy-Syansyuri", "Fiqh", MazhabOption.SYAFIYYAH, 1, "Syarah utama Matan ar-Rahbiyah tentang pembagian waris."),
            meta("Raddul Muhtar (Hasyiyah Ibn 'Abidin)", "رد المحتار على الدر المختار", "Imam Muhammad Amin Ibn 'Abidin", "Fiqh", MazhabOption.HANAFIYAH, 6, "Rujukan otoritatif tertinggi mazhab Hanafi muta'akhkhirin."),
            meta("Bada'i'ush Shana'i' fi Tartibisy Syara'i'", "بدائع الصنائع في ترتيب الشرائع", "Imam Ala'uddin al-Kasani", "Fiqh", MazhabOption.HANAFIYAH, 7, "Fiqh Hanafi sistematis penuh argumentasi rasional dan dalil."),
            meta("Bidayatul Mujtahid wa Nihayatul Muqtashid", "بداية المجتهد ونهاية المقتصد", "Imam Ibn Rusyd al-Qurtubi", "Fiqh", MazhabOption.MALIKIYAH, 2, "Karya monumental fiqh perbandingan sebab perbedaan ulama."),
            meta("Al-Mughni li Ibn Qudamah", "المغني لابن قدامة", "Imam Muwaffaquddin Ibn Qudamah al-Maqdisi", "Fiqh", MazhabOption.HANABILAH, 15, "Ensiklopedia fiqh perbandingan klasik mazhab Hanbali."),

            // USHUL FIQH (6 tambahan)
            meta("Al-Waraqat fi Ushulil Fiqh", "متن الورقات في أصول الفقه", "Imam al-Haramayn al-Juwaini", "Ushul Fiqh", MazhabOption.SYAFIYYAH, 1, "Matan pengantar ushul fiqh pertama santri."),
            meta("Al-Luma' fi Ushulil Fiqh", "اللمع في أصول الفقه", "Imam Abu Ishaq asy-Syirazi", "Ushul Fiqh", MazhabOption.SYAFIYYAH, 1, "Matan ringkas padat ushul fiqh mazhab Syafi'i."),
            meta("Al-Ihkam fi Ushulil Ahkam (Al-Amidi)", "الإحكام في أصول الأحكام", "Imam Saifuddin al-Amidi", "Ushul Fiqh", MazhabOption.SYAFIYYAH, 4, "Kajian mendalam ushul fiqh bercorak mutakallimin."),
            meta("Al-Bahrul Muhith fi Ushulil Fiqh", "البحر المحيط في أصول الفقه", "Imam Badruddin az-Zarkasyi", "Ushul Fiqh", MazhabOption.SYAFIYYAH, 6, "Ensiklopedia luas pendapat ulama ushul fiqh."),
            meta("Ushul al-Fiqh al-Islami (Wahbah az-Zuhaili)", "أصول الفقه الإسلامي", "Prof. Dr. Wahbah az-Zuhaili", "Ushul Fiqh", MazhabOption.UMUM, 2, "Rujukan kontemporer komparatif ushul fiqh 4 madzhab."),
            meta("Manarul Anwar fi Ushulil Fiqh", "منار الأنوار في أصول الفقه", "Imam Hafizhuddin an-Nasafi", "Ushul Fiqh", MazhabOption.HANAFIYAH, 1, "Matan pokok ushul fiqh mazhab Hanafi."),

            // QAWAID FIQHIYYAH (6 tambahan)
            meta("Al-Asybah wan Nazha'ir (As-Suyuthi)", "الأشباه والنظائر في قواعد وفروع فقه الشافعية", "Imam Jalaluddin as-Suyuthi", "Qawaid Fiqhiyyah", MazhabOption.SYAFIYYAH, 1, "Kitab kaidah fiqh pokok mazhab Syafi'i."),
            meta("Al-Asybah wan Nazha'ir (Ibn Nujaim)", "الأشباه والنظائر على مذهب أبي حنيفة", "Imam Zainuddin Ibn Nujaim", "Qawaid Fiqhiyyah", MazhabOption.HANAFIYAH, 1, "Kaidah fiqh rujukan mazhab Hanafi."),
            meta("Al-Majmu' al-Mudzhab fi Qawa'id al-Madzhab", "المجموع المذهب في قواعد المذهب", "Imam Salahuddin al-'Ala'i", "Qawaid Fiqhiyyah", MazhabOption.SYAFIYYAH, 2, "Uraian historis dan aplikatif lima kaidah fiqh utama."),
            meta("Al-Idhah fi Qawa'idil Fiqh", "الإيضاح في قواعد الفقه", "Imam al-Wansyarisi", "Qawaid Fiqhiyyah", MazhabOption.MALIKIYAH, 1, "Kompilasi kaidah fiqh mazhab Maliki."),
            meta("Al-Wajiz fi Idhah Qawa'idil Fiqhil Kulliyyah", "الوجيز في إيضاح قواعد الفقه الكلية", "Dr. Muhammad Shidqi al-Burnu", "Qawaid Fiqhiyyah", MazhabOption.UMUM, 1, "Sistematika praktis kaidah fiqh lintas madzhab."),
            meta("Fara'idul Fawa'id fi 'Ilmil Qawa'id", "فرائد الفوائد", "KH. Ahmad Yasin Asymuni", "Qawaid Fiqhiyyah", MazhabOption.SYAFIYYAH, 1, "Rangkuman kaidah fiqh praktis untuk pesantren Nusantara."),

            // TAFSIR (7 tambahan)
            meta("Tafsir al-Jalalain", "تفسير الجلالين", "Imam al-Mahalli & Imam as-Suyuthi", "Tafsir", MazhabOption.SYAFIYYAH, 1, "Tafsir ringkas standar utama seluruh pesantren."),
            meta("Tafsir Ibn Katsir", "تفسير القرآن العظيم", "Imam Isma'il Ibn Katsir", "Tafsir", MazhabOption.SYAFIYYAH, 8, "Tafsir bil ma'tsur paling masyhur dan terpercaya."),
            meta("Tafsir ash-Shabuni (Shafwatut Tafasir)", "صفوة التفاسير", "Syaikh Muhammad Ali ash-Shabuni", "Tafsir", MazhabOption.SYAFIYYAH, 3, "Ringkasan tafsir klasik dengan bahasa ilmiah modern."),
            meta("Tafsir al-Baghawi (Ma'alimut Tanzil)", "معالم التنزيل", "Imam al-Husain al-Baghawi", "Tafsir", MazhabOption.SYAFIYYAH, 8, "Tafsir klasik kaya riwayat sahih dan penjelasan fiqh."),
            meta("Tafsir al-Baidhawi (Anwarut Tanzil)", "أنوار التنزيل وأسرار التأويل", "Imam Nashiruddin al-Baidhawi", "Tafsir", MazhabOption.SYAFIYYAH, 5, "Tafsir mendalam dari sisi bahasa, balaghah, dan kalam."),
            meta("Tafsir al-Kasyaf (Az-Zamakhsyari)", "الكشاف عن حقائق غوامض التنزيل", "Imam al-Zamakhsyari", "Tafsir", MazhabOption.HANAFIYAH, 4, "Rujukan balaghah Al-Qur'an (dibaca dengan catatan akidah)."),
            meta("Rawai'ul Bayan fi Tafsir Ayatil Ahkam", "روائع البيان تفسير آيات الأحكام", "Syaikh Muhammad Ali ash-Shabuni", "Tafsir", MazhabOption.SYAFIYYAH, 2, "Kajian tafsir ayat-ayat hukum 4 madzhab."),

            // ULUMUL QUR'AN (7 tambahan)
            meta("Mabahits fi 'Ulumil Qur'an (Manna' al-Qaththan)", "مباحث في علوم القرآن", "Syaikh Manna' al-Qaththan", "Ulumul Qur'an", MazhabOption.UMUM, 1, "Buku ajar standar ilmu-ilmu Al-Qur'an."),
            meta("Mabahits fi 'Ulumil Qur'an (Shubhi ash-Shalih)", "مباحث في علوم القرآن", "Dr. Shubhi ash-Shalih", "Ulumul Qur'an", MazhabOption.UMUM, 1, "Pembahasan historis dan tematik ulumul Qur'an."),
            meta("Al-Qawa'idul Hisan li Tafsiril Qur'an", "القواعد الحسان لتفسير القرآن", "Imam Abdurrahman as-Sa'di", "Ulumul Qur'an", MazhabOption.HANABILAH, 1, "Kaidah praktis memahami makna ayat Al-Qur'an."),
            meta("Tuhfatul Athfal wal Ghilman", "تحفة الأطفال والغلمان في تجويد القرآن", "Syaikh Sulaiman al-Jamzuri", "Ulumul Qur'an", MazhabOption.SYAFIYYAH, 1, "Nazham tajwid dasar wajib santri Al-Qur'an."),
            meta("Al-Muqaddimah al-Jazariyah", "المقدمة الجزرية في التجويد", "Imam Muhammad Ibn al-Jazari", "Ulumul Qur'an", MazhabOption.SYAFIYYAH, 1, "Matan induk makhraj huruf dan sifatul huruf."),
            meta("Hidayatul Mustafid fi Ahkamit Tajwid", "هداية المستفيد في أحكام التجويد", "Syaikh Muhammad al-Mahmud", "Ulumul Qur'an", MazhabOption.UMUM, 1, "Tanya jawab ringkas hukum-hukum ilmu tajwid."),
            meta("Hirzul Amani wa Wajhut Tahani (Asy-Syathibiyah)", "حرز الأماني ووجه التهاني (الشاطبية)", "Imam Qasim bin Firruh asy-Syathibi", "Ulumul Qur'an", MazhabOption.SYAFIYYAH, 1, "Nazham induk qira'ah sab'ah."),

            // HADIS (7 tambahan)
            meta("Shahih al-Bukhari", "الجامع المسند الصحيح (صحيح البخاري)", "Imam Muhammad bin Isma'il al-Bukhari", "Hadis", MazhabOption.UMUM, 9, "Kitab paling sahih setelah Al-Qur'an."),
            meta("Fathul Bari Syarh Shahih al-Bukhari", "فتح الباري بشرح صحيح البخاري", "Al-Hafizh Ibn Hajar al-'Asqalani", "Hadis", MazhabOption.SYAFIYYAH, 13, "Syarah paling otoritatif atas Shahih al-Bukhari."),
            meta("Riyadhush Shalihin", "رياض الصالحين من كلام سيد المرسلين", "Imam Yahya bin Syaraf an-Nawawi", "Hadis", MazhabOption.SYAFIYYAH, 1, "Himpunan hadis adab, ibadah, dan penyucian jiwa."),
            meta("Bulughul Maram min Adillatil Ahkam", "بلوغ المرام من أدلة الأحكام", "Al-Hafizh Ibn Hajar al-'Asqalani", "Hadis", MazhabOption.SYAFIYYAH, 1, "Hadis-hadis hukum utama kajian pesantren."),
            meta("Subulus Salam Syarh Bulughul Maram", "سبل السلام شرح بلوغ المرام", "Imam Muhammad bin Isma'il ash-Shan'ani", "Hadis", MazhabOption.UMUM, 4, "Syarah terpopuler Bulughul Maram dengan istinbath hukum."),
            meta("Al-Arba'in an-Nawawiyah", "الأربعون النووية", "Imam Yahya bin Syaraf an-Nawawi", "Hadis", MazhabOption.SYAFIYYAH, 1, "42 hadis pokok kaidah agama Islam."),
            meta("Jami'ul 'Ulum wal Hikam", "جامع العلوم والحكم", "Al-Hafizh Ibn Rajab al-Hanbali", "Hadis", MazhabOption.HANABILAH, 2, "Syarah mendalam 50 hadis Arba'in Nawawi."),

            // ULUMUL HADIS (6 tambahan)
            meta("Muqaddimah Ibn ash-Shalah", "معرفة أنواع علوم الحديث (مقدمة ابن الصلاح)", "Imam Utsman bin Abdurrahman Ibn ash-Shalah", "Ulumul Hadis", MazhabOption.SYAFIYYAH, 1, "Tonggak utama kodifikasi ilmu musthalah hadis."),
            meta("Taisir Musthalah al-Hadis", "تيسير مصطلح الحديث", "Dr. Mahmud ath-Thahhan", "Ulumul Hadis", MazhabOption.UMUM, 1, "Panduan sistematis ilmu musthalah hadis modern."),
            meta("At-Taqrib wat Taisir (An-Nawawi)", "التقريب والتيسير لمعرفة سنن البشير النذير", "Imam Yahya bin Syaraf an-Nawawi", "Ulumul Hadis", MazhabOption.SYAFIYYAH, 1, "Ringkasan Muqaddimah Ibn ash-Shalah."),
            meta("Minhatul Mughits fi 'Ilmi Musthalahil Hadis", "منحة المغيث في علم مصطلح الحديث", "Syaikh Hafizh Hasan al-Mas'udi", "Ulumul Hadis", MazhabOption.UMUM, 1, "Kitab dasar musthalah hadis populer di madrasah."),
            meta("Al-Baa'itsul Hatsits Syarh Ikhtishar 'Ulumil Hadis", "الباعث الحثيث", "Syaikh Ahmad Syakir", "Ulumul Hadis", MazhabOption.UMUM, 1, "Syarah ringkas ilmu hadis karya Ibn Katsir."),
            meta("Al-Manhal al-Lathif fi Ushulil Haditsisy Syarif", "المنهل اللطيف في أصول الحديث الشريف", "Sayyid Muhammad bin Alawi al-Maliki", "Ulumul Hadis", MazhabOption.MALIKIYAH, 1, "Pengantar ilmu hadis jernih khas Makkah & pesantren."),

            // AKIDAH / TAUHID (7 tambahan)
            meta("'Aqidatul 'Awam", "منظومة عقيدة العوام", "Sayyid Ahmad al-Marzuqi al-Maliki", "Akidah / Tauhid", MazhabOption.MALIKIYAH, 1, "Nazham akidah dasar 57 bait wajib santri pemula."),
            meta("Nuruzh Zhalam Syarh 'Aqidatul 'Awam", "نور الظلام شرح منظومة عقيدة العوام", "Syaikh Muhammad Nawawi al-Bantani", "Akidah / Tauhid", MazhabOption.SYAFIYYAH, 1, "Syarah lengkap nazham 'Aqidatul 'Awam."),
            meta("Khoridatul Bahiyah", "الخريدة البهية في علم التوحيد", "Imam Ahmad ad-Dardir", "Akidah / Tauhid", MazhabOption.MALIKIYAH, 1, "Nazham ilmu tauhid Ahlussunnah Asy'ariyah."),
            meta("Ad-Dasuqi 'ala Ummil Barahin", "حاشية الدسوقي على أم البراهين", "Imam Muhammad bin Ahmad ad-Dasuqi", "Akidah / Tauhid", MazhabOption.MALIKIYAH, 1, "Hasyiyah kalam mendalam atas karya Imam as-Sanusi."),
            meta("Tijanud Darari fi Syarh Risalatil Baijuri", "تيجان الدراري", "Syaikh Muhammad Nawawi al-Bantani", "Akidah / Tauhid", MazhabOption.SYAFIYYAH, 1, "Kitab tauhid sifat 20 populer di pesantren Indonesia."),
            meta("Al-Ibanah 'an Ushulid Diyanah", "الإبانة عن أصول الديانة", "Imam Abul Hasan al-Asy'ari", "Akidah / Tauhid", MazhabOption.SYAFIYYAH, 1, "Karya induk pendiri mazhab akidah Asy'ariyah."),
            meta("Syarh al-'Aqidah ath-Thahawiyah (Al-Babarti)", "شرح العقيدة الطحاوية", "Imam Akmaluddin al-Babarti", "Akidah / Tauhid", MazhabOption.HANAFIYAH, 1, "Syarah klasik akidah Ahlussunnah Maturidiyah."),

            // AKHLAK (6 tambahan)
            meta("Ta'limul Muta'allim Thariqat Ta'allum", "تعليم المتعلم طريق التعلم", "Imam Burhanuddin az-Zarnuji", "Akhlak", MazhabOption.HANAFIYAH, 1, "Pedoman utama adab mencari ilmu di seluruh pesantren."),
            meta("Nashaihul 'Ibad", "نصائح العباد في الاستعداد ليوم المعاد", "Syaikh Muhammad Nawawi al-Bantani", "Akhlak", MazhabOption.SYAFIYYAH, 1, "Kumpulan nasihat dua hingga sepuluh butir penyucian akhlak."),
            meta("Al-Adab fid Din", "الأدب في الدين", "Hujjatul Islam Imam al-Ghazali", "Akhlak", MazhabOption.SYAFIYYAH, 1, "Etika harian seorang Muslim dalam beribadah dan bermasyarakat."),
            meta("Bidayatul Hidayah", "بداية الهداية", "Hujjatul Islam Imam al-Ghazali", "Akhlak", MazhabOption.SYAFIYYAH, 1, "Panduan praktis adab ketaatan dan menjauhi maksiat."),
            meta("Taisirul Khallaq fi 'Ilmil Akhlaq", "تيسير الخلاق في علم الأخلاق", "Syaikh Hafizh Hasan al-Mas'udi", "Akhlak", MazhabOption.UMUM, 1, "Buku ajar akhlak dasar madrasah & pesantren."),
            meta("Al-Akhlak fil Islam", "الأخلاق في الإسلام", "Syaikh Muhammad bin Alawi al-Maliki", "Akhlak", MazhabOption.MALIKIYAH, 1, "Uraian akhlak Qur'ani dan keteladanan Nabi."),

            // TASAWUF (6 tambahan)
            meta("Ihya' 'Ulumiddin", "إحياء علوم الدين", "Hujjatul Islam Imam al-Ghazali", "Tasawuf", MazhabOption.SYAFIYYAH, 4, "Mahakarya penyatuan syariat, tarekat, dan akhlak."),
            meta("Kifayatul Atqiya' wa Minhajul Ashfiya'", "كفاية الأتقياء ومنهاج الأصفياء", "Sayyid Abu Bakr Syatha ad-Dimyathi", "Tasawuf", MazhabOption.SYAFIYYAH, 1, "Syarah nazham Hidayatul Adzkiya' tentang suluk tasawuf."),
            meta("Nashaihud Diniyah wal Washayal Imaniyah", "النصائح الدينية والوصايا الإيمانية", "Habib Abdullah bin Alawi al-Haddad", "Tasawuf", MazhabOption.SYAFIYYAH, 1, "Nasihat keimanan lembut penuh hikmah khas Bani Alawi."),
            meta("Risalatul Mu'awanah", "رسالة المعاونة والمظاهرة والمؤازرة", "Habib Abdullah bin Alawi al-Haddad", "Tasawuf", MazhabOption.SYAFIYYAH, 1, "Panduan istiqamah ibadah, wirid, dan adab hati."),
            meta("Sirajul Thalibin Syarh Minhajil 'Abidin", "سراج الطالبين شرح منهاج العابدين", "Syaikh Ihsan bin Muhammad Dahlan Jampes", "Tasawuf", MazhabOption.SYAFIYYAH, 2, "Karya ulama Kediri yang mendunia di Timur Tengah."),
            meta("Qutul Qulub fi Mu'amalatil Mahbub", "قوت القلوب في معاملة المحبوب", "Imam Abu Thalib al-Makki", "Tasawuf", MazhabOption.UMUM, 2, "Salah satu sumber utama Imam al-Ghazali dalam Ihya'."),

            // NAHWU (6 tambahan)
            meta("Al-Ajurumiyah (Matan)", "المقدمة الآجرومية", "Imam Ibn Ajurrum ash-Shinhaji", "Nahwu", MazhabOption.MALIKIYAH, 1, "Matan nahwu paling dasar dan dihafal seluruh santri."),
            meta("Alfiyah Ibn Malik (Matan)", "ألفية ابن مالك (الخلاصة)", "Imam Jamaluddin Ibn Malik", "Nahwu", MazhabOption.SYAFIYYAH, 1, "1000 bait puncak kaidah tata bahasa Arab."),
            meta("Syarh Ibn 'Aqil 'ala Alfiyah Ibn Malik", "شرح ابن عقيل على ألفية ابن مالك", "Imam Baha'uddin Ibn 'Aqil", "Nahwu", MazhabOption.SYAFIYYAH, 2, "Syarah utama Alfiyah di pesantren."),
            meta("Fathu Rabbil Bariyah (Al-Fawakih al-Janiyah)", "الفواكه الجنية على متممة الآجرومية", "Syaikh Abdullah bin Ahmad al-Fakihi", "Nahwu", MazhabOption.SYAFIYYAH, 1, "Syarah rujukan Mutammimah al-Ajurumiyah."),
            meta("Jami'ud Durus al-'Arabiyah", "جامع الدروس العربية", "Syaikh Mushthafa al-Ghulayaini", "Nahwu", MazhabOption.UMUM, 3, "Ensiklopedia nahwu dan sharaf komprehensif."),
            meta("Qawa'idul Lughatil 'Arabiyah", "قواعد اللغة العربية", "Hifni Bek Nashif dkk.", "Nahwu", MazhabOption.UMUM, 1, "Buku ajar terstruktur nahwu & sharaf klasik-modern."),

            // SHARAF (5 tambahan)
            meta("Kailani (Syarah Tashrif al-'Izzi)", "شرح التصريف العزي (الكيلاني)", "Imam Abul Hasan Ali al-Kailani", "Sharaf", MazhabOption.UMUM, 1, "Syarah populer Tashrif al-'Izzi di pesantren."),
            meta("Matlub Syarh Maqsud", "مطلوب شرح المقصود", "Ulama Sharaf Klasik", "Sharaf", MazhabOption.UMUM, 1, "Syarah mendalam nadzam Maqsud tentang perubahan kata."),
            meta("Al-Kafiyah wasy Syafiyah", "الشافية في علم التصريف", "Imam Jamaluddin Ibn al-Hajib", "Sharaf", MazhabOption.MALIKIYAH, 1, "Rujukan sharaf tingkat tinggi."),
            meta("Hasyiyah as-Sayyid al-Jurjani 'ala asy-Syafiyah", "حاشية الجرجاني على الشافية", "Imam asy-Syarif al-Jurjani", "Sharaf", MazhabOption.HANAFIYAH, 1, "Ulasan filosofis dan linguistik ilmu sharaf."),
            meta("Al-Qawa'idul Asasiyah fi 'Ilmish Sharf", "القواعد الأساسية في علم الصرف", "Syaikh Ahmad al-Hasyimi", "Sharaf", MazhabOption.UMUM, 1, "Ringkasan rapi wazan, bina', dan i'lal."),

            // BALAGHAH (4 tambahan)
            meta("Al-Idhah fi 'Ulumil Balaghah", "الإيضاح في علوم البلاغة", "Imam al-Khatib al-Qazwini", "Balaghah", MazhabOption.SYAFIYYAH, 1, "Syarah utama Talkhish al-Miftah tentang ma'ani-bayan-badi'."),
            meta("Mukhtasharul Ma'ani", "مختصر المعاني", "Imam Sa'duddin at-Taftazani", "Balaghah", MazhabOption.SYAFIYYAH, 1, "Kitab balaghah tingkat lanjut di pesantren tinggi."),
            meta("Asrarul Balaghah", "أسرار البلاغة", "Imam Abdul Qahir al-Jurjani", "Balaghah", MazhabOption.SYAFIYYAH, 1, "Karya klasik keindahan majaz, tasybih, dan isti'arah."),
            meta("Uslub al-Qur'an wal Balaghah", "البلاغة العربية", "Syaikh Abdurrahman Hasan Habannakah", "Balaghah", MazhabOption.UMUM, 2, "Analisis aplikatif balaghah ayat Al-Qur'an."),

            // MANTIQ (3 tambahan)
            meta("Sullamul 'Ulum", "سلم العلوم في المنطق", "Imam Muhibbullah al-Bihari", "Mantiq", MazhabOption.HANAFIYAH, 1, "Rujukan mantiq klasik tingkat tinggi."),
            meta("Adh-Dhawabithul 'Ilmiyah fi 'Ilmil Mantiq", "ضوابط المعرفة", "Syaikh Abdurrahman Hasan Habannakah", "Mantiq", MazhabOption.UMUM, 1, "Pendekatan modern dan mudah dipahami ilmu logika Islam."),
            meta("Al-Mantiq (Al-Mudhaffar)", "المنطق", "Ulama Mantiq Klasik", "Mantiq", MazhabOption.UMUM, 1, "Uraian sistematis qiyas, hadd, dan burhan."),

            // TARIKH / SIROH (4 tambahan)
            meta("Maulid al-Barzanji (Nazham & Natsr)", "مولد البرزنجي", "Sayyid Ja'far bin Hasan al-Barzanji", "Tarikh / Siroh", MazhabOption.SYAFIYYAH, 1, "Sastra sirah dan pujian kelahiran Nabi SAW paling masyhur."),
            meta("Maulid ad-Diba'i", "مولد الديبعي", "Imam Abdurrahman ad-Diba'i", "Tarikh / Siroh", MazhabOption.SYAFIYYAH, 1, "Sirah Maulid Nabi SAW karya ulama hadis Zabid Yaman."),
            meta("Simthud Durar", "سمط الدرر في أخبار مولد خير البشر", "Habib Ali bin Muhammad al-Habsyi", "Tarikh / Siroh", MazhabOption.SYAFIYYAH, 1, "Maulid al-Habsyi berisi sejarah, akhlak, dan sholawat."),
            meta("Tarikhul Khulafa'", "تاريخ الخلفاء", "Imam Jalaluddin as-Suyuthi", "Tarikh / Siroh", MazhabOption.SYAFIYYAH, 1, "Sejarah ringkas para khalifah Islam sejak Abu Bakar Ash-Shiddiq.")
        )
    }

    private fun meta(
        titleLatin: String,
        titleArabic: String,
        authorName: String,
        fanIlmu: String,
        mazhab: MazhabOption,
        totalVolumes: Int,
        notes: String
    ): KitabEntry = KitabEntry(
        titleLatin = titleLatin,
        titleArabic = titleArabic,
        authorName = authorName,
        fanIlmu = fanIlmu,
        mazhab = mazhab.code,
        publisher = "Katalog Klasik Pesantren",
        edition = "Metadata Resmi",
        totalVolumes = totalVolumes,
        sourceUrl = "",
        sourceStatus = KitabSourceStatus.METADATA_ONLY.code,
        chunkCount = 0,
        notes = notes
    )
}
