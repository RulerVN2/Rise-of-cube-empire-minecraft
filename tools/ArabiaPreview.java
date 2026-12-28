import com.aoe2mod.world.ArabiaLayout;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

/** Draw a top-down image of the Arabia layout (fake height to show hills/ponds; trees, mines, starting areas exactly as in game).
 *  Run: javac -d /tmp/x src/main/java/com/aoe2mod/world/ArabiaLayout.java tools/ArabiaPreview.java && java -cp /tmp/x ArabiaPreview 256 2 out.png [seed] */
public class ArabiaPreview {
    public static void main(String[] a) throws Exception {
        int size = Integer.parseInt(a[0]), players = Integer.parseInt(a[1]);
        long seed = a.length > 3 ? Long.parseLong(a[3]) : 12345L;
        ArabiaLayout L = new ArabiaLayout(size, players);
        int k = 4, pad = 12, half = size / 2;
        int w = (size + pad * 2) * k;
        BufferedImage img = new BufferedImage(w, w, BufferedImage.TYPE_INT_RGB);
        ArabiaLayout.Noise hills = (x, z) -> 0.55 * (0.9 * Math.sin(x * 0.045 + 1) * Math.cos(z * 0.04) + 0.5 * Math.sin((x + z) * 0.03));
        ArabiaLayout.Noise detail = (x, z) -> 0.6 * Math.sin(x * 0.2) * Math.sin(z * 0.17);
        for (int px = 0; px < w; px++) {
            for (int pz = 0; pz < w; pz++) {
                int x = px / k - half - pad, z = pz / k - half - pad;
                int h = L.height(x, z, hills, detail);
                int rgb;
                if (h < ArabiaLayout.SEA) rgb = h < ArabiaLayout.SEA - 6 ? 0x2A5C9E : 0x3F7FC4;
                else if (h <= ArabiaLayout.SEA + 1) rgb = 0xD9C98A;
                else {
                    double t = Math.max(-1, Math.min(1, (h - ArabiaLayout.BASE) / 7.0));
                    int r = (int) (190 + 25 * t), g = (int) (172 + 22 * t), b = (int) (94 + 15 * t);
                    rgb = (Math.min(255, r) << 16) | (Math.min(255, g) << 8) | Math.min(255, b);
                }
                img.setRGB(px, pz, rgb);
            }
        }
        List<ArabiaLayout.Spot> spots = L.spots(seed, -half - pad, -half - pad, half + pad, half + pad);
        int[] colors = {0x2F6B2A, 0xFFD42A, 0x8A8A8A, 0xD23A5A};
        int[] sizes = {5, 4, 4, 3};
        for (ArabiaLayout.Spot s : spots) {
            int cx = (s.x() + half + pad) * k + k / 2, cz = (s.z() + half + pad) * k + k / 2;
            int r = sizes[s.kind()] / 2;
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                int x = cx + dx, z = cz + dz;
                if (x >= 0 && z >= 0 && x < w && z < w) img.setRGB(x, z, colors[s.kind()]);
            }
        }
        for (int i = 0; i < players; i++) {   // Town Center 21x21
            int x0 = (L.startX(i) - 10 + half + pad) * k, z0 = (L.startZ(i) - 10 + half + pad) * k;
            for (int dx = 0; dx < 21 * k; dx++) for (int dz = 0; dz < 21 * k; dz++) {
                boolean edge = dx < 2 || dz < 2 || dx >= 21 * k - 2 || dz >= 21 * k - 2;
                img.setRGB(x0 + dx, z0 + dz, edge ? 0x222222 : (i % 2 == 0 ? 0x3D63B8 : 0xB83D3D));
            }
        }
        int bx0 = pad * k, bx1 = (size + pad) * k;           // map edge (world border)
        for (int i = bx0; i <= bx1; i++) for (int t = 0; t < 2; t++) {
            img.setRGB(i, bx0 + t, 0xFFFFFF); img.setRGB(i, bx1 - t, 0xFFFFFF);
            img.setRGB(bx0 + t, i, 0xFFFFFF); img.setRGB(bx1 - t, i, 0xFFFFFF);
        }
        ImageIO.write(img, "png", new File(a[2]));
        int[] count = new int[4];
        for (ArabiaLayout.Spot s : spots) count[s.kind()]++;
        System.out.println("trees=" + count[0] + " gold=" + count[1] + " stone=" + count[2] + " berry=" + count[3]);
    }
}
