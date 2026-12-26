package com.example.data.cloud

import com.example.data.local.MyRimutDatabase
import com.example.data.model.Santri
import kotlinx.coroutines.flow.first

/**
 * Idempotent real-time hydrator that merges Firestore operational records into local Room tables.
 * Preserves local auto-increment IDs and resolves cross-device santriId/kitabId by natural keys (NIS / namaKitab).
 */
class CloudHydrator(private val db: MyRimutDatabase) {
    private val edu = db.educationDao()
    private val fin = db.financeDao()
    private val sys = db.dakwahSystemDao()

    suspend fun syncPengumuman(records: List<CloudOperationalRecord>) {
        if (records.isEmpty()) return
        val existing = sys.getAllPengumuman().first()
        records.forEach { rec ->
            val mapped = CloudPayloadMapper.toPengumuman(rec) ?: return@forEach
            val match = existing.firstOrNull {
                it.judul.equals(mapped.judul, ignoreCase = true) && it.tanggal == mapped.tanggal
            }
            if (match == null) {
                sys.insertPengumuman(mapped)
            } else if (match.isi != mapped.isi || match.targetPenerima != mapped.targetPenerima || match.status != mapped.status) {
                sys.insertPengumuman(mapped.copy(id = match.id))
            }
        }
    }

    suspend fun syncKegiatan(records: List<CloudOperationalRecord>) {
        if (records.isEmpty()) return
        val existing = sys.getAllKegiatan().first()
        records.forEach { rec ->
            val mapped = CloudPayloadMapper.toKegiatan(rec) ?: return@forEach
            val match = existing.firstOrNull {
                it.namaKegiatan.equals(mapped.namaKegiatan, ignoreCase = true) && it.tanggal == mapped.tanggal
            }
            if (match == null) {
                sys.insertKegiatan(mapped)
            } else if (match.waktu != mapped.waktu || match.lokasi != mapped.lokasi || match.deskripsi != mapped.deskripsi || match.peserta != mapped.peserta || match.status != mapped.status) {
                sys.insertKegiatan(mapped.copy(id = match.id))
            }
        }
    }

    suspend fun syncQuotes(records: List<CloudOperationalRecord>) {
        if (records.isEmpty()) return
        val existing = sys.getAllQuotes().first()
        records.forEach { rec ->
            val mapped = CloudPayloadMapper.toQuote(rec) ?: return@forEach
            val match = existing.firstOrNull {
                it.judul.equals(mapped.judul, ignoreCase = true) && it.tanggal == mapped.tanggal
            }
            if (match == null) {
                sys.insertQuote(mapped)
            } else if (
                match.kutipan != mapped.kutipan ||
                match.sumber != mapped.sumber ||
                match.referensi != mapped.referensi ||
                match.penjelasan != mapped.penjelasan ||
                match.templateId != mapped.templateId ||
                (mapped.imageUri.isNotBlank() && match.imageUri != mapped.imageUri)
            ) {
                sys.insertQuote(
                    mapped.copy(
                        id = match.id,
                        isFavorite = match.isFavorite,
                        imageUri = mapped.imageUri.ifBlank { match.imageUri }
                    )
                )
            }
        }
    }

    suspend fun syncArticles(records: List<CloudOperationalRecord>) {
        if (records.isEmpty()) return
        val existing = sys.getAllArticles().first()
        records.forEach { rec ->
            val mapped = CloudPayloadMapper.toArticle(rec) ?: return@forEach
            val match = existing.firstOrNull {
                it.judul.equals(mapped.judul, ignoreCase = true) &&
                    it.tanggalPublikasi == mapped.tanggalPublikasi
            }
            if (match == null) {
                sys.insertArticle(mapped)
            } else if (
                match.isi != mapped.isi ||
                match.kategori != mapped.kategori ||
                match.referensi != mapped.referensi ||
                match.isWeekly != mapped.isWeekly ||
                match.status != mapped.status
            ) {
                sys.insertArticle(
                    mapped.copy(
                        id = match.id,
                        isFavorite = match.isFavorite
                    )
                )
            }
        }
    }

    suspend fun syncKitab(records: List<CloudOperationalRecord>) {
        if (records.isEmpty()) return
        val existing = edu.getAllKitab().first()
        records.forEach { rec ->
            val mapped = CloudPayloadMapper.toKitab(rec) ?: return@forEach
            val match = existing.firstOrNull {
                it.namaKitab.equals(mapped.namaKitab, ignoreCase = true) &&
                    it.bidang.equals(mapped.bidang, ignoreCase = true)
            }
            if (match == null) {
                edu.insertKitab(mapped)
            } else if (match.jadwal != mapped.jadwal || match.ustazPengampu != mapped.ustazPengampu || match.kelompokKajian != mapped.kelompokKajian || match.isActive != mapped.isActive) {
                edu.insertKitab(mapped.copy(id = match.id))
            }
        }
    }

    suspend fun syncMateri(records: List<CloudOperationalRecord>) {
        if (records.isEmpty()) return
        val kitabs = edu.getAllKitab().first()
        val existing = edu.getAllMateriKajian().first()
        records.forEach { rec ->
            val kitabNamaFromJson = runCatching { org.json.JSONObject(rec.payloadJson).optString("kitabNama") }.getOrDefault("").ifBlank { rec.category }
            val resolvedKitabId = kitabs.firstOrNull { it.namaKitab.equals(kitabNamaFromJson, ignoreCase = true) }?.id ?: 0
            val mapped = CloudPayloadMapper.toMateri(rec, resolvedKitabId) ?: return@forEach
            val match = existing.firstOrNull {
                it.kitabNama.equals(mapped.kitabNama, ignoreCase = true) &&
                    it.judulMateri.equals(mapped.judulMateri, ignoreCase = true) &&
                    it.tanggal == mapped.tanggal
            }
            if (match == null) {
                edu.insertMateriKajian(mapped)
            } else if (match.ringkasan != mapped.ringkasan || match.progresPersen != mapped.progresPersen) {
                edu.insertMateriKajian(mapped.copy(id = match.id))
            }
        }
    }

    suspend fun syncRekening(records: List<CloudOperationalRecord>) {
        if (records.isEmpty()) return
        val existing = fin.getAllRekening().first()
        records.forEach { rec ->
            val mapped = CloudPayloadMapper.toRekening(rec) ?: return@forEach
            val cleanNo = mapped.nomorRekening.filter { it.isDigit() }
            val match = existing.firstOrNull {
                it.nomorRekening.filter { c -> c.isDigit() } == cleanNo &&
                    it.namaBank.equals(mapped.namaBank, ignoreCase = true)
            }
            if (match == null) {
                fin.insertRekening(mapped)
            } else if (match.atasNama != mapped.atasNama || match.peruntukan != mapped.peruntukan || match.catatan != mapped.catatan || match.isActive != mapped.isActive) {
                fin.insertRekening(
                    mapped.copy(
                        id = match.id,
                        saldoTercatat = maxOf(match.saldoTercatat, mapped.saldoTercatat)
                    )
                )
            }
        }
    }

    suspend fun syncBills(records: List<CloudOperationalRecord>, currentSantri: List<Santri>) {
        if (records.isEmpty()) return
        val allSantri = currentSantri.ifEmpty { edu.getAllSantri().first() }
        val existing = fin.getAllBills().first()
        records.forEach { rec ->
            val resolvedSantriId = allSantri.firstOrNull { it.nis.equals(rec.santriNis, ignoreCase = true) }?.id ?: 0
            val mapped = CloudPayloadMapper.toBill(rec, resolvedSantriId) ?: return@forEach
            val match = existing.firstOrNull {
                it.nis.equals(mapped.nis, ignoreCase = true) &&
                    it.bulanPeriode.equals(mapped.bulanPeriode, ignoreCase = true) &&
                    it.judulTagihan.equals(mapped.judulTagihan, ignoreCase = true)
            }
            if (match == null) {
                fin.insertBill(mapped)
            } else if (
                match.santriId != resolvedSantriId && resolvedSantriId > 0 ||
                match.terbayar != mapped.terbayar ||
                match.status != mapped.status ||
                match.statusVerifikasi != mapped.statusVerifikasi ||
                match.nominal != mapped.nominal ||
                match.catatanPembayaran != mapped.catatanPembayaran
            ) {
                fin.insertBill(
                    mapped.copy(
                        id = match.id,
                        santriId = if (resolvedSantriId > 0) resolvedSantriId else match.santriId,
                        buktiBayarUri = mapped.buktiBayarUri.ifBlank { match.buktiBayarUri }
                    )
                )
            }
        }
    }

    suspend fun syncPenilaian(records: List<CloudOperationalRecord>, currentSantri: List<Santri>) {
        if (records.isEmpty()) return
        val allSantri = currentSantri.ifEmpty { edu.getAllSantri().first() }
        val existing = edu.getAllPenilaianSantri().first()
        records.forEach { rec ->
            val resolvedSantriId = allSantri.firstOrNull { it.nis.equals(rec.santriNis, ignoreCase = true) }?.id ?: 0
            val mapped = CloudPayloadMapper.toPenilaian(rec, resolvedSantriId) ?: return@forEach
            val match = existing.firstOrNull {
                it.nis.equals(mapped.nis, ignoreCase = true) &&
                    it.periode.equals(mapped.periode, ignoreCase = true)
            }
            if (match == null) {
                edu.insertPenilaianSantri(mapped)
            } else if (
                (resolvedSantriId > 0 && match.santriId != resolvedSantriId) ||
                match.rataRata != mapped.rataRata ||
                match.predikat != mapped.predikat ||
                match.catatanUstaz != mapped.catatanUstaz ||
                match.tindakLanjut != mapped.tindakLanjut
            ) {
                edu.insertPenilaianSantri(
                    mapped.copy(
                        id = match.id,
                        santriId = if (resolvedSantriId > 0) resolvedSantriId else match.santriId
                    )
                )
            }
        }
    }

    suspend fun syncHafalan(records: List<CloudOperationalRecord>, currentSantri: List<Santri>) {
        if (records.isEmpty()) return
        val allSantri = currentSantri.ifEmpty { edu.getAllSantri().first() }
        val kitabs = edu.getAllKitab().first()
        val existing = edu.getAllHafalanKitab().first()
        records.forEach { rec ->
            val resolvedSantriId = allSantri.firstOrNull { it.nis.equals(rec.santriNis, ignoreCase = true) }?.id ?: 0
            val kitabNamaFromJson = runCatching { org.json.JSONObject(rec.payloadJson).optString("kitabNama") }.getOrDefault("")
            val resolvedKitabId = kitabs.firstOrNull { it.namaKitab.equals(kitabNamaFromJson, ignoreCase = true) }?.id ?: 0
            val mapped = CloudPayloadMapper.toHafalan(rec, resolvedSantriId, resolvedKitabId) ?: return@forEach
            val match = existing.firstOrNull {
                it.nis.equals(mapped.nis, ignoreCase = true) &&
                    it.kitabNama.equals(mapped.kitabNama, ignoreCase = true) &&
                    it.babBagian.equals(mapped.babBagian, ignoreCase = true) &&
                    it.tanggalSetoran == mapped.tanggalSetoran
            }
            if (match == null) {
                edu.insertHafalanKitab(mapped)
            } else if (match.nilai != mapped.nilai || match.status != mapped.status || match.catatan != mapped.catatan) {
                edu.insertHafalanKitab(
                    mapped.copy(
                        id = match.id,
                        santriId = if (resolvedSantriId > 0) resolvedSantriId else match.santriId,
                        kitabId = if (resolvedKitabId > 0) resolvedKitabId else match.kitabId
                    )
                )
            }
        }
    }

    suspend fun syncKirimanUang(records: List<CloudOperationalRecord>, currentSantri: List<Santri>) {
        if (records.isEmpty()) return
        val allSantri = currentSantri.ifEmpty { edu.getAllSantri().first() }
        val existing = fin.getAllKirimanUang().first()
        records.forEach { rec ->
            val resolvedSantriId = allSantri.firstOrNull { it.nis.equals(rec.santriNis, ignoreCase = true) }?.id ?: 0
            val mapped = CloudPayloadMapper.toKiriman(rec, resolvedSantriId) ?: return@forEach
            val match = existing.firstOrNull {
                it.nomorKiriman.equals(mapped.nomorKiriman, ignoreCase = true)
            }
            if (match == null) {
                fin.insertKirimanUang(mapped)
            } else if (
                match.status != mapped.status ||
                match.verifikasiOleh != mapped.verifikasiOleh ||
                match.catatanAdmin != mapped.catatanAdmin ||
                (resolvedSantriId > 0 && match.santriId != resolvedSantriId)
            ) {
                fin.insertKirimanUang(
                    mapped.copy(
                        id = match.id,
                        santriId = if (resolvedSantriId > 0) resolvedSantriId else match.santriId,
                        waliUserId = match.waliUserId,
                        rekeningId = match.rekeningId,
                        buktiUri = mapped.buktiUri.ifBlank { match.buktiUri }
                    )
                )
            }
        }
    }
}
