package com.example.data

import com.example.crypto.EncryptionManager
import com.example.crypto.TotpGenerator
import kotlinx.coroutines.flow.Flow
import javax.crypto.spec.SecretKeySpec

class ChatRepository(private val database: AppDatabase) {

    private val contactDao = database.contactDao()
    private val messageDao = database.messageDao()
    private val settingDao = database.settingDao()

    val allContacts: Flow<List<Contact>> = contactDao.getAllContacts()

    fun getMessagesForContact(contactId: Int): Flow<List<Message>> =
        messageDao.getMessagesForContactFlow(contactId)

    // Check if the user is registered with a Google Authenticator TOTP Secret
    suspend fun getTotpSecret(): String? {
        return settingDao.getSettingValue("totp_secret")
    }

    // Register a brand new TOTP secret in settings
    suspend fun registerTotpSecret(secret: String) {
        settingDao.insertSetting(AppSetting("totp_secret", secret))
        settingDao.insertSetting(AppSetting("is_registered", "true"))
    }

    // Core encrypted message sending
    suspend fun sendEncryptedMessage(contactId: Int, senderName: String, plainText: String, attachmentType: String = "TEXT", attachmentData: String = ""): Message? {
        val contact = contactDao.getContactById(contactId) ?: return null
        
        // Derive AES Key using standard EncryptionManager
        val derivedKey = EncryptionManager.deriveKey(contact.sharedSecret)
        
        // Encrypt the plain text content
        val payload = EncryptionManager.encrypt(plainText, derivedKey)
        
        val message = Message(
            contactId = contactId,
            senderName = senderName,
            isIncoming = false,
            cipherText = payload.cipherText,
            iv = payload.iv,
            timestamp = System.currentTimeMillis(),
            isRead = true,
            attachmentType = attachmentType,
            attachmentData = attachmentData
        )
        
        messageDao.insertMessage(message)
        return message
    }

    // Insertion of received (incoming) encrypted messages
    suspend fun receiveEncryptedMessage(contactId: Int, senderName: String, plainText: String, attachmentType: String = "TEXT", attachmentData: String = "") {
        val contact = contactDao.getContactById(contactId) ?: return
        val derivedKey = EncryptionManager.deriveKey(contact.sharedSecret)
        val payload = EncryptionManager.encrypt(plainText, derivedKey)

        val message = Message(
            contactId = contactId,
            senderName = senderName,
            isIncoming = true,
            cipherText = payload.cipherText,
            iv = payload.iv,
            timestamp = System.currentTimeMillis(),
            isRead = false,
            attachmentType = attachmentType,
            attachmentData = attachmentData
        )
        messageDao.insertMessage(message)
    }

    // Helper to decrypt a package inside Composable/ViewModel
    fun decryptMessage(message: Message, sharedSecret: String): String {
        val derivedKey = EncryptionManager.deriveKey(sharedSecret)
        return EncryptionManager.decrypt(message.cipherText, message.iv, derivedKey)
    }

    // Establish full seed data upon first startup
    suspend fun initializeDummyContactsIfEmpty() {
        // Query database to see if we have seeded contacts yet
        contactDao.getAllContacts().collect { list ->
            if (list.isEmpty()) {
                // Pre-populate with standard safe contacts
                val self = Contact(
                    name = "Safe Self",
                    avatarColorHex = "0xFF1E88E5",
                    publicKey = "g^x mod p (DH Self)",
                    sharedSecret = "SessionSecretMasterKey1029",
                    isSelf = true,
                    status = "Ready"
                )
                contactDao.insertContact(self)

                val alice = Contact(
                    name = "Alice (Crypto Specialist)",
                    avatarColorHex = "0xFFE91E63",
                    publicKey = "RSA-PUB-38A9F1B2",
                    sharedSecret = "AliceSharedSecretA481B92",
                    isSelf = false,
                    status = "Online"
                )
                val aliceId = contactDao.insertContact(alice).toInt()

                // Welcome message from Alice
                receiveEncryptedMessage(
                    contactId = aliceId,
                    senderName = "Alice",
                    plainText = "Hey! I've established our secure e2e channel. Send me any ciphertext, drawing, or voice memo!"
                )

                val bob = Contact(
                    name = "Bob (Security Analyst)",
                    avatarColorHex = "0xFF00ATC9",
                    publicKey = "RSA-PUB-99B7D1A2",
                    sharedSecret = "BobSharedSecretD992F23",
                    isSelf = false,
                    status = "Online"
                )
                val bobId = contactDao.insertContact(bob).toInt()
                receiveEncryptedMessage(
                    contactId = bobId,
                    senderName = "Bob",
                    plainText = "Hello from Bob. All our text transmissions are locked with 128-bit AES-GCM tags."
                )

                val echoBot = Contact(
                    name = "Cosmic Cryptoloop Bot",
                    avatarColorHex = "0xFF9C27B0",
                    publicKey = "LOOPBACK-KEY-FFCC",
                    sharedSecret = "LoopbackKeyShared49",
                    isSelf = false,
                    status = "Active Live"
                )
                val echoId = contactDao.insertContact(echoBot).toInt()
                receiveEncryptedMessage(
                    contactId = echoId,
                    senderName = "Cosmic Cryptoloop Bot",
                    plainText = "I am a loopback cryptographic validator! Anything you send me, I will immediately echo back encrypted so you can inspect decrypt outputs."
                )
            }
        }
    }

    suspend fun clearAllData() {
        messageDao.deleteAllMessages()
        contactDao.deleteAllContacts()
        settingDao.deleteSetting("totp_secret")
        settingDao.deleteSetting("is_registered")
    }
}
