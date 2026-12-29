package multithreading.section4.performanceoptimzation.learning;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LatencyOptimizationImageProcessingGreyToPurple {
    public static final String SOURCE_FILE = "src/main/resources/many-flowers.jpg";
    public static final String DESTINATION_FILE = "src/main/resources/out/many-flowers.jpg";

    public static void main(String[] args) throws IOException {

        BufferedImage originalImage = ImageIO.read(new File(SOURCE_FILE));
        BufferedImage resultImage = new BufferedImage(originalImage.getWidth(), originalImage.getHeight(), BufferedImage.TYPE_INT_RGB);

        long startTime = System.currentTimeMillis();
//            recolorSingleThreaded(originalImage, resultImage);
        int numberOfThreads = 2;
        recolorMultithreaded(originalImage, resultImage, numberOfThreads);
        long endTime = System.currentTimeMillis();

        long duration = endTime - startTime;

        File outputFile = new File(DESTINATION_FILE);
        ImageIO.write(resultImage, "jpg", outputFile);

        System.out.println(String.valueOf(duration));
    }

    public static void recolorMultithreaded(BufferedImage originalImage, BufferedImage resultImage, int numberOfThreads) {
        List<Thread> threads = new ArrayList<>();
        int width = originalImage.getWidth();
        int height = originalImage.getHeight() / numberOfThreads;

        for (int i = 0; i < numberOfThreads; i++) {
            final int threadMultiplier = i;

            Thread thread = new Thread(() -> {
                int xOrigin = 0;
                int yOrigin = height * threadMultiplier;

                recolorImage(originalImage, resultImage, xOrigin, yOrigin, width, height);
            });

            threads.add(thread);
        }

        for (Thread thread : threads) {
            thread.start();
        }

        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
            }
        }
    }

    public static void recolorSingleThreaded(BufferedImage originalImage, BufferedImage resultImage) {
        recolorImage(originalImage, resultImage, 0, 0, originalImage.getWidth(), originalImage.getHeight());
    }

    // in the single threaded version we pass 0 to both. In the multithreading version we chose to partition by height
    // had we chosen to partition by width then outer for loop check (x < leftCorner + width && x < originalImage.getWidth())
    // would be used so we won't go out of bound.
    // i.e. partition by height: <b>x < leftCorner + width</b> && x < originalImage.getWidth(), bold part is unused
    // while partition by width: <b>y < topCorner + height</b> && y < originalImage.getHeight(), bold part is unused
    public static void recolorImage(BufferedImage originalImage, BufferedImage resultImage, int leftCorner, int topCorner,
                                    int width, int height) {
        for (int x = leftCorner; x < leftCorner + width && x < originalImage.getWidth(); x++) {
            for (int y = topCorner; y < topCorner + height && y < originalImage.getHeight(); y++) {
                recolorPixel(originalImage, resultImage, x, y);
            }
        }
    }

    public static void recolorPixel(BufferedImage originalImage, BufferedImage resultImage, int x, int y) {
        int rgb = originalImage.getRGB(x, y);

        int red = getRed(rgb);
        int green = getGreen(rgb);
        int blue = getBlue(rgb);

        int newRed;
        int newGreen;
        int newBlue;

        // by trial and error to get combination of purple shade
        if (isShadeOfGrey(red, green, blue)) {
            newRed = Math.min(255, red + 10);
            newGreen = Math.max(0, green - 80);
            newBlue = Math.max(0, blue - 20);
        } else {
            newRed = red;
            newGreen = green;
            newBlue = blue;
        }
        int newRGB = createRGBFromColors(newRed, newGreen, newBlue);
        setRGB(resultImage, x, y, newRGB);
    }

    public static void setRGB(BufferedImage image, int x, int y, int rgb) {
        image.getRaster().setDataElements(x, y, image.getColorModel().getDataElements(rgb, null));
    }

    /**
     * Here image pixel encoding is represented in ARGB
     * ARGB - Alpha (transparency), Red, Green, Blue; each component is represented in memory by 1 byte i.e. 8 bits (00000000)(00000000)(00000000)(00000000).
     * In hexadecimal 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, A, B, C, D, E, F;
     * here each bits can have 0x-0xFF range i.e. 0 to 255 in int which counts to 2^8=256
     * <p>
     * [COLOUR COMPONENT EXTRACTION]
     * <p>
     * In order to get a particular component (red, green, or blue), we need to first get rid of all the other color components in the pixel, while keeping the desired component.
     * To achieve this we apply a bitmask.
     * A bitmask defines which bits we want to keep, and which bits we want to clear.
     * We apply a bitwise AND with 0x00 (0000 0000 in binary) to get rid of a component since X AND 0 = 0, for any X.
     * We apply a bitwise AND with 0xFF (1111 1111 in binary) to keep the value of a component since X AND 1 = X, for any X.
     * <p>
     * However, after applying a bitmask we are not done. We still need to shift the byte representing our component to the lowest byte.
     * <p>
     * For example in the getRed(..) method, after we apply the bitmask on 0x76543210 we end up with 0x00540000, but what we need is 0x00000054
     * So we need to shift all the bits in the result of the bitmask to the right., using the >> operator.
     * For the blue color extraction, we don't need to perform any shifting since it's already the right-most byte.
     * For the green color extraction, we need to move all the bits 1 byte (8 bits) to the right.
     * For the red color extraction, we need to move all the bits 2 bytes (16 bits) to the right.
     */

    // no shifting needed as explained above
    public static int getBlue(int rgb) {
        return rgb & 0x000000FF;
    }

    // we need to shift bits to right most place
    public static int getGreen(int rgb) {
        return (rgb & 0x0000FF00) >> 8;
    }

    // we need to shift bits to right most place
    public static int getRed(int rgb) {
        return (rgb & 0x00FF0000) >> 16;
    }

    /**
     * [COMBINING COLOUR COMPONENTS INTO PIXEL]
     * <p>
     * We perform the opposite of color component extraction. We take each component and shift it to the right place in the ARGB pixel representation.
     * Blue is placed at the lowest byte so we simply bitwise OR the pixel color representation with the blue component
     * Green needs to be placed at the second byte so it is first shifted 1 byte (8 bits) to the left, and then is bitwise ORed with the pixel color
     * Similarly, red needs to be placed at the third byte so its component is shifted 2 bytes (16 bits) to the left, and then it is bitwise ORed with the pixel color
     * <p>
     * The final step is to set the transparency level to the highest, making the color completely opaque (0 levels mean fully transparent, 255 means fully opaque).
     * That is achieved by setting the left-most byte, representing the alpha component to 0xFF which is 1111 1111 in binary.
     */
    public static int createRGBFromColors(int red, int green, int blue) {
        int rgb = 0;

        // rgb = (rgb | blue) as explained above to ADD blue colour to rgb
        rgb |= blue;

        // rgb = rgb | (green << 8) as explained above to ADD green colour to rgb
        rgb |= green << 8;

        // rgb = rgb | (red << 16) as explained above to ADD red colour to rgb
        rgb |= red << 16;

        // rgb = rgb | (alpha full component value << 24) as explained above to ADD full opacity to rgb, alternatively
        rgb |= 0xFF000000;

        return rgb;
    }

    /**
     * Various shades of grey are created when all 3 pigments are roughly equal
     * i.e. they do not differ ROUGHLY more than 30 between all three components.
     * <p>
     * White = 255, 255, 255
     * Grey = 127.5, 127.5, 127.5 i.e half
     * Black = 0, 0, 0
     */
    public static boolean isShadeOfGrey(int red, int green, int blue) {
        return Math.abs(red - green) < 30
                && Math.abs(red - blue) < 30
                && Math.abs(green - blue) < 30;
    }
}
