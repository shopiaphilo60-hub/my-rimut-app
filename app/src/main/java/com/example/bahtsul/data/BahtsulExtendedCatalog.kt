package com.example.bahtsul.data

/**
 * Additional verified Archive.org PDF links (40 new URLs) plus authoritative
 * metadata-only classical pesantren titles across all 12 fan ilmu so the
 * Bahtsul Masail Pustaka Kitab exceeds 200 curated titles with honest statuses.
 *
 * Honesty rules:
 * - [pdf]: ONLY verified https://archive.org/details/... URLs from search.
 * - [meta]: Classic mu'tabarah titles with sourceUrl = "" and METADATA_ONLY status.
 */
object BahtsulExtendedCatalog {

    val extraVerifiedPdfEntries: List<KitabEntry> by lazy {
        listOf(
            // USHUL FIQH (verified Archive.org)
            pdf("Syarah Al-Waraqat (Ash-Shathry)", "شرح الورقات في أصول الفقه", "Imam al-Haramayn al-Juwaini (syarh ash-Shathry)", "Ushul Fiqh", MazhabOption.SYAFIYYAH, "Arsip Turats", "Syarah Arab", 1, "https://archive.org/details/ar_Papers_explain_the_principles_of_jurisprudence", "Penjelasan matan Al-Waraqat fi Ushulil Fiqh."),
            pdf("Syarah Al-Waraqat (Edisi Klasik)", "شرح الورقات", "Imam al-Haramayn al-Juwaini", "Ushul Fiqh", MazhabOption.SYAFIYYAH, "Arsip Klasik", "Pindai Klasik", 1, "https://archive.org/details/sharhalwaraqat00unse", "Manuskrip dan pindai klasik Syarah Al-Waraqat."),
            pdf("Al-Waraqat (Anotasi & Terjemah)", "الورقات (ترجمة وشرح)", "Imam al-Haramayn al-Juwaini", "Ushul Fiqh", MazhabOption.SYAFIYYAH, "Australian Islamic Library", "AIL Annotated", 1, "https://archive.org/details/UsulAlFiqh", "Panduan klasik Al-Waraqat dengan anotasi ushul fiqh."),
            pdf("Jam'ul Jawami' (Imam as-Subki)", "جمع الجوامع في أصول الفقه", "Imam Tajuddin as-Subki", "Ushul Fiqh", MazhabOption.SYAFIYYAH, "Arsip Turats", "Arab Standar", 1, "https://archive.org/details/JamulJawami", "Matan induk ushul fiqh lanjutan di pesantren."),
            pdf("Jam'ul Jawami' (PDF Berindeks)", "جمع الجوامع - مفهرس", "Imam Tajuddin as-Subki", "Ushul Fiqh", MazhabOption.SYAFIYYAH, "Arsip Turats", "Berindeks PDF", 1, "https://archive.org/details/jam_elJawami_pdf", "Versi PDF terindeks kitab Jam'ul Jawami'."),
            pdf("Jam'ul Jawami' (Edisi 2026)", "جمع الجوامع", "Imam Tajuddin as-Subki", "Ushul Fiqh", MazhabOption.SYAFIYYAH, "Arsip Turats", "Edisi 2026", 1, "https://archive.org/details/20260220_20260220_1139", "Salinan PDF alternatif Jam'ul Jawami'."),
            pdf("Raudhatul Jami' Syarah Jam'ul Jawami'", "روضة الجامع في شرح جمع الجوامع", "KH. Imaduddin Utsman al-Bantani", "Ushul Fiqh", MazhabOption.SYAFIYYAH, "Ulama Nusantara", "Syarah Nusantara", 1, "https://archive.org/details/kitab-raudlatul-jami-syarah-jamul-jawami-kh.-imaduddin-utsman-al-bantanie", "Syarah Jam'ul Jawami' karya ulama Nusantara."),
            pdf("Al-Mustashfa min 'Ilmil Ushul", "المستصفى من علم الأصول", "Hujjatul Islam Imam al-Ghazali", "Ushul Fiqh", MazhabOption.SYAFIYYAH, "Arsip Turats", "Tahqiq al-Asyqar", 2, "https://archive.org/details/20200808_20200808_0214", "Karya agung ushul fiqh Imam al-Ghazali."),
            pdf("Al-Mustashfa (Cet. Ar-Risalah)", "المستصفى (طبعة الرسالة)", "Hujjatul Islam Imam al-Ghazali", "Ushul Fiqh", MazhabOption.SYAFIYYAH, "Mu'assasah ar-Risalah", "Cet. Ar-Risalah", 2, "https://archive.org/details/2_20220928_20220928_1212", "Tahqiq Muhammad Sulaiman al-Asyqar."),
            pdf("Al-Mustashfa (Pindai 4 Jilid)", "المستصفى - 4 أجزاء", "Hujjatul Islam Imam al-Ghazali", "Ushul Fiqh", MazhabOption.SYAFIYYAH, "Arsip Turats", "Scan 4 Jilid", 4, "https://archive.org/details/1_20200201_20200201_1051", "Edisi pindai lengkap empat bagian."),

            // FIQH PESANTREN TAMBAHAN
            pdf("Safinatun Najah (Cet. Petuk)", "سفينة النجاة", "Syaikh Salim bin Sumair al-Hadhrami", "Fiqh", MazhabOption.SYAFIYYAH, "Pesantren Petuk", "Makna Petuk", 1, "https://archive.org/details/3-safinatunnajah-1", "Kitab fiqh dasar wajib santri dengan makna pesantren."),
            pdf("Terjemah Safinatun Najah", "ترجمة سفينة النجاة", "Syaikh Salim bin Sumair al-Hadhrami", "Fiqh", MazhabOption.SYAFIYYAH, "Terjemah Indonesia", "Terjemah ID", 1, "https://archive.org/details/kitab-terjemah-safinatun-naja-1", "Terjemahan bahasa Indonesia Safinatun Najah."),
            pdf("Fathul Izar (Arab)", "فتح الإزار", "KH. Abdullah Fauzi", "Fiqh", MazhabOption.SYAFIYYAH, "Pesantren Nusantara", "Arab Standar", 1, "https://archive.org/details/FathulIzar", "Kitab fiqh dan adab rumah tangga pesantren."),
            pdf("Terjemah Fathul Izar", "ترجمة فتح الإزار", "KH. Abdullah Fauzi", "Fiqh", MazhabOption.SYAFIYYAH, "Terjemah Indonesia", "Terjemah ID", 1, "https://archive.org/details/terjemah-fathul-izar-mktbhazzaen", "Terjemah bahasa Indonesia Fathul Izar."),

            // ULUMUL QUR'AN
            pdf("Al-Itqan fi 'Ulumil Qur'an", "الإتقان في علوم القرآن", "Imam Jalaluddin as-Suyuthi", "Ulumul Qur'an", MazhabOption.UMUM, "Arsip Turats", "Arab Lengkap", 2, "https://archive.org/details/Alitqanfiulumalquran", "Ensiklopedia klasik ilmu-ilmu Al-Qur'an."),
            pdf("Al-Itqan fi 'Ulumil Qur'an (Alt)", "الإتقان في علوم القرآن", "Imam Jalaluddin as-Suyuthi", "Ulumul Qur'an", MazhabOption.UMUM, "Al-Maqraa", "Edisi Alternatif", 2, "https://archive.org/details/AlItqaneFiUlumAlQuran", "Salinan alternatif Al-Itqan fi Ulumil Qur'an."),

            // ULUMUL HADIS
            pdf("Tadrib ar-Rawi fi Syarh Taqrib an-Nawawi", "تدريب الراوي في شرح تقريب النواوي", "Imam Jalaluddin as-Suyuthi", "Ulumul Hadis", MazhabOption.SYAFIYYAH, "Arsip Turats", "Arab Standar", 2, "https://archive.org/details/tdrebrawi5", "Rujukan utama ilmu musthalah hadis lanjutan."),

            // SHARAF
            pdf("Matan Al-Bina wal Asas", "متن البناء والأساس", "Imam al-Qudsi / Ulama Sharaf", "Sharaf", MazhabOption.UMUM, "Arsip Turats", "Matan Arab", 1, "https://archive.org/details/hgwfhdh", "Matan sharaf dasar pembagian bab tashrif."),
            pdf("Al-Inba' Syarah Matan Al-Bina", "الإنباء بشرح متن البناء", "Ulama Sharaf", "Sharaf", MazhabOption.UMUM, "Arsip Turats", "Syarah Arab", 1, "https://archive.org/details/20200404_20200404_0403", "Syarah penjelasan praktis Matan Al-Bina."),
            pdf("Syarah Matan Bina' al-Af'al", "شرح متن بناء الأفعال", "Ulama Sharaf", "Sharaf", MazhabOption.UMUM, "Maktabah az-Zain", "Edisi 2024", 1, "https://archive.org/details/20240818_20240818_1104_mktbhazzaen", "Penjelasan bab-bab fi'il dalam ilmu sharaf."),
            pdf("Matan Nazham Maqsud fi Fannis Sharf", "نظم المقصود في فن الصرف", "Syaikh Ahmad bin Abdurrahim", "Sharaf", MazhabOption.UMUM, "Arsip Turats", "Matan Arab", 1, "https://archive.org/details/Matn_nazm-al-maqsudFiFannAl-sarf", "Nazham sharaf klasik pesantren."),
            pdf("Nazham Maqsud (Al-Buhairi)", "نظم المقصود", "Syaikh Ahmad bin Abdurrahim", "Sharaf", MazhabOption.UMUM, "Al-Buhairi", "Edisi Al-Buhairi", 1, "https://archive.org/details/20201011_20201011_0328", "Salinan alternatif Nazham Maqsud."),
            pdf("Ithaf al-Wufud Syarah Nazham Maqsud", "إتحاف الوفود بشرح نظم المقصود", "Ulama Sharaf", "Sharaf", MazhabOption.UMUM, "Arsip Kajian", "Syarah Arab", 1, "https://archive.org/details/zaad3380_gmail", "Syarah lengkap bait Nazham Maqsud."),
            pdf("Matan Lamiyatul Af'al", "لامية الأفعال مع الزيادات", "Imam Jamaluddin Ibn Malik", "Sharaf", MazhabOption.UMUM, "Arsip Turats", "Matan PDF", 1, "https://archive.org/details/lamiatalafal-pdf", "Nazham sharaf tingkat menengah-tinggi karya Ibnu Malik."),
            pdf("Ath-Thurrah Syarah Lamiyatul Af'al", "طرة لامية الأفعال", "Syaikh al-Hasan bin Zain", "Sharaf", MazhabOption.UMUM, "Arsip Turats", "Syarah Thurrah", 1, "https://archive.org/details/20231127_20231127_1412", "Hasyiyah masyhur atas Lamiyatul Af'al."),
            pdf("Lamiyatul Af'al (Tahqiq al-Qasim)", "لامية الأفعال (تحقيق القاسم)", "Imam Jamaluddin Ibn Malik", "Sharaf", MazhabOption.UMUM, "Tahqiq al-Qasim", "Edisi 2023", 1, "https://archive.org/details/20230805_20230805_1247_mktbhazzaen", "Teks rapi tahqiq Dr. Abdul Muhsin al-Qasim."),

            // BALAGHAH
            pdf("Matan Al-Jauhar al-Maknun", "الجوهر المكنون في صدف الثلاثة الفنون", "Imam Abdurrahman al-Akhdhari", "Balaghah", MazhabOption.UMUM, "Arsip Turats", "Matan Arab", 1, "https://archive.org/details/20200203_20200203_1249", "Nazham balaghah (ma'ani, bayan, badi') pegangan pesantren."),
            pdf("Syarah Al-Jauhar al-Maknun (Manuskrip)", "شرح الجوهر المكنون (مخطوط)", "Imam Abdurrahman al-Akhdhari", "Balaghah", MazhabOption.UMUM, "Arsip Manuskrip", "Manuskrip", 1, "https://archive.org/details/ar102arab181", "Digitalisasi manuskrip klasik balaghah."),
            pdf("Jadid ats-Tsalatsah al-Funun (Syarah Jauhar al-Maknun)", "جديد الثلاثة الفنون في شرح الجوهر المكنون", "Syaikh Ali Allal Nurim", "Balaghah", MazhabOption.UMUM, "Arsip Kajian", "Syarah Modern", 1, "https://archive.org/details/j-t-f", "Penjelasan sistematis tiga cabang ilmu balaghah."),

            // MANTIQ
            pdf("Hasyiyah 'ala as-Sullam al-Murauniq", "حاشية على السلم المنورق في المنطق", "Imam Abdurrahman al-Akhdhari", "Mantiq", MazhabOption.UMUM, "McGill University Library", "Arsip McGill", 1, "https://archive.org/details/McGillLibrary-rbsc_isl_hashiyah_BC66A7A4331861-16630", "Syarah dan hasyiyah kitab logika Islam klasik Sullamul Munauraq."),
            pdf("Matan Isaghuji fi al-Mantiq", "متن إيساغوجي في المنطق", "Imam Atsiruddin al-Abhari", "Mantiq", MazhabOption.UMUM, "Arsip Turats", "Matan Arab", 1, "https://archive.org/details/matnisaghujifialmantiq", "Kitab dasar ilmu mantiq dan tata pikir logis pesantren."),

            // TARIKH / SIROH
            pdf("As-Sirah an-Nabawiyah (Ibnu Hisyam)", "السيرة النبوية لابن هشام", "Imam Ibn Hisyam", "Tarikh / Siroh", MazhabOption.UMUM, "Arsip Turats", "Multi-Jilid", 4, "https://archive.org/details/20240104_20240104_0520", "Sumber primer sirah Nabi Muhammad SAW."),
            pdf("Sirah Ibnu Hisyam (Dar Ibn Hazm)", "السيرة النبوية (دار ابن حزم)", "Imam Ibn Hisyam", "Tarikh / Siroh", MazhabOption.UMUM, "Dar Ibn Hazm", "Dar Ibn Hazm", 2, "https://archive.org/details/20200211_20200211_1551", "Edisi cetak Dar Ibn Hazm."),
            pdf("Sirah Ibnu Hisyam (Yedali)", "السيرة النبوية لابن هشام", "Imam Ibn Hisyam", "Tarikh / Siroh", MazhabOption.UMUM, "Arsip Yedali", "Edisi Yedali", 2, "https://archive.org/details/Sirat_Ibn_Hisham", "Salinan PDF alternatif Sirah Ibnu Hisyam."),
            pdf("Ar-Rahiq al-Makhtum", "الرحيق المختوم", "Syaikh Shafiyyurrahman al-Mubarakfuri", "Tarikh / Siroh", MazhabOption.UMUM, "Arsip Sirah", "Arab Standar", 1, "https://archive.org/details/sealed_nectar", "Sirah Nabawiyah pemenang penghargaan Rabithah Alam Islami."),
            pdf("Ar-Rahiq al-Makhtum (Awqaf Qatar)", "الرحيق المختوم (أوقاف قطر)", "Syaikh Shafiyyurrahman al-Mubarakfuri", "Tarikh / Siroh", MazhabOption.UMUM, "Awqaf Qatar", "Cet. Qatar", 1, "https://archive.org/details/20200223_20200223_1246", "Edisi Kementerian Wakaf Qatar."),
            pdf("Ar-Rahiq al-Makhtum (Dar as-Salam)", "الرحيق المختوم (دار السلام)", "Syaikh Shafiyyurrahman al-Mubarakfuri", "Tarikh / Siroh", MazhabOption.UMUM, "Dar as-Salam", "Cet. Dar as-Salam", 1, "https://archive.org/details/061Pdf042.", "Edisi cetakan Dar as-Salam."),
            pdf("Nurul Yaqin fi Sirah Sayyidil Mursalin", "نور اليقين في سيرة سيد المرسلين", "Syaikh Muhammad al-Khudhari Bek", "Tarikh / Siroh", MazhabOption.UMUM, "Maktabaty", "Arab Standar", 1, "https://archive.org/details/maktabaty2211_yahoo", "Kitab sirah utama kurikulum madrasah dan pesantren."),
            pdf("Nurul Yaqin (Al-Maktabah al-Ashriyah)", "نور اليقين", "Syaikh Muhammad al-Khudhari Bek", "Tarikh / Siroh", MazhabOption.UMUM, "Al-Maktabah al-Ashriyah", "Edisi Ashriyah", 1, "https://archive.org/details/azm101010_gmail_20180328_1509", "Cetakan Al-Maktabah al-Ashriyah."),
            pdf("Khulashah Nurul Yaqin", "خلاصة نور اليقين", "Syaikh Umar Abdul Jabbar", "Tarikh / Siroh", MazhabOption.UMUM, "Arsip Pesantren", "Jilid 1-3", 3, "https://archive.org/details/Kholast-noor.alyageen", "Ringkasan Nurul Yaqin pegangan ibtidaiyah & tsanawiyah.")
        )
    }

    /**
     * Authoritative classic mu'tabarah titles without verified direct Archive.org URLs yet.
     * Honestly marked METADATA_ONLY (sourceUrl = "") until PDF/text chunks are verified.
     */
    val classicMetadataEntries: List<KitabEntry> by lazy {
        listOf(
            // FIQH (16)
            meta("Tuhfatul Muhtaj bi Syarh al-Minhaj", "تحفة المحتاج بشرح المنهاج", "Imam Ibn Hajar al-Haitami", "Fiqh", MazhabOption.SYAFIYYAH, 10, "Rujukan utama fatwa mazhab Syafi'i muta'akhirin."),
            meta("Nihayatul Muhtaj ila Syarh al-Minhaj", "نهاية المحتاج إلى شرح المنهاج", "Imam Syamsuddin ar-Ramli", "Fiqh", MazhabOption.SYAFIYYAH, 8, "Syarah Minhajut Thalibin poros fatwa Syafi'iyah Mesir."),
            meta("Mughnil Muhtaj ila Ma'rifati Ma'ani Alfazh al-Minhaj", "مغني المحتاج", "Imam al-Khatib asy-Syirbini", "Fiqh", MazhabOption.SYAFIYYAH, 6, "Syarah Minhajut Thalibin dengan bahasa jernih."),
            meta("Hasyiyah al-Bajuri 'ala Ibn Qasim", "حاشية الباجوري على ابن قاسم", "Syaikh Ibrahim al-Bajuri", "Fiqh", MazhabOption.SYAFIYYAH, 2, "Hasyiyah populer atas Fathul Qarib di pesantren."),
            meta("Hasyiyah al-Bujairimi 'ala al-Khatib", "حاشية البجيرمي على الخطيب", "Syaikh Sulaiman al-Bujairimi", "Fiqh", MazhabOption.SYAFIYYAH, 4, "Hasyiyah mendalam atas Al-Iqna'."),
            meta("Asnal Mathalib fi Syarh Raudh ath-Thalib", "أسنى المطالب", "Syaikhul Islam Zakariya al-Anshari", "Fiqh", MazhabOption.SYAFIYYAH, 4, "Syarah ensiklopedis mazhab Syafi'i."),
            meta("Fathul Wahhab bi Syarh Manhaj ath-Thullab", "فتح الوهاب بشرح منهج الطلاب", "Syaikhul Islam Zakariya al-Anshari", "Fiqh", MazhabOption.SYAFIYYAH, 2, "Kitab fiqh kurikulum ulya pesantren."),
            meta("Bughyatul Mustarsyidin", "بغية المسترشدين", "Sayyid Abdurrahman Ba'alawi", "Fiqh", MazhabOption.SYAFIYYAH, 1, "Himpunan fatwa muta'akhirin rujukan Bahtsul Masail."),
            meta("Al-Mabsuth", "المبسوط للسرخسي", "Imam Syamsul A'immah as-Sarakhsi", "Fiqh", MazhabOption.HANAFIYAH, 30, "Ensiklopedia terbesar fiqh mazhab Hanafi."),
            meta("Fathul Qadir", "فتح القدير لابن الهمام", "Imam Ibn al-Humam", "Fiqh", MazhabOption.HANAFIYAH, 10, "Syarah dalil utama atas Al-Hidayah."),
            meta("Al-Fatawa al-Hindiyah", "الفتاوى الهندية", "Lajnah Ulama Hanafiyah", "Fiqh", MazhabOption.HANAFIYAH, 6, "Kompendium fatwa resmi mazhab Hanafi."),
            meta("Al-Mudawwanah al-Kubra", "المدونة الكبرى", "Imam Sahnun (dari Imam Malik)", "Fiqh", MazhabOption.MALIKIYAH, 4, "Kitab induk fiqh mazhab Maliki setelah Al-Muwaththa'."),
            meta("Mukhtashar Khalil", "مختصر خليل", "Imam Khalil bin Ishaq", "Fiqh", MazhabOption.MALIKIYAH, 1, "Matan poros fatwa mazhab Maliki."),
            meta("Asy-Syarh al-Kabir (Ad-Dardir)", "الشرح الكبير للدردير", "Imam Ahmad ad-Dardir", "Fiqh", MazhabOption.MALIKIYAH, 4, "Syarah otoritatif Mukhtashar Khalil."),
            meta("Al-Inshaf fi Ma'rifatir Rajih minal Khilaf", "الإنصاف للمرداوي", "Imam Ala'uddin al-Mardawi", "Fiqh", MazhabOption.HANABILAH, 12, "Penentu qaul rajih dalam mazhab Hanbali."),
            meta("Kasyful Qina' 'an Matnil Iqna'", "كشاف القناع", "Imam Manshur al-Buhuti", "Fiqh", MazhabOption.HANABILAH, 6, "Rujukan utama fatwa mazhab Hanbali muta'akhirin."),
            meta("Al-Fiqh al-Islami wa Adillatuhu", "الفقه الإسلامي وأدلته", "Prof. Dr. Wahbah az-Zuhaili", "Fiqh", MazhabOption.LINTAS_MAZHAB, 10, "Ensiklopedia perbandingan empat mazhab kontemporer."),
            meta("Ar-Rahmah al-Ummah fi Ikhtilaf al-A'immah", "رحمة الأمة في اختلاف الأئمة", "Imam Muhammad ad-Dimasyqi", "Fiqh", MazhabOption.LINTAS_MAZHAB, 1, "Ringkasan perbandingan pendapat empat mazhab."),

            // USHUL FIQH (7)
            meta("Ar-Risalah (Imam asy-Syafi'i)", "الرسالة للإمام الشافعي", "Imam Muhammad bin Idris asy-Syafi'i", "Ushul Fiqh", MazhabOption.SYAFIYYAH, 1, "Kitab pertama perintis kodifikasi ilmu ushul fiqh."),
            meta("Lubb al-Ushul", "لب الأصول", "Syaikhul Islam Zakariya al-Anshari", "Ushul Fiqh", MazhabOption.SYAFIYYAH, 1, "Ringkasan Jam'ul Jawami'."),
            meta("Ghayaatul Wushul Syarh Lubb al-Ushul", "غاية الوصول شرح لب الأصول", "Syaikhul Islam Zakariya al-Anshari", "Ushul Fiqh", MazhabOption.SYAFIYYAH, 1, "Syarah resmi atas Lubb al-Ushul."),
            meta("Latha'if al-Isyarat Syarh al-Waraqat", "لطائف الإشارات", "Syaikh Abdul Hamid Hakim", "Ushul Fiqh", MazhabOption.SYAFIYYAH, 1, "Syarah populer pesantren karya ulama Minangkabau."),
            meta("Al-Muwafaqat fi Ushulisy Syari'ah", "الموافقات للشاطبي", "Imam Abu Ishaq asy-Syathibi", "Ushul Fiqh", MazhabOption.MALIKIYAH, 4, "Kitab induk maqashid asy-syari'ah."),
            meta("Ushul as-Sarakhsi", "أصول السرخسي", "Imam Syamsul A'immah as-Sarakhsi", "Ushul Fiqh", MazhabOption.HANAFIYAH, 2, "Rujukan utama ushul fiqh metode fuqaha Hanafiyah."),
            meta("Raudhatun Nazhir wa Junnatul Munazhir", "روضة الناظر", "Imam Ibn Qudamah", "Ushul Fiqh", MazhabOption.HANABILAH, 2, "Kitab pokok ushul fiqh mazhab Hanbali."),

            // QAWAID FIQHIYYAH (6)
            meta("Al-Mawahib as-Saniyyah (Syarah Fara'id Bahiyyah)", "المواهب السنية", "Syaikh Abdullah al-Fadani", "Qawaid Fiqhiyyah", MazhabOption.SYAFIYYAH, 1, "Syarah nazham kaidah fiqh populer di pesantren."),
            meta("Al-Fara'id al-Bahiyyah", "الفرائد البهية في القواعد الفقهية", "Sayyid Abu Bakr al-Ahdal", "Qawaid Fiqhiyyah", MazhabOption.SYAFIYYAH, 1, "Nazham ringkas kaidah fiqh dari Al-Asybah wan Nazhair."),
            meta("Qawaidul Ahkam fi Mashalihil Anam", "قواعد الأحكام في مصالح الأنام", "Imam Izzuddin bin Abdissalam", "Qawaid Fiqhiyyah", MazhabOption.SYAFIYYAH, 2, "Kaidah maslahat dan mafsadat dalam syariat."),
            meta("Al-Furuq (Al-Qarafi)", "الفروق للقرافي", "Imam Syihabuddin al-Qarafi", "Qawaid Fiqhiyyah", MazhabOption.MALIKIYAH, 4, "Pembedaan kaidah dan hukum serupa dalam fiqh."),
            meta("Al-Qawaid (Ibnu Rajab)", "القواعد لابن رجب", "Imam Ibn Rajab al-Hanbali", "Qawaid Fiqhiyyah", MazhabOption.HANABILAH, 1, "Kaidah fiqh mazhab Hanbali."),
            meta("Syarah Qawaidul Fiqhiyyah (Az-Zarqa)", "شرح القواعد الفقهية للزرقا", "Syaikh Ahmad az-Zarqa", "Qawaid Fiqhiyyah", MazhabOption.HANAFIYAH, 1, "Syarah sistematis 99 kaidah Majallatul Ahkam."),

            // TAFSIR & ULUMUL QUR'AN (9)
            meta("Jami' al-Bayan (Tafsir ath-Thabari)", "جامع البيان في تأويل آي القرآن", "Imam Ibn Jarir ath-Thabari", "Tafsir", MazhabOption.UMUM, 24, "Induk tafsir bil ma'tsur klasik."),
            meta("Al-Jami' li Ahkamil Qur'an (Tafsir al-Qurthubi)", "الجامع لأحكام القرآن", "Imam al-Qurthubi", "Tafsir", MazhabOption.MALIKIYAH, 20, "Tafsir ayat hukum lintas empat mazhab."),
            meta("Mafatih al-Ghaib (Tafsir ar-Razi)", "مفاتيح الغيب (التفسير الكبير)", "Imam Fakhruddin ar-Razi", "Tafsir", MazhabOption.SYAFIYYAH, 32, "Tafsir kebahasaan, kalam, dan fiqh."),
            meta("Ruh al-Ma'ani (Al-Alusi)", "روح المعاني", "Imam Syihabuddin al-Alusi", "Tafsir", MazhabOption.HANAFIYAH, 15, "Tafsir mendalam bernuansa sastra dan isyari."),
            meta("Hasyiyah ash-Shawi 'ala Tafsir al-Jalalain", "حاشية الصاوي على الجلالين", "Syaikh Ahmad ash-Shawi", "Tafsir", MazhabOption.MALIKIYAH, 4, "Hasyiyah populer atas Tafsir Jalalain."),
            meta("Marah Labid (Tafsir al-Munir)", "مراح لبيد لكشف معنى القرآن المجيد", "Syaikh Muhammad Nawawi al-Bantani", "Tafsir", MazhabOption.SYAFIYYAH, 2, "Tafsir lengkap 30 juz karya ulama Nusantara."),
            meta("Al-Burhan fi 'Ulumil Qur'an", "البرهان في علوم القرآن", "Imam Badruddin az-Zarkasyi", "Ulumul Qur'an", MazhabOption.SYAFIYYAH, 4, "Rujukan induk ulumul Qur'an sebelum Al-Itqan."),
            meta("At-Tibyan fi Adabi Hamalatil Qur'an", "التبيان في آداب حملة القرآن", "Imam an-Nawawi", "Ulumul Qur'an", MazhabOption.SYAFIYYAH, 1, "Adab membaca, menghafal, dan mengajarkan Al-Qur'an."),
            meta("Manahilul 'Irfan fi 'Ulumil Qur'an", "مناهل العرفان", "Syaikh Muhammad Abdul Azhim az-Zarqani", "Ulumul Qur'an", MazhabOption.UMUM, 2, "Rujukan modern ulumul Qur'an pesantren."),

            // HADIS & ULUMUL HADIS (10)
            meta("Shahih Muslim", "صحيح مسلم", "Imam Muslim bin al-Hajjaj", "Hadis", MazhabOption.UMUM, 5, "Kitab hadis shahih kedua setelah Shahih al-Bukhari."),
            meta("Al-Minhaj Syarh Shahih Muslim", "المنهاج شرح صحيح مسلم", "Imam an-Nawawi", "Hadis", MazhabOption.SYAFIYYAH, 18, "Syarah utama Shahih Muslim karya Imam an-Nawawi."),
            meta("Sunan Abi Dawud", "سنن أبي داود", "Imam Abu Dawud as-Sijistani", "Hadis", MazhabOption.UMUM, 4, "Kutubus Sittah fokus hadis-hadis ahkam."),
            meta("Jami' at-Tirmidzi", "جامع الترمذي", "Imam at-Tirmidzi", "Hadis", MazhabOption.UMUM, 5, "Kutubus Sittah lengkap komentar fiqh sahabat & imam."),
            meta("Sunan an-Nasa'i", "سنن النسائي", "Imam an-Nasa'i", "Hadis", MazhabOption.UMUM, 8, "Kutubus Sittah dengan seleksi sanad ketat."),
            meta("Sunan Ibn Majah", "سنن ابن ماجه", "Imam Ibn Majah", "Hadis", MazhabOption.UMUM, 2, "Pelengkap Kutubus Sittah."),
            meta("Mukhtarul Ahadits an-Nabawiyah", "مختار الأحاديث النبوية", "Sayyid Ahmad al-Hasyimi", "Hadis", MazhabOption.UMUM, 1, "Himpunan hadis pilihan kurikulum madrasah."),
            meta("Al-Manzhumah al-Baiquniyah", "المنظومة البيقونية", "Imam Umar al-Baiquni", "Ulumul Hadis", MazhabOption.UMUM, 1, "34 bait dasar ilmu musthalah hadis."),
            meta("Nuzhatun Nazhar (Syarah Nukhbatul Fikar)", "نزهة النظر شرح نخبة الفكر", "Al-Hafizh Ibn Hajar al-Asqalani", "Ulumul Hadis", MazhabOption.SYAFIYYAH, 1, "Klasifikasi sistematis istilah ilmu hadis."),
            meta("Alfiyah al-Iraqi fi 'Ilmil Hadis", "ألفية العراقي", "Al-Hafizh Zainuddin al-Iraqi", "Ulumul Hadis", MazhabOption.SYAFIYYAH, 1, "1.000 bait ilmu musthalah hadis."),

            // AKIDAH / TAUHID (7)
            meta("Ummul Barahin (As-Sanusi)", "أم البراهين للسنوسي", "Imam Muhammad bin Yusuf as-Sanusi", "Akidah / Tauhid", MazhabOption.MALIKIYAH, 1, "Kitab pokok sifat 20 akidah Asy'ariyah."),
            meta("Kifayatul Awam", "كفاية العوام", "Syaikh Muhammad al-Fadhali", "Akidah / Tauhid", MazhabOption.SYAFIYYAH, 1, "Uraian dalil aqli dan naqli sifat wajib, mustahil, jaiz."),
            meta("Jauharut Tauhid", "جوهرة التوحيد", "Syaikh Ibrahim al-Laqqani", "Akidah / Tauhid", MazhabOption.MALIKIYAH, 1, "Nazham induk akidah Ahlussunnah wal Jama'ah."),
            meta("Tuhfatul Murid Syarh Jauharut Tauhid", "تحفة المريد شرح جوهرة التوحيد", "Syaikh Ibrahim al-Bajuri", "Akidah / Tauhid", MazhabOption.SYAFIYYAH, 1, "Syarah masyhur Jauharut Tauhid di pesantren."),
            meta("Fathul Majid Syarh ad-Durr al-Farid", "فتح المجيد شرح الدر الفريد", "Syaikh Muhammad Nawawi al-Bantani", "Akidah / Tauhid", MazhabOption.SYAFIYYAH, 1, "Kajian tauhid tingkat lanjutan ulama Nusantara."),
            meta("Al-Iqtishad fil I'tiqad", "الاقتصاد في الاعتقاد", "Hujjatul Islam Imam al-Ghazali", "Akidah / Tauhid", MazhabOption.SYAFIYYAH, 1, "Pembelaan ilmiah akidah Asy'ariyah."),
            meta("Hushunul Hamidiyah", "الحصون الحميدية", "Sayyid Husain Afandi al-Jisr", "Akidah / Tauhid", MazhabOption.HANAFIYAH, 1, "Argumentasi akidah Islam menghadapi pemikiran modern."),

            // TASAWUF & AKHLAK (9)
            meta("Al-Hikam (Ibnu Atha'illah)", "الحكم العطائية", "Imam Ibn Atha'illah as-Sakandari", "Tasawuf", MazhabOption.MALIKIYAH, 1, "Aforisme puncak tasawuf Sunni."),
            meta("Syarah Al-Hikam (Ibn Abbad)", "غيث المواهب العلية شرح الحكم", "Imam Ibn Abbad ar-Rundi", "Tasawuf", MazhabOption.MALIKIYAH, 2, "Syarah klasik Al-Hikam."),
            meta("Ar-Risalah al-Qusyairiyah", "الرسالة القشيرية", "Imam Abdul Karim al-Qusyairi", "Tasawuf", MazhabOption.SYAFIYYAH, 1, "Rujukan utama istilah dan maqamat tasawuf Sunni."),
            meta("Minhajul 'Abidin", "منهاج العابدين", "Hujjatul Islam Imam al-Ghazali", "Tasawuf", MazhabOption.SYAFIYYAH, 1, "Tujuh tanjakan spiritual ahli ibadah."),
            meta("Ayyuhal Walad", "أيها الولد", "Hujjatul Islam Imam al-Ghazali", "Akhlak", MazhabOption.SYAFIYYAH, 1, "Wasiat lembut tentang ilmu yang bermanfaat."),
            meta("Akhlaq lil Banin", "الأخلاق للبنين", "Syaikh Umar bin Ahmad Baraja", "Akhlak", MazhabOption.SYAFIYYAH, 3, "Kurikulum adab dasar santri putra."),
            meta("Akhlaq lil Banat", "الأخلاق للبنات", "Syaikh Umar bin Ahmad Baraja", "Akhlak", MazhabOption.SYAFIYYAH, 3, "Kurikulum adab dasar santri putri."),
            meta("Adabul 'Alim wal Muta'allim", "آداب العالم والمتعلم", "Hadratussyaikh KH. M. Hasyim Asy'ari", "Akhlak", MazhabOption.SYAFIYYAH, 1, "Pedoman etika guru dan santri pesantren Nusantara."),
            meta("Washaya al-Aba' lil Abna'", "وصايا الآباء للأبناء", "Syaikh Muhammad Syakir", "Akhlak", MazhabOption.UMUM, 1, "Nasihat adab menuntut ilmu dan pergaulan."),

            // NAHWU (8)
            meta("Nazham al-Imrithi", "الدرة البهية نظم الآجرومية", "Syaikh Syarafuddin Yahya al-Imrithi", "Nahwu", MazhabOption.SYAFIYYAH, 1, "Nazham 254 bait pengembangan Matan Jurumiyah."),
            meta("Mutammimah al-Ajurumiyah", "متممة الآجرومية", "Syaikh Syamsuddin ar-Ru'aini al-Haththab", "Nahwu", MazhabOption.MALIKIYAH, 1, "Pelengkap kaidah nahwu sebelum Alfiyah."),
            meta("Al-Kawakib ad-Durriyah", "الكواكب الدرية شرح متممة الآجرومية", "Syaikh Muhammad bin Ahmad al-Ahdal", "Nahwu", MazhabOption.SYAFIYYAH, 2, "Syarah luas atas Mutammimah al-Ajurumiyah."),
            meta("Mukhtashar Jiddan", "مختصر جدا على الآجرومية", "Sayyid Ahmad Zaini Dahlan", "Nahwu", MazhabOption.SYAFIYYAH, 1, "Syarah ringkas Jurumiyah yang paling banyak dipelajari."),
            meta("Kafrawi 'ala al-Ajurumiyah", "شرح الكفراوي على الآجرومية", "Syaikh Hasan al-Kafrawi", "Nahwu", MazhabOption.SYAFIYYAH, 1, "Syarah latihan i'rab atas Jurumiyah."),
            meta("Awdhah al-Masalik ila Alfiyah Ibn Malik", "أوضح المسالك إلى ألفية ابن مالك", "Imam Ibn Hisyam al-Anshari", "Nahwu", MazhabOption.HANABILAH, 4, "Syarah Alfiyah bernuansa analitis tinggi."),
            meta("Qathrun Nada wa Ballush Shada", "قطر الندى وبل الصدى", "Imam Ibn Hisyam al-Anshari", "Nahwu", MazhabOption.HANABILAH, 1, "Syarah nahwu menengah yang sangat sistematis."),
            meta("Mughnil Labib 'an Kutubil A'arib", "مغني اللبيب", "Imam Ibn Hisyam al-Anshari", "Nahwu", MazhabOption.HANABILAH, 2, "Rujukan puncak analisis huruf dan kalimat Arab."),

            // SHARAF (6)
            meta("Al-Amtsilah at-Tashrifiyah", "الأمثلة التصريفية", "KH. Muhammad Ma'shum bin Ali", "Sharaf", MazhabOption.SYAFIYYAH, 1, "Kitab tabel tashrif isthilahi & lughawi karya ulama Jombang."),
            meta("Al-Qawa'id ash-Sharfiyah (Kailani)", "شرح الكيلاني (التصريف العزي)", "Syaikh Abul Hasan al-Kailani", "Sharaf", MazhabOption.UMUM, 1, "Syarah Tashrif al-Izzi pegangan madrasah."),
            meta("Tashrif al-Izzi (Matan al-Izzi)", "تصريف العزي", "Imam Izzuddin az-Zanjani", "Sharaf", MazhabOption.SYAFIYYAH, 1, "Matan pokok sharaf tingkat menengah."),
            meta("Al-I'lal (Qawaidul I'lal)", "قواعد الإعلال في الصرف", "KH. Mundzir Nadzir", "Sharaf", MazhabOption.SYAFIYYAH, 1, "Kaidah perubahan huruf illat dalam kata Arab."),
            meta("Syadza al-'Arf fi Fannish Sharf", "شذا العرف في فن الصرف", "Syaikh Ahmad al-Hamlawi", "Sharaf", MazhabOption.UMUM, 1, "Buku sharaf sistematis klasik-modern."),
            meta("As-Syafiyah (Ibnu Hajib)", "الشافية في علم التصريف", "Imam Ibn al-Hajib", "Sharaf", MazhabOption.MALIKIYAH, 1, "Rujukan tinggi ilmu tashrif dan fonologi Arab."),

            // BALAGHAH (6)
            meta("'Uqud al-Juman fi 'Ilmil Ma'ani wal Bayan", "عقود الجمان", "Imam Jalaluddin as-Suyuthi", "Balaghah", MazhabOption.SYAFIYYAH, 1, "1.000 bait ilmu balaghah karya Imam as-Suyuthi."),
            meta("Al-Balaghah al-Wadhihah", "البلاغة الواضحة", "Ali al-Jarim & Musthafa Amin", "Balaghah", MazhabOption.UMUM, 1, "Buku balaghah praktis dengan contoh sastra dan Al-Qur'an."),
            meta("Jawahir al-Balaghah", "جواهر البلاغة", "Sayyid Ahmad al-Hasyimi", "Balaghah", MazhabOption.UMUM, 1, "Rujukan lengkap ma'ani, bayan, dan badi'."),
            meta("Hilyatul Lubb al-Mashun", "حلية اللب المصون", "Syaikh Ahmad ad-Damanhuri", "Balaghah", MazhabOption.SYAFIYYAH, 1, "Syarah otoritatif Al-Jauhar al-Maknun."),
            meta("Talkhish al-Miftah", "تلخيص المفتاح", "Imam al-Khatib al-Qazwini", "Balaghah", MazhabOption.SYAFIYYAH, 1, "Ringkasan bagian balaghah dari Miftahul 'Ulum."),
            meta("Dala'il al-I'jaz", "دلائل الإعجاز", "Imam Abdul Qahir al-Jurjani", "Balaghah", MazhabOption.SYAFIYYAH, 1, "Kitab induk teori nazhm dan kemukjizatan bahasa Al-Qur'an."),

            // MANTIQ (5)
            meta("As-Sullam al-Murauniq (Matan)", "السلم المنورق في المنطق", "Imam Abdurrahman al-Akhdhari", "Mantiq", MazhabOption.UMUM, 1, "Nazham 144 bait dasar logika pesantren."),
            meta("Idhahul Mubham Syarh as-Sullam", "إيضاح المبهم من معاني السلم", "Syaikh Ahmad ad-Damanhuri", "Mantiq", MazhabOption.SYAFIYYAH, 1, "Syarah ringkas dan jernih atas Sullamul Munauraq."),
            meta("Mughni ath-Thullab Syarh Isaghuji", "مغني الطلاب شرح إيساغوجي", "Syaikh Mahmud bin Hasan al-Maghnisi", "Mantiq", MazhabOption.HANAFIYAH, 1, "Syarah populer Isaghuji di pesantren."),
            meta("Tahdzib al-Mantiq wal Kalam", "تهذيب المنطق", "Imam Sa'duddin at-Taftazani", "Mantiq", MazhabOption.SYAFIYYAH, 1, "Rujukan lanjutan ilmu mantiq klasik."),
            meta("Al-Qisthas al-Mustaqim", "القسطاس المستقيم", "Hujjatul Islam Imam al-Ghazali", "Mantiq", MazhabOption.SYAFIYYAH, 1, "Neraca berpikir lurus berbasis logika Al-Qur'an."),

            // TARIKH / SIROH (6)
            meta("Tarikh ath-Thabari (Tarikh al-Umam wal Muluk)", "تاريخ الرسل والملوك", "Imam Ibn Jarir ath-Thabari", "Tarikh / Siroh", MazhabOption.UMUM, 11, "Ensiklopedia sejarah Islam klasik paling berpengaruh."),
            meta("Al-Bidayah wan Nihayah", "البداية والنهاية", "Imam Ibn Katsir", "Tarikh / Siroh", MazhabOption.SYAFIYYAH, 21, "Sejarah umum penciptaan, nabi, hingga peradaban Islam."),
            meta("Al-Kamil fit Tarikh", "الكامل في التاريخ", "Imam Ibn al-Atsir", "Tarikh / Siroh", MazhabOption.UMUM, 10, "Rujukan sejarah Islam kronologis klasik."),
            meta("Asy-Syama'il al-Muhammadiyah", "الشمائل المحمدية", "Imam at-Tirmidzi", "Tarikh / Siroh", MazhabOption.UMUM, 1, "Potret fisik, akhlak, dan keseharian Rasulullah SAW."),
            meta("Fiqh as-Sirah (Al-Buthi)", "فقه السيرة النبوية", "Syaikh Dr. Muhammad Sa'id Ramadhan al-Buthi", "Tarikh / Siroh", MazhabOption.SYAFIYYAH, 1, "Pembelajaran hikmah hukum dan dakwah dari sirah Nabi."),
            meta("Siyar A'lam an-Nubala'", "سير أعلام النبلاء", "Imam Syamsuddin adz-Dzahabi", "Tarikh / Siroh", MazhabOption.SYAFIYYAH, 25, "Biografi tokoh-tokoh ulama dan pembesar Islam.")
        )
    }

    private fun pdf(
        titleLatin: String,
        titleArabic: String,
        authorName: String,
        fanIlmu: String,
        mazhab: MazhabOption,
        publisher: String,
        edition: String,
        totalVolumes: Int,
        sourceUrl: String,
        notes: String
    ): KitabEntry = KitabEntry(
        titleLatin = titleLatin,
        titleArabic = titleArabic,
        authorName = authorName,
        fanIlmu = fanIlmu,
        mazhab = mazhab.code,
        publisher = publisher,
        edition = edition,
        totalVolumes = totalVolumes,
        sourceUrl = sourceUrl,
        sourceStatus = KitabSourceStatus.SOURCE_LINKED.code,
        chunkCount = 0,
        notes = notes
    )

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
