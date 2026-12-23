package doiskin;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;

public class Skins {
    public static Identifier skin;
    public static SkinTextures.Model model = SkinTextures.Model.WIDE;
    public static String name = "gốc";
    private static boolean started;

    private static Path dir() {
        return FabricLoader.getInstance().getConfigDir().resolve("skins");
    }

    private static List<String> list() {
        try {
            Files.createDirectories(dir());
            try (var s = Files.list(dir())) {
                return s.map(p -> p.getFileName().toString())
                        .filter(n -> n.endsWith(".png")).sorted().toList();
            }
        } catch (Exception e) {
            return List.of();
        }
    }

    public static void start() {
        if (started) return;
        started = true;
        try {
            use(Files.readString(dir().resolve("chon.txt")));
        } catch (Exception e) {
            list();
        }
    }

    public static void next() {
        List<String> all = list();
        int i = all.indexOf(name) + 1;
        use(i < all.size() ? all.get(i) : "gốc");
        try {
            Files.writeString(dir().resolve("chon.txt"), name);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void use(String file) {
        skin = null;
        name = "gốc";
        if (file.equals("gốc")) return;
        try (InputStream in = Files.newInputStream(dir().resolve(file))) {
            Identifier id = Identifier.of("doiskin", "skin");
            MinecraftClient.getInstance().getTextureManager()
                    .registerTexture(id, new NativeImageBackedTexture(NativeImage.read(in)));
            model = file.endsWith("_slim.png") ? SkinTextures.Model.SLIM : SkinTextures.Model.WIDE;
            skin = id;
            name = file;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
