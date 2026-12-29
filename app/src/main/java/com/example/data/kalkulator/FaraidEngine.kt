package com.example.data.kalkulator

import java.math.BigInteger

/**
 * Exact rational fraction using [BigInteger] (zero floating-point rounding drift)
 * for classical Fiqh Syafi'iyah Faraid calculations.
 */
data class FaraidFraction(val num: BigInteger, val den: BigInteger) {
    init {
        require(den != BigInteger.ZERO) { "Denominator cannot be zero" }
    }

    fun reduced(): FaraidFraction {
        if (num == BigInteger.ZERO) return ZERO
        val sign = if (den < BigInteger.ZERO) -1 else 1
        val n = if (sign < 0) num.negate() else num
        val d = if (sign < 0) den.negate() else den
        val g = n.gcd(d)
        return FaraidFraction(n / g, d / g)
    }

    operator fun plus(other: FaraidFraction): FaraidFraction =
        FaraidFraction(num * other.den + other.num * den, den * other.den).reduced()

    operator fun minus(other: FaraidFraction): FaraidFraction =
        FaraidFraction(num * other.den - other.num * den, den * other.den).reduced()

    operator fun times(other: FaraidFraction): FaraidFraction =
        FaraidFraction(num * other.num, den * other.den).reduced()

    operator fun div(other: FaraidFraction): FaraidFraction =
        FaraidFraction(num * other.den, den * other.num).reduced()

    fun isZero(): Boolean = num == BigInteger.ZERO
    fun isPositive(): Boolean = num.signum() * den.signum() > 0

    fun toDouble(): Double = num.toDouble() / den.toDouble()

    fun toRupiah(totalEstate: Long): Long {
        if (isZero() || totalEstate <= 0L) return 0L
        return (BigInteger.valueOf(totalEstate) * num).divide(den).toLong()
    }

    fun display(): String {
        val r = reduced()
        return if (r.den == BigInteger.ONE) r.num.toString() else "${r.num}/${r.den}"
    }

    companion object {
        val ZERO = FaraidFraction(BigInteger.ZERO, BigInteger.ONE)
        val ONE = FaraidFraction(BigInteger.ONE, BigInteger.ONE)
        fun of(n: Long, d: Long = 1L) = FaraidFraction(BigInteger.valueOf(n), BigInteger.valueOf(d)).reduced()

        fun lcm(a: BigInteger, b: BigInteger): BigInteger {
            if (a == BigInteger.ZERO || b == BigInteger.ZERO) return BigInteger.ONE
            return (a.abs() / a.gcd(b)) * b.abs()
        }
    }
}

enum class PewarisGender(val label: String) {
    LAKI_LAKI("Laki-laki (Almarhum)"),
    PEREMPUAN("Perempuan (Almarhumah)")
}

data class FaraidInput(
    val totalTirkah: Long,
    val biayaTajhiz: Long = 0L,
    val hutang: Long = 0L,
    val wasiatDiminta: Long = 0L,
    val pewarisGender: PewarisGender = PewarisGender.LAKI_LAKI,
    val hasSpouse: Boolean = false, // Istri jika pewaris laki-laki; Suami jika perempuan
    val spouseCount: Int = 1, // 1..4 istri (atau 1 suami)
    val sons: Int = 0,
    val daughters: Int = 0,
    val hasFather: Boolean = false,
    val hasMother: Boolean = false,
    val hasPaternalGrandfather: Boolean = false, // Kakek (bapak dari bapak)
    val hasMaternalGrandmother: Boolean = false, // Nenek dari ibu
    val hasPaternalGrandmother: Boolean = false, // Nenek dari bapak
    val fullBrothers: Int = 0, // Saudara laki-laki kandung
    val fullSisters: Int = 0, // Saudara perempuan kandung
    val paternalBrothers: Int = 0, // Saudara laki-laki seayah
    val paternalSisters: Int = 0, // Saudara perempuan seayah
    val maternalSiblings: Int = 0 // Saudara seibu (laki-laki & perempuan setara)
)

data class FaraidShareRow(
    val heirLabel: String,
    val count: Int,
    val shareLabel: String, // e.g., "1/8", "'Ashabah", "Mahjub"
    val totalFraction: FaraidFraction,
    val perPersonFraction: FaraidFraction,
    val totalRupiah: Long,
    val perPersonRupiah: Long,
    val isBlocked: Boolean,
    val reason: String
)

data class FaraidResult(
    val totalTirkah: Long,
    val biayaTajhiz: Long,
    val hutang: Long,
    val wasiatSah: Long,
    val wasiatDipotongNote: String?,
    val hartaWarisBersih: Long,
    val asalMasalahAwal: Int,
    val asalMasalahAkhir: Int,
    val isAul: Boolean,
    val isRadd: Boolean,
    val isGharawain: Boolean,
    val baitulMalRemainderRupiah: Long,
    val shares: List<FaraidShareRow>,
    val explanationSteps: List<String>,
    val specialNotes: List<String>
)

/**
 * Classical Fiqh Syafi'iyah Faraid Engine (referensi: Ar-Rahbiyah & Al-Fawa'idul Jinaniyah).
 * Covers: Tajhiz, Hutang, Wasiat (capped at 1/3), Hijab Hirman/Nuqshan,
 * 'Umariyyatain (Gharawain), Asal Masalah, 'Aul, Radd (excluding spouse per Syafi'iyah mu'tamad),
 * and 'Ashabah bi nafsihi / bil ghair / ma'al ghair.
 */
object FaraidEngine {

    fun calculate(input: FaraidInput): FaraidResult {
        val tirkah = input.totalTirkah.coerceAtLeast(0L)
        val tajhiz = input.biayaTajhiz.coerceAtLeast(0L)
        val hutang = input.hutang.coerceAtLeast(0L)
        val sisaSebelumWasiat = (tirkah - tajhiz - hutang).coerceAtLeast(0L)
        val maxWasiat = sisaSebelumWasiat / 3L
        val wasiatDiminta = input.wasiatDiminta.coerceAtLeast(0L)
        val wasiatSah = wasiatDiminta.coerceAtMost(maxWasiat)
        val wasiatNote = if (wasiatDiminta > maxWasiat) {
            "Wasiat dibatasi maksimal 1/3 sisa harta (Rp ${fmt(maxWasiat)}) sesuai HR. Bukhari-Muslim (Sa'ad bin Abi Waqqash)."
        } else null
        val netEstate = (sisaSebelumWasiat - wasiatSah).coerceAtLeast(0L)

        val steps = mutableListOf<String>()
        val notes = mutableListOf<String>()
        steps += "Harta siap bagi (Net Estate) = Tirkah (Rp ${fmt(tirkah)}) − Tajhiz (Rp ${fmt(tajhiz)}) − Hutang (Rp ${fmt(hutang)}) − Wasiat Sah (Rp ${fmt(wasiatSah)}) = Rp ${fmt(netEstate)}."
        if (wasiatNote != null) steps += wasiatNote

        val hasChildren = input.sons > 0 || input.daughters > 0
        val hasMaleDesc = input.sons > 0
        val totalSiblings = input.fullBrothers + input.fullSisters + input.paternalBrothers + input.paternalSisters + input.maternalSiblings
        val spouses = if (input.hasSpouse) {
            if (input.pewarisGender == PewarisGender.LAKI_LAKI) input.spouseCount.coerceIn(1, 4) else 1
        } else 0

        val sharesMap = linkedMapOf<String, MutableShare>()

        fun addBlocked(key: String, label: String, count: Int, reason: String) {
            if (count <= 0) return
            sharesMap[key] = MutableShare(label, count, "Mahjub", FaraidFraction.ZERO, true, reason)
        }

        fun addFixed(key: String, label: String, count: Int, frac: FaraidFraction, reason: String, isSpouse: Boolean = false) {
            if (count <= 0) return
            sharesMap[key] = MutableShare(label, count, frac.display(), frac, false, reason, isSpouse = isSpouse, isFixed = true)
        }

        // Check Hijab Hirman
        val fatherActive = input.hasFather
        val grandfatherActive = input.hasPaternalGrandfather && !fatherActive
        if (input.hasPaternalGrandfather && fatherActive) {
            addBlocked("kakek", "Kakek (Bapak dari Bapak)", 1, "Terhalang (mahjub) oleh Ayah.")
        }

        val motherActive = input.hasMother
        val gmMaternalActive = input.hasMaternalGrandmother && !motherActive
        val gmPaternalActive = input.hasPaternalGrandmother && !motherActive && !fatherActive
        if (input.hasMaternalGrandmother && motherActive) {
            addBlocked("nenek_ibu", "Nenek (dari Ibu)", 1, "Terhalang (mahjub) oleh Ibu.")
        }
        if (input.hasPaternalGrandmother && (motherActive || fatherActive)) {
            addBlocked(
                "nenek_bapak", "Nenek (dari Bapak)", 1,
                if (motherActive) "Terhalang (mahjub) oleh Ibu." else "Terhalang (mahjub) oleh Ayah."
            )
        }

        val blockSiblingsByAscMale = hasMaleDesc || fatherActive
        val blockByGrandfatherInBasic = grandfatherActive && totalSiblings > 0
        if (blockByGrandfatherInBasic) {
            notes += "Catatan Syafi'iyah (Bab Jadd wal Ikhwah): jika ada Kakek bersama Saudara kandung/seayah, ulama Syafi'iyah membandingkan bagian terbaik bagi Kakek (1/3 harta, muqasamah, atau 1/6). Di kalkulator ini dihitung dengan muqasamah/1/6 sederhana; kasus kompleks dianjurkan ditashih ahli faraid."
        }

        val fullBroActive = if (input.fullBrothers > 0 && !blockSiblingsByAscMale) input.fullBrothers else 0
        val fullSisActive = if (input.fullSisters > 0 && !blockSiblingsByAscMale) input.fullSisters else 0
        if (input.fullBrothers > 0 && blockSiblingsByAscMale) {
            addBlocked("sdr_kd_l", "Saudara Laki-laki Kandung", input.fullBrothers, if (hasMaleDesc) "Mahjub oleh Anak Laki-laki." else "Mahjub oleh Ayah.")
        }
        if (input.fullSisters > 0 && blockSiblingsByAscMale) {
            addBlocked("sdr_kd_p", "Saudara Perempuan Kandung", input.fullSisters, if (hasMaleDesc) "Mahjub oleh Anak Laki-laki." else "Mahjub oleh Ayah.")
        }

        val blockPaternalSiblings = blockSiblingsByAscMale || fullBroActive > 0 || (fullSisActive > 0 && input.daughters > 0)
        val patBroActive = if (input.paternalBrothers > 0 && !blockPaternalSiblings) input.paternalBrothers else 0
        val patSisBlockedByTwoFullSisters = fullSisActive >= 2 && input.paternalBrothers == 0
        val patSisActive = if (input.paternalSisters > 0 && !blockPaternalSiblings && !patSisBlockedByTwoFullSisters) input.paternalSisters else 0
        if (input.paternalBrothers > 0 && blockPaternalSiblings) {
            addBlocked("sdr_sy_l", "Saudara Laki-laki Seayah", input.paternalBrothers, "Mahjub oleh Anak Laki-laki, Ayah, atau Saudara Laki-laki Kandung / 'Ashabah ma'al ghair.")
        }
        if (input.paternalSisters > 0 && (blockPaternalSiblings || patSisBlockedByTwoFullSisters)) {
            addBlocked("sdr_sy_p", "Saudara Perempuan Seayah", input.paternalSisters, if (patSisBlockedByTwoFullSisters) "Mahjub karena 2+ Saudara Perempuan Kandung telah menghabiskan 2/3." else "Mahjub oleh ahli waris yang lebih dekat.")
        }

        val blockMaternalSiblings = hasChildren || fatherActive || grandfatherActive
        val matSibActive = if (input.maternalSiblings > 0 && !blockMaternalSiblings) input.maternalSiblings else 0
        if (input.maternalSiblings > 0 && blockMaternalSiblings) {
            addBlocked("sdr_si", "Saudara Seibu", input.maternalSiblings, "Mahjub oleh keturunan (anak), Ayah, atau Kakek.")
        }

        // Check Umariyyatain (Gharawain): Spouse + Mother + Father ONLY (no children, <2 siblings)
        val isGharawain = spouses > 0 && motherActive && fatherActive && !hasChildren && totalSiblings < 2 && !grandfatherActive
        if (spouses > 0) {
            val isHusband = input.pewarisGender == PewarisGender.PEREMPUAN
            val frac = when {
                isHusband && hasChildren -> FaraidFraction.of(1, 4)
                isHusband -> FaraidFraction.of(1, 2)
                !isHusband && hasChildren -> FaraidFraction.of(1, 8)
                else -> FaraidFraction.of(1, 4)
            }
            val label = if (isHusband) "Suami" else if (spouses > 1) "Istri ($spouses orang)" else "Istri"
            val reason = when {
                isHusband && hasChildren -> "1/4 karena ada keturunan (QS. An-Nisa': 12)."
                isHusband -> "1/2 karena tidak ada keturunan (QS. An-Nisa': 12)."
                hasChildren -> "1/8 (dibagi rata jika lebih dari 1 istri) karena ada keturunan."
                else -> "1/4 (dibagi rata jika lebih dari 1 istri) karena tidak ada keturunan."
            }
            addFixed("spouse", label, spouses, frac, reason, isSpouse = true)
        }

        if (isGharawain) {
            val spouseFrac = sharesMap["spouse"]!!.fraction
            val remainderAfterSpouse = FaraidFraction.ONE - spouseFrac
            val motherFrac = (remainderAfterSpouse * FaraidFraction.of(1, 3)).reduced()
            val fatherFrac = (remainderAfterSpouse - motherFrac).reduced()
            addFixed("ibu", "Ibu", 1, motherFrac, "Kasus Gharawain ('Umariyyatain): 1/3 sisa setelah bagian pasangan agar ayah tetap mendapat 2× ibu.")
            sharesMap["ayah"] = MutableShare("Ayah", 1, "'Ashabah (2× Ibu)", fatherFrac, false, "Kasus Gharawain: mengambil sisa setelah pasangan dan ibu.", isFixed = false)
            steps += "Terdeteksi Kasus Gharawain ('Umariyyatain): Ibu mendapat 1/3 dari sisa setelah pasangan, dan Ayah mengambil seluruh sisanya."
        } else {
            // Mother
            if (motherActive) {
                val frac = if (hasChildren || totalSiblings >= 2) FaraidFraction.of(1, 6) else FaraidFraction.of(1, 3)
                val reason = if (hasChildren || totalSiblings >= 2) "1/6 karena ada anak atau ≥2 saudara (QS. An-Nisa': 11)."
                else "1/3 karena tidak ada anak dan saudara kurang dari 2."
                addFixed("ibu", "Ibu", 1, frac, reason)
            }

            // Grandmother(s) share 1/6
            val activeGrandmothers = (if (gmMaternalActive) 1 else 0) + (if (gmPaternalActive) 1 else 0)
            if (activeGrandmothers > 0) {
                val gmShare = FaraidFraction.of(1, 6) / FaraidFraction.of(activeGrandmothers.toLong())
                if (gmMaternalActive) addFixed("nenek_ibu", "Nenek (dari Ibu)", 1, gmShare, "Berbagi 1/6 bersama nenek yang tidak terhalang.")
                if (gmPaternalActive) addFixed("nenek_bapak", "Nenek (dari Bapak)", 1, gmShare, "Berbagi 1/6 bersama nenek yang tidak terhalang.")
            }

            // Father / Grandfather fixed share when children exist
            if (fatherActive && hasMaleDesc) {
                addFixed("ayah", "Ayah", 1, FaraidFraction.of(1, 6), "1/6 fardh karena ada anak laki-laki (QS. An-Nisa': 11).")
            } else if (fatherActive && hasChildren) {
                addFixed("ayah", "Ayah", 1, FaraidFraction.of(1, 6), "1/6 fardh + sisa ('ashabah) jika ada setelah bagian anak perempuan.")
            }
            if (grandfatherActive && hasMaleDesc) {
                addFixed("kakek", "Kakek (Bapak dari Bapak)", 1, FaraidFraction.of(1, 6), "1/6 fardh menggantikan ayah karena ada anak laki-laki.")
            } else if (grandfatherActive && hasChildren) {
                addFixed("kakek", "Kakek (Bapak dari Bapak)", 1, FaraidFraction.of(1, 6), "1/6 fardh + sisa ('ashabah) bila ada.")
            }

            // Daughters (if no sons -> fixed share)
            if (input.daughters > 0 && !hasMaleDesc) {
                val frac = if (input.daughters == 1) FaraidFraction.of(1, 2) else FaraidFraction.of(2, 3)
                val reason = if (input.daughters == 1) "1/2 fardh (anak perempuan tunggal tanpa anak laki-laki)." else "2/3 dibagi rata (${input.daughters} anak perempuan tanpa anak laki-laki)."
                addFixed("anak_p", "Anak Perempuan", input.daughters, frac, reason)
            }

            // Maternal siblings
            if (matSibActive > 0) {
                val frac = if (matSibActive == 1) FaraidFraction.of(1, 6) else FaraidFraction.of(1, 3)
                val reason = if (matSibActive == 1) "1/6 fardh (saudara seibu tunggal, QS. An-Nisa': 12)." else "1/3 dibagi rata tanpa beda laki-laki/perempuan (QS. An-Nisa': 12)."
                addFixed("sdr_si", "Saudara Seibu", matSibActive, frac, reason)
            }

            // Full sisters (fixed only when no sons, no daughters, no father, no full brothers)
            if (fullSisActive > 0 && !hasChildren && fullBroActive == 0) {
                val frac = if (fullSisActive == 1) FaraidFraction.of(1, 2) else FaraidFraction.of(2, 3)
                val reason = if (fullSisActive == 1) "1/2 fardh (kalalah: tanpa anak/ayah/saudara lk kandung)." else "2/3 dibagi rata (QS. An-Nisa': 176)."
                addFixed("sdr_kd_p", "Saudara Perempuan Kandung", fullSisActive, frac, reason)
            }

            // Paternal sisters (fixed only when no children, no full bro, no pat bro)
            if (patSisActive > 0 && !hasChildren && patBroActive == 0) {
                if (fullSisActive == 1) {
                    addFixed("sdr_sy_p", "Saudara Perempuan Seayah", patSisActive, FaraidFraction.of(1, 6), "1/6 takmilatan lits-tsulutsain (melengkapi 2/3 bersama 1 saudari kandung).")
                } else if (fullSisActive == 0) {
                    val frac = if (patSisActive == 1) FaraidFraction.of(1, 2) else FaraidFraction.of(2, 3)
                    addFixed("sdr_sy_p", "Saudara Perempuan Seayah", patSisActive, frac, "Bagian fardh kalalah menggantikan saudari kandung.")
                }
            }
        }

        // Calculate Asal Masalah Awal (LCM of active fixed denominators)
        var asalAwal = BigInteger.ONE
        sharesMap.values.filter { !it.isBlocked && it.isFixed }.forEach {
            asalAwal = FaraidFraction.lcm(asalAwal, it.fraction.den)
        }
        val totalFixed = sharesMap.values.filter { !it.isBlocked && it.isFixed }
            .fold(FaraidFraction.ZERO) { acc, s -> acc + s.fraction }

        var isAul = false
        var isRadd = false
        var asalAkhir = asalAwal
        var baitulMalRp = 0L

        if (!isGharawain) {
            if (totalFixed.num > totalFixed.den) {
                // 'Aul: reduce everyone proportionally by increasing asal masalah
                isAul = true
                asalAkhir = (totalFixed.num * asalAwal) / totalFixed.den
                sharesMap.values.filter { !it.isBlocked && it.isFixed }.forEach { s ->
                    s.fraction = (s.fraction / totalFixed).reduced()
                    s.shareLabel = "${s.shareLabel} → 'Aul (${s.fraction.display()})"
                }
                steps += "Total bagian fardh (${totalFixed.display()}) melebihi 1 harta → terjadi 'AUL dari asal masalah $asalAwal menjadi $asalAkhir."
            } else {
                val remainder = (FaraidFraction.ONE - totalFixed).reduced()
                if (remainder.isPositive()) {
                    // Allocate 'Ashabah in strict Syafi'iyah priority order
                    when {
                        hasMaleDesc -> {
                            val totalParts = input.sons * 2 + input.daughters
                            val sonFrac = (remainder * FaraidFraction.of((input.sons * 2).toLong(), totalParts.toLong())).reduced()
                            sharesMap["anak_l"] = MutableShare("Anak Laki-laki", input.sons, "'Ashabah", sonFrac, false, "2 bagian untuk tiap anak laki-laki (QS. An-Nisa': 11).")
                            if (input.daughters > 0) {
                                val dFrac = (remainder * FaraidFraction.of(input.daughters.toLong(), totalParts.toLong())).reduced()
                                sharesMap["anak_p"] = MutableShare("Anak Perempuan", input.daughters, "'Ashabah bil Ghair", dFrac, false, "1 bagian bersama anak laki-laki (rasio L:P = 2:1).")
                            }
                            steps += "Sisa harta (${remainder.display()}) menjadi 'Ashabah bagi Anak Laki-laki" + if (input.daughters > 0) " bersama Anak Perempuan (2:1)." else "."
                        }
                        fatherActive -> {
                            val existing = sharesMap["ayah"]
                            if (existing != null) {
                                existing.fraction = (existing.fraction + remainder).reduced()
                                existing.shareLabel = "1/6 + 'Ashabah"
                                existing.reason = "1/6 fardh ditambah sisa ('ashabah) karena tidak ada anak laki-laki."
                            } else {
                                sharesMap["ayah"] = MutableShare("Ayah", 1, "'Ashabah", remainder, false, "Mengambil seluruh sisa harta karena tidak ada anak.")
                            }
                            steps += "Sisa harta (${remainder.display()}) diambil oleh Ayah sebagai 'Ashabah."
                        }
                        grandfatherActive -> {
                            val existing = sharesMap["kakek"]
                            if (existing != null) {
                                existing.fraction = (existing.fraction + remainder).reduced()
                                existing.shareLabel = "1/6 + 'Ashabah"
                                existing.reason = "1/6 fardh ditambah sisa ('ashabah) menggantikan ayah."
                            } else {
                                sharesMap["kakek"] = MutableShare("Kakek (Bapak dari Bapak)", 1, "'Ashabah", remainder, false, "Mengambil sisa harta menggantikan posisi ayah.")
                            }
                            steps += "Sisa harta (${remainder.display()}) diambil oleh Kakek sebagai 'Ashabah."
                        }
                        fullBroActive > 0 -> {
                            val totalParts = fullBroActive * 2 + fullSisActive
                            val bFrac = (remainder * FaraidFraction.of((fullBroActive * 2).toLong(), totalParts.toLong())).reduced()
                            sharesMap["sdr_kd_l"] = MutableShare("Saudara Laki-laki Kandung", fullBroActive, "'Ashabah", bFrac, false, "Mengambil sisa harta (2:1 jika bersama saudari kandung).")
                            if (fullSisActive > 0) {
                                val sFrac = (remainder * FaraidFraction.of(fullSisActive.toLong(), totalParts.toLong())).reduced()
                                sharesMap["sdr_kd_p"] = MutableShare("Saudara Perempuan Kandung", fullSisActive, "'Ashabah bil Ghair", sFrac, false, "1 bagian bersama saudara laki-laki kandung.")
                            }
                            steps += "Sisa harta (${remainder.display()}) menjadi 'Ashabah saudara kandung."
                        }
                        fullSisActive > 0 && input.daughters > 0 -> {
                            // 'Ashabah ma'al ghair
                            sharesMap["sdr_kd_p"] = MutableShare("Saudara Perempuan Kandung", fullSisActive, "'Ashabah ma'al Ghair", remainder, false, "Menjadi 'ashabah karena bersama anak perempuan.")
                            steps += "Saudari kandung menjadi 'Ashabah ma'al Ghair mengambil sisa (${remainder.display()})."
                        }
                        patBroActive > 0 -> {
                            val totalParts = patBroActive * 2 + patSisActive
                            val bFrac = (remainder * FaraidFraction.of((patBroActive * 2).toLong(), totalParts.toLong())).reduced()
                            sharesMap["sdr_sy_l"] = MutableShare("Saudara Laki-laki Seayah", patBroActive, "'Ashabah", bFrac, false, "Mengambil sisa harta (2:1 jika bersama saudari seayah).")
                            if (patSisActive > 0) {
                                val sFrac = (remainder * FaraidFraction.of(patSisActive.toLong(), totalParts.toLong())).reduced()
                                sharesMap["sdr_sy_p"] = MutableShare("Saudara Perempuan Seayah", patSisActive, "'Ashabah bil Ghair", sFrac, false, "1 bagian bersama saudara laki-laki seayah.")
                            }
                            steps += "Sisa harta (${remainder.display()}) menjadi 'Ashabah saudara seayah."
                        }
                        patSisActive > 0 && input.daughters > 0 -> {
                            sharesMap["sdr_sy_p"] = MutableShare("Saudara Perempuan Seayah", patSisActive, "'Ashabah ma'al Ghair", remainder, false, "Menjadi 'ashabah karena bersama anak perempuan.")
                            steps += "Saudari seayah menjadi 'Ashabah ma'al Ghair mengambil sisa (${remainder.display()})."
                        }
                        else -> {
                            // No 'Ashabah -> Radd (excluding spouse per Syafi'iyah mu'tamad!)
                            val raddEligible = sharesMap.values.filter { !it.isBlocked && !it.isSpouse }
                            if (raddEligible.isNotEmpty()) {
                                isRadd = true
                                val spouseFrac = sharesMap["spouse"]?.fraction ?: FaraidFraction.ZERO
                                val poolForRadd = (FaraidFraction.ONE - spouseFrac).reduced()
                                val eligibleSum = raddEligible.fold(FaraidFraction.ZERO) { acc, s -> acc + s.fraction }
                                raddEligible.forEach { s ->
                                    val newFrac = ((s.fraction / eligibleSum) * poolForRadd).reduced()
                                    s.fraction = newFrac
                                    s.shareLabel = "${s.shareLabel} → Radd (${newFrac.display()})"
                                    s.reason += " Mendapat tambahan Radd (sisa tidak diberikan ke pasangan sesuai pendapat mu'tamad Syafi'iyah)."
                                }
                                steps += "Tidak ada 'ashabah & masih ada sisa (${remainder.display()}) → terjadi RADD kepada ahli waris nasab (pasangan tidak menerima Radd)."
                            } else {
                                // Only spouse exists -> Baitul Mal / Dzawil Arham note
                                baitulMalRp = remainder.toRupiah(netEstate)
                                notes += "Hanya terdapat pasangan tanpa ahli waris nasab. Menurut mazhab Syafi'i mu'tamad, sisa harta (Rp ${fmt(baitulMalRp)}) diserahkan ke Baitul Mal / kemaslahatan umat (atau radd ke pasangan bila Baitul Mal tidak terkelola — pendapat muta'akhkhirin)."
                            }
                        }
                    }
                }
            }
        }

        val rows = sharesMap.values.map { s ->
            val totalRp = s.fraction.toRupiah(netEstate)
            val perFrac = if (s.count > 0 && !s.isBlocked) s.fraction / FaraidFraction.of(s.count.toLong()) else FaraidFraction.ZERO
            val perRp = if (s.count > 0 && !s.isBlocked) totalRp / s.count else 0L
            FaraidShareRow(
                heirLabel = s.label,
                count = s.count,
                shareLabel = s.shareLabel,
                totalFraction = s.fraction,
                perPersonFraction = perFrac,
                totalRupiah = totalRp,
                perPersonRupiah = perRp,
                isBlocked = s.isBlocked,
                reason = s.reason
            )
        }

        notes += "Hasil ini merujuk pada kaidah Fiqh Syafi'iyah (Ar-Rahbiyah). Untuk kasus sengketa, anak angkat, munasakhah, atau dzawil arham, tetap wajib berkonsultasi dengan ulama ahli faraid / Pengadilan Agama."

        return FaraidResult(
            totalTirkah = tirkah,
            biayaTajhiz = tajhiz,
            hutang = hutang,
            wasiatSah = wasiatSah,
            wasiatDipotongNote = wasiatNote,
            hartaWarisBersih = netEstate,
            asalMasalahAwal = asalAwal.toInt(),
            asalMasalahAkhir = asalAkhir.toInt(),
            isAul = isAul,
            isRadd = isRadd,
            isGharawain = isGharawain,
            baitulMalRemainderRupiah = baitulMalRp,
            shares = rows,
            explanationSteps = steps,
            specialNotes = notes
        )
    }

    private data class MutableShare(
        val label: String,
        val count: Int,
        var shareLabel: String,
        var fraction: FaraidFraction,
        val isBlocked: Boolean,
        var reason: String,
        val isSpouse: Boolean = false,
        val isFixed: Boolean = false
    )

    private fun fmt(v: Long): String = "%,d".format(v).replace(',', '.')
}
