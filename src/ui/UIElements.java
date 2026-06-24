package src.ui;

import java.awt.*;
import java.io.File;
import java.text.SimpleDateFormat;

public class UIElements {

    // ==== Fonts =====
    public Font headerFont;
    public Font header2Font;
    public Font bodyFont;
    public Font bodyFontBold;

    // ==== Colors ====
    public static final Color WhiteTranslucent = new Color(255, 255, 255, 200);
    public static final Color Maroon = new Color(128, 0, 0);
    public static final Color MaroonAlpha = new Color(128, 0, 0, 155);
    public static final Color LightRed = new Color(242, 204, 204);
    public static final Color CustomGray = new Color(230, 230, 230);
    public static final Color darkGreen = new Color(2, 48, 32);
    public static final Color lightGreen = new Color(144, 238, 144);

    // ==== Time formatting ====
    public static SimpleDateFormat dateTime = new SimpleDateFormat("yyyy-MM-dd hh:mm a");

    public void loadFonts() {
        try {
            
            headerFont = Font.createFont(Font.TRUETYPE_FONT, new File("util/fonts/Poppins-ExtraBold.ttf"));
            headerFont = headerFont.deriveFont(Font.BOLD, 24);

            header2Font = Font.createFont(Font.TRUETYPE_FONT, new File("util/fonts/Montserrat-Bold.ttf"));
            header2Font = header2Font.deriveFont(Font.PLAIN, 16);

            bodyFont = Font.createFont(Font.TRUETYPE_FONT, new File("util/fonts/Montserrat-Regular.ttf"));
            bodyFont = bodyFont.deriveFont(Font.PLAIN, 12);

            bodyFontBold = Font.createFont(Font.TRUETYPE_FONT, new File("util/fonts/Montserrat-Bold.ttf"));
            bodyFontBold = bodyFontBold.deriveFont(Font.BOLD, 12);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
