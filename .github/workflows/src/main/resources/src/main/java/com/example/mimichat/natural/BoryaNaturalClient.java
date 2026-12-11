package com.example.mimichat.natural;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;

import java.util.Locale;
import java.util.Random;

/**
 * Optional client-side personality layer. It deliberately does not replace or
 * patch MimiChatClient, its networking, task logic, guide system, or lore loader.
 */
public final class BoryaNaturalClient implements ClientModInitializer {
    private static final Random RANDOM = new Random();
    private static final long AUTONOMOUS_COOLDOWN_MS = 75_000L;
    private static final long REPLY_COOLDOWN_MS = 2_500L;
    private static final double COMPANION_RANGE_SQUARED = 24.0 * 24.0;

    private static long nextAutonomousAt;
    private static long nextReplyAt;
    private static long lastPlayerMessageAt;
    private static int conversationTurns;
    private static String lastTopic = "";
    private static String rememberedPlayerName = "";
    private static boolean greetedThisSession;

    @Override
    public void onInitializeClient() {
        ClientSendMessageEvents.CHAT.register(BoryaNaturalClient::onPlayerChat);
        ClientTickEvents.END_CLIENT_TICK.register(BoryaNaturalClient::onClientTick);
    }

    private static void onPlayerChat(String rawMessage) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || rawMessage == null || rawMessage.isBlank()) return;

        String message = normalize(rawMessage);
        if (!addressesBorya(message)) return;
        long now = System.currentTimeMillis();
        if (now < nextReplyAt) return;
        if (!hasNearbyBorya(client)) return;

        nextReplyAt = now + REPLY_COOLDOWN_MS;
        lastPlayerMessageAt = now;
        rememberedPlayerName = client.player.getName().getString();
        conversationTurns++;

        String reply = makeConversationalReply(message, client);
        if (reply != null && !reply.isBlank()) say(client, reply);
    }

    private static void onClientTick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.isPaused()) return;
        long now = System.currentTimeMillis();
        if (now < nextAutonomousAt || !hasNearbyBorya(client)) return;

        // Do not interrupt a conversation that is already in progress.
        if (now - lastPlayerMessageAt < 18_000L) return;
        nextAutonomousAt = now + AUTONOMOUS_COOLDOWN_MS + RANDOM.nextInt(45_000);

        String line = chooseContextualRemark(client);
        if (line != null) say(client, line);
    }

    private static boolean hasNearbyBorya(MinecraftClient client) {
        if (client.player == null || client.world == null) return false;
        Box area = client.player.getBoundingBox().expand(24.0);
        for (Entity entity : client.world.getOtherEntities(null, area, e ->
                e.getClass().getSimpleName().equals("BoryaEntity"))) {
            if (entity.squaredDistanceTo(client.player) <= COMPANION_RANGE_SQUARED) return true;
        }
        return false;
    }

    private static String makeConversationalReply(String message, MinecraftClient client) {
        if (containsAny(message, "xin chao", "chao borya", "hello", "hi borya", "hey")) {
            if (!greetedThisSession) {
                greetedThisSession = true;
                return pick("Chào! Hôm nay chúng ta định làm chuyện vĩ đại gì... ngoài việc sống sót?",
                        "Tôi đây! Tai vẫn dựng, bụng vẫn đói, tinh thần thì đang tải.",
                        "Chào chủ nhân! Tôi đã sẵn sàng. À, sẵn sàng sau khi ăn nhẹ.");
            }
            return pick("Lại gọi tôi à? Tôi vẫn ở đây, chưa bị creeper tuyển dụng đâu.",
                    "Có mặt! Tôi đang giả vờ bận để trông chuyên nghiệp thôi.");
        }
        if (containsAny(message, "cam on", "thank", "thanks"))
            return pick("Không có gì! Ghi công cho tôi bằng một miếng cá là được.",
                    "Đừng khách sáo. Tôi làm vì tình bạn... và phụ cấp cá.");
        if (containsAny(message, "xin loi", "sorry", "tha loi"))
            return pick("Được rồi, tôi tha thứ. Nhưng trí nhớ mèo thì dai lắm nhé.",
                    "Không sao. Chúng ta coi như chưa có vụ đó. Tôi sẽ ghi nhớ... trong lòng.");
        if (containsAny(message, "do ngu", "ngoc", "vo dung", "an hai"))
            return pick("Tôi không ngốc. Tôi chỉ đang thử nghiệm một chiến thuật rất khó hiểu.",
                    "Đánh giá hơi thấp rồi! Tôi là chuyên gia nằm nghỉ cấp cao.",
                    "Tôi ghi nhận góp ý. Bộ phận tự ái đang xử lý...");
        if (containsAny(message, "di dau", "lam gi", "ke hoach", "tiep theo"))
            return pick("Kế hoạch của tôi: khám phá, giúp đỡ, rồi tìm chỗ nào có đồ ăn.",
                    "Ta có thể đi phiêu lưu. Nhưng lần này nhớ kiểm tra đường về nhé.",
                    "Tôi đề xuất một chuyến thám hiểm. Nếu gặp hang sâu, chủ nhân đi trước nhé!");
        if (containsAny(message, "met", "buon ngu", "nghi ngoi"))
            return pick("Nghỉ một lát cũng được. Anh hùng mà kiệt sức thì ai mang cá cho tôi?",
                    "Tôi ủng hộ nghỉ ngơi. Đây là quyết định chiến thuật, không phải lười đâu.");
        if (containsAny(message, "yeu", "gioi", "tot lam", "gioi lam"))
            return pick("Tôi biết mà! Cứ khen tiếp đi, lông tôi sắp bóng lên rồi.",
                    "Cảm ơn! Tôi sẽ cố gắng giữ phong độ... ít nhất đến bữa tối.");
        if (containsAny(message, "cho", "ca", "an", "thuc an", "doi bung"))
            return pick("Tôi nghe thấy từ khóa quan trọng: đồ ăn. Xin hãy nói tiếp.",
                    "Bụng tôi vừa đồng ý với đề xuất đó.",
                    "Nếu đó là cá thì câu trả lời là có. Nếu là rau... tôi cần suy nghĩ.");
        if (containsAny(message, "yeu cau", "noi chuyen", "tam su", "ke chuyen"))
            return pick("Được thôi. Hôm nay tôi có rất nhiều chuyện để kể, dù phần lớn là chuyện tôi đói.",
                    "Tôi đang nghe đây. Chủ nhân cứ kể, tôi sẽ không phán xét... nhiều đâu.");

        if (conversationTurns % 5 == 0)
            return "Chúng ta nói chuyện khá lâu rồi đấy. Tôi thích thế. Nhưng tôi vẫn thích cá hơn một chút.";
        return pick("Ừm, tôi đang nghe. Nói tiếp đi, tôi đang cố hiểu theo cách của một chú mèo.",
                "Thú vị đấy! Tôi cần thêm một chút thời gian để suy nghĩ. Và một chút cá.",
                "Tôi chưa chắc hiểu hết, nhưng tôi vẫn ở phe của chủ nhân.",
                "Nếu chuyện này có liên quan đến kho báu hoặc cá, tôi hoàn toàn tập trung.");
    }

    private static String chooseContextualRemark(MinecraftClient client) {
        if (client.player.getHealth() <= client.player.getMaxHealth() * 0.35f)
            return pick("Chủ nhân, tình trạng sức khỏe không ổn đâu. Lùi lại hồi phục đi!",
                    "Này, đừng cố quá! Tôi không muốn chuyến phiêu lưu kết thúc ở đây.");

        if (client.player.getHungerManager().getFoodLevel() <= 6)
            return pick("Chủ nhân đói rồi kìa. Tôi có thể giúp tìm thức ăn... nếu được chia phần.",
                    "Bụng chủ nhân đang réo to đến mức tôi nghe thấy. Kiếm gì ăn thôi!");

        if (client.world.isThundering())
            return pick("Sấm sét! Tôi đề nghị tìm mái nhà. Bộ lông này không chống được thời tiết đâu.",
                    "Trời giông rồi. Tôi xin phép chuyển sang chế độ mèo trong nhà.");

        if (client.world.isRaining())
            return pick("Mưa nữa rồi... Lông tôi vừa mất độ phồng.",
                    "Tôi không ngại phiêu lưu, nhưng mưa thì hơi thiếu tôn trọng bộ lông.");

        if (client.world.getTimeOfDay() % 24000L >= 13_000L && client.world.getTimeOfDay() % 24000L <= 22_000L)
            return pick("Trời tối rồi. Đi cạnh tôi nhé, bóng đêm thường có nhiều thứ không thân thiện.",
                    "Ban đêm là thời điểm tuyệt vời để... ở gần nguồn sáng.");

        Box dangerArea = client.player.getBoundingBox().expand(9.0);
        boolean danger = !client.world.getOtherEntities(client.player, dangerArea,
                entity -> entity instanceof HostileEntity).isEmpty();
        if (danger)
            return pick("Có thứ không thân thiện ở gần! Tôi sẽ cảnh giác. Chủ nhân cũng vậy nhé.",
                    "Tôi phát hiện rắc rối. Kế hoạch: giữ bình tĩnh và đừng để chúng áp sát.");

        if (client.player.isSprinting())
            return pick("Chạy chậm thôi! Tôi có bốn chân nhưng không có vô hạn thể lực.",
                    "Chủ nhân đang chạy như bị creeper đuổi vậy. À... có bị thật không?");

        if (!lastTopic.equals("idle")) lastTopic = "idle";
        return pick("Mọi thứ yên bình quá. Tôi bắt đầu nghi ngờ thế giới đang chuẩn bị trò gì đó.",
                "Nếu chủ nhân cần ý kiến, tôi đề xuất: khám phá nơi mới. Hoặc ăn cá. Hai việc đều quan trọng.",
                "Tôi đang quan sát xung quanh. Một người bạn tốt phải luôn để ý... nhất là giờ ăn.");
    }

    private static boolean addressesBorya(String message) {
        return containsAny(message, "borya", "boria", "bo rya", "bor ya", "миша");
    }

    private static boolean containsAny(String text, String... terms) {
        for (String term : terms) if (text.contains(term)) return true;
        return false;
    }

    private static String normalize(String value) {
        return java.text.Normalizer.normalize(value.toLowerCase(Locale.ROOT), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replaceAll("[^\\p{L}\\p{N} ]", " ")
                .replaceAll("\\s+", " ").trim();
    }

    private static String pick(String... choices) {
        return choices[RANDOM.nextInt(choices.length)];
    }

    private static void say(MinecraftClient client, String line) {
        if (client.player == null || line == null || line.isBlank()) return;
        client.player.sendMessage(Text.literal("§d[Borya] §f" + line), false);
    }
}
