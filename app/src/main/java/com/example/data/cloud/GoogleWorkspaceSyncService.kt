package com.example.data.cloud

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class SheetsPullResult(
    val tab: String,
    val rows: List<Map<String, String>>,
    val message: String = ""
)

data class WorkspaceDispatchResult(
    val ok: Boolean,
    val message: String,
    val deduplicated: Boolean = false
)

/**
 * HTTPS client for two-way Google Spreadsheet sync & real-time Gmail activity dispatch
 * via a user-configured Google Apps Script Web App URL (zero hardcoded URLs or tokens).
 */
object GoogleWorkspaceSyncService {

    private const val TIMEOUT_MS = 18_000

    fun isValidWebAppUrl(raw: String): Boolean {
        val url = raw.trim()
        return url.startsWith("https://script.google.com/") || url.startsWith("https://script.googleusercontent.com/")
    }

    suspend fun ping(webAppUrl: String, syncToken: String): WorkspaceDispatchResult = withContext(Dispatchers.IO) {
        if (!isValidWebAppUrl(webAppUrl)) {
            return@withContext WorkspaceDispatchResult(false, "URL Web App harus dimulai dengan https://script.google.com/")
        }
        runCatching {
            val payload = JSONObject().apply {
                put("action", "ping")
                put("token", syncToken.trim())
            }
            val respText = postJsonFollowingRedirects(webAppUrl.trim(), payload.toString())
            val obj = JSONObject(respText.ifBlank { "{}" })
            val ok = obj.optBoolean("ok", false)
            WorkspaceDispatchResult(ok, obj.optString("message", if (ok) "Koneksi Apps Script aktif" else "Gagal verifikasi"))
        }.getOrElse { e ->
            WorkspaceDispatchResult(false, e.message ?: "Gagal menghubungi Web App Apps Script")
        }
    }

    suspend fun upsertRows(
        webAppUrl: String,
        syncToken: String,
        tab: String,
        keyField: String,
        headers: List<String>,
        rows: List<List<String>>
    ): WorkspaceDispatchResult = withContext(Dispatchers.IO) {
        if (!isValidWebAppUrl(webAppUrl)) {
            return@withContext WorkspaceDispatchResult(false, "URL Web App belum dikonfigurasi.")
        }
        if (rows.isEmpty()) return@withContext WorkspaceDispatchResult(true, "Tidak ada baris untuk dikirim.")
        runCatching {
            val headerArr = JSONArray().apply { headers.forEach { put(it) } }
            val rowsArr = JSONArray().apply {
                rows.forEach { row ->
                    put(JSONArray().apply { row.forEach { put(it) } })
                }
            }
            val payload = JSONObject().apply {
                put("action", "upsert_rows")
                put("token", syncToken.trim())
                put("tab", tab)
                put("keyField", keyField)
                put("headers", headerArr)
                put("rows", rowsArr)
            }
            val respText = postJsonFollowingRedirects(webAppUrl.trim(), payload.toString())
            val obj = JSONObject(respText.ifBlank { "{}" })
            val ok = obj.optBoolean("ok", false)
            WorkspaceDispatchResult(
                ok = ok,
                message = obj.optString("message", if (ok) "Tab $tab tersinkron (${rows.size} baris)" else "Gagal sinkron tab $tab")
            )
        }.getOrElse { e ->
            WorkspaceDispatchResult(false, e.message ?: "Gagal kirim ke Sheets ($tab)")
        }
    }

    suspend fun deleteRow(
        webAppUrl: String,
        syncToken: String,
        tab: String,
        keyField: String,
        keyValue: String
    ): WorkspaceDispatchResult = withContext(Dispatchers.IO) {
        if (!isValidWebAppUrl(webAppUrl)) {
            return@withContext WorkspaceDispatchResult(false, "URL Web App belum dikonfigurasi.")
        }
        runCatching {
            val payload = JSONObject().apply {
                put("action", "delete_row")
                put("token", syncToken.trim())
                put("tab", tab)
                put("keyField", keyField)
                put("keyValue", keyValue)
            }
            val respText = postJsonFollowingRedirects(webAppUrl.trim(), payload.toString())
            val obj = JSONObject(respText.ifBlank { "{}" })
            WorkspaceDispatchResult(obj.optBoolean("ok", false), obj.optString("message", "Hapus baris selesai"))
        }.getOrElse { e ->
            WorkspaceDispatchResult(false, e.message ?: "Gagal menghapus baris di Sheets")
        }
    }

    suspend fun sendActivityEmail(
        webAppUrl: String,
        syncToken: String,
        eventKey: String,
        toEmail: String,
        recipientName: String,
        roleLabel: String,
        category: String,
        subject: String,
        summaryLines: List<Pair<String, String>>,
        archiveToSheet: Boolean = true
    ): WorkspaceDispatchResult = withContext(Dispatchers.IO) {
        if (!isValidWebAppUrl(webAppUrl)) {
            return@withContext WorkspaceDispatchResult(false, "URL Web App belum dikonfigurasi.")
        }
        val cleanEmail = toEmail.trim()
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return@withContext WorkspaceDispatchResult(false, "Email tujuan belum valid ($cleanEmail)")
        }
        runCatching {
            val detailsArr = JSONArray().apply {
                summaryLines.forEach { (k, v) ->
                    put(JSONObject().apply {
                        put("label", k)
                        put("value", v)
                    })
                }
            }
            val payload = JSONObject().apply {
                put("action", "send_activity_email")
                put("token", syncToken.trim())
                put("eventKey", eventKey.take(100))
                put("to", cleanEmail)
                put("recipientName", recipientName.take(100))
                put("roleLabel", roleLabel.take(60))
                put("category", category.take(60))
                put("subject", subject.take(140))
                put("details", detailsArr)
                put("archiveToSheet", archiveToSheet)
            }
            val respText = postJsonFollowingRedirects(webAppUrl.trim(), payload.toString())
            val obj = JSONObject(respText.ifBlank { "{}" })
            val ok = obj.optBoolean("ok", false)
            WorkspaceDispatchResult(
                ok = ok,
                message = obj.optString("message", if (ok) "Email terkirim ke $cleanEmail" else "Gagal kirim email"),
                deduplicated = obj.optBoolean("deduplicated", false)
            )
        }.getOrElse { e ->
            WorkspaceDispatchResult(false, e.message ?: "Gagal mengirim email aktivitas")
        }
    }

    suspend fun pullTab(
        webAppUrl: String,
        syncToken: String,
        tab: String
    ): Result<SheetsPullResult> = withContext(Dispatchers.IO) {
        if (!isValidWebAppUrl(webAppUrl)) {
            return@withContext Result.failure(IllegalArgumentException("URL Web App belum dikonfigurasi."))
        }
        runCatching {
            val sep = if (webAppUrl.contains("?")) "&" else "?"
            val fullUrl = "${webAppUrl.trim()}${sep}action=pull&tab=${URLEncoder.encode(tab, "UTF-8")}&token=${URLEncoder.encode(syncToken.trim(), "UTF-8")}"
            val respText = getFollowingRedirects(fullUrl)
            val obj = JSONObject(respText)
            if (!obj.optBoolean("ok", false)) {
                throw IllegalStateException(obj.optString("message", "Gagal tarik tab $tab"))
            }
            val headersArr = obj.optJSONArray("headers") ?: JSONArray()
            val headers = (0 until headersArr.length()).map { headersArr.optString(it) }
            val rowsArr = obj.optJSONArray("rows") ?: JSONArray()
            val parsedRows = mutableListOf<Map<String, String>>()
            for (i in 0 until rowsArr.length()) {
                val r = rowsArr.optJSONArray(i) ?: continue
                val map = linkedMapOf<String, String>()
                headers.forEachIndexed { colIdx, colName ->
                    map[colName] = r.optString(colIdx, "")
                }
                parsedRows.add(map)
            }
            SheetsPullResult(tab = tab, rows = parsedRows, message = obj.optString("message", "Berhasil menarik ${parsedRows.size} baris"))
        }
    }

    private fun postJsonFollowingRedirects(startUrl: String, body: String): String {
        var currentUrl = startUrl
        repeat(4) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                instanceFollowRedirects = false
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(body)
                writer.flush()
            }
            val code = conn.responseCode
            if (code in 301..308) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) throw IllegalStateException("Redirect tanpa Location ($code)")
                // Google Apps Script redirects POST responses to a GET URL on script.googleusercontent.com
                return getFollowingRedirects(location)
            }
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.let { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { br -> br.readText() } } ?: ""
            conn.disconnect()
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code: ${text.take(180)}")
            }
            return text
        }
        throw IllegalStateException("Terlalu banyak redirect dari Apps Script.")
    }

    private fun getFollowingRedirects(startUrl: String): String {
        var currentUrl = startUrl
        repeat(4) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                instanceFollowRedirects = false
                requestMethod = "GET"
            }
            val code = conn.responseCode
            if (code in 301..308) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) throw IllegalStateException("Redirect GET tanpa Location ($code)")
                currentUrl = location
            } else {
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val text = stream?.let { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { br -> br.readText() } } ?: ""
                conn.disconnect()
                if (code !in 200..299) {
                    throw IllegalStateException("HTTP $code: ${text.take(180)}")
                }
                return text
            }
        }
        throw IllegalStateException("Terlalu banyak redirect GET.")
    }

    /**
     * Ready-to-copy Google Apps Script (Code.gs) template for MY RIMUT.
     * Supports LockService, optional SYNC_TOKEN check, CacheService event deduplication,
     * auto tab creation, two-way upsert/pull, and formatted HTML Gmail notifications.
     */
    val APPS_SCRIPT_TEMPLATE: String = """
// Tempelkan ke Google Spreadsheet -> Ekstensi -> Apps Script (Code.gs)
// Deploy -> New deployment -> Web app -> Execute as: Me -> Who has access: Anyone
const SYNC_TOKEN = ''; // Opsional: isi sama dengan Token Rahasia di Pengaturan MY RIMUT

function jsonOut(obj) {
  return ContentService.createTextOutput(JSON.stringify(obj))
    .setMimeType(ContentService.MimeType.JSON);
}

function isAuthorized(token) {
  return !SYNC_TOKEN || String(token || '').trim() === SYNC_TOKEN;
}

function getOrCreateTab(ss, tabName, headers) {
  var sheet = ss.getSheetByName(tabName);
  if (!sheet) {
    sheet = ss.insertSheet(tabName);
  }
  if (sheet.getLastRow() === 0 && headers && headers.length > 0) {
    sheet.getRange(1, 1, 1, headers.length).setValues([headers]).setFontWeight('bold');
    sheet.setFrozenRows(1);
  }
  return sheet;
}

function doGet(e) {
  try {
    var p = e.parameter || {};
    if (!isAuthorized(p.token)) return jsonOut({ ok: false, message: 'Token rahasia tidak cocok.' });
    var tab = String(p.tab || '').trim();
    if (!tab) return jsonOut({ ok: false, message: 'Parameter tab wajib diisi.' });
    var ss = SpreadsheetApp.getActiveSpreadsheet();
    var sheet = ss.getSheetByName(tab);
    if (!sheet || sheet.getLastRow() <= 1) {
      return jsonOut({ ok: true, tab: tab, headers: [], rows: [], message: 'Tab kosong atau belum ada.' });
    }
    var values = sheet.getDataRange().getDisplayValues();
    return jsonOut({ ok: true, tab: tab, headers: values[0], rows: values.slice(1) });
  } catch (err) {
    return jsonOut({ ok: false, message: String(err) });
  }
}

function doPost(e) {
  var lock = LockService.getScriptLock();
  lock.waitLock(15000);
  try {
    var body = JSON.parse(e.postData.contents || '{}');
    if (!isAuthorized(body.token)) return jsonOut({ ok: false, message: 'Token rahasia tidak cocok.' });
    var ss = SpreadsheetApp.getActiveSpreadsheet();
    var action = body.action || '';

    if (action === 'ping') {
      return jsonOut({ ok: true, message: 'Terhubung ke ' + ss.getName() });
    }

    if (action === 'upsert_rows') {
      var tab = body.tab;
      var keyField = body.keyField;
      var headers = body.headers || [];
      var rows = body.rows || [];
      var sheet = getOrCreateTab(ss, tab, headers);
      var existing = sheet.getDataRange().getValues();
      var headerRow = existing.length > 0 ? existing[0] : headers;
      var keyIdx = headerRow.indexOf(keyField);
      if (keyIdx < 0) keyIdx = 0;

      var rowIndexByKey = {};
      for (var i = 1; i < existing.length; i++) {
        rowIndexByKey[String(existing[i][keyIdx]).trim()] = i + 1;
      }

      var updated = 0, inserted = 0;
      rows.forEach(function(r) {
        var k = String(r[keyIdx] || '').trim();
        if (!k) return;
        if (rowIndexByKey[k]) {
          sheet.getRange(rowIndexByKey[k], 1, 1, r.length).setValues([r]);
          updated++;
        } else {
          sheet.appendRow(r);
          inserted++;
        }
      });
      return jsonOut({ ok: true, message: tab + ': +' + inserted + ' baru, ' + updated + ' diperbarui.' });
    }

    if (action === 'delete_row') {
      var sheetDel = ss.getSheetByName(body.tab);
      if (!sheetDel) return jsonOut({ ok: true, message: 'Tab belum ada.' });
      var vals = sheetDel.getDataRange().getValues();
      var kIdx = vals[0].indexOf(body.keyField);
      if (kIdx < 0) kIdx = 0;
      for (var j = vals.length - 1; j >= 1; j--) {
        if (String(vals[j][kIdx]).trim() === String(body.keyValue).trim()) {
          sheetDel.deleteRow(j + 1);
          return jsonOut({ ok: true, message: 'Baris dihapus.' });
        }
      }
      return jsonOut({ ok: true, message: 'Kunci tidak ditemukan.' });
    }

    if (action === 'send_activity_email') {
      var eventKey = String(body.eventKey || '');
      var cache = CacheService.getScriptCache();
      if (eventKey && cache.get('ev_' + eventKey)) {
        return jsonOut({ ok: true, deduplicated: true, message: 'Event sudah pernah dikirim.' });
      }

      var details = body.details || [];
      var rowsHtml = details.map(function(d) {
        return '<tr><td style="padding:6px 10px;border:1px solid #ddd;color:#555;font-weight:bold;">' +
          escapeHtml(d.label) + '</td><td style="padding:6px 10px;border:1px solid #ddd;color:#111;">' +
          escapeHtml(d.value) + '</td></tr>';
      }).join('');

      var htmlBody = '<div style="font-family:sans-serif;max-width:560px;margin:auto;border:1px solid #e2dfd7;border-radius:12px;overflow:hidden;">' +
        '<div style="background:#0B4F3A;color:#fff;padding:16px 20px;border-bottom:3px solid #D4AF37;">' +
        '<h2 style="margin:0;font-size:18px;">MY RIMUT • Riyadlul Muttaqien</h2>' +
        '<p style="margin:4px 0 0;font-size:12px;color:#E6F4EE;">' + escapeHtml(body.category || 'Notifikasi Aktivitas') + '</p></div>' +
        '<div style="padding:18px 20px;">' +
        '<p style="margin-top:0;">Assalamu\'alaikum <b>' + escapeHtml(body.recipientName || 'Pengguna') + '</b> (' + escapeHtml(body.roleLabel || '') + '),</p>' +
        '<p style="color:#333;">Berikut arsip aktivitas terbaru yang tercatat otomatis dari aplikasi MY RIMUT:</p>' +
        '<table style="width:100%;border-collapse:collapse;margin:12px 0;">' + rowsHtml + '</table>' +
        '<p style="font-size:11px;color:#777;margin-top:16px;">Email ini dikirim otomatis ke akun Gmail terkait agar penyimpanan cloud utama tetap ringan dan aman.</p>' +
        '</div></div>';

      MailApp.sendEmail({
        to: body.to,
        subject: '[MY RIMUT] ' + (body.subject || 'Aktivitas Baru'),
        htmlBody: htmlBody
      });

      if (body.archiveToSheet !== false) {
        var arsip = getOrCreateTab(ss, 'ArsipAktivitas', ['EventKey', 'Waktu', 'Kategori', 'Peran', 'EmailTujuan', 'Penerima', 'Subjek', 'Ringkasan']);
        var summaryStr = details.map(function(d) { return d.label + ': ' + d.value; }).join(' | ');
        arsip.appendRow([eventKey, new Date().toISOString(), body.category || '', body.roleLabel || '', body.to, body.recipientName || '', body.subject || '', summaryStr]);
      }

      if (eventKey) cache.put('ev_' + eventKey, '1', 21600);
      return jsonOut({ ok: true, message: 'Email terkirim ke ' + body.to });
    }

    return jsonOut({ ok: false, message: 'Aksi tidak dikenali: ' + action });
  } catch (err) {
    return jsonOut({ ok: false, message: String(err) });
  } finally {
    lock.releaseLock();
  }
}

function escapeHtml(s) {
  return String(s || '').replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
}
""".trimIndent()
}
