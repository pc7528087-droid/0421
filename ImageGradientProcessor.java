import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImageGradientProcessor {

    public static void main(String[] args) {
        try {
            // 1. Setup File Paths
            File inputFile = new File("C:/Users/User/Desktop/111/713fe3780269.jpg");
            File outputFile = new File("C:/Users/User/Desktop/111/final_merged_output.png");

            // 2. Load Source Image
            BufferedImage source = ImageIO.read(inputFile);
            if (source == null) {
                System.err.println("Error: Could not load image.");
                return;
            }

            int width = source.getWidth();
            int height = source.getHeight();

            // 3. Create Gradient Image (Ix using Central Difference)
            BufferedImage gradientImg = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);

            for (int y = 1; y < height - 1; y++) {
                for (int x = 1; x < width - 1; x++) {
                    // Central Difference Formula: Ix ≈ [f(x+1, y) - f(x-1, y)] / 2
                    int grayRight = getLuminance(source.getRGB(x + 1, y));
                    int grayLeft = getLuminance(source.getRGB(x - 1, y));

                    // Add 128 offset for neutral gray visualization
                    int val = (grayRight - grayLeft) / 2 + 128;

                    // Clamp values to [0, 255]
                    val = Math.max(0, Math.min(255, val));

                    gradientImg.getRaster().setSample(x, y, 0, val);
                }
            }

            // 4. Merge Original and Result Side-by-Side
            BufferedImage merged = new BufferedImage(width * 2, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = merged.createGraphics();

            g2d.drawImage(source, 0, 0, null);           // Left: Original
            g2d.drawImage(gradientImg, width, 0, null);  // Right: Gradient Result

            g2d.dispose();

            // 5. Save Output
            ImageIO.write(merged, "png", outputFile);
            System.out.println("Process complete. Saved to: " + outputFile.getAbsolutePath());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static int getLuminance(int rgb) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        return (int) (0.299 * r + 0.587 * g + 0.114 * b);
    }
}