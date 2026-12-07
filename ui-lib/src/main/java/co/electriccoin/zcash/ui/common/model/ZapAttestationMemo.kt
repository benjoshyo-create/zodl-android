package co.electriccoin.zcash.ui.common.model

/**
 * A ZAP1 or legacy NSM1 marker in a memo already decrypted by the wallet.
 *
 * The wire type is a two-digit lowercase hexadecimal byte, followed by a 32-byte payload hash
 * encoded as 64 lowercase hexadecimal characters. Type 09 carries a Merkle root rather than a
 * leaf hash. See Frontier-Compute/zap1 ONCHAIN_PROTOCOL.md, version 3.0.0, and issue #2172.
 *
 * Recognition only classifies the memo text. It does not verify the event claim, a Merkle proof,
 * or a root's binding to a Zcash transaction. No external lookup is needed to render the card.
 */
data class ZapAttestationMemo(
    val protocol: Protocol,
    val eventType: String,
    val payloadHash: String,
) {
    enum class Protocol {
        ZAP1,
        NSM1
    }

    companion object {
        private val MEMO_PATTERN = Regex("^(ZAP1|NSM1):([0-9a-f]{2}):([0-9a-f]{64})$")

        /** Returns null for ordinary or malformed memos so their existing rendering is preserved. */
        fun parse(memo: String): ZapAttestationMemo? {
            val match = MEMO_PATTERN.matchEntire(memo.trim()) ?: return null
            val (prefix, type, hash) = match.destructured
            return ZapAttestationMemo(
                protocol = Protocol.valueOf(prefix),
                eventType = type,
                payloadHash = hash
            )
        }
    }
}
