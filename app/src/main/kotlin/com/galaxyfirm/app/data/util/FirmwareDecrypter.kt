package com.galaxyfirm.app.data.util

import com.galaxyfirm.app.common.util.Tools

object FirmwareDecrypter {

    private val YEARS_NARROW = listOf("Z", "Y", "X", "W", "V")
    private val YEARS_EXTENDED = ('A'..'Z').map { it.toString() }

    private val VERSIONS_NARROW = listOf("D", "C", "E", "B", "F", "A", "G", "H")
    private val VERSIONS_EXTENDED = ('A'..'Z').map { it.toString() }

    private val MONTHS = ('A'..'L').map { it.toString() }

    private val MINORS_NARROW = ('1'..'9').map { it.toString() } +
            ('A'..'F').map { it.toString() }
    private val MINORS_EXTENDED = ('1'..'9').map { it.toString() } +
            ('A'..'Z').map { it.toString() }

    private val REVISIONS = ('1'..'9').map { it.toString() } +
            ('A'..'Z').map { it.toString() }

    // Common international AP carriers. The newest firmware for a region is
    // published on that region's standard AP carrier (captured from the official
    // firmware), so this set plus the derived carrier reliably covers the latest.
    private val FALLBACK_AP_CARRIERS = listOf(
        "XXU", "XXS", "XXV", "OXA", "OXE", "OXF", "OXI", "OXM", "OLB"
    )

    /**
     * Full carrier code list used by SamsungDecrypter's native brute-forcer.
     * Only used in the extended phase to crack hashes whose AP carrier differs
     * from the ones derived from the official firmware.
     */
    private val ALL_CARRIERS = listOf(
        "XXU", "XXS", "XXV", "OXM", "OXA", "OXE", "OXF", "OXI", "OLM", "OLE",
        "OJM", "OWO", "ODM", "OYM", "OYN", "OYV", "OZS", "OKR", "OPS",
        "ACR", "AFG", "AFR", "AIO", "ANC", "ATR", "ATT", "BKD", "BNG", "BOG",
        "BRI", "BVO", "BVT", "CAC", "CAU", "CCT", "CHA", "CHC", "CHE", "CHL",
        "CHN", "CHO", "CHT", "CHX", "CPW", "DKR", "DSA", "DSG", "ECT", "EGY",
        "EUX", "EUY", "FFL", "FKR", "FWD", "GCF", "GLB", "GTO", "IFF", "III",
        "ILI", "ILL", "ILO", "ILP", "INS", "JFF", "JJI", "JLI", "KKK", "KSA",
        "LAO", "LCC", "LFJ", "LFL", "LII", "LJL", "LLF", "LLI", "LLL", "LLZ",
        "LRA", "LYS", "MEO", "MET", "MID", "MOB", "MOT", "MSR", "MWD", "NBS",
        "NPB", "NPL", "PAK", "PKD", "PLS", "PRT", "QTR", "SEK", "SER", "SFR",
        "SIM", "SIN", "SKZ", "SLK", "SMA", "SOZ", "STH", "SWC", "TEL", "TGY",
        "THL", "TMB", "TMK", "TOP", "TSE", "TSF", "TSG", "TSH", "TSI", "TSJ",
        "TUN", "TUR", "USC", "VAU", "VFL", "VIL", "VIP", "VJJ", "VJL", "VLF",
        "VLI", "VLL", "VLZ", "VZW", "WWA", "WWC", "WWD", "XAA", "XAG", "XAR",
        "XFA", "XFE", "XFV", "XID", "XME", "XNZ", "XPO", "XSA", "XSG", "XSP",
        "XTC", "ZLI", "ZLL", "ZTA", "ZTM", "ZTO", "ZTR", "ZVV", "ZZI"
    )

    /**
     * Decrypts all MD5 hashes from the test firmware list at once by scanning
     * candidates in a single pass, then returns the newest decrypted firmware.
     *
     * Strategy: build a candidate once, check it against ALL target hashes (O(1)
     * per check), rather than running a separate brute-force per hash.
     *
     * @param hashes        list of MD5 hex strings from version.test.xml
     * @param officialFirmware  latest official firmware triplet for carrier extraction
     * @param modelCode     model code without prefix, e.g. "A366B"
     * @return newest decrypted firmware triplet, or null if none found
     */
    fun decryptLatest(
        hashes: List<String>,
        officialFirmware: String,
        modelCode: String
    ): String? {
        val md5Hashes = hashes.filter { it.length == 32 }.toHashSet()
        if (md5Hashes.isEmpty()) return null

        val (apCarriers, cscCarrier) = extractCarriers(officialFirmware, modelCode)
        val cracked = mutableMapOf<String, String>()

        // Phase 1: carriers derived from official firmware, recent build codes.
        // Fast path (<1s). The newest firmware always has the highest build code
        // on the main AP carrier, so this alone resolves the latest in practice.
        scanCandidates(md5Hashes, modelCode, apCarriers, cscCarrier,
            VERSIONS_NARROW, YEARS_NARROW, MINORS_NARROW, cracked)

        // Phase 2 (fallback): only when the derived carriers matched nothing.
        // Scans the full carrier list for test builds published under an AP
        // carrier unrelated to the official firmware.
        if (cracked.isEmpty()) {
            scanCandidates(md5Hashes, modelCode, ALL_CARRIERS, cscCarrier,
                VERSIONS_NARROW, YEARS_NARROW, MINORS_NARROW, cracked)
        }

        // Phase 3 (last resort): exhaustive build codes on the derived carriers
        // for models whose builds fall outside the recent ranges entirely. Kept
        // to the derived carriers (not the full list) to bound the search space.
        if (cracked.isEmpty()) {
            scanCandidates(md5Hashes, modelCode, apCarriers, cscCarrier,
                VERSIONS_EXTENDED, YEARS_EXTENDED, MINORS_EXTENDED, cracked)
        }

        if (cracked.isEmpty()) return null

        return cracked.values.maxWithOrNull { a, b -> compareRecency(a, b) }
    }

    /**
     * Orders two firmware triplets by recency. Primary key is the 4-char build
     * code (version, year, month, minor); ties break on the revision digit so a
     * higher rebuild of the same build sorts as newer.
     */
    private fun compareRecency(a: String, b: String): Int {
        val shortA = Tools.getShortBuildInfo(a)
        val shortB = Tools.getShortBuildInfo(b)
        if (shortA.isEmpty()) return -1
        if (shortB.isEmpty()) return 1

        val buildCmp = compareBuildCodes(shortA, shortB)
        if (buildCmp != 0) return buildCmp

        val revA = revisionChar(a)
        val revB = revisionChar(b)
        return revA.compareTo(revB)
    }

    private fun revisionChar(firmware: String): Char {
        val full = Tools.getBuildInfo(firmware)
        return if (full.length >= 2) full[1] else ' '
    }

    private fun scanCandidates(
        targets: Set<String>,
        modelCode: String,
        apCarriers: List<String>,
        cscCarrier: String,
        versions: List<String>,
        years: List<String>,
        minors: List<String>,
        result: MutableMap<String, String>
    ) {
        val remaining = targets.toHashSet()
        outer@ for (apCarrier in apCarriers) {
            for (rev in REVISIONS) {
                for (ver in versions) {
                    for (year in years) {
                        for (month in MONTHS) {
                            for (minor in minors) {
                                val buildCode = "$ver$year$month$minor"
                                val ap = "$modelCode$apCarrier$rev$buildCode"
                                val csc = "$modelCode$cscCarrier$rev$buildCode"
                                val candidate = "$ap/$csc/$ap"
                                val hash = Tools.getMD5Hash(candidate)
                                if (hash in remaining) {
                                    result[hash] = candidate
                                    remaining.remove(hash)
                                    if (remaining.isEmpty()) break@outer
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun compareBuildCodes(a: String, b: String): Int {
        if (a.length < 4 || b.length < 4) return a.compareTo(b)
        for (i in 0..3) {
            val cmp = a[i].compareTo(b[i])
            if (cmp != 0) return cmp
        }
        return 0
    }

    private fun extractCarriers(
        officialFirmware: String,
        modelCode: String
    ): Pair<List<String>, String> {
        if (officialFirmware.isBlank()) {
            return Pair(FALLBACK_AP_CARRIERS, "OXM")
        }

        val parts = officialFirmware.split("/")
        val apCarriers = linkedSetOf<String>()
        var cscCarrier = "OXM"

        for ((idx, part) in parts.withIndex()) {
            if (part.startsWith(modelCode) && part.length >= modelCode.length + 3) {
                val carrier = part.substring(modelCode.length, modelCode.length + 3)
                if (carrier.all { it.isUpperCase() }) {
                    when (idx) {
                        0, 2 -> apCarriers.add(carrier)
                        1 -> cscCarrier = carrier
                    }
                }
            }
        }

        apCarriers.addAll(FALLBACK_AP_CARRIERS)
        return Pair(apCarriers.toList(), cscCarrier)
    }
}
