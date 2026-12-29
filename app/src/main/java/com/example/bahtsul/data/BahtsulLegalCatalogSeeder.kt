package com.example.bahtsul.data

import com.example.data.cloud.CloudUserProfile

/**
 * Curated catalog of verified, legal, open-access Islamic classic (kitab kuning)
 * PDF pages hosted on Internet Archive (archive.org).
 *
 * Honesty guarantee:
 * - No PDFs are bundled inside the APK.
 * - Every entry uses [KitabSourceStatus.SOURCE_LINKED] because only the external
 *   HTTPS PDF source page is linked; it is NEVER falsely marked VERIFIED_INDEXED
 *   until actual text chunks are imported and verified by staff.
 * - Deterministic checksums prevent duplicates across repeated syncs and devices.
 */
object BahtsulLegalCatalogSeeder {

    data class SeedResult(
        val totalCatalog: Int,
        val addedCount: Int,
        val skippedCount: Int,
        val failedCount: Int,
        val summary: String
    )

    fun deterministicChecksum(entry: KitabEntry): String =
        sha256Short(
            "${entry.titleLatin.trim().lowercase()}|" +
                "${entry.authorName.trim().lowercase()}|" +
                entry.edition.trim().lowercase()
        )

    fun deterministicDocId(entry: KitabEntry): String =
        "kitab_leg_${deterministicChecksum(entry).take(18)}"

    /**
     * Verified open-access Archive.org PDF catalog across 4 madhabs and core pesantren sciences.
     */
    val verifiedEntries: List<KitabEntry> by lazy {
        listOf(
            // ============================================================
            // FIQH SYAFI'IYAH
            // ============================================================
            item(
                titleLatin = "Fathul Qarib al-Mujib",
                titleArabic = "فتح القريب المجيب في شرح ألفاظ التقريب",
                authorName = "Imam Ibn Qasim al-Ghazzi",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Dar al-Minhaj",
                edition = "Dar al-Minhaj",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/20191110",
                notes = "Syarah Matan Abi Syuja' (Al-Ghayah wat Taqrib) untuk kajian fiqh dasar."
            ),
            item(
                titleLatin = "Fathul Qarib al-Mujib (Edisi Umum)",
                titleArabic = "فتح القريب المجيب",
                authorName = "Imam Ibn Qasim al-Ghazzi",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Internet Archive",
                edition = "Edisi Umum 2021",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/20210827_20210827_1611",
                notes = "Salinan PDF legal teks Arab Fathul Qarib."
            ),
            item(
                titleLatin = "Fathul Qarib al-Mujib (Makna Pesantren)",
                titleArabic = "فتح القريب المجيب (بمعنى فسانترين)",
                authorName = "Imam Ibn Qasim al-Ghazzi",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Pesantren / Pegon",
                edition = "Makna Pesantren",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/20190720_20190720_1829",
                notes = "Edisi makna gandul pesantren Nusantara."
            ),
            item(
                titleLatin = "Fathul Qarib al-Mujib (Al-Halabi)",
                titleArabic = "فتح القريب المجيب",
                authorName = "Imam Ibn Qasim al-Ghazzi",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Musthafa al-Babi al-Halabi",
                edition = "Cet. Al-Halabi",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/Pdf4022.",
                notes = "Edisi klasik percetakan Al-Halabi Kairo."
            ),
            item(
                titleLatin = "Fathul Qarib al-Mujib (Manuskrip Columbia)",
                titleArabic = "فتح القريب المجيب (مخطوط)",
                authorName = "Imam Ibn Qasim al-Ghazzi",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Columbia University Libraries",
                edition = "Manuskrip Digital",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/ldpd_14642786_000",
                notes = "Digitalisasi manuskrip klasik domain publik."
            ),
            item(
                titleLatin = "Fathul Mu'in bi Syarh Qurratil 'Ain",
                titleArabic = "فتح المعين بشرح قرة العين بمهمات الدين",
                authorName = "Syaikh Zainuddin al-Malibari",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Arsip Klasik Arab",
                edition = "Arab Standar",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/FathulMuiin",
                notes = "Rujukan utama fiqh muta'akhirin Syafi'iyah di pesantren."
            ),
            item(
                titleLatin = "Fathul Mu'in (Dar al-Faiha)",
                titleArabic = "فتح المعين",
                authorName = "Syaikh Zainuddin al-Malibari",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Dar al-Faiha",
                edition = "Dar al-Faiha",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/20240224_20240224_1200",
                notes = "Edisi tahqiq Dar al-Faiha."
            ),
            item(
                titleLatin = "Fathul Mu'in (Edisi Shamela)",
                titleArabic = "فتح المعين",
                authorName = "Syaikh Zainuddin al-Malibari",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Maktabah Syamilah",
                edition = "Edisi Shamela",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/20210208_20210208_0246",
                notes = "PDF teks rapi siap rujuk kajian."
            ),
            item(
                titleLatin = "Fathul Mu'in (Makna Pesantren)",
                titleArabic = "فتح المعين (بمعنى فسانترين)",
                authorName = "Syaikh Zainuddin al-Malibari",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Pesantren / Pegon",
                edition = "Makna Pesantren",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/20190720_20190720_1617",
                notes = "Edisi makna pegon pesantren untuk pengajian bandongan."
            ),
            item(
                titleLatin = "Fathul Mu'in (Terjemah Jilid 1)",
                titleArabic = "ترجمة فتح المعين",
                authorName = "Syaikh Zainuddin al-Malibari",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Terjemah Indonesia",
                edition = "Terjemah Jilid 1",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/muin-terjemah1",
                notes = "Terjemah bahasa Indonesia Fathul Mu'in jilid pertama."
            ),
            item(
                titleLatin = "Kifayatul Akhyar (Dar al-Minhaj)",
                titleArabic = "كفاية الأخيار في حل غاية الاختصار",
                authorName = "Imam Taqiyuddin al-Hishni",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Dar al-Minhaj",
                edition = "Dar al-Minhaj",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/Fadlansepangaro_gmail_20190109",
                notes = "Syarah Matan Abi Syuja' beserta dalil hadis dan khilaf Syafi'iyah."
            ),
            item(
                titleLatin = "Kifayatul Akhyar (Dar al-Khair)",
                titleArabic = "كفاية الأخيار",
                authorName = "Imam Taqiyuddin al-Hishni",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Dar al-Khair",
                edition = "Dar al-Khair",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/20200206_20200206_1535",
                notes = "Edisi cetak Dar al-Khair."
            ),
            item(
                titleLatin = "Kifayatul Akhyar (Dar al-Basha'ir)",
                titleArabic = "كفاية الأخيار",
                authorName = "Imam Taqiyuddin al-Hishni",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Dar al-Basha'ir al-Islamiyyah",
                edition = "Dar al-Basha'ir",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/20200206_20200206_1541",
                notes = "Edisi cetak Dar al-Basha'ir al-Islamiyyah."
            ),
            item(
                titleLatin = "Kifayatul Akhyar (Terjemah Indonesia)",
                titleArabic = "ترجمة كفاية الأخيار",
                authorName = "Imam Taqiyuddin al-Hishni",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Terjemah Indonesia",
                edition = "Terjemah ID",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/terjemahan-kifayatul-akhyar-islami-ques.-net",
                notes = "Terjemahan bahasa Indonesia Kifayatul Akhyar."
            ),
            item(
                titleLatin = "Minhajut Thalibin wa 'Umdatul Muftin",
                titleArabic = "منهاج الطالبين وعمدة المفتين",
                authorName = "Imam an-Nawawi",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Arsip Turats",
                edition = "Arab Standar",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/MinhajalTalibinWaUmdahAlMuftin",
                notes = "Matan poros fatwa mazhab Syafi'i karya Imam an-Nawawi."
            ),
            item(
                titleLatin = "Minhajut Thalibin (Edisi Alternatif)",
                titleArabic = "منهاج الطالبين",
                authorName = "Imam an-Nawawi",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Arsip Turats",
                edition = "Arab Alt",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/MinhajTholibin",
                notes = "Salinan PDF alternatif teks Arab Minhajut Thalibin."
            ),
            item(
                titleLatin = "Minhajut Thalibin (Terjemah Inggris 1914)",
                titleArabic = "منهاج الطالبين (إنجليزي)",
                authorName = "Imam an-Nawawi",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "W. Thacker & Co. (Domain Publik)",
                edition = "Cet. 1914",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/minhaj_al-talibin_english",
                notes = "Edisi domain publik terjemahan bahasa Inggris klasik (1914)."
            ),
            item(
                titleLatin = "Al-Majmu' Syarh al-Muhadzdzab",
                titleArabic = "المجموع شرح المهذب",
                authorName = "Imam an-Nawawi",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Arsip Turats",
                edition = "Edisi Lengkap",
                totalVolumes = 20,
                sourceUrl = "https://archive.org/details/AlMajmuSyarahAlMuhadzdzab",
                notes = "Ensiklopedia perbandingan fiqh utama dalam mazhab Syafi'i."
            ),
            item(
                titleLatin = "Al-Majmu' Syarh al-Muhadzdzab (Edisi Alt)",
                titleArabic = "المجموع شرح المهذب",
                authorName = "Imam an-Nawawi",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Arsip Turats",
                edition = "Edisi Alternatif",
                totalVolumes = 20,
                sourceUrl = "https://archive.org/details/MajmueSharhMuhathab",
                notes = "Koleksi alternatif Al-Majmu' Syarh al-Muhadzdzab."
            ),
            item(
                titleLatin = "Kitab Al-Umm (Arab)",
                titleArabic = "الأم للإمام الشافعي",
                authorName = "Imam Muhammad bin Idris asy-Syafi'i",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Arsip Turats",
                edition = "Arab Lengkap",
                totalVolumes = 8,
                sourceUrl = "https://archive.org/details/KitabalUmm",
                notes = "Kitab induk mazhab Syafi'i karya langsung Imam asy-Syafi'i."
            ),
            item(
                titleLatin = "Kitab Al-Umm (Jilid 2)",
                titleArabic = "الأم - الجزء الثاني",
                authorName = "Imam Muhammad bin Idris asy-Syafi'i",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Arsip Turats",
                edition = "Jilid 2",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/KitabAlUmmJilid2",
                notes = "Kitab Al-Umm jilid kedua."
            ),
            item(
                titleLatin = "Ringkasan Kitab Al-Umm (Terjemah Jilid 1)",
                titleArabic = "مختصر الأم",
                authorName = "Imam Muhammad bin Idris asy-Syafi'i",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Terjemah Indonesia",
                edition = "Ringkasan Jilid 1",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/terjemah-Al-umm-rks-1",
                notes = "Terjemah ringkasan Kitab Al-Umm jilid 1."
            ),
            item(
                titleLatin = "Ringkasan Kitab Al-Umm (Jilid 3)",
                titleArabic = "مختصر الأم - الجزء الثالث",
                authorName = "Imam Muhammad bin Idris asy-Syafi'i",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Terjemah Indonesia",
                edition = "Ringkasan Jilid 3",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/kitab-al-umm-ringkasan-jilid-3-dari-3_202109",
                notes = "Terjemah ringkasan Kitab Al-Umm jilid 3 dari 3."
            ),
            item(
                titleLatin = "Marqah Su'ud at-Tashdiq (Syarah Sullam at-Taufiq)",
                titleArabic = "مرقاة صعود التصديق في شرح سلم التوفيق",
                authorName = "Syaikh Muhammad Nawawi al-Bantani",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Arsip Pesantren",
                edition = "Arab Standar",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/20200813_20200813_1359",
                notes = "Syarah Sullam at-Taufiq karya ulama besar Nusantara Syaikh Nawawi Banten."
            ),
            item(
                titleLatin = "Hukum Fatwa dan Taqlid dalam I'anatut Thalibin",
                titleArabic = "إعانة الطالبين (باب الفتوى والتقليد)",
                authorName = "Sayyid Abu Bakr Syatha ad-Dimyathi",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Arsip Kajian",
                edition = "Petikan 2023",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/00-hukum-fatwa-dan-taqlid-di-kitab-ianatut-tholibin-ok_202311",
                notes = "Rujukan adab fatwa dan taqlid dari hasyiyah I'anatut Thalibin."
            ),
            item(
                titleLatin = "Al-Asybah wan Nazhair (As-Suyuthi)",
                titleArabic = "الأشباه والنظائر في قواعد وفروع فقه الشافعية",
                authorName = "Imam Jalaluddin as-Suyuthi",
                fanIlmu = "Qawaid Fiqhiyyah",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Digital Library of India",
                edition = "DLI Klasik",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/in.ernet.dli.2015.431894",
                notes = "Kitab induk kaidah fiqh (Qawaid Fiqhiyyah) mazhab Syafi'i."
            ),

            // ============================================================
            // FIQH HANAFIYAH
            // ============================================================
            item(
                titleLatin = "Al-Hidayah (Arab)",
                titleArabic = "الهداية في شرح بداية المبتدي",
                authorName = "Imam Burhanuddin al-Marghinani",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.HANAFIYAH,
                publisher = "Arsip Turats",
                edition = "Arab Standar",
                totalVolumes = 4,
                sourceUrl = "https://archive.org/details/al-hidaya",
                notes = "Rujukan otoritatif fiqh mazhab Hanafi."
            ),
            item(
                titleLatin = "Al-Hidayah (Manuskrip UPenn)",
                titleArabic = "الهداية (مخطوط)",
                authorName = "Imam Burhanuddin al-Marghinani",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.HANAFIYAH,
                publisher = "University of Pennsylvania / Katz Center",
                edition = "Manuskrip MS143",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/kcajs_rar_ms143",
                notes = "Manuskrip klasik Al-Hidayah koleksi Universitas Pennsylvania."
            ),
            item(
                titleLatin = "The Hedaya (Al-Hidayah Terjemah Inggris)",
                titleArabic = "الهداية (ترجمة إنجليزية)",
                authorName = "Imam Burhanuddin al-Marghinani (terj. Charles Hamilton)",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.HANAFIYAH,
                publisher = "Domain Publik",
                edition = "Terjemah Hamilton",
                totalVolumes = 4,
                sourceUrl = "https://archive.org/details/hedaysorguide00hamigoog",
                notes = "Terjemahan klasik domain publik bahasa Inggris Al-Hidayah."
            ),
            item(
                titleLatin = "Al-Hidayah (Urdu Rahmania Vol. 1)",
                titleArabic = "الهداية (أردو - رحمانية)",
                authorName = "Imam Burhanuddin al-Marghinani",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.HANAFIYAH,
                publisher = "Maktabah Rahmania",
                edition = "Urdu Vol. 1",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/al-hidayah-vol-1-rahmania",
                notes = "Syarah/terjemah Urdu jilid 1 Al-Hidayah."
            ),
            item(
                titleLatin = "Al-Hidayah (Urdu Lengkap)",
                titleArabic = "الهداية (أردو)",
                authorName = "Imam Burhanuddin al-Marghinani",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.HANAFIYAH,
                publisher = "Arsip Klasik",
                edition = "Urdu Lengkap",
                totalVolumes = 4,
                sourceUrl = "https://archive.org/details/al-hidayah-urdu",
                notes = "Edisi terjemah bahasa Urdu Al-Hidayah."
            ),
            item(
                titleLatin = "Radd al-Muhtar 'ala ad-Durr al-Mukhtar",
                titleArabic = "رد المحتار على الدر المختار (حاشية ابن عابدين)",
                authorName = "Imam Ibn Abidin",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.HANAFIYAH,
                publisher = "Arsip Turats",
                edition = "Arab Standar",
                totalVolumes = 6,
                sourceUrl = "https://archive.org/details/raddulmukhtar",
                notes = "Hasyiyah rujukan utama fatwa mazhab Hanafi muta'akhirin."
            ),
            item(
                titleLatin = "Radd al-Muhtar (Vol. 1 DLI)",
                titleArabic = "رد المحتار - الجزء الأول",
                authorName = "Imam Ibn Abidin",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.HANAFIYAH,
                publisher = "Digital Library of India",
                edition = "DLI Vol. 1",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/in.ernet.dli.2015.323845",
                notes = "Salinan digital domain publik jilid pertama Radd al-Muhtar."
            ),
            item(
                titleLatin = "Badai' ash-Shanai' fi Tartib asy-Syarai'",
                titleArabic = "بدائع الصنائع في ترتيب الشرائع",
                authorName = "Imam Ala'uddin al-Kasani",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.HANAFIYAH,
                publisher = "Dar al-Hadith Cairo",
                edition = "Dar al-Hadith",
                totalVolumes = 7,
                sourceUrl = "https://archive.org/details/Badai_al_Sanai_of_Imam_Abu_Bakr_Ala_al_Din_al_Kasanai_al_Hanafi_Dar_al_Hadith_Cairo",
                notes = "Ensiklopedia fiqh Hanafi tersusun sangat sistematis."
            ),
            item(
                titleLatin = "Badai' ash-Shanai' (Edisi Klasik)",
                titleArabic = "بدائع الصنائع",
                authorName = "Imam Ala'uddin al-Kasani",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.HANAFIYAH,
                publisher = "Arsip Turats",
                edition = "Edisi 2015",
                totalVolumes = 7,
                sourceUrl = "https://archive.org/details/hanafi_01_20150718",
                notes = "Salinan digital klasik Badai' ash-Shanai'."
            ),
            item(
                titleLatin = "Al-Asybah wan Nazhair (Ibnu Nujaim)",
                titleArabic = "الأشباه والنظائر لابن نجيم",
                authorName = "Imam Zainuddin Ibn Nujaim al-Hanafi",
                fanIlmu = "Qawaid Fiqhiyyah",
                mazhab = MazhabOption.HANAFIYAH,
                publisher = "Digital Library of India",
                edition = "DLI Klasik",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/dli.ernet.432534",
                notes = "Kaidah fiqh utama dalam mazhab Hanafi."
            ),
            item(
                titleLatin = "Al-Asybah wan Nazhair (Makna Pesantren)",
                titleArabic = "الأشباه والنظائر (بمعنى فسانترين)",
                authorName = "Imam Jalaluddin as-Suyuthi / Ibn Nujaim",
                fanIlmu = "Qawaid Fiqhiyyah",
                mazhab = MazhabOption.LINTAS_MAZHAB,
                publisher = "Pesantren / Pegon",
                edition = "Makna Pesantren",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/asybah-wan-nadhoir-makna-pesantren",
                notes = "Edisi makna pegon pesantren untuk kajian kaidah fiqh."
            ),

            // ============================================================
            // FIQH MALIKIYAH & PERBANDINGAN MAZHAB
            // ============================================================
            item(
                titleLatin = "Al-Muwaththa' Imam Malik (Arab)",
                titleArabic = "موطأ الإمام مالك",
                authorName = "Imam Malik bin Anas",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.MALIKIYAH,
                publisher = "Arsip Turats",
                edition = "Arab Standar",
                totalVolumes = 2,
                sourceUrl = "https://archive.org/details/muwattaimammalikaltareeqalmumajjadarabic2",
                notes = "Kitab hadis dan fiqh tertua pendiri mazhab Maliki."
            ),
            item(
                titleLatin = "Al-Muwaththa' (Edisi Maroko)",
                titleArabic = "موطأ الإمام مالك (الطبعة المغربية)",
                authorName = "Imam Malik bin Anas",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.MALIKIYAH,
                publisher = "Edisi Maroko",
                edition = "Cet. Maroko",
                totalVolumes = 2,
                sourceUrl = "https://archive.org/details/muwatta_MoroccanEdition",
                notes = "Riwayat dan cetakan resmi Maroko."
            ),
            item(
                titleLatin = "Al-Muwaththa' Imam Malik (Terjemah ID)",
                titleArabic = "ترجمة موطأ الإمام مالك",
                authorName = "Imam Malik bin Anas",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.MALIKIYAH,
                publisher = "Terjemah Indonesia",
                edition = "Terjemah ID",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/terjemah-al-muwatha",
                notes = "Terjemah bahasa Indonesia Al-Muwaththa' Imam Malik."
            ),
            item(
                titleLatin = "Al-Muwaththa' Imam Malik (Inggris)",
                titleArabic = "موطأ الإمام مالك (إنجليزي)",
                authorName = "Imam Malik bin Anas",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.MALIKIYAH,
                publisher = "Arsip Terjemah",
                edition = "Edisi Inggris",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/almuwattaofimamm0000mali",
                notes = "Edisi terjemahan bahasa Inggris Al-Muwaththa'."
            ),
            item(
                titleLatin = "Bidayatul Mujtahid wa Nihayatul Muqtashid",
                titleArabic = "بداية المجتهد ونهاية المقتصد",
                authorName = "Imam Ibn Rusyd al-Hafid",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.LINTAS_MAZHAB,
                publisher = "Digital Library of India",
                edition = "DLI Arab",
                totalVolumes = 2,
                sourceUrl = "https://archive.org/details/dli.ernet.432399",
                notes = "Masterpiece perbandingan fiqh lintas mazhab (Ilmul Khilaf)."
            ),
            item(
                titleLatin = "Bidayatul Mujtahid (Inggris Vol. 1)",
                titleArabic = "بداية المجتهد (إنجليزي 1)",
                authorName = "Imam Ibn Rusyd al-Hafid",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.LINTAS_MAZHAB,
                publisher = "Terjemah Inggris",
                edition = "Inggris Vol. 1",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/learnislampdfenglishbookthedistinguishedjuristsprimervol.1bidayatalmujtahid",
                notes = "The Distinguished Jurist's Primer jilid 1."
            ),
            item(
                titleLatin = "Bidayatul Mujtahid (Inggris Vol. 2)",
                titleArabic = "بداية المجتهد (إنجليزي 2)",
                authorName = "Imam Ibn Rusyd al-Hafid",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.LINTAS_MAZHAB,
                publisher = "Terjemah Inggris",
                edition = "Inggris Vol. 2",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/BidayatAl-mujtahidTheDistinguishedJuristsPrimerVol2",
                notes = "The Distinguished Jurist's Primer jilid 2."
            ),

            // ============================================================
            // FIQH HANABILAH
            // ============================================================
            item(
                titleLatin = "Al-Mughni li Ibn Qudamah (Arab)",
                titleArabic = "المغني لابن قدامة المقدسي",
                authorName = "Imam Muwaffaquddin Ibn Qudamah",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.HANABILAH,
                publisher = "Arsip Turats",
                edition = "Arab Lengkap",
                totalVolumes = 15,
                sourceUrl = "https://archive.org/details/al-mughni",
                notes = "Rujukan utama fiqh Hanbali dan perbandingan empat mazhab."
            ),
            item(
                titleLatin = "Al-Mughni (Inggris Vol. 2 - Shalat)",
                titleArabic = "المغني - كتاب الصلاة (إنجليزي)",
                authorName = "Imam Muwaffaquddin Ibn Qudamah",
                fanIlmu = "Fiqh",
                mazhab = MazhabOption.HANABILAH,
                publisher = "Terjemah Inggris",
                edition = "Vol. 2 Prayer",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/AlMughniByIbnQudamahVolume2PrayerEnglishTranslation",
                notes = "Terjemahan bahasa Inggris bab shalat dalam Al-Mughni."
            ),

            // ============================================================
            // TAFSIR
            // ============================================================
            item(
                titleLatin = "Tafsir al-Jalalain (Arab)",
                titleArabic = "تفسير الجلالين",
                authorName = "Imam al-Mahalli & Imam as-Suyuthi",
                fanIlmu = "Tafsir",
                mazhab = MazhabOption.UMUM,
                publisher = "Arsip Turats",
                edition = "Arab Standar",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/Jalaalain",
                notes = "Tafsir klasik ringkas pegangan utama pesantren Ahlussunnah."
            ),
            item(
                titleLatin = "Tafsir al-Jalalain (Koleksi 2023)",
                titleArabic = "تفسير الجلالين",
                authorName = "Imam al-Mahalli & Imam as-Suyuthi",
                fanIlmu = "Tafsir",
                mazhab = MazhabOption.UMUM,
                publisher = "Arsip Turats",
                edition = "Koleksi 2023",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/tafsir-jalalain_202301",
                notes = "Salinan PDF alternatif teks Arab Tafsir Jalalain."
            ),
            item(
                titleLatin = "Terjemah Tafsir Jalalain 30 Juz (ID)",
                titleArabic = "ترجمة تفسير الجلالين",
                authorName = "Imam al-Mahalli & Imam as-Suyuthi",
                fanIlmu = "Tafsir",
                mazhab = MazhabOption.UMUM,
                publisher = "Terjemah Indonesia",
                edition = "30 Juz Lengkap",
                totalVolumes = 2,
                sourceUrl = "https://archive.org/details/terjemah-tafsir-jalalain-30-juz",
                notes = "Terjemahan bahasa Indonesia lengkap 30 juz Tafsir Jalalain."
            ),
            item(
                titleLatin = "Tafsir al-Qur'an al-'Azhim (Ibnu Katsir)",
                titleArabic = "تفسير القرآن العظيم لابن كثير",
                authorName = "Imam Isma'il bin Katsir",
                fanIlmu = "Tafsir",
                mazhab = MazhabOption.UMUM,
                publisher = "Arsip Turats",
                edition = "Edisi Shahih 04",
                totalVolumes = 4,
                sourceUrl = "https://archive.org/details/04_20210316",
                notes = "Tafsir bil ma'tsur rujukan umat Islam sedunia."
            ),

            // ============================================================
            // HADIS & SYARAH HADIS
            // ============================================================
            item(
                titleLatin = "Shahih al-Bukhari (Arab Lengkap)",
                titleArabic = "الجامع الصحيح للبخاري",
                authorName = "Imam Muhammad bin Isma'il al-Bukhari",
                fanIlmu = "Hadis",
                mazhab = MazhabOption.UMUM,
                publisher = "Arsip Turats",
                edition = "Arab Lengkap",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/sahih-al-bukhari-arabic-full",
                notes = "Kitab hadis paling otentik setelah Al-Qur'an al-Karim."
            ),
            item(
                titleLatin = "Fathul Bari Syarh Shahih al-Bukhari (Vol. 1)",
                titleArabic = "فتح الباري شرح صحيح البخاري",
                authorName = "Al-Hafizh Ibn Hajar al-Asqalani",
                fanIlmu = "Hadis",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Arsip Turats",
                edition = "Vol. 1",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/FathAlBariVol01",
                notes = "Syarah utama Shahih al-Bukhari karya Al-Hafizh Ibn Hajar."
            ),
            item(
                titleLatin = "Hadyus Sari (Muqaddimah Fathul Bari)",
                titleArabic = "هدي الساري مقدمة فتح الباري",
                authorName = "Al-Hafizh Ibn Hajar al-Asqalani",
                fanIlmu = "Ulumul Hadis",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Arsip Turats",
                edition = "Muqaddimah",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/Hady_Al-Sari",
                notes = "Pengantar metodologi hadis dan biografi Imam al-Bukhari."
            ),
            item(
                titleLatin = "Fathul Bari (Edisi Multi-Jilid 08)",
                titleArabic = "فتح الباري",
                authorName = "Al-Hafizh Ibn Hajar al-Asqalani",
                fanIlmu = "Hadis",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Arsip Turats",
                edition = "Seri 08",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/fbssb08",
                notes = "Jilid koleksi Fathul Bari."
            ),
            item(
                titleLatin = "Bulughul Maram (Al-Qasim)",
                titleArabic = "بلوغ المرام من أدلة الأحكام",
                authorName = "Al-Hafizh Ibn Hajar al-Asqalani",
                fanIlmu = "Hadis",
                mazhab = MazhabOption.LINTAS_MAZHAB,
                publisher = "Tahqiq Al-Qasim",
                edition = "Matan Al-Qasim",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/bulughul-maram-alqasim-matn",
                notes = "Himpunan hadis hukum pegangan kajian fiqh & Bahtsul Masail."
            ),
            item(
                titleLatin = "Bulughul Maram (Mahir al-Fahl)",
                titleArabic = "بلوغ المرام",
                authorName = "Al-Hafizh Ibn Hajar al-Asqalani",
                fanIlmu = "Hadis",
                mazhab = MazhabOption.LINTAS_MAZHAB,
                publisher = "Tahqiq Mahir al-Fahl",
                edition = "Mahir al-Fahl",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/bulughul-maram--mahir-alFahl",
                notes = "Edisi tahqiq Syaikh Mahir Yasin al-Fahl."
            ),
            item(
                titleLatin = "Bulughul Maram (Pindai Arab)",
                titleArabic = "بلوغ المرام",
                authorName = "Al-Hafizh Ibn Hajar al-Asqalani",
                fanIlmu = "Hadis",
                mazhab = MazhabOption.LINTAS_MAZHAB,
                publisher = "Arsip Klasik",
                edition = "Scan Arab 2019",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/145220_201910",
                notes = "Salinan pindai PDF Arab Bulughul Maram."
            ),
            item(
                titleLatin = "Riyadhus Shalihin (Arab)",
                titleArabic = "رياض الصالحين من كلام سيد المرسلين",
                authorName = "Imam an-Nawawi",
                fanIlmu = "Hadis",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Fiqh Academy",
                edition = "Arab Standar",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/riyad-us-saliheen_fiqhacademy",
                notes = "Kumpulan hadis adab, ibadah, dan akhlak karya Imam an-Nawawi."
            ),
            item(
                titleLatin = "Riyadhus Shalihin (Terjemah ID)",
                titleArabic = "ترجمة رياض الصالحين",
                authorName = "Imam an-Nawawi",
                fanIlmu = "Hadis",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Terjemah Indonesia",
                edition = "Terjemah ID",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/RiyadusShalihinTerjemah",
                notes = "Terjemah bahasa Indonesia Riyadhus Shalihin."
            ),
            item(
                titleLatin = "Riyadhus Shalihin (Terjemah Jilid 1 & 2)",
                titleArabic = "ترجمة رياض الصالحين (1-2)",
                authorName = "Imam an-Nawawi",
                fanIlmu = "Hadis",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Terjemah Indonesia",
                edition = "Jilid 1-2",
                totalVolumes = 2,
                sourceUrl = "https://archive.org/details/terjemah-riyadhussholihin",
                notes = "Terjemah lengkap dua jilid Riyadhus Shalihin."
            ),
            item(
                titleLatin = "Syarah Riyadhus Shalihin",
                titleArabic = "شرح رياض الصالحين",
                authorName = "Imam an-Nawawi (syarh al-Utsaimin)",
                fanIlmu = "Hadis",
                mazhab = MazhabOption.UMUM,
                publisher = "Arsip Kajian",
                edition = "Syarah Lengkap",
                totalVolumes = 6,
                sourceUrl = "https://archive.org/details/SYARAH_RIYADHUS_SHALIHIN_Syaikh_Muhammad_Al-utsaimin",
                notes = "Syarah penjelasan Riyadhus Shalihin."
            ),
            item(
                titleLatin = "Al-Arba'in an-Nawawiyah (Darul Minhaj)",
                titleArabic = "الأربعون النووية",
                authorName = "Imam an-Nawawi",
                fanIlmu = "Hadis",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Dar al-Minhaj",
                edition = "Dar al-Minhaj",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/arbaoon-nawawi-darul-minhaj",
                notes = "42 hadis pokok ajaran Islam cetakan Dar al-Minhaj."
            ),
            item(
                titleLatin = "Al-Arba'in an-Nawawiyah (Dengan Catatan)",
                titleArabic = "الأربعون النووية بحواشيها",
                authorName = "Imam an-Nawawi",
                fanIlmu = "Hadis",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Arsip Turats",
                edition = "Catatan Pinggir",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/arbein.nwawiah",
                notes = "Matan Arba'in Nawawi disertai hasyiyah ringkas."
            ),
            item(
                titleLatin = "Syarah Al-Arba'in an-Nawawiyah",
                titleArabic = "شرح الأربعين النووية",
                authorName = "Imam an-Nawawi (syarh al-Utsaimin)",
                fanIlmu = "Hadis",
                mazhab = MazhabOption.UMUM,
                publisher = "Arsip Kajian",
                edition = "Syarah Arab",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/sharh-arbaoon-nawawi-uthaymeen",
                notes = "Penjelasan lengkap matan hadis Arba'in Nawawi."
            ),
            item(
                titleLatin = "Hadis Arba'in an-Nawawi (Terjemah ID)",
                titleArabic = "الأربعون النووية (إندونيسي)",
                authorName = "Imam an-Nawawi",
                fanIlmu = "Hadis",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Terjemah Indonesia",
                edition = "Terjemah ID",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/AlArbaunAnNawawiyyah",
                notes = "Terjemah Indonesia Hadis Arba'in Nawawi."
            ),

            // ============================================================
            // AKIDAH / TAUHID
            // ============================================================
            item(
                titleLatin = "Aqidatul Awam (Arab)",
                titleArabic = "عقيدة العوام",
                authorName = "Sayyid Ahmad al-Marzuqi",
                fanIlmu = "Akidah / Tauhid",
                mazhab = MazhabOption.UMUM,
                publisher = "Arsip Pesantren",
                edition = "Arab Standar",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/Aqidatal3awam",
                notes = "Nazham akidah Ahlussunnah wal Jama'ah untuk santri pemula."
            ),
            item(
                titleLatin = "Aqidatul Awam (Terjemah ID)",
                titleArabic = "ترجمة عقيدة العوام",
                authorName = "Sayyid Ahmad al-Marzuqi",
                fanIlmu = "Akidah / Tauhid",
                mazhab = MazhabOption.UMUM,
                publisher = "Terjemah Indonesia",
                edition = "Terjemah ID",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/aqidatul-awam",
                notes = "Terjemah bahasa Indonesia nazham Aqidatul Awam."
            ),
            item(
                titleLatin = "Aqidatul Awam & Jala' al-Afham",
                titleArabic = "عقيدة العوام وجلاء الأفهام",
                authorName = "Sayyid Ahmad al-Marzuqi & Sayyid Muhammad al-Maliki",
                fanIlmu = "Akidah / Tauhid",
                mazhab = MazhabOption.UMUM,
                publisher = "Arsip Turats",
                edition = "Syarah Lengkap",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/MAwam",
                notes = "Matan Aqidatul Awam beserta syarah Jala' al-Afham."
            ),
            item(
                titleLatin = "Tijan ad-Darari (Arab)",
                titleArabic = "تيجان الدراري",
                authorName = "Syaikh Ibrahim al-Baijuri",
                fanIlmu = "Akidah / Tauhid",
                mazhab = MazhabOption.UMUM,
                publisher = "Arsip Pesantren",
                edition = "Arab Standar",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/tijan-darori",
                notes = "Kitab tauhid Asy'ariyah dasar yang diajarkan di madrasah diniyah."
            ),
            item(
                titleLatin = "Syarah Tijan ad-Darari (Nawawi al-Bantani)",
                titleArabic = "شرح تيجان الدراري",
                authorName = "Syaikh Muhammad Nawawi al-Bantani",
                fanIlmu = "Akidah / Tauhid",
                mazhab = MazhabOption.UMUM,
                publisher = "Arsip Pesantren",
                edition = "Syarah Nawawi",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/KitabSyarahTijanAdDaroriTauhid",
                notes = "Syarah Tijan ad-Darari oleh Syaikh Nawawi al-Bantani."
            ),
            item(
                titleLatin = "Kumpulan Kitab Aqidah & Fiqih Aswaja",
                titleArabic = "مجموعة كتب العقيدة والفقه",
                authorName = "Kompilasi Ulama Ahlussunnah wal Jama'ah",
                fanIlmu = "Akidah / Tauhid",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Arsip Aswaja",
                edition = "Kompilasi",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/KumpulanKitabAqidahFiqihAswaja",
                notes = "Bundel kajian akidah dan fiqh Aswaja."
            ),

            // ============================================================
            // TASAWUF & AKHLAK
            // ============================================================
            item(
                titleLatin = "Ihya' 'Ulumiddin (Dar al-Minhaj)",
                titleArabic = "إحياء علوم الدين",
                authorName = "Hujjatul Islam Imam al-Ghazali",
                fanIlmu = "Tasawuf",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Dar al-Minhaj",
                edition = "Dar al-Minhaj",
                totalVolumes = 10,
                sourceUrl = "https://archive.org/details/IhyaGhazali",
                notes = "Karya agung penyucian jiwa, ibadah, dan adab Islam."
            ),
            item(
                titleLatin = "Ihya' 'Ulumiddin (Cet. Kairo 1937)",
                titleArabic = "إحياء علوم الدين (طبعة 1937)",
                authorName = "Hujjatul Islam Imam al-Ghazali",
                fanIlmu = "Tasawuf",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Percetakan Kairo",
                edition = "Cet. 1937",
                totalVolumes = 4,
                sourceUrl = "https://archive.org/details/Ihya1937",
                notes = "Edisi klasik domain publik cetakan Kairo 1937."
            ),
            item(
                titleLatin = "Ihya' 'Ulumiddin (Terjemah Jilid 1 ID)",
                titleArabic = "ترجمة إحياء علوم الدين - ج 1",
                authorName = "Hujjatul Islam Imam al-Ghazali",
                fanIlmu = "Tasawuf",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Terjemah Indonesia",
                edition = "Terjemah Jilid 1",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/ihya-ulumuddin-terjemahan-jilid-1",
                notes = "Terjemah Indonesia kitab Ihya' 'Ulumiddin jilid pertama."
            ),
            item(
                titleLatin = "Ihya' 'Ulumiddin (Terjemah Jilid 3 ID)",
                titleArabic = "ترجمة إحياء علوم الدين - ج 3",
                authorName = "Hujjatul Islam Imam al-Ghazali",
                fanIlmu = "Tasawuf",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Terjemah Indonesia",
                edition = "Terjemah Jilid 3",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/ihya-ulumuddin-terjemahan-jilid-3",
                notes = "Terjemah Indonesia kitab Ihya' 'Ulumiddin jilid ketiga."
            ),
            item(
                titleLatin = "Bidayatul Hidayah (Arab)",
                titleArabic = "بداية الهداية",
                authorName = "Hujjatul Islam Imam al-Ghazali",
                fanIlmu = "Akhlak",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Arsip Turats",
                edition = "Edisi 2022",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/bidayatulhidayah_202211",
                notes = "Panduan adab harian santri dan penuntut ilmu."
            ),
            item(
                titleLatin = "Bidayatul Hidayah (Edisi Klasik)",
                titleArabic = "بداية الهداية",
                authorName = "Hujjatul Islam Imam al-Ghazali",
                fanIlmu = "Akhlak",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Arsip Klasik",
                edition = "Klasik",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/bidayatalhidayah00unse",
                notes = "Pindai klasik domain publik Bidayatul Hidayah."
            ),
            item(
                titleLatin = "Nashaihul Ibad (Makna Pesantren)",
                titleArabic = "نصائح العباد",
                authorName = "Syaikh Muhammad Nawawi al-Bantani",
                fanIlmu = "Akhlak",
                mazhab = MazhabOption.UMUM,
                publisher = "Pesantren / Pegon",
                edition = "Makna Pesantren",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/ratusheema2008_gmail_201902",
                notes = "Kumpulan nasihat bijak makna pegon pesantren."
            ),
            item(
                titleLatin = "Uqudul Lujain fi Bayani Huquqiz Zaujaini",
                titleArabic = "عقود اللجين في بيان حقوق الزوجين",
                authorName = "Syaikh Muhammad Nawawi al-Bantani",
                fanIlmu = "Akhlak",
                mazhab = MazhabOption.SYAFIYYAH,
                publisher = "Arsip Jawi / Pesantren",
                edition = "Edisi Jawi",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/kitab-uqudul-lujain-fi-bayani-huquqiz-zaujaini-jawi-sheikh-muhammad-nawawi-al-jawi",
                notes = "Kitab adab dan hak kewajiban rumah tangga Islami."
            ),
            item(
                titleLatin = "Ta'lim al-Muta'allim (Arab)",
                titleArabic = "تعليم المتعلم طريق التعلم",
                authorName = "Syaikh Burhanuddin az-Zarnuji",
                fanIlmu = "Akhlak",
                mazhab = MazhabOption.HANAFIYAH,
                publisher = "Arsip Turats",
                edition = "Arab Standar",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/Ta-limulMuta-allim-SyeikhBurhanuddinaz-Zarnujial-Hanafi",
                notes = "Kitab induk adab mencari ilmu di seluruh pesantren Nusantara."
            ),
            item(
                titleLatin = "Ta'lim al-Muta'allim (Terjemah ID)",
                titleArabic = "ترجمة تعليم المتعلم",
                authorName = "Syaikh Burhanuddin az-Zarnuji",
                fanIlmu = "Akhlak",
                mazhab = MazhabOption.HANAFIYAH,
                publisher = "Terjemah Indonesia",
                edition = "Terjemah ID",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/TalimMutaallimTerjemah.o",
                notes = "Terjemahan bahasa Indonesia Ta'lim al-Muta'allim."
            ),
            item(
                titleLatin = "Pelita Penuntut (Terjemah Ta'lim al-Muta'allim)",
                titleArabic = "تعليم المتعلم (ترجمة ملايوية)",
                authorName = "Syaikh Muhammad Syafi'i al-Fathani",
                fanIlmu = "Akhlak",
                mazhab = MazhabOption.HANAFIYAH,
                publisher = "Arsip Melayu/Jawi",
                edition = "Pelita Penuntut",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/PelitaPenuntutTerjemahTaLlimulMutaAllimThoriqAtTaAllumSyeikhMuhammadSyafieAlFathani",
                notes = "Terjemah klasik Melayu kitab Ta'lim al-Muta'allim."
            ),

            // ============================================================
            // NAHWU / SHARAF / ILMU ALAT
            // ============================================================
            item(
                titleLatin = "Matan Al-Ajurumiyah (Arab)",
                titleArabic = "متن الآجرومية",
                authorName = "Imam Ibn Ajurrum ash-Shinhaji",
                fanIlmu = "Nahwu",
                mazhab = MazhabOption.UMUM,
                publisher = "Arsip Turats",
                edition = "Arab Standar",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/ajouroumiyyah",
                notes = "Matan gramatika Arab dasar wajib pesantren."
            ),
            item(
                titleLatin = "Matan Jurumiyah (Kitab Kuning)",
                titleArabic = "متن الآجرومية",
                authorName = "Imam Ibn Ajurrum ash-Shinhaji",
                fanIlmu = "Nahwu",
                mazhab = MazhabOption.UMUM,
                publisher = "Arsip Kitab Kuning",
                edition = "Edisi Pesantren",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/matan-jurumiyah",
                notes = "Edisi matan Jurumiyah siap cetak/hafal santri."
            ),
            item(
                titleLatin = "Al-Ajurumiyah (Dar ash-Shami'i)",
                titleArabic = "الآجرومية (دار الصميعي)",
                authorName = "Imam Ibn Ajurrum ash-Shinhaji",
                fanIlmu = "Nahwu",
                mazhab = MazhabOption.UMUM,
                publisher = "Dar ash-Shami'i",
                edition = "Dar ash-Shami'i",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/ajroumia-smi3i",
                notes = "Cetakan tahqiq Dar ash-Shami'i."
            ),
            item(
                titleLatin = "Alfiyah Ibnu Malik (Arab PDF/EPUB)",
                titleArabic = "ألفية ابن مالك في النحو والصرف",
                authorName = "Imam Jamaluddin Ibn Malik",
                fanIlmu = "Nahwu",
                mazhab = MazhabOption.UMUM,
                publisher = "Australian Islamic Library",
                edition = "AIL Standar",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/alfiyyah-ibn-maalik",
                notes = "1.000 bait nazham nahwu dan sharaf rujukan santri."
            ),
            item(
                titleLatin = "Matan Alfiyah Ibnu Malik",
                titleArabic = "متن ألفية ابن مالك",
                authorName = "Imam Jamaluddin Ibn Malik",
                fanIlmu = "Nahwu",
                mazhab = MazhabOption.UMUM,
                publisher = "Arsip Turats",
                edition = "Matan Arab",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/MatanAlfiyahIbnuMalik",
                notes = "Teks matan murni Alfiyah Ibnu Malik untuk hafalan."
            ),
            item(
                titleLatin = "Alfiyah Ibnu Malik (Makna Pesantren)",
                titleArabic = "ألفية ابن مالك (بمعنى فسانترين)",
                authorName = "Imam Jamaluddin Ibn Malik",
                fanIlmu = "Nahwu",
                mazhab = MazhabOption.UMUM,
                publisher = "Pesantren / Pegon",
                edition = "Makna Pesantren",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/kitab-alfiyah-ibnu-malik-makna-pesantren",
                notes = "Edisi makna pegon pesantren Nusantara."
            ),
            item(
                titleLatin = "Syarah Alfiyah Ibnu Malik (al-Utsaimin)",
                titleArabic = "شرح ألفية ابن مالك",
                authorName = "Syaikh Muhammad bin Shalih al-Utsaimin",
                fanIlmu = "Nahwu",
                mazhab = MazhabOption.UMUM,
                publisher = "Arsip Kajian",
                edition = "Syarah Vol. 1",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/AlfiahIbnMalikUthaimin1",
                notes = "Syarah kontemporer penjelas bait Alfiyah Ibnu Malik."
            ),
            item(
                titleLatin = "Syarah Ibnu Aqil 'ala Alfiyah Ibnu Malik",
                titleArabic = "شرح ابن عقيل على ألفية ابن مالك",
                authorName = "Imam Baha'uddin Ibn Aqil",
                fanIlmu = "Nahwu",
                mazhab = MazhabOption.UMUM,
                publisher = "Arsip Turats",
                edition = "Arab Standar",
                totalVolumes = 4,
                sourceUrl = "https://archive.org/details/syarah-ibnu-aqil",
                notes = "Syarah Alfiyah Ibnu Malik paling masyhur di pesantren."
            ),
            item(
                titleLatin = "Syarah Ibnu Aqil (Jilid 1–4)",
                titleArabic = "شرح ابن عقيل (1-4)",
                authorName = "Imam Baha'uddin Ibn Aqil",
                fanIlmu = "Nahwu",
                mazhab = MazhabOption.UMUM,
                publisher = "Arsip Turats",
                edition = "Lengkap 1-4",
                totalVolumes = 4,
                sourceUrl = "https://archive.org/details/12_20200416",
                notes = "Edisi empat jilid lengkap Syarah Ibnu Aqil."
            ),
            item(
                titleLatin = "Syarah Ibnu Aqil (Dar at-Turats)",
                titleArabic = "شرح ابن عقيل (دار التراث)",
                authorName = "Imam Baha'uddin Ibn Aqil",
                fanIlmu = "Nahwu",
                mazhab = MazhabOption.UMUM,
                publisher = "Dar at-Turats",
                edition = "Dar at-Turats",
                totalVolumes = 4,
                sourceUrl = "https://archive.org/details/Yedali_20140330",
                notes = "Edisi tahqiq Dar at-Turats."
            ),
            item(
                titleLatin = "Hasyiyah as-Suja'i 'ala Syarh Ibnu Aqil",
                titleArabic = "حاشية السجاعي على شرح ابن عقيل",
                authorName = "Syaikh Ahmad as-Suja'i",
                fanIlmu = "Nahwu",
                mazhab = MazhabOption.UMUM,
                publisher = "Arsip Turats",
                edition = "Hasyiyah 2020",
                totalVolumes = 1,
                sourceUrl = "https://archive.org/details/20201209_20201209_1055",
                notes = "Hasyiyah pendalaman analisis i'rab dan syawahid Alfiyah."
            )
        )
    }

    private fun item(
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

    /**
     * Full 12-fan catalog (>200 entries) combining verified Archive.org legal PDF links
     * (SOURCE_LINKED) and authoritative classical metadata (METADATA_ONLY).
     */
    val allCatalogEntries: List<KitabEntry> by lazy {
        verifiedEntries +
            BahtsulExtendedCatalog.extraVerifiedPdfEntries +
            BahtsulExtendedCatalog.classicMetadataEntries +
            BahtsulExtendedCatalogPart2.extraClassicMetadataEntries
    }

    suspend fun seedIdempotent(
        repo: BahtsulRepository,
        actor: CloudUserProfile,
        existingList: List<KitabEntry>
    ): Result<SeedResult> = runCatching {
        val remoteExisting = repo.fetchExistingKitabChecksums().getOrDefault(emptySet())
        val knownChecksums = (existingList.map { it.checksumHash } + remoteExisting)
            .filter { it.isNotBlank() }
            .toMutableSet()

        val catalog = allCatalogEntries
        var added = 0
        var skipped = 0
        var failed = 0

        for (entry in catalog) {
            val checksum = deterministicChecksum(entry)
            if (checksum in knownChecksums) {
                skipped++
                continue
            }
            val docId = deterministicDocId(entry)
            val result = repo.upsertSeededKitab(actor, docId, entry.copy(checksumHash = checksum))
            if (result.isSuccess) {
                added++
                knownChecksums.add(checksum)
            } else {
                failed++
            }
        }

        val summary = "Katalog 12 Fan Ilmu (${catalog.size} kitab): $added baru ditambahkan, $skipped sudah ada" +
            if (failed > 0) ", $failed gagal." else "."

        if (added > 0 && (actor.roleCode == "SUPER_ADMIN" || actor.roleCode == "ADMIN")) {
            repo.recordIngestionJob(
                actor = actor,
                jobType = "LEGAL_ARCHIVE_SEED",
                total = catalog.size,
                succeeded = added,
                skipped = skipped,
                failed = failed,
                summary = summary
            )
        }

        SeedResult(
            totalCatalog = catalog.size,
            addedCount = added,
            skippedCount = skipped,
            failedCount = failed,
            summary = summary
        )
    }
}
