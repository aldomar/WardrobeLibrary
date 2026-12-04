import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;

/**
 * Makes OCR test variants of one photo, the way the app would see it.
 * Usage: java Prep.java <photo> <outdir> <turn> [cropX cropY cropW cropH [cropTurn]]
 *   turn     : degrees (0, 90, 180, 270) to turn the photo upright (what the camera's EXIF note does)
 *   crop     : the tag, in pixels of the upright photo; cropTurn turns the cut-out until its text reads left to right
 *   base   : gray, long side 1600 (what the app saves and reads today)
 *   up2    : base enlarged 2x
 *   up2s   : up2 with contrast stretched (1st..99th percentile)
 *   up2si  : up2s inverted (light text on dark tag -> dark on light)
 *   crop*  : the same, from a crop of the ORIGINAL photo (what a crop step could give), long side 1600
 */
public class Prep {
    public static void main(String[] a) throws Exception {
        BufferedImage src = rotate(ImageIO.read(new File(a[0])), Integer.parseInt(a[2]));
        File out = new File(a[1]);
        out.mkdirs();
        System.out.println(a[0] + " " + src.getWidth() + "x" + src.getHeight());
        BufferedImage base = scale(gray(src), 1600.0 / Math.max(src.getWidth(), src.getHeight()));
        variants(base, out, "");
        if (a.length >= 7) {
            int x = Integer.parseInt(a[3]), y = Integer.parseInt(a[4]), w = Integer.parseInt(a[5]), h = Integer.parseInt(a[6]);
            BufferedImage crop = rotate(gray(src).getSubimage(x, y, w, h), a.length >= 8 ? Integer.parseInt(a[7]) : 0);
            crop = gray(crop);
            w = crop.getWidth(); h = crop.getHeight();
            double f = Math.min(1.0, 1600.0 / Math.max(w, h));
            variants(scale(crop, f), out, "crop-");
        }
    }

    static void variants(BufferedImage base, File out, String prefix) throws Exception {
        ImageIO.write(base, "png", new File(out, prefix + "base.png"));
        BufferedImage up2 = scale(base, 2.0);
        ImageIO.write(up2, "png", new File(out, prefix + "up2.png"));
        BufferedImage s = stretch(up2);
        ImageIO.write(s, "png", new File(out, prefix + "up2s.png"));
        ImageIO.write(invert(s), "png", new File(out, prefix + "up2si.png"));
        if (!prefix.isEmpty()) {
            for (int r : new int[] {2, 4}) {
                BufferedImage b = stretch(blur(blur(up2, r), r));
                ImageIO.write(b, "png", new File(out, prefix + "b" + r + ".png"));
                ImageIO.write(otsu(b), "png", new File(out, prefix + "b" + r + "o.png"));
                ImageIO.write(invert(otsu(b)), "png", new File(out, prefix + "b" + r + "oi.png"));
            }
        }
    }

    static BufferedImage rotate(BufferedImage s, int deg) {
        if (deg == 0) return s;
        boolean q = deg == 90 || deg == 270;
        int w = q ? s.getHeight() : s.getWidth(), h = q ? s.getWidth() : s.getHeight();
        BufferedImage d = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = d.createGraphics();
        g.translate(w / 2.0, h / 2.0);
        g.rotate(Math.toRadians(deg));
        g.translate(-s.getWidth() / 2.0, -s.getHeight() / 2.0);
        g.drawImage(s, 0, 0, null);
        g.dispose();
        return d;
    }

    static BufferedImage gray(BufferedImage src) {
        BufferedImage g = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D gr = g.createGraphics();
        gr.drawImage(src, 0, 0, null);
        gr.dispose();
        return g;
    }

    static BufferedImage scale(BufferedImage src, double f) {
        int w = (int) Math.round(src.getWidth() * f), h = (int) Math.round(src.getHeight() * f);
        BufferedImage d = new BufferedImage(w, h, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g = d.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return d;
    }

    static BufferedImage stretch(BufferedImage src) {
        int[] px = src.getRaster().getPixels(0, 0, src.getWidth(), src.getHeight(), (int[]) null);
        int[] sorted = px.clone();
        Arrays.sort(sorted);
        int lo = sorted[sorted.length / 100], hi = sorted[sorted.length * 99 / 100];
        if (hi <= lo) return src;
        for (int i = 0; i < px.length; i++) px[i] = Math.max(0, Math.min(255, (px[i] - lo) * 255 / (hi - lo)));
        BufferedImage d = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        d.getRaster().setPixels(0, 0, src.getWidth(), src.getHeight(), px);
        return d;
    }

    static BufferedImage blur(BufferedImage src, int r) {
        int n = 2 * r + 1; float[] k = new float[n * n]; java.util.Arrays.fill(k, 1f / (n * n));
        BufferedImage padded = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        new java.awt.image.ConvolveOp(new java.awt.image.Kernel(n, n, k), java.awt.image.ConvolveOp.EDGE_NO_OP, null).filter(src, padded);
        return padded;
    }

    static BufferedImage otsu(BufferedImage src) {
        int[] px = src.getRaster().getPixels(0, 0, src.getWidth(), src.getHeight(), (int[]) null);
        int[] hist = new int[256]; for (int p : px) hist[p]++;
        long total = px.length, sum = 0; for (int i = 0; i < 256; i++) sum += (long) i * hist[i];
        long sumB = 0, wB = 0; double best = -1; int t = 128;
        for (int i = 0; i < 256; i++) { wB += hist[i]; if (wB == 0) continue; long wF = total - wB; if (wF == 0) break;
            sumB += (long) i * hist[i]; double mB = (double) sumB / wB, mF = (double) (sum - sumB) / wF;
            double v = (double) wB * wF * (mB - mF) * (mB - mF); if (v > best) { best = v; t = i; } }
        for (int i = 0; i < px.length; i++) px[i] = px[i] > t ? 255 : 0;
        BufferedImage d = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        d.getRaster().setPixels(0, 0, src.getWidth(), src.getHeight(), px);
        return d;
    }

    static BufferedImage invert(BufferedImage src) {
        int[] px = src.getRaster().getPixels(0, 0, src.getWidth(), src.getHeight(), (int[]) null);
        for (int i = 0; i < px.length; i++) px[i] = 255 - px[i];
        BufferedImage d = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        d.getRaster().setPixels(0, 0, src.getWidth(), src.getHeight(), px);
        return d;
    }
}
