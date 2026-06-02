package com.agrolink.whatsapp;

import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Builds wa.me deep links pre-filled with order details.
 * No external API call: the URL is consumed by the user's WhatsApp client.
 */
@Service
public class WhatsAppService {

    /**
     * Builds a URL such as:
     *   https://wa.me/<phone>?text=Hola%2C%20solicito%20Maiz...
     *
     * Phone is sanitized: only digits are kept. Country code is required by WhatsApp.
     */
    public String buildOrderLink(String providerPhone, String productName, int quantity,
                                 Long orderId, java.math.BigDecimal totalPrice) {
        String digits = providerPhone == null ? "" : providerPhone.replaceAll("\\D", "");
        String message = String.format(
                "Hola, solicito %s x%d. Ref: %d. Precio: $%s",
                productName, quantity, orderId, totalPrice.toPlainString()
        );
        String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8);
        return "https://wa.me/" + digits + "?text=" + encoded;
    }
}
