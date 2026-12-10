package com.ecom.webbanhang.service;

import com.ecom.webbanhang.dto.chat.ChatProductSuggestion;
import com.ecom.webbanhang.dto.chat.ChatResponse;
import com.ecom.webbanhang.entity.Product;
import com.ecom.webbanhang.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {
    private final ProductRepository productRepository;

    public ChatResponse reply(String rawMessage) {
        String message = normalize(rawMessage);

        if (containsAny(message, "chao", "hello", "hi", "xin chao")) {
            return base("Xin chào! Mình có thể giúp bạn tìm mỹ phẩm, so sánh sản phẩm hoặc hướng dẫn đặt hàng.",
                    "GREETING",
                    List.of("Tìm sản phẩm", "Sản phẩm cho da dầu", "Cách đặt hàng"));
        }
        if (containsAny(message, "dat hang", "mua hang", "thanh toan", "checkout", "gio hang")) {
            return base("Bạn có thể thêm sản phẩm vào giỏ, đăng nhập, mở giỏ hàng rồi nhấn Thanh toán. Sau khi đặt hàng, bạn có thể xem trạng thái trong mục Đơn hàng.",
                    "ORDER_HELP",
                    List.of("Xem giỏ hàng", "Xem đơn hàng", "Tìm sản phẩm"));
        }
        if (containsAny(message, "doi tra", "hoan tien", "giao hang", "van chuyen", "chinh sach")) {
            return base("Hiện chatbot demo chưa thể xác nhận chính sách của từng đơn. Bạn vui lòng liên hệ cửa hàng để được xử lý nhanh về giao hàng, đổi/trả hoặc hoàn tiền.",
                    "POLICY",
                    List.of("Cách đặt hàng", "Tìm sản phẩm", "Liên hệ"));
        }

        List<Product> matches = findProducts(message);
        if (matches.isEmpty()) {
            return base("Mình chưa tìm thấy sản phẩm phù hợp với mô tả này. Bạn có thể cho mình biết loại da, mức ngân sách hoặc tên sản phẩm cần tìm.",
                    "NO_MATCH",
                    List.of("Da dầu", "Da khô", "Dưới 300 nghìn"));
        }

        String reply = "Mình tìm được " + matches.size()
                + " lựa chọn phù hợp. Bạn có thể mở sản phẩm để xem mô tả, giá và tồn kho mới nhất.";
        return ChatResponse.builder()
                .reply(reply)
                .intent("PRODUCT_SEARCH")
                .products(matches.stream().map(this::toSuggestion).collect(Collectors.toList()))
                .quickReplies(List.of("Sản phẩm còn hàng", "Da dầu", "Da khô"))
                .build();
    }

    private List<Product> findProducts(String message) {
        String keyword = extractSearchKeyword(message);
        List<Product> all = productRepository.findAll(PageRequest.of(0, 24)).getContent();
        if (keyword.isEmpty()) {
            return all.stream()
                    .filter(product -> product.getQuantity() != null && product.getQuantity() > 0)
                    .limit(3)
                    .toList();
        }

        return all.stream()
                .map(product -> new ScoredProduct(product, score(product, keyword, message)))
                .filter(scored -> scored.score() > 0)
                .sorted((left, right) -> Integer.compare(right.score(), left.score()))
                .limit(3)
                .map(ScoredProduct::product)
                .toList();
    }

    private int score(Product product, String keyword, String message) {
        String haystack = normalize(product.getName() + " "
                + nullToEmpty(product.getDescription()) + " "
                + (product.getCategory() != null ? product.getCategory().getName() : ""));
        int score = 0;
        for (String word : keyword.split("\\s+")) {
            if (word.length() >= 2 && haystack.contains(word)) score += 3;
        }
        if (message.contains("da dau") && (haystack.contains("dau") || haystack.contains("toner"))) score += 4;
        if (message.contains("da kho") && (haystack.contains("duong") || haystack.contains("kem") || haystack.contains("serum"))) score += 4;
        if (message.contains("con hang") && product.getQuantity() != null && product.getQuantity() > 0) score += 5;
        return score;
    }

    private String extractSearchKeyword(String message) {
        String[] stopWords = {"tim", "tôi", "toi", "cho", "can", "san", "pham", "mỹ", "my",
                "co", "gi", "nao", "voi", "vui long", "duoi", "nghin", "ngan", "dong", "con", "hang"};
        String keyword = message;
        for (String stopWord : stopWords) {
            keyword = keyword.replace(stopWord, " ");
        }
        return keyword.replaceAll("[^a-z0-9\\s]", " ").replaceAll("\\s+", " ").trim();
    }

    private ChatProductSuggestion toSuggestion(Product product) {
        return ChatProductSuggestion.builder()
                .id(product.getId())
                .name(product.getName())
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : null)
                .imageUrl(product.getImageUrl())
                .price(product.getPrice())
                .quantity(product.getQuantity())
                .build();
    }

    private ChatResponse base(String reply, String intent, List<String> quickReplies) {
        return ChatResponse.builder()
                .reply(reply)
                .intent(intent)
                .products(List.of())
                .quickReplies(quickReplies)
                .build();
    }

    private boolean containsAny(String message, String... terms) {
        for (String term : terms) {
            if (message.contains(term)) return true;
        }
        return false;
    }

    private String normalize(String value) {
        String normalized = Normalizer.normalize(nullToEmpty(value), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
        return normalized.replaceAll("[^a-z0-9\\s]", " ").replaceAll("\\s+", " ").trim();
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private record ScoredProduct(Product product, int score) {}
}
