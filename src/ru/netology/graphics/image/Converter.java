package ru.netology.graphics.image;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.WritableRaster;
import java.io.IOException;
import java.net.URL;

public class Converter implements TextGraphicsConverter {
    private int maxWidth;
    private int maxHeight;
    private double maxRatio;
    private TextColorSchema schema = new SchemaWindows();

    @Override
    public String convert(String url) throws IOException, BadImageSizeException {
        BufferedImage img = ImageIO.read(new URL(url));
        /** Ввожу newWidth и newHeight уже на этом этапе, чтобы была возможность на них сослаться далее даже если
         * уменьшение размеров в процессе не пригодится */
        int newWidth = img.getWidth();
        int newHeight = img.getHeight();

        /** Проверяю не превышает ли изображение допустимое соотношение сторон */
        if (maxRatio < ((double) Math.max(img.getWidth(), img.getHeight()) / Math.min(img.getHeight(), img.getWidth()))) {
            throw new BadImageSizeException((double) Math.max(img.getWidth(), img.getHeight()) / Math.min(img.getHeight(), img.getWidth()), maxRatio);
        }

        /** Если ширина/высота изображения превышает допустимые пар-ры, то пропорционально уменьшаю размеры.
         * В противном случае выбрасывается ошибка что пропорциональность обеспечить не удаётся */
        if (maxWidth != 0 && maxWidth < img.getWidth() || maxHeight != 0 && maxHeight < img.getHeight()) {
            for (int i = 105; i <= 1000; i += 5) {                                                     // С шагом 0,05 пытаюсь подобрать новые размеры
                double value = i / 100.0;                                                              // Переводной костыль для чисел с плавающей запятой
                if (img.getWidth() % value == 0 && img.getHeight() % value == 0) {                     // Проверяю что новые размеры делятся без остатка
                    if (img.getWidth() / value <= maxWidth && img.getHeight() / value <= maxHeight) {  // Проверяю что новые размеры не более выставленных ограничений
                        newWidth = (int) (img.getWidth() / value);
                        newHeight = (int) (img.getHeight() / value);                                   // Если проверки успешны, присваиваю новые размеры
                        break;
                    }
                }
            }
            if (newWidth == img.getWidth()) {                                                          // То есть если размер изображения не изменился
                throw new ImpossibleShrinkException(maxWidth, maxHeight);                              // (перебор не удался) - выбрасываю ошибку
            }
        }

        /** Блок кода предодавателя, до которого я с текущими знаниями не додумался бы */
        Image scaledImage = img.getScaledInstance(newWidth, newHeight, BufferedImage.SCALE_SMOOTH);
        BufferedImage bwImg = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D graphics = bwImg.createGraphics();
        graphics.drawImage(scaledImage, 0, 0, null);
        WritableRaster bwRaster = bwImg.getRaster();

        /** Пробегаюсь по каждому пикселю изображения, подбирая ему соответствующий символ и заполняя матрицу */
        char[][] symbolMatrix = new char[newHeight][newWidth];
        for (int h = 0; h < newHeight; h++) {
            for (int w = 0; w < newWidth; w++) {
                int color = bwRaster.getPixel(w, h, new int[3])[0];
                char c = schema.convert(color);
                symbolMatrix[h][w] = c;
            }
        }

        /** Приступаю к сборке текстового изображения воедино */
        String imgTxt = "";
        for (int h = 0; h < newHeight; h++) {
            for (int w = 0; w < newWidth; w++) {
                imgTxt += String.valueOf(symbolMatrix[h][w]) + String.valueOf(symbolMatrix[h][w]);
            }
            imgTxt += "\n";
        }
        return imgTxt;
    }

    @Override
    public void setMaxWidth(int maxWidth) {
        if (maxWidth <= 0) {
            System.out.println("Число должно быть целым и положительным (кол-во пикселей в ширину)!");
        } else this.maxWidth = maxWidth;
    }

    @Override
    public void setMaxHeight(int maxHeight) {
        if (maxHeight <= 0) {
            System.out.println("Число должно быть целым и положительным (кол-во пикселей в высоту)!");
        } else this.maxHeight = maxHeight;
    }

    @Override
    public void setMaxRatio(double maxRatio) {
        if (maxRatio <= 0) {
            System.out.println("Соотношение сторон должно быть положительным числом!");
        } else this.maxRatio = maxRatio;
    }

    @Override
    public void setTextColorSchema(TextColorSchema schema) {
        this.schema = schema;
    }
}
