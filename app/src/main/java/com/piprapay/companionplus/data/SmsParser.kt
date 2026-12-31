package com.piprapay.companionplus.data

/**
 * Client-side field extraction for the card UI (amount / payer / TrxID).
 * The server remains the authority — this only powers display and lets the
 * user sanity-check a capture before it syncs.
 */
object SmsParser {

    private val AMOUNT = Regex("""(?:Tk\.?|BDT|৳)\s*:?\s*([\d,]+(?:\.\d+)?)""", RegexOption.IGNORE_CASE)
    private val AMOUNT_TRAILING = Regex("""([\d,]+(?:\.\d+)?)\s*Tk\b""", RegexOption.IGNORE_CASE)
    private val TRX = Regex("""(?:TrxID|Trx ID|TxnID|Txn ID|TxID|Transaction ID|TrxId)\s*[:\s]*([A-Z0-9]{6,})""", RegexOption.IGNORE_CASE)
    private val PAYER = Regex("""\b(01[3-9]\d{8})\b""")

    fun parse(message: String): Parsed = Parsed(
        amount = (AMOUNT.find(message) ?: AMOUNT_TRAILING.find(message))?.groupValues?.get(1),
        trxId = TRX.find(message)?.groupValues?.get(1),
        payerNumber = PAYER.find(message)?.groupValues?.get(1),
    )
}

data class Parsed(val amount: String?, val trxId: String?, val payerNumber: String?)
