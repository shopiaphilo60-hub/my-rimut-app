package com.example.data.kalkulator

import kotlin.math.roundToLong

enum class ZakatType(val label: String, val dalil: String) {
    MAAL("Zakat Maal (Harta/Tabungan)", "QS. At-Taubah: 103 & HR. Abu Dawud (nishab 85 gr emas, haul 1 tahun, kadar 2,5%)."),
    EMAS_PERAK("Zakat Emas & Perak", "Nishab emas 85 gram (20 mitsqal), perak 595 gram (200 dirham), haul 1 tahun, kadar 2,5%."),
    PROFESI("Zakat Penghasilan / Profesi", "Qiyas zakat maal/pertanian (Fatwa MUI No. 3/2003 & BAZNAS): nishab setara 85 gr emas/tahun, kadar 2,5%."),
    PERDAGANGAN("Zakat Perdagangan (Tijarah)", "Modal barang dagangan + keuntungan + piutang lancar − hutang jatuh tempo; nishab 85 gr emas, kadar 2,5%."),
    PERTANIAN("Zakat Pertanian (Zira'ah)", "QS. Al-An'am: 141: nishab 653 kg gabah / 520 kg beras (5 wasaq), dibayar saat panen (5% beririgasi / 10% tadah hujan)."),
    FITRAH("Zakat Fitrah", "HR. Bukhari-Muslim: 1 sha' (±2,5 kg atau 2,7–3,0 kg beras sesuai kehati-hatian mazhab Syafi'i) per jiwa.")
}

data class ZakatResult(
    val type: ZakatType,
    val isWajib: Boolean,
    val statusTitle: String,
    val zakatNominalRupiah: Long,
    val zakatDisplayValue: String,
    val nishabDisplayValue: String,
    val assetSummary: String,
    val explanationSteps: List<String>,
    val dalilNote: String
)

object ZakatCalculator {
    const val GOLD_NISHAB_GRAM = 85.0
    const val SILVER_NISHAB_GRAM = 595.0
    const val GRAIN_NISHAB_KG = 653.0
    const val RICE_NISHAB_KG = 520.0
    const val FITRAH_KG_SYAFI = 2.75 // 1 sha' ~ 2.75 kg (kehati-hatian Syafi'iyah)

    fun calculateMaal(
        totalHarta: Long,
        hutangJatuhTempo: Long,
        hargaEmasPerGram: Long,
        sudahHaul: Boolean
    ): ZakatResult {
        val hargaEmas = hargaEmasPerGram.coerceAtLeast(1L)
        val bersih = (totalHarta - hutangJatuhTempo).coerceAtLeast(0L)
        val nishab = (GOLD_NISHAB_GRAM * hargaEmas).roundToLong()
        val wajib = bersih >= nishab && sudahHaul
        val zakat = if (wajib) (bersih * 25L) / 1000L else 0L
        val steps = buildList {
            add("Total harta tersimpan: Rp ${fmt(totalHarta)} dikurangi hutang jatuh tempo Rp ${fmt(hutangJatuhTempo)} = Rp ${fmt(bersih)}.")
            add("Nishab zakat maal = 85 gram emas × Rp ${fmt(hargaEmas)} = Rp ${fmt(nishab)}.")
            add("Status haul (kepemilikan 1 tahun qamariyah): ${if (sudahHaul) "Sudah mencapai haul." else "Belum mencapai haul."}")
            if (wajib) add("Karena harta bersih ≥ nishab dan sudah haul, zakat wajib = 2,5% × Rp ${fmt(bersih)} = Rp ${fmt(zakat)}.")
            else add("Belum wajib zakat maal karena ${if (bersih < nishab) "belum mencapai nishab" else "belum genap 1 tahun (haul)"}.")
        }
        return ZakatResult(
            type = ZakatType.MAAL,
            isWajib = wajib,
            statusTitle = if (wajib) "Wajib Zakat Maal" else "Belum Wajib Zakat Maal",
            zakatNominalRupiah = zakat,
            zakatDisplayValue = "Rp ${fmt(zakat)}",
            nishabDisplayValue = "Rp ${fmt(nishab)} (85 gr emas)",
            assetSummary = "Harta bersih: Rp ${fmt(bersih)}",
            explanationSteps = steps,
            dalilNote = ZakatType.MAAL.dalil
        )
    }

    fun calculateEmasPerak(
        beratEmasGram: Double,
        beratPerakGram: Double,
        hargaEmasPerGram: Long,
        hargaPerakPerGram: Long,
        sudahHaul: Boolean
    ): ZakatResult {
        val emas = beratEmasGram.coerceAtLeast(0.0)
        val perak = beratPerakGram.coerceAtLeast(0.0)
        val emasWajib = sudahHaul && emas >= GOLD_NISHAB_GRAM
        val perakWajib = sudahHaul && perak >= SILVER_NISHAB_GRAM
        val zakatEmasRp = if (emasWajib) (emas * hargaEmasPerGram * 0.025).roundToLong() else 0L
        val zakatPerakRp = if (perakWajib) (perak * hargaPerakPerGram * 0.025).roundToLong() else 0L
        val total = zakatEmasRp + zakatPerakRp
        val wajib = emasWajib || perakWajib
        val steps = listOf(
            "Emas murni: $emas gr (nishab 85 gr) → ${if (emasWajib) "Wajib (2,5% ≈ ${"%.2f".format(emas * 0.025)} gr = Rp ${fmt(zakatEmasRp)})" else "Belum wajib"}.",
            "Perak murni: $perak gr (nishab 595 gr) → ${if (perakWajib) "Wajib (2,5% ≈ ${"%.2f".format(perak * 0.025)} gr = Rp ${fmt(zakatPerakRp)})" else "Belum wajib"}.",
            "Status haul: ${if (sudahHaul) "Sudah mencapai 1 tahun qamariyah." else "Belum mencapai haul."}",
            "Catatan Syafi'iyah: emas/perak perhiasan yang dipakai wajar tidak wajib zakat, kecuali disimpan atau melebihi batas 'urf."
        )
        return ZakatResult(
            type = ZakatType.EMAS_PERAK,
            isWajib = wajib,
            statusTitle = if (wajib) "Wajib Zakat Emas / Perak" else "Belum Wajib Zakat",
            zakatNominalRupiah = total,
            zakatDisplayValue = "Rp ${fmt(total)}",
            nishabDisplayValue = "85 gr emas / 595 gr perak",
            assetSummary = "Emas: $emas gr • Perak: $perak gr",
            explanationSteps = steps,
            dalilNote = ZakatType.EMAS_PERAK.dalil
        )
    }

    fun calculateProfesi(
        penghasilanBulanan: Long,
        kebutuhanPokokBulanan: Long,
        hargaEmasPerGram: Long
    ): ZakatResult {
        val hargaEmas = hargaEmasPerGram.coerceAtLeast(1L)
        val bersihBulan = (penghasilanBulanan - kebutuhanPokokBulanan).coerceAtLeast(0L)
        val nishabTahun = (GOLD_NISHAB_GRAM * hargaEmas).roundToLong()
        val nishabBulan = nishabTahun / 12L
        val wajib = bersihBulan >= nishabBulan
        val zakat = if (wajib) (bersihBulan * 25L) / 1000L else 0L
        val steps = listOf(
            "Penghasilan bersih/bulan = Rp ${fmt(penghasilanBulanan)} − kebutuhan pokok Rp ${fmt(kebutuhanPokokBulanan)} = Rp ${fmt(bersihBulan)}.",
            "Nishab tahunan (85 gr emas) = Rp ${fmt(nishabTahun)}; dibagi 12 bulan = Rp ${fmt(nishabBulan)}/bulan.",
            if (wajib) "Mencapai nishab bulanan → zakat profesi 2,5% = Rp ${fmt(zakat)}/bulan (Rp ${fmt(zakat * 12)}/tahun)."
            else "Belum mencapai nishab bulanan. Disarankan digabung saat perhitungan zakat maal tahunan."
        )
        return ZakatResult(
            type = ZakatType.PROFESI,
            isWajib = wajib,
            statusTitle = if (wajib) "Wajib Zakat Penghasilan" else "Belum Wajib Zakat Penghasilan",
            zakatNominalRupiah = zakat,
            zakatDisplayValue = "Rp ${fmt(zakat)} / bulan",
            nishabDisplayValue = "Rp ${fmt(nishabBulan)}/bln",
            assetSummary = "Penghasilan bersih: Rp ${fmt(bersihBulan)}/bln",
            explanationSteps = steps,
            dalilNote = ZakatType.PROFESI.dalil
        )
    }

    fun calculatePerdagangan(
        modalDanStok: Long,
        keuntungan: Long,
        piutangLancar: Long,
        hutangJatuhTempo: Long,
        hargaEmasPerGram: Long,
        sudahHaul: Boolean
    ): ZakatResult {
        val hargaEmas = hargaEmasPerGram.coerceAtLeast(1L)
        val bersih = (modalDanStok + keuntungan + piutangLancar - hutangJatuhTempo).coerceAtLeast(0L)
        val nishab = (GOLD_NISHAB_GRAM * hargaEmas).roundToLong()
        val wajib = sudahHaul && bersih >= nishab
        val zakat = if (wajib) (bersih * 25L) / 1000L else 0L
        val steps = listOf(
            "Aset niaga = Modal/stok (Rp ${fmt(modalDanStok)}) + Keuntungan (Rp ${fmt(keuntungan)}) + Piutang lancar (Rp ${fmt(piutangLancar)}) − Hutang (Rp ${fmt(hutangJatuhTempo)}) = Rp ${fmt(bersih)}.",
            "Nishab perdagangan = 85 gr emas = Rp ${fmt(nishab)}.",
            if (wajib) "Wajib zakat 2,5% = Rp ${fmt(zakat)}." else "Belum memenuhi syarat nishab/haul."
        )
        return ZakatResult(
            type = ZakatType.PERDAGANGAN,
            isWajib = wajib,
            statusTitle = if (wajib) "Wajib Zakat Perdagangan" else "Belum Wajib Zakat Perdagangan",
            zakatNominalRupiah = zakat,
            zakatDisplayValue = "Rp ${fmt(zakat)}",
            nishabDisplayValue = "Rp ${fmt(nishab)}",
            assetSummary = "Aset niaga bersih: Rp ${fmt(bersih)}",
            explanationSteps = steps,
            dalilNote = ZakatType.PERDAGANGAN.dalil
        )
    }

    fun calculatePertanian(
        hasilPanenKg: Double,
        isGabah: Boolean,
        irigasiBerbayar: Boolean,
        hargaPerKg: Long
    ): ZakatResult {
        val nishab = if (isGabah) GRAIN_NISHAB_KG else RICE_NISHAB_KG
        val panen = hasilPanenKg.coerceAtLeast(0.0)
        val wajib = panen >= nishab
        val rate = if (irigasiBerbayar) 0.05 else 0.10
        val zakatKg = if (wajib) panen * rate else 0.0
        val zakatRp = (zakatKg * hargaPerKg).roundToLong()
        val jenis = if (isGabah) "gabah" else "beras"
        val steps = listOf(
            "Hasil panen bersih: ${"%.1f".format(panen)} kg $jenis (nishab 5 wasaq ≈ ${"%.0f".format(nishab)} kg $jenis).",
            "Pengairan: ${if (irigasiBerbayar) "Berbiaya/pompa (kadar 5%)" else "Tadah hujan/sungai alami (kadar 10%)"}.",
            if (wajib) "Zakat wajib dibayar saat panen = ${"%.2f".format(zakatKg)} kg $jenis (setara Rp ${fmt(zakatRp)})."
            else "Belum mencapai nishab 5 wasaq."
        )
        return ZakatResult(
            type = ZakatType.PERTANIAN,
            isWajib = wajib,
            statusTitle = if (wajib) "Wajib Zakat Pertanian" else "Belum Wajib Zakat Pertanian",
            zakatNominalRupiah = zakatRp,
            zakatDisplayValue = "${"%.2f".format(zakatKg)} kg (Rp ${fmt(zakatRp)})",
            nishabDisplayValue = "${"%.0f".format(nishab)} kg $jenis",
            assetSummary = "Panen: ${"%.1f".format(panen)} kg $jenis",
            explanationSteps = steps,
            dalilNote = ZakatType.PERTANIAN.dalil
        )
    }

    fun calculateFitrah(
        jumlahJiwa: Int,
        hargaBerasPerKg: Long
    ): ZakatResult {
        val jiwa = jumlahJiwa.coerceAtLeast(0)
        val totalKg = jiwa * FITRAH_KG_SYAFI
        val totalRp = (totalKg * hargaBerasPerKg).roundToLong()
        val wajib = jiwa > 0
        val steps = listOf(
            "Standar kehati-hatian mazhab Syafi'i: 1 sha' ≈ 2,75 kg beras per jiwa.",
            "Total beras untuk $jiwa jiwa = ${"%.2f".format(totalKg)} kg beras.",
            "Konversi nilai setara (jika dibayar dengan standar qimah/uang mengikuti pendapat Hanafiyah/BAZNAS): Rp ${fmt(totalRp)}."
        )
        return ZakatResult(
            type = ZakatType.FITRAH,
            isWajib = wajib,
            statusTitle = if (wajib) "Wajib Zakat Fitrah ($jiwa jiwa)" else "Masukkan Jumlah Jiwa",
            zakatNominalRupiah = totalRp,
            zakatDisplayValue = "${"%.2f".format(totalKg)} kg (≈ Rp ${fmt(totalRp)})",
            nishabDisplayValue = "2,75 kg / jiwa",
            assetSummary = "$jiwa jiwa × Rp ${fmt(hargaBerasPerKg)}/kg",
            explanationSteps = steps,
            dalilNote = ZakatType.FITRAH.dalil
        )
    }

    private fun fmt(v: Long): String = "%,d".format(v).replace(',', '.')
}
