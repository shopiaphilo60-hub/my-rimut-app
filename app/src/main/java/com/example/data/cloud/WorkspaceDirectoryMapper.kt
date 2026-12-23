package com.example.data.cloud

import com.example.data.model.*
import com.example.util.Formatters

/**
 * Pure mapper converting MY RIMUT domain models to canonical Google Spreadsheet tab rows
 * and structured JSON envelopes for lightweight Firestore operational sync.
 */
object WorkspaceDirectoryMapper {

    val santriHeaders = listOf("NIS", "NamaLengkap", "JK", "Kelas", "KelompokKajian", "UstazPembimbing", "NamaAyah", "NamaIbu", "NoHpWali", "Status")
    fun santriRows(list: List<Santri>): List<List<String>> = list.map {
        listOf(it.nis, it.namaLengkap, it.jenisKelamin, it.kelas, it.kelompokKajian, it.ustazPengampuNama, it.namaAyah, it.namaIbu, it.noHpWali, it.status)
    }

    val ustazHeaders = listOf("KodeUstaz", "NamaLengkap", "JK", "Keahlian", "KelompokKajian", "NoHp", "Status")
    fun ustazRows(list: List<Ustaz>): List<List<String>> = list.map {
        listOf(it.kodeUstaz, it.namaLengkap, it.jenisKelamin, it.keahlian, it.kelompokKajian, it.noHp, if (it.isActive) "Aktif" else "Nonaktif")
    }

    val orangTuaHeaders = listOf("UID", "NamaLengkap", "Email", "NoHp", "SantriNIS", "SantriNama", "AfiliasiGanda", "Status")
    fun orangTuaRows(cloudUsers: List<CloudUserProfile>): List<List<String>> =
        cloudUsers.filter { it.roleCode == UserRole.WALI_SANTRI.code }.map {
            val extra = listOfNotNull(
                "Alumni".takeIf { _ -> it.isAlsoAlumni },
                "Jama'ah".takeIf { _ -> it.isAlsoJamaah }
            ).joinToString(" + ").ifBlank { "-" }
            listOf(it.uid, it.fullName, it.email, it.phone, it.linkedSantriNis, it.linkedSantriNames, extra, it.status)
        }

    val pimpinanHeaders = listOf("UID", "NamaLengkap", "Email", "NoHp", "Status", "DisetujuiOleh")
    fun pimpinanRows(cloudUsers: List<CloudUserProfile>): List<List<String>> =
        cloudUsers.filter { it.roleCode == UserRole.PIMPINAN.code }.map {
            listOf(it.uid, it.fullName, it.email, it.phone, it.status, it.approvedBy)
        }

    val alumniHeaders = listOf("NIS", "NamaLengkap", "JK", "Angkatan", "TahunLulus", "KelasTerakhir", "Pekerjaan", "Instansi", "Kota", "NoHp", "Email", "Terverifikasi")
    fun alumniRows(list: List<Alumni>): List<List<String>> = list.map {
        listOf(it.nis, it.namaLengkap, it.jenisKelamin, it.angkatan, it.tahunLulus, it.kelasTerakhir, it.pekerjaan, it.instansi, it.kotaDomisili, it.noHp, it.email, if (it.isVerified) "Ya" else "Tidak")
    }

    val jamaahHeaders = listOf("KodeJamaah", "NamaLengkap", "JK", "Majelis", "TahunBergabung", "Pekerjaan", "Instansi", "Kota", "NoHp", "Email", "Status")
    fun jamaahRows(list: List<Jamaah>): List<List<String>> = list.map {
        listOf(it.kodeJamaah, it.namaLengkap, it.jenisKelamin, it.kelompokMajelis, it.tahunBergabung, it.pekerjaan, it.instansi, it.kotaDomisili, it.noHp, it.email, it.statusKeaktifan)
    }

    val kirimanHeaders = listOf("NomorKiriman", "GrupTransfer", "Tanggal", "Pengirim", "Keperluan", "Jenis", "SantriNIS", "SantriNama", "Nominal", "Metode", "Status", "CatatanAdmin")
    fun kirimanRows(list: List<KirimanUang>): List<List<String>> = list.map {
        listOf(it.nomorKiriman, it.batchGroupId.ifBlank { "-" }, it.tanggal, it.waliNama, it.keperluan, it.jenisKiriman, it.nis, it.santriNama, it.nominal.toString(), it.metode, it.status, it.catatanAdmin)
    }

    val billHeaders = listOf("KodeTagihan", "SantriNIS", "SantriNama", "Jenis", "Periode", "Nominal", "Terbayar", "Status")
    fun billRows(list: List<StudentBill>): List<List<String>> = list.map {
        listOf("BL-${it.id}-${it.nis}", it.nis, it.santriNama, it.jenis, it.bulanPeriode, it.nominal.toString(), it.terbayar.toString(), it.status)
    }

    val zakatHeaders = listOf("Kode", "Tanggal", "Muzaki", "NoHp", "Kategori", "Jenis", "Nominal", "Metode")
    fun zakatRows(list: List<ZakatReceipt>): List<List<String>> = list.map {
        listOf(it.nomorTransaksi, it.tanggal, it.namaMuzaki, it.noHp, it.kategoriUtama, it.jenisZakat, it.nominal.toString(), it.metode)
    }

    val shodaqohHeaders = listOf("Kode", "Tanggal", "Donatur", "Kategori", "Peruntukan", "Nominal", "Metode")
    fun shodaqohRows(list: List<ShodaqohReceipt>): List<List<String>> = list.map {
        listOf(it.nomorTransaksi, it.tanggal, if (it.isAnonim) "Hamba Allah" else it.namaDonatur, it.kategori, it.peruntukan, it.nominal.toString(), it.metode)
    }

    val absensiHeaders = listOf("Kunci", "Tanggal", "Sesi", "SantriNIS", "SantriNama", "Kelas", "Status", "Keterangan", "Pencatat")
    fun absensiRows(list: List<Absensi>): List<List<String>> = list.map {
        listOf("${it.tanggal}_${it.sesi}_${it.nis}", it.tanggal, it.sesi, it.nis, it.santriNama, it.kelas, it.status, it.keterangan, it.pencatat)
    }

    val penilaianHeaders = listOf("Kunci", "Tanggal", "Periode", "SantriNIS", "SantriNama", "Adab", "Ibadah", "Akademik", "Hafalan", "Kebersihan", "RataRata", "Predikat", "Ustaz")
    fun penilaianRows(list: List<PenilaianSantri>): List<List<String>> = list.map {
        listOf("${it.periode}_${it.nis}", it.tanggal, it.periode, it.nis, it.santriNama, it.nilaiAdab.toString(), it.nilaiIbadah.toString(), it.nilaiAkademik.toString(), it.nilaiHafalan.toString(), it.nilaiKebersihan.toString(), it.rataRata.toString(), it.predikat, it.ustazNama)
    }

    val auditHeaders = listOf("EventKey", "Waktu", "Aktor", "Peran", "Modul", "Aksi", "Detail")
    fun auditRows(list: List<CloudAuditLog>): List<List<String>> = list.map {
        listOf(it.id, Formatters.nowTimestampLabel(), it.actorName, it.actorRole, it.modul, it.aksi, it.detail)
    }

    fun resolveWaliEmailsForNis(nis: String, cloudUsers: List<CloudUserProfile>): List<String> {
        val cleanNis = nis.trim()
        if (cleanNis.isBlank() || cleanNis.equals("ALUMNI", true) || cleanNis.equals("JAMAAH", true)) return emptyList()
        return cloudUsers
            .filter { u ->
                u.roleCode == UserRole.WALI_SANTRI.code &&
                    u.email.contains("@") &&
                    u.linkedSantriNis.split(",", ";", " ").any { it.trim().equals(cleanNis, ignoreCase = true) }
            }
            .map { it.email.trim() }
            .distinct()
    }
}
