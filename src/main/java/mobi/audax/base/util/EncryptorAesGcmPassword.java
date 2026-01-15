package mobi.audax.base.util;


import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import mobi.audax.base.config.SystemProperties;

/**
 * AES-GCM inputs - 12 bytes IV, need the same IV and secret keys for encryption and decryption.
 * <p>
 * The output consist of iv, password's salt, encrypted content and auth tag in the following format:
 * output = byte[] {i i i s s s c c c c c c ...}
 * <p>
 * i = IV bytes
 * s = Salt bytes
 * c = content bytes (encrypted content)
 */
@Component
public class EncryptorAesGcmPassword {

	@Autowired
	private  SystemProperties properties;
	
    private  final String ENCRYPT_ALGO = "AES/GCM/NoPadding";

    private  final int TAG_LENGTH_BIT = 128; // must be one of {128, 120, 112, 104, 96}
    private  final int IV_LENGTH_BYTE = 12;
    private  final int SALT_LENGTH_BYTE = 16;
    private  final Charset UTF_8 = StandardCharsets.UTF_8;

    public  String encrypt(byte[] pText) throws Exception {
    	var password = properties.getEncryptPass();
        var salt = CryptoUtils.getRandomNonce(SALT_LENGTH_BYTE);
        var iv = CryptoUtils.getRandomNonce(IV_LENGTH_BYTE);
        var aesKeyFromPassword = CryptoUtils.getAESKeyFromPassword(password.toCharArray(), salt);

        var cipher = Cipher.getInstance(ENCRYPT_ALGO);
        cipher.init(Cipher.ENCRYPT_MODE, aesKeyFromPassword, new GCMParameterSpec(TAG_LENGTH_BIT, iv));

        var cipherText = cipher.doFinal(pText);
        var cipherTextWithIvSalt = ByteBuffer.allocate(iv.length + salt.length + cipherText.length)
                .put(iv)
                .put(salt)
                .put(cipherText)
                .array();

        return Base64.getEncoder().encodeToString(cipherTextWithIvSalt);

    }

    // we need the same password, salt and iv to decrypt it
    public  String decrypt(@NotNull String cText) throws Exception {

    	var password =  properties.getEncryptPass();
        var decode = Base64.getDecoder().decode(cText.getBytes(UTF_8));
        var bb = ByteBuffer.wrap(decode);

        var iv = new byte[IV_LENGTH_BYTE];
        bb.get(iv);

        var salt = new byte[SALT_LENGTH_BYTE];
        bb.get(salt);

        var cipherText = new byte[bb.remaining()];
        bb.get(cipherText);

        var aesKeyFromPassword = CryptoUtils.getAESKeyFromPassword(password.toCharArray(), salt);
        var cipher = Cipher.getInstance(ENCRYPT_ALGO);
        cipher.init(Cipher.DECRYPT_MODE, aesKeyFromPassword, new GCMParameterSpec(TAG_LENGTH_BIT, iv));
        var plainText = cipher.doFinal(cipherText);

        return new String(plainText, UTF_8);

    }

    public static void main(String[] args) {
        try {
            // 1. Criamos um "mock" manual das propriedades
            SystemProperties mockProps = new SystemProperties() {
                @Override
                public String getEncryptPass() {
                    return "j]h82[V8HeGF-vG_"; // Use a senha que está no seu .properties
                }
            };

            // 2. Instanciamos o Encryptor e injetamos as propriedades manualmente
            EncryptorAesGcmPassword encryptor = new EncryptorAesGcmPassword();

            // Como o campo é privado e o Spring usa reflexão,
            // em um teste real usaríamos ReflectionTestUtils,
            // mas para um main simples, vamos ajustar a visibilidade ou usar um Mock.
            // DICA: Se você mudar o @Autowired para um construtor, fica mais fácil testar.

            // Para este exemplo funcionar no seu main, você precisará setar o campo via Reflexão:
            java.lang.reflect.Field field = EncryptorAesGcmPassword.class.getDeclaredField("properties");
            field.setAccessible(true);
            field.set(encryptor, mockProps);

            // 3. Teste com número de cartão
            String numeroCartao = "5502094988998758";
            System.out.println("Cartão Original: " + numeroCartao);

            // Criptografando
            String cartaoCriptografado = encryptor.encrypt(numeroCartao.getBytes(StandardCharsets.UTF_8));
            System.out.println("Criptografado (Base64): " + cartaoCriptografado);

            // Descriptografando para conferir
            String cartaoDescriptografado = encryptor.decrypt(cartaoCriptografado);
            System.out.println("Descriptografado: " + cartaoDescriptografado);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

//    public static void main(String[] args) throws Exception {
//
//        String OUTPUT_FORMAT = "%-30s:%s";
//        String PASSWORD = "this is a password";
//        String pText = "AES-GSM Password-Bases encryption!";
//
//        String encryptedTextBase64 = EncryptorAesGcmPassword.encrypt(pText.getBytes(UTF_8));
//
//        System.out.println("\n------ AES GCM Password-based Encryption ------");
//        System.out.println(String.format(OUTPUT_FORMAT, "Input (plain text)", pText));
//        System.out.println(String.format(OUTPUT_FORMAT, "Encrypted (base64) ", encryptedTextBase64));
//
//        System.out.println("\n------ AES GCM Password-based Decryption ------");
//        System.out.println(String.format(OUTPUT_FORMAT, "Input (base64)", encryptedTextBase64));
//
//        String decryptedText = EncryptorAesGcmPassword.decrypt(encryptedTextBase64);
//        System.out.println(String.format(OUTPUT_FORMAT, "Decrypted (plain text)", decryptedText));
//
//    }

}
